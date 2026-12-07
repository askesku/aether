package dev.aether.ui.providers.modules;

import dev.aether.ui.MainGUIRegistry;
import dev.aether.ui.MainGUIRegistryProvider;
import dev.aether.ui.settings.InfoSetting;
import dev.aether.ui.settings.SettingGroup;

import java.util.List;

/**
 * Kuudra and Slayer progression landing page.
 */
public final class KuudraRegistryProvider implements MainGUIRegistryProvider {
    @Override
    public void register(MainGUIRegistry.Registrar registrar) {
        SettingGroup overview = SettingGroup.alwaysOn(
                "Kuudra & Slayer",
                "Boss progression, preparation, and run statistics")
            .add(new InfoSetting("Planned Tools", () ->
                "Kuudra phase reference, equipment checklist, Slayer tier and drop tracking, " +
                "boss completion history, and loot/profit summaries.").multiline())
            .add(new InfoSetting("Current Status", () ->
                "This page is a foundation for progression utilities. It does not run boss fights or Slayer tasks automatically.").multiline());
        registrar.registerModuleSection("kuudra_slayer", "Kuudra / Slayer", 170, 1,
            MainGUIRegistry.subTab("Kuudra / Slayer", "Boss progression and run utilities", List.of(overview)));
    }
}
