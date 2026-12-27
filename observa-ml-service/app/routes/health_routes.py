from fastapi import APIRouter
from datetime import datetime

router = APIRouter(prefix="/api/ml", tags=["Health"])


@router.get("/health")
async def health_check():
    """Health check endpoint"""
    return {
        "status": "UP",
        "service": "Observa ML Service",
        "version": "1.0.0",
        "timestamp": datetime.now().isoformat()
    }


@router.get("/info")
async def info():
    """Service information"""
    return {
        "name": "Observa ML Service",
        "description": "AI-powered analytics for DevOps monitoring",
        "features": [
            "Anomaly Detection",
            "Predictive Analytics",
            "Root Cause Analysis"
        ],
        "models": {
            "anomaly_detection": "Isolation Forest",
            "prediction": "Linear Trend Analysis",
            "root_cause": "Correlation Analysis"
        },
        "endpoints": {
            "health": "/api/ml/health",
            "anomaly_detection": "/api/ml/anomaly/detect",
            "prediction": "/api/ml/predict",
            "root_cause": "/api/ml/root-cause"
        }
    }