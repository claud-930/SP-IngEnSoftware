import os
from pathlib import Path

import numpy as np
import tensorflow as tf
from sklearn.ensemble import IsolationForest

MODEL_DIR = Path(os.getenv("MODEL_DIR", "models"))
MODEL_VERSION = "tf-2.18-flowgov-v1"


class ModelManager:
    def __init__(self):
        MODEL_DIR.mkdir(parents=True, exist_ok=True)
        self.delay_model = self._build_delay_model()
        self.priority_model = self._build_priority_model()
        self.anomaly_detector = IsolationForest(
            contamination=0.12,
            random_state=42,
            n_estimators=100,
        )
        self._warmup()

    def _build_delay_model(self) -> tf.keras.Model:
        model = tf.keras.Sequential(
            [
                tf.keras.layers.Input(shape=(6,)),
                tf.keras.layers.Dense(32, activation="relu"),
                tf.keras.layers.Dropout(0.1),
                tf.keras.layers.Dense(16, activation="relu"),
                tf.keras.layers.Dense(1, activation="sigmoid"),
            ],
            name="delay_risk_model",
        )
        model.compile(optimizer="adam", loss="mse")
        return model

    def _build_priority_model(self) -> tf.keras.Model:
        model = tf.keras.Sequential(
            [
                tf.keras.layers.Input(shape=(6,)),
                tf.keras.layers.Dense(24, activation="relu"),
                tf.keras.layers.Dense(12, activation="relu"),
                tf.keras.layers.Dense(1, activation="sigmoid"),
            ],
            name="priority_model",
        )
        model.compile(optimizer="adam", loss="mse")
        return model

    def _warmup(self):
        rng = np.random.default_rng(42)
        synthetic = rng.random((200, 6), dtype=np.float32)
        delay_labels = np.clip(synthetic[:, 0] / 30 + synthetic[:, 1] * 0.1, 0, 1)
        priority_labels = np.clip(1 - synthetic[:, 0] / 40 + synthetic[:, 1] * 0.15, 0, 1)

        self.delay_model.fit(synthetic, delay_labels, epochs=8, batch_size=32, verbose=0)
        self.priority_model.fit(synthetic, priority_labels, epochs=8, batch_size=32, verbose=0)
        self.anomaly_detector.fit(synthetic)

        delay_path = MODEL_DIR / "delay_model.keras"
        priority_path = MODEL_DIR / "priority_model.keras"
        self.delay_model.save(delay_path)
        self.priority_model.save(priority_path)

    def predict_delay(self, features: np.ndarray) -> tuple[float, float]:
        if features.shape[0] == 0:
            return 0.0, 0.0
        score = float(self.delay_model.predict(features, verbose=0)[0][0])
        confidence = min(0.99, 0.75 + score * 0.2)
        return score, confidence

    def predict_priority(self, features: np.ndarray) -> np.ndarray:
        if features.shape[0] == 0:
            return np.array([])
        return self.priority_model.predict(features, verbose=0).flatten()

    def detect_anomalies(self, features: np.ndarray) -> tuple[np.ndarray, np.ndarray]:
        if features.shape[0] == 0:
            return np.array([]), np.array([])
        scores = -self.anomaly_detector.decision_function(features)
        predictions = self.anomaly_detector.predict(features)
        return scores, predictions


model_manager = ModelManager()
