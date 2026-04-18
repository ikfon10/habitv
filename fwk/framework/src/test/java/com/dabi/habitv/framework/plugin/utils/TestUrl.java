package com.dabi.habitv.framework.plugin.utils;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Live HTTP request to a broadcaster site; run with {@code -Pintegration}. */
@Tag("integration")
public class TestUrl {

    @Test
    public void test() {
        RetrieverUtils.getTitleByUrl("http://www.beinsports.fr");
    }
}
