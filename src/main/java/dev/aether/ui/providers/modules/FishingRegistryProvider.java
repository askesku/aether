package dev.aether.ui.providers.modules;

import dev.aether.ui.MainGUIRegistry;
import dev.aether.ui.MainGUIRegistryProvider;
import dev.aether.ui.settings.InfoSetting;
import dev.aether.ui.settings.SettingGroup;

import java.util.List;

/**
 * Fishing feature landing page for local tracking and reference utilities.
 */
public final class FishingRegistryProvider implements MainGUIRegistryProvider {
    @Override
    public void register(MainGUIRegistry.Registrar registrar) {
        SettingGroup overview = SettingGroup.alwaysOn(
                "Fishing Utilities",
                "Fishing progress, catches, and sea-creature reference tools")
            .add(new InfoSetting("Planned Tools", () ->
                "Fishing XP and catch tracking, sea-creature checklist, event and location notes, " +
                "loot summaries, and gear/bait reminders.").multiline())
            .add(new InfoSetting("Current Status", () ->
                "This page is a foundation for local tracking tools. It does not cast or reel automatically.").multiline());
        registrar.registerModuleSection("fishing", "Fishing", 160, 1,
            MainGUIRegistry.subTab("Fishing", "Fishing progress and reference tools", List.of(overview)));
    }
}
