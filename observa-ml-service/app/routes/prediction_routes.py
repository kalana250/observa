from fastapi import APIRouter, HTTPException
from datetime import datetime
from loguru import logger

from app.schemas.ml_schemas import (
    PredictionRequest,
    PredictionResponse,
    RootCauseRequest,
    RootCauseResponse
)
from app.models.prediction_model import PredictionModel
from app.models.root_cause_analyzer import RootCauseAnalyzer

router = APIRouter(prefix="/api/ml", tags=["Prediction"])

# Initialize models
prediction_model = PredictionModel()
root_cause_analyzer = RootCauseAnalyzer()


@router.post("/predict", response_model=PredictionResponse)
async def predict_metrics(request: PredictionRequest):
    """
    Predict future server metrics using trend analysis
    """
    try:
        logger.info(
            f"Generating predictions for server: {request.server_id}"
        )

        result = prediction_model.predict(
            server_id=request.server_id,
            historical_data=request.historical_data,
            prediction_minutes=request.prediction_minutes
        )

        return result

    except Exception as e:
        logger.error(f"Prediction failed: {e}")
        raise HTTPException(
            status_code=500,
            detail=f"Prediction failed: {str(e)}"
        )


@router.post("/root-cause", response_model=RootCauseResponse)
async def analyze_root_cause(request: RootCauseRequest):
    """
    Analyze root cause of an incident using correlation analysis
    """
    try:
        logger.info(f"Analyzing incident: {request.incident_id}")

        result = root_cause_analyzer.analyze(
            incident_id=request.incident_id,
            server_id=request.server_id,
            affected_metric=request.affected_metric,
            incident_time=request.incident_time,
            related_metrics=request.related_metrics
        )

        return result

    except Exception as e:
        logger.error(f"Root cause analysis failed: {e}")
        raise HTTPException(
            status_code=500,
            detail=f"Analysis failed: {str(e)}"
        )