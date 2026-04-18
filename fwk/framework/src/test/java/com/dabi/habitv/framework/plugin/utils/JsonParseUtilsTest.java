package com.dabi.habitv.framework.plugin.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.dabi.habitv.api.plugin.exception.TechnicalException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

public class JsonParseUtilsTest {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(@JsonProperty("id") int id, @JsonProperty("name") String name) {}

    @Test
    public void parsesRecord() {
        final Item item = JsonParseUtils.parse("{\"id\":42,\"name\":\"alice\"}", Item.class);
        assertEquals(42, item.id());
        assertEquals("alice", item.name());
    }

    @Test
    public void ignoresUnknownFields() {
        // "extra" is not part of the record; should not fail.
        final Item item = JsonParseUtils.parse("{\"id\":1,\"name\":\"x\",\"extra\":true}", Item.class);
        assertEquals(1, item.id());
    }

    @Test
    public void parsesListWithTypeReference() {
        final String json = "[{\"id\":1,\"name\":\"a\"},{\"id\":2,\"name\":\"b\"}]";
        final List<Item> items = JsonParseUtils.parse(json, new TypeReference<List<Item>>() {});
        assertEquals(2, items.size());
        assertEquals("b", items.get(1).name());
    }

    @Test
    public void parsesFromInputStream() {
        final byte[] bytes = "{\"id\":7,\"name\":\"stream\"}".getBytes(StandardCharsets.UTF_8);
        final Item item = JsonParseUtils.parse(new ByteArrayInputStream(bytes), Item.class);
        assertEquals(7, item.id());
    }

    @Test
    public void wrapsIoExceptionInTechnicalException() {
        assertThrows(TechnicalException.class, () -> JsonParseUtils.parse("{not-json", Item.class));
    }
}
