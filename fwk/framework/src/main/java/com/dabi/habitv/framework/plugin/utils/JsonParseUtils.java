package com.dabi.habitv.framework.plugin.utils;

import com.dabi.habitv.api.plugin.exception.TechnicalException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;

/**
 * Typed Jackson helpers.
 *
 * <p>Centralizes how plugins parse JSON from external APIs so they avoid
 * {@code Map.class}/{@code List.class} + unchecked casts. Callers are
 * expected to pass either a record {@code MyDto} or a {@link TypeReference}
 * such as {@code new TypeReference<List<MyDto>>() {}}.</p>
 *
 * <p>The shared {@link ObjectMapper} is configured to ignore unknown JSON
 * properties (external APIs routinely ship more fields than a habiTv plugin
 * cares about) while preserving strict primitive parsing.</p>
 */
public final class JsonParseUtils {

    private static final ObjectMapper MAPPER =
            new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private JsonParseUtils() {}

    /** Shared read-only mapper for advanced call-sites that need {@code readTree(...)} etc. */
    public static ObjectMapper mapper() {
        return MAPPER;
    }

    public static <T> T parse(final String json, final Class<T> type) {
        try {
            return MAPPER.readValue(json, type);
        } catch (final IOException e) {
            throw new TechnicalException(e);
        }
    }

    public static <T> T parse(final String json, final TypeReference<T> type) {
        try {
            return MAPPER.readValue(json, type);
        } catch (final IOException e) {
            throw new TechnicalException(e);
        }
    }

    public static <T> T parse(final InputStream json, final Class<T> type) {
        try {
            return MAPPER.readValue(json, type);
        } catch (final IOException e) {
            throw new TechnicalException(e);
        }
    }

    public static <T> T parse(final InputStream json, final TypeReference<T> type) {
        try {
            return MAPPER.readValue(json, type);
        } catch (final IOException e) {
            throw new TechnicalException(e);
        }
    }
}
