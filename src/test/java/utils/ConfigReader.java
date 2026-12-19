package utils;

import java.util.Properties;
import java.io.*;

public final class ConfigReader {
    private static final Properties config = load("config.properties");
    private static final Properties data = load("input/testdata.properties");

    private static Properties load(String path) {
        var p = new Properties();
        try (var in = ConfigReader.class.getResourceAsStream("/"+path)) {
            if (in == null) throw new FileNotFoundException(path);
            p.load(new InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
            return p;
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    public static String get(String key) {
        return System.getProperty(key, config.getProperty(key));
    }

    public static java.nio.file.Path output(String category) {
        return java.nio.file.Path.of(System.getProperty("outputRoot", "output"), category);
    }

    public static String picturePath() {
        String resource = "/" + get("imageFolder") + "/" + data("picture");
        var url = ConfigReader.class.getResource(resource);
        if (url == null) throw new IllegalArgumentException("Missing upload fixture " + resource);
        try {
            return java.nio.file.Path.of(url.toURI()).toString();
        } catch (java.net.URISyntaxException e) { throw new IllegalArgumentException(resource,e); }
    }

    public static String data(String key) {
        return java.util.Objects.requireNonNull(data.getProperty(key),key);
    }
}
