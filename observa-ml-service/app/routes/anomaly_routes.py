from fastapi import APIRouter, HTTPException
from datetime import datetime
from loguru import logger

from app.schemas.ml_schemas import (
    AnomalyDetectionRequest,
    AnomalyDetectionResponse
)
from app.models.anomaly_detector import AnomalyDetector

router = APIRouter(prefix="/api/ml/anomaly", tags=["Anomaly"])

# Initialize detector (singleton)
detector = AnomalyDetector()


@router.post("/detect", response_model=AnomalyDetectionResponse)
async def detect_anomalies(request: AnomalyDetectionRequest):
    """
    Detect anomalies in server metrics using Isolation Forest
    """
    try:
        logger.info(f"Analyzing {len(request.metrics)} metrics")

        results = detector.detect(request.metrics)
        anomaly_count = sum(1 for r in results if r.is_anomaly)

        logger.info(f"Found {anomaly_count} anomalies")

        return AnomalyDetectionResponse(
            results=results,
            total_anomalies=anomaly_count,
            processed_at=datetime.now()
        )

    except Exception as e:
        logger.error(f"Anomaly detection failed: {e}")
        raise HTTPException(
            status_code=500,
            detail=f"Detection failed: {str(e)}"
        )


@router.post("/retrain")
async def retrain_model():
    """Retrain the anomaly detection model"""
    try:
        detector._train_initial_model()
        return {
            "success": True,
            "message": "Model retrained successfully",
            "timestamp": datetime.now().isoformat()
        }
    except Exception as e:
        raise HTTPException(
            status_code=500,
            detail=str(e)
        )


@router.get("/status")
async def get_model_status():
    """Get current model status"""
    return {
        "is_trained": detector.is_trained,
        "model_type": "Isolation Forest",
        "contamination": 0.1,
        "estimators": 100
    }