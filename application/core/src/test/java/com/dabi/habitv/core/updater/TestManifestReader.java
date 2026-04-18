package com.dabi.habitv.core.updater;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.jar.Attributes;
import java.util.jar.JarInputStream;
import java.util.jar.Manifest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestManifestReader {

    private static final String VERSION = "4.0.0-SNAPSHOT";

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {}

    @AfterAll
    public static void tearDownAfterClass() throws Exception {}

    @BeforeEach
    public void setUp() throws Exception {}

    @AfterEach
    public void tearDown() throws Exception {}

    @Test
    public final void test() {
        JarInputStream jarStream;
        try {
            jarStream = new JarInputStream(new FileInputStream("target/core-" + VERSION + ".jar"));
            final Manifest mf = jarStream.getManifest();
            assertEquals(VERSION, mf.getMainAttributes().get(Attributes.Name.IMPLEMENTATION_VERSION));
        } catch (final IOException e) {
            e.printStackTrace();
        }
    }
}
