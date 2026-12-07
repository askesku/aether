package dev.aether.ui.providers.modules;

import dev.aether.config.AetherConfig;
import dev.aether.ui.MainGUIRegistry;
import dev.aether.ui.MainGUIRegistryProvider;
import dev.aether.ui.settings.InfoSetting;
import dev.aether.ui.settings.ModulesTab;
import dev.aether.ui.settings.SettingGroup;
import dev.aether.ui.settings.SliderSetting;

import java.util.List;

public final class BazaarRegistryProvider implements MainGUIRegistryProvider {
    @Override
    public void register(MainGUIRegistry.Registrar registrar) {
        SettingGroup pricing = SettingGroup.alwaysOn(
                "Bazaar Tools",
                "Configure the existing Bazaar interaction timing and profit tools")
            .add(new InfoSetting("Available Tools", () ->
                "Aether already includes Bazaar item buying/selling helpers and a Bazaar-backed profit calculator. " +
                "Use these controls to tune menu interaction delays.").multiline())
            .add(new SliderSetting("Minimum Bazaar Delay", 0, 1000,
                () -> (float) AetherConfig.BAZAAR_DELAY_MIN.get(),
                v -> { AetherConfig.BAZAAR_DELAY_MIN.set(Math.round(v)); AetherConfig.save(); })
                .withDecimals(0).withSuffix(" ms"))
            .add(new SliderSetting("Maximum Bazaar Delay", 0, 1000,
                () -> (float) AetherConfig.BAZAAR_DELAY_MAX.get(),
                v -> { AetherConfig.BAZAAR_DELAY_MAX.set(Math.round(v)); AetherConfig.save(); })
                .withDecimals(0).withSuffix(" ms"))
            .add(new InfoSetting("Planned Bazaar Analytics", () ->
                "Live spread comparison, order-book history, flip watchlists, and profit-per-hour tracking are not implemented yet.").multiline());
        registrar.registerModuleSection("bazaar", "Bazaar", 110, 1,
            MainGUIRegistry.subTab("Bazaar", "Bazaar helpers and market analytics", List.of(pricing)));
    }
}