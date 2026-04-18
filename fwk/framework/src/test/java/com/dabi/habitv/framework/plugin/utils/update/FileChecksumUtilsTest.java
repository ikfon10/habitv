package com.dabi.habitv.framework.plugin.utils.update;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class FileChecksumUtilsTest {

    @TempDir
    Path tmp;

    @Test
    public void sha256Hex_matchesKnownVector() throws Exception {
        final Path f = tmp.resolve("f.txt");
        Files.writeString(f, "hello", StandardCharsets.UTF_8);
        assertEquals(
                "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824",
                FileChecksumUtils.sha256Hex(f.toFile()));
    }
}
