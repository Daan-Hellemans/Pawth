package be.kdg.integration3.pawth.service.weather;

import ai.onnxruntime.OrtException;

public interface RainPredictionService {
    float predictRainProbability(float[] features) throws OrtException;
}
