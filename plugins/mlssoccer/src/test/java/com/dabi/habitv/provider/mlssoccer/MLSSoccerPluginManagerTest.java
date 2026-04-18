package com.dabi.habitv.provider.mlssoccer;

import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class MLSSoccerPluginManagerTest extends BasePluginProviderTester {

    @Test
    public final void test() throws InstantiationException, IllegalAccessException, DownloadFailedException {
        testPluginProvider(MLSSoccerPluginManager.class, true);
    }
}
