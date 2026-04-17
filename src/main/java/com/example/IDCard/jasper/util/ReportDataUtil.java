package com.example.IDCard.jasper.util;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Date;
import java.util.regex.Pattern;

import com.fasterxml.jackson.databind.JsonNode;

public class ReportDataUtil {
    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");

    private static InputStream classpathStream(Class<?> clazz, String normalizedPath) {
        InputStream in = clazz.getResourceAsStream(normalizedPath);
        if (in != null) {
            return in;
        }
        String withoutLeadingSlash = normalizedPath.startsWith("/")
                ? normalizedPath.substring(1)
                : normalizedPath;
        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        if (contextLoader != null) {
            in = contextLoader.getResourceAsStream(withoutLeadingSlash);
            if (in != null) {
                return in;
            }
        }
        return ReportDataUtil.class.getResourceAsStream(normalizedPath);
    }

    public static String readString(Map<String, Object> data, String key, String fallback) {
        Object value = data.get(key);
        if (value == null) {
            return fallback;
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? fallback : text;
    }

    public static Date readDate(Map<String, Object> data, String key, Date fallback) {
        Object value = data.get(key);
        if (value == null) {
            return fallback;
        }
        if (value instanceof Date date) {
            return date;
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return fallback;
        }
        try {
            LocalDate localDate = LocalDate.parse(text);
            return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        } catch (DateTimeParseException ex) {
            return fallback;
        }
    }

    public static Integer readInt(Map<String, Object> data, String key, Integer fallback) {
        Object value = data.get(key);
        if (value == null) {
            return fallback;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    public static Boolean readBoolean(Map<String, Object> data, String key, Boolean fallback) {
        Object value = data.get(key);
        if (value == null) {
            return fallback;
        }
        if (value instanceof Boolean bool) {
            return bool;
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return fallback;
        }
        if ("true".equalsIgnoreCase(text)) {
            return true;
        }
        if ("false".equalsIgnoreCase(text)) {
            return false;
        }
        return fallback;
    }

    public static String readColor(Map<String, Object> data, String key, String fallback) {
        String value = readString(data, key, fallback);
        return HEX_COLOR.matcher(value).matches() ? value : fallback;
    }

    public static int[] resolvePageSize(String size, String orientation) {
        String normalizedSize = (size == null ? "A4" : size.trim().toUpperCase());
        String normalizedOrientation = (orientation == null ? "portrait" : orientation.trim().toLowerCase());
        Map<String, int[]> sizes = Map.ofEntries(
                Map.entry("A3_portrait", new int[] { 842, 1191 }),
                Map.entry("A3_landscape", new int[] { 1191, 842 }),
                Map.entry("A4_portrait", new int[] { 595, 842 }),
                Map.entry("A4_landscape", new int[] { 842, 595 }),
                Map.entry("A5_portrait", new int[] { 420, 595 }),
                Map.entry("A5_landscape", new int[] { 595, 420 }));
        return sizes.getOrDefault(normalizedSize + "_" + normalizedOrientation, new int[] { 595, 842 });
    }

    public static InputStream readImage(Class<?> clazz, Map<String, Object> data, String key, String fallbackPath) throws Exception {
        String path = readString(data, key, fallbackPath);
        if (path.startsWith("http://") || path.startsWith("https://")) {
            return URI.create(path).toURL().openStream();
        }

        String normalized = path.startsWith("/") ? path : "/" + path;
        InputStream classpath = classpathStream(clazz, normalized);
        if (classpath != null) {
            return classpath;
        }

        Path filePath = Path.of(path);
        if (Files.exists(filePath)) {
            return Files.newInputStream(filePath);
        }

        throw new FileNotFoundException("Image not found on classpath or filesystem: " + path);
    }

    public static String readText(JsonNode node, String key, String fallback) {
        JsonNode value = node.path(key);
        if (value.isMissingNode() || value.asText().isBlank()) {
            return fallback;
        }
        return value.asText();
    }

    public static Date parseDate(String dateValue, Date fallback) {
        if (dateValue == null || dateValue.isBlank()) {
            return fallback;
        }
        try {
            LocalDate localDate = LocalDate.parse(dateValue);
            return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        } catch (DateTimeParseException ex) {
            return fallback;
        }
    }

    public static InputStream openClasspathResource(Class<?> clazz, String resourcePath) throws IOException {
        if (resourcePath == null || resourcePath.isBlank()) {
            throw new FileNotFoundException("Classpath resource path is blank");
        }
        String normalized = resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath;
        InputStream in = classpathStream(clazz, normalized);
        if (in != null) {
            return in;
        }
        throw new FileNotFoundException("Classpath resource not found: " + resourcePath);
    }

    public static InputStream openJsonStream(Class<?> clazz, String jsonPath) throws IOException {
        String effectivePath = (jsonPath == null || jsonPath.isBlank()) ? "data.json" : jsonPath;
        String normalized = effectivePath.startsWith("/") ? effectivePath : "/" + effectivePath;
        InputStream fromClasspath = classpathStream(clazz, normalized);
        if (fromClasspath != null) {
            return fromClasspath;
        }

        Path filePath = Path.of(effectivePath);
        if (Files.exists(filePath)) {
            return Files.newInputStream(filePath);
        }
        throw new FileNotFoundException("JSON file not found: " + effectivePath);
    }

    public static InputStream openImageStream(Class<?> clazz, String imagePath, String fallbackPath) throws IOException {
        if (imagePath == null || imagePath.isBlank()) {
            imagePath = fallbackPath;
        }

        String normalized = imagePath.startsWith("/") ? imagePath : "/" + imagePath;
        InputStream stream = classpathStream(clazz, normalized);
        if (stream != null) {
            return stream;
        }

        Path path = Path.of(imagePath);
        if (Files.exists(path)) {
            return Files.newInputStream(path);
        }

        String fallbackNormalized = fallbackPath.startsWith("/") ? fallbackPath : "/" + fallbackPath;
        stream = classpathStream(clazz, fallbackNormalized);
        if (stream != null) {
            return stream;
        }

        Path fallbackFile = Path.of(fallbackPath);
        if (Files.exists(fallbackFile)) {
            return Files.newInputStream(fallbackFile);
        }

        throw new FileNotFoundException("Image not found (tried classpath and filesystem): " + imagePath
                + " and fallback: " + fallbackPath);
    }
}