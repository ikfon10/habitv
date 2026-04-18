package com.dabi.habitv.provider.canalplus;

import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class D8PluginManagerTest extends BasePluginProviderTester {

    @Test
    public final void testProviderD8() throws InstantiationException, IllegalAccessException {
        testPluginProvider(D8PluginManager.class, true);
    }
}
