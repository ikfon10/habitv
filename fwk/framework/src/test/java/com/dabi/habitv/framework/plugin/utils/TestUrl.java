package com.dabi.habitv.framework.plugin.utils;

import org.junit.Ignore;
import org.junit.Test;

// Integration test: hits a live broadcaster site. Skipped from CI until it is
// tagged with JUnit 5 @Tag("integration") in phase 2.5.
@Ignore("integration: requires network to www.beinsports.fr")
public class TestUrl {

    @Test
    public void test() {
        RetrieverUtils.getTitleByUrl("http://www.beinsports.fr");
    }
}
