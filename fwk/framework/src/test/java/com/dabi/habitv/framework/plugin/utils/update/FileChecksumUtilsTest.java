package com.dabi.habitv.framework.plugin.utils.update;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class FileChecksumUtilsTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void sha256Hex_matchesKnownVector() throws Exception {
        final File f = tmp.newFile();
        Files.writeString(f.toPath(), "hello", StandardCharsets.UTF_8);
        assertEquals(
                "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824", FileChecksumUtils.sha256Hex(f));
    }
}
