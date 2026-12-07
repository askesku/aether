package dev.aether.ui.providers.modules;

import dev.aether.ui.MainGUIRegistry;
import dev.aether.ui.MainGUIRegistryProvider;
import dev.aether.ui.settings.InfoSetting;
import dev.aether.ui.settings.ModulesTab;
import dev.aether.ui.settings.SettingGroup;

import java.util.List;

public final class DungeonsRegistryProvider implements MainGUIRegistryProvider {
    @Override
    public void register(MainGUIRegistry.Registrar registrar) {
        SettingGroup overview = SettingGroup.alwaysOn(
                "Dungeon Utilities",
                "Dungeon progress, party and run assistance")
            .add(new InfoSetting("Dungeon Categories", () ->
                "Planned tools: floor and class tracking, secrets checklist, puzzle reference, " +
                "score and completion tracking, party finder notes, and run statistics.").multiline())
            .add(new InfoSetting("Current Status", () ->
                "Dungeon tools are not implemented in this build yet. No dungeon bot or automatic run completion is included.").multiline());
        registrar.registerModuleSection("dungeons", "Dungeons", 140, 1,
            MainGUIRegistry.subTab("Dungeons", "Dungeon trackers and run utilities", List.of(overview)));
    }
}