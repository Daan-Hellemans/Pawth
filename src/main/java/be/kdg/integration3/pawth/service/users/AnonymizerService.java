package be.kdg.integration3.pawth.service.users;

import org.springframework.core.io.Resource;

import java.io.IOException;
import java.util.List;

public interface AnonymizerService {

    List<String> loadWordsFromResource(Resource resource) throws IOException;

    String generateAnonymousName();
}
