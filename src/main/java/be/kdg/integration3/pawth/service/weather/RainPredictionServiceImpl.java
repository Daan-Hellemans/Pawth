package be.kdg.integration3.pawth.service.weather;

import ai.onnxruntime.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.util.Map;

@Service
public class RainPredictionServiceImpl implements RainPredictionService {

    private static final Logger logger = LoggerFactory.getLogger(RainPredictionServiceImpl.class);

    private final OrtEnvironment env;
    private final OrtSession session;

    public RainPredictionServiceImpl() throws Exception {
        env = OrtEnvironment.getEnvironment();

        ClassPathResource modelResource = new ClassPathResource("model/rain_random_forest.onnx");
        File tempFile = File.createTempFile("rain_model", ".onnx");
        try (InputStream in = modelResource.getInputStream();
             FileOutputStream out = new FileOutputStream(tempFile)) {
            in.transferTo(out);
        }
        session = env.createSession(tempFile.getAbsolutePath(), new OrtSession.SessionOptions());
        tempFile.deleteOnExit();
        logger.info("ONNX model loaded from {}", tempFile.getAbsolutePath());
    }

    @Override
    public float predictRainProbability(float[] features) throws OrtException {
        if (features.length != 26) {
            throw new IllegalArgumentException("Expected 26 features, got " + features.length);
        }

        try (OnnxTensor tensor = OnnxTensor.createTensor(env, FloatBuffer.wrap(features), new long[]{1, features.length});
             OrtSession.Result result = session.run(Map.of("input", tensor))) {
            float[][] probs = null;
            for (int i = 0; i < result.size(); i++) {
                Object output = result.get(i).getValue();
                if (output instanceof float[][] array) {
                    probs = array;
                    break;
                }
            }

            if (probs == null) {
                throw new RuntimeException("Could not find probability output in ONNX result.");
            }
            return probs[0][1];
        }
    }

}
