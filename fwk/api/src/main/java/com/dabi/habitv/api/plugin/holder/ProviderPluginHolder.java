package com.dabi.habitv.api.plugin.holder;

import com.dabi.habitv.api.plugin.api.PluginProviderInterface;
import java.util.Map;

public final class ProviderPluginHolder extends AbstractPluginHolder<PluginProviderInterface> {

    public ProviderPluginHolder(final Map<String, PluginProviderInterface> providerName2Provider) {
        super(providerName2Provider);
    }
}
