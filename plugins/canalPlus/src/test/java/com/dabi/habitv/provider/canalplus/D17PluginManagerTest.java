package com.dabi.habitv.provider.canalplus;

import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class D17PluginManagerTest extends BasePluginProviderTester {

    @Test
    public final void testProviderD17() throws InstantiationException, IllegalAccessException {
        testPluginProvider(D17PluginManager.class, true);
    }
}
