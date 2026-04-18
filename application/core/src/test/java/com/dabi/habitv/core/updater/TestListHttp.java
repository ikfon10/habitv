package com.dabi.habitv.core.updater;

import com.dabi.habitv.framework.plugin.utils.update.FindArtifactUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Resolves a published artifact URL from GitHub; run with {@code -Pintegration}. */
@Tag("integration")
public class TestListHttp {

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
        final String groupId = "com.dabi.habitv";
        final String artifactId = "framework";
        final String coreVersion = "3.7.3";
        final boolean autoriseSnapshot = false;

        System.out.println(
                FindArtifactUtils.findLastVersionUrl(groupId, artifactId, coreVersion, autoriseSnapshot, ".jar"));
    }
}
