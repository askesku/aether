package dev.aether.ui.providers.modules;

import dev.aether.ui.MainGUIRegistry;
import dev.aether.ui.MainGUIRegistryProvider;
import dev.aether.ui.settings.InfoSetting;
import dev.aether.ui.settings.ModulesTab;
import dev.aether.ui.settings.SettingGroup;

import java.util.List;

public final class CombatRegistryProvider implements MainGUIRegistryProvider {
    @Override
    public void register(MainGUIRegistry.Registrar registrar) {
        SettingGroup overview = SettingGroup.alwaysOn(
                "Combat Utilities",
                "Combat-related tracking and assistance")
            .add(new InfoSetting("Combat Categories", () ->
                "Planned categories: Slayer bosses, Bestiary and mob kills, dragons, Kuudra, Crimson Isle, " +
                "dungeon combat, damage and DPS tracking, and combat skill progress.").multiline())
            .add(new InfoSetting("Current Status", () ->
                "These combat trackers are not implemented in this build. This page is a category landing page, not an active combat macro.").multiline());
        registrar.registerModuleSection("combat", "Combat", 130, 1,
            MainGUIRegistry.subTab("Combat", "Combat trackers and utilities", List.of(overview)));
    }
}