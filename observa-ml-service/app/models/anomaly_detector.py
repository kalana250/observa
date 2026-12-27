import numpy as np
import joblib
from sklearn.ensemble import IsolationForest
from sklearn.preprocessing import StandardScaler
from datetime import datetime
from loguru import logger
from typing import List
import os

from app.schemas.ml_schemas import (
    MetricInput,
    AnomalyResult,
    AnomalySeverity
)
from app.config import settings


class AnomalyDetector:
    """
    Detects anomalies in server metrics using Isolation Forest
    """

    def __init__(self):
        self.model = None
        self.scaler = StandardScaler()
        self.is_trained = False
        self._initialize_model()

    def _initialize_model(self):
        """Initialize or load existing model"""
        if (os.path.exists(settings.ANOMALY_MODEL_PATH) and
                os.path.exists(settings.SCALER_PATH)):
            try:
                self.model = joblib.load(settings.ANOMALY_MODEL_PATH)
                self.scaler = joblib.load(settings.SCALER_PATH)
                self.is_trained = True
                logger.info("Loaded existing anomaly model")
            except Exception as e:
                logger.error(f"Failed to load model: {e}")
                self._train_initial_model()
        else:
            self._train_initial_model()

    def _train_initial_model(self):
        """Train with synthetic normal data"""
        logger.info("Training initial anomaly model...")

        np.random.seed(42)
        normal_data = np.random.normal(
            loc=[40, 50, 45, 1000000, 500000],
            scale=[10, 15, 10, 200000, 100000],
            size=(1000, 5)
        )

        # Clip CPU/Memory/Disk to 0-100
        normal_data[:, 0] = np.clip(normal_data[:, 0], 0, 100)
        normal_data[:, 1] = np.clip(normal_data[:, 1], 0, 100)
        normal_data[:, 2] = np.clip(normal_data[:, 2], 0, 100)

        # Fit scaler
        self.scaler.fit(normal_data)
        scaled_data = self.scaler.transform(normal_data)

        # Train Isolation Forest
        self.model = IsolationForest(
            contamination=settings.ANOMALY_CONTAMINATION,
            random_state=42,
            n_estimators=100
        )
        self.model.fit(scaled_data)

        # Save model
        os.makedirs(settings.MODELS_DIR, exist_ok=True)
        joblib.dump(self.model, settings.ANOMALY_MODEL_PATH)
        joblib.dump(self.scaler, settings.SCALER_PATH)

        self.is_trained = True
        logger.info("Anomaly model trained and saved")

    def detect(self, metrics: List[MetricInput]) -> List[AnomalyResult]:
        """Detect anomalies in metrics"""
        if not self.is_trained:
            logger.warning("Model not trained!")
            return []

        results = []

        # Convert to numpy array
        data = np.array([
            [m.cpu_usage, m.memory_usage, m.disk_usage,
             m.network_in, m.network_out]
            for m in metrics
        ])

        # Scale data
        try:
            scaled_data = self.scaler.transform(data)
        except Exception as e:
            logger.error(f"Scaling failed: {e}")
            return []

        # Get predictions: 1 = normal, -1 = anomaly
        predictions = self.model.predict(scaled_data)
        scores = self.model.score_samples(scaled_data)

        # Process each metric
        for i, metric in enumerate(metrics):
            is_anomaly = predictions[i] == -1
            score = float(scores[i])

            # Normalize score to 0-1
            normalized_score = max(0, min(1, (score + 0.5) * -2))

            severity = self._calculate_severity(
                metric, normalized_score, is_anomaly
            )
            reason = self._explain_anomaly(metric, is_anomaly)

            results.append(AnomalyResult(
                server_id=metric.server_id,
                is_anomaly=is_anomaly,
                anomaly_score=normalized_score,
                severity=severity,
                confidence=abs(score),
                reason=reason,
                timestamp=metric.timestamp or datetime.now()
            ))

        return results

    def _calculate_severity(
            self,
            metric: MetricInput,
            score: float,
            is_anomaly: bool
    ) -> AnomalySeverity:
        """Calculate severity based on score and metric values"""
        if not is_anomaly:
            return AnomalySeverity.LOW

        # Check if any metric is critical
        if (metric.cpu_usage > 90 or
                metric.memory_usage > 90 or
                metric.disk_usage > 90):
            return AnomalySeverity.CRITICAL

        if score > 0.8:
            return AnomalySeverity.HIGH
        elif score > 0.6:
            return AnomalySeverity.MEDIUM
        else:
            return AnomalySeverity.LOW

    def _explain_anomaly(
            self,
            metric: MetricInput,
            is_anomaly: bool
    ) -> str:
        """Generate human-readable explanation"""
        if not is_anomaly:
            return "Metrics within normal range"

        issues = []
        if metric.cpu_usage > 80:
            issues.append(f"High CPU usage ({metric.cpu_usage:.1f}%)")
        if metric.memory_usage > 80:
            issues.append(f"High memory usage ({metric.memory_usage:.1f}%)")
        if metric.disk_usage > 80:
            issues.append(f"High disk usage ({metric.disk_usage:.1f}%)")

        if issues:
            return "Anomaly detected: " + ", ".join(issues)
        else:
            return "Unusual pattern detected compared to baseline"