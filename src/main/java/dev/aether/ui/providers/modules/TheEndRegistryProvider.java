package dev.aether.ui.providers.modules;

import dev.aether.ui.MainGUIRegistry;
import dev.aether.ui.MainGUIRegistryProvider;
import dev.aether.ui.settings.InfoSetting;
import dev.aether.ui.settings.SettingGroup;

import java.util.List;

/**
 * The End feature landing page. Live combat automation is intentionally not
 * implemented here; this page describes the planned local assistance tools.
 */
public final class TheEndRegistryProvider implements MainGUIRegistryProvider {
    @Override
    public void register(MainGUIRegistry.Registrar registrar) {
        SettingGroup overview = SettingGroup.alwaysOn(
                "The End",
                "Enderman, Zealot, and End progression assistance")
            .add(new InfoSetting("Planned Tools", () ->
                "End route notes, spawn-area reference, kill and Bestiary progress tracking, " +
                "loot/profit estimates, and gear reminders.").multiline())
            .add(new InfoSetting("Current Status", () ->
                "This is a category page only. It does not automatically target or attack mobs.").multiline());
        registrar.registerModuleSection("the_end", "The End", 135, 1,
            MainGUIRegistry.subTab("The End", "End progression assistance", List.of(overview)));
    }
}
