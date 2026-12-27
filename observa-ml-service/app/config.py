import os
from dotenv import load_dotenv

load_dotenv()

class Settings:
    APP_NAME: str = "Observa ML Service"
    APP_VERSION: str = "1.0.0"
    DEBUG: bool = True
    
    # Server
    HOST: str = "0.0.0.0"
    PORT: int = 8086
    
    # CORS
    ALLOWED_ORIGINS: list = [
        "http://localhost:4200",
        "http://localhost:8080",
        "http://localhost:8082",
        "http://localhost:8083"
    ]
    
    # Model paths
    MODELS_DIR: str = "trained_models"
    ANOMALY_MODEL_PATH: str = f"{MODELS_DIR}/anomaly_model.pkl"
    SCALER_PATH: str = f"{MODELS_DIR}/scaler.pkl"
    
    # ML Config
    ANOMALY_CONTAMINATION: float = 0.1
    PREDICTION_WINDOW: int = 30  # minutes
    CPU_THRESHOLD: float = 85.0
    MEMORY_THRESHOLD: float = 85.0

settings = Settings()