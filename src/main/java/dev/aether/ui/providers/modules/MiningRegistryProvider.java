package dev.aether.ui.providers.modules;

import dev.aether.config.AetherConfig;
import dev.aether.modules.mining.MiningAutomationManager;
import dev.aether.ui.MainGUIRegistry;
import dev.aether.ui.providers.base.AbstractMiningRegistryProvider;
import dev.aether.ui.settings.InfoSetting;
import dev.aether.ui.settings.ListSetting;
import dev.aether.ui.settings.ModulesTab;
import dev.aether.ui.settings.SettingGroup;

import java.util.List;

public final class MiningRegistryProvider extends AbstractMiningRegistryProvider {
    public MiningRegistryProvider() {
        super(3);
    }

    @Override
    protected ModulesTab.SubTab createSubTab() {
        SettingGroup metalDetector = SettingGroup.alwaysOn(
                        "Metal Detector",
                        "Crystal Hollows metal detector automation and backpack filling")
                .add(new InfoSetting("Trigger",
                        () -> "Run /aether metaldetector to start or stop the solver. This menu only edits backpack options.")
                        .multiline())
                .add(new ListSetting("Blacklist Backpacks", "Add backpack number (1-18)",
                        () -> AetherConfig.METAL_DETECTOR_BACKPACK_BLACKLIST.get(),
                        values -> {
                            AetherConfig.METAL_DETECTOR_BACKPACK_BLACKLIST.set(values);
                            AetherConfig.save();
                        }));

        SettingGroup oreScanner = SettingGroup.alwaysOn(
                        "Ore Scanner",
                        "Nearby ore detection and AOTE/AOTV hotbar helper")
                .add(new InfoSetting("Scanner Status", MiningAutomationManager::getScannerStatus).multiline())
                .add(new InfoSetting("Controls",
                        () -> "F9: toggle nearby ore scan. F8: toggle mining assist while aiming at a supported block. The scanner reports target coordinates and AOTE range guidance; it does not move or teleport the player." ).multiline());

        return MainGUIRegistry.subTab(
                "Metal Detector",
                "Crystal Hollows metal detector automation settings",
                List.of(metalDetector, oreScanner));
    }
}
