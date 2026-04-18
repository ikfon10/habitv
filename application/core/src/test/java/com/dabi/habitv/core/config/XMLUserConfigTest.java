package com.dabi.habitv.core.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

public class XMLUserConfigTest {

    @BeforeEach
    public void setUp() throws Exception {}

    @AfterEach
    public void tearDown() throws Exception {}

    @Test
    @Disabled("Copies testOldConfig.xml into cwd — re-enable with an isolated temp dir fixture")
    public void testInitConfig() throws IOException {
        File configFile = new File("config.xml");
        configFile.delete();
        Files.copy(new File("testOldConfig.xml").toPath(), configFile.toPath());
        UserConfig config = XMLUserConfig.initConfig();
        assertNotNull(config);
    }
}
