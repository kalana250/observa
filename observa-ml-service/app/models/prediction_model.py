import numpy as np
from datetime import datetime, timedelta
from typing import List
from loguru import logger

from app.schemas.ml_schemas import (
    MetricInput,
    PredictionPoint,
    PredictionResponse
)
from app.config import settings


class PredictionModel:
    """
    Predicts future metrics using linear trend analysis
    """

    def __init__(self):
        self.cpu_threshold = settings.CPU_THRESHOLD
        self.memory_threshold = settings.MEMORY_THRESHOLD
        logger.info("Prediction model initialized")

    def predict(
            self,
            server_id: str,
            historical_data: List[MetricInput],
            prediction_minutes: int = 30
    ) -> PredictionResponse:
        """Predict future metrics"""
        if len(historical_data) < 3:
            return self._empty_prediction(server_id)

        # Extract historical values
        cpu_values = [m.cpu_usage for m in historical_data]
        memory_values = [m.memory_usage for m in historical_data]

        # Calculate trends
        cpu_trend = self._calculate_trend(cpu_values)
        memory_trend = self._calculate_trend(memory_values)

        # Generate predictions
        predictions = []
        breach_time = None
        will_breach = False

        last_timestamp = historical_data[-1].timestamp or datetime.now()
        current_cpu = cpu_values[-1]
        current_memory = memory_values[-1]

        # Predict every 2 minutes
        for i in range(1, prediction_minutes // 2 + 1):
            future_time = last_timestamp + timedelta(minutes=i * 2)

            predicted_cpu = self._predict_value(
                current_cpu, cpu_trend, i
            )
            predicted_memory = self._predict_value(
                current_memory, memory_trend, i
            )

            # Clamp values
            predicted_cpu = max(0, min(100, predicted_cpu))
            predicted_memory = max(0, min(100, predicted_memory))

            # Calculate confidence (decreases with time)
            confidence = max(0.3, 1.0 - (i * 0.05))

            predictions.append(PredictionPoint(
                timestamp=future_time,
                predicted_cpu=predicted_cpu,
                predicted_memory=predicted_memory,
                confidence=confidence
            ))

            # Check for breach
            if not will_breach and (
                    predicted_cpu > self.cpu_threshold or
                    predicted_memory > self.memory_threshold
            ):
                will_breach = True
                breach_time = future_time

        recommendation = self._generate_recommendation(
            will_breach, breach_time, cpu_trend, memory_trend
        )

        return PredictionResponse(
            server_id=server_id,
            predictions=predictions,
            will_breach_threshold=will_breach,
            breach_time=breach_time,
            recommendation=recommendation,
            generated_at=datetime.now()
        )

    def _calculate_trend(self, values: List[float]) -> float:
        """Calculate trend using simple linear regression"""
        if len(values) < 2:
            return 0.0

        x = np.arange(len(values))
        y = np.array(values)

        n = len(x)
        slope = ((n * np.sum(x * y) - np.sum(x) * np.sum(y)) /
                 (n * np.sum(x ** 2) - np.sum(x) ** 2 + 1e-10))

        return float(slope)

    def _predict_value(
            self,
            current: float,
            trend: float,
            steps_ahead: int
    ) -> float:
        """Predict future value with trend"""
        noise = np.random.normal(0, 2)
        predicted = current + (trend * steps_ahead * 2) + noise
        return float(predicted)

    def _generate_recommendation(
            self,
            will_breach: bool,
            breach_time,
            cpu_trend: float,
            memory_trend: float
    ) -> str:
        """Generate human-readable recommendation"""
        if will_breach and breach_time:
            minutes_until = int(
                (breach_time - datetime.now()).total_seconds() / 60
            )
            return (
                f"Threshold breach predicted in {minutes_until} minutes. "
                "Consider scaling resources or investigating high usage."
            )

        if cpu_trend > 1.0 or memory_trend > 1.0:
            return (
                "Rising trend detected. "
                "Monitor closely for potential issues."
            )

        if cpu_trend < -1.0 and memory_trend < -1.0:
            return "Resources usage decreasing. System stabilizing."

        return "System metrics stable. No action needed."

    def _empty_prediction(self, server_id: str) -> PredictionResponse:
        """Return empty prediction when not enough data"""
        return PredictionResponse(
            server_id=server_id,
            predictions=[],
            will_breach_threshold=False,
            breach_time=None,
            recommendation="Insufficient historical data for prediction",
            generated_at=datetime.now()
        )