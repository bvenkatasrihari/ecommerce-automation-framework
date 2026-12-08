package com.automation.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * Reads JSON array test data files using Jackson {@link ObjectMapper}.
 */
public final class JsonReader {

    private static final Logger LOG = LoggerUtil.getLogger(JsonReader.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonReader() {
    }

    /**
     * Parses a JSON array of objects into a 2D Object array where each row holds one {@code Map<String, String>}.
     *
     * @param resourcePath classpath-relative path (e.g. {@code testdata/checkout-data.json})
     * @return Object[][] suitable for TestNG {@code @DataProvider}
     */
    public static Object[][] getJsonData(String resourcePath) {
        try (InputStream stream = openResource(resourcePath)) {
            List<Map<String, String>> records = MAPPER.readValue(
                    stream,
                    new TypeReference<List<Map<String, String>>>() {
                    }
            );
            Object[][] data = new Object[records.size()][1];
            for (int i = 0; i < records.size(); i++) {
                data[i][0] = records.get(i);
            }
            LOG.info("Loaded {} JSON test data records from {}", records.size(), resourcePath);
            return data;
        } catch (IOException e) {
            LOG.error("Failed to read JSON test data from {}", resourcePath, e);
            throw new IllegalStateException("Unable to read JSON test data: " + resourcePath, e);
        }
    }

    private static InputStream openResource(String resourcePath) throws IOException {
        InputStream stream = JsonReader.class.getClassLoader().getResourceAsStream(resourcePath);
        if (stream != null) {
            return stream;
        }
        Path fallback = Paths.get("src", "test", "resources", resourcePath);
        if (Files.exists(fallback)) {
            return Files.newInputStream(fallback);
        }
        throw new IllegalStateException("JSON test data file not found: " + resourcePath);
    }
}
