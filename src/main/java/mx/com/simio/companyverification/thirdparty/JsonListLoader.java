package mx.com.simio.companyverification.thirdparty;

import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public final class JsonListLoader {

  private JsonListLoader() {
  }

  public static <T> List<T> load(ObjectMapper objectMapper, String resourcePath, Class<T> type) {
    try (InputStream in = new ClassPathResource(resourcePath).getInputStream()) {
      return objectMapper.readValue(in,
          objectMapper.getTypeFactory().constructCollectionType(List.class, type));
    } catch (IOException e) {
      throw new IllegalStateException("Failed to load dataset from " + resourcePath, e);
    }
  }
}
