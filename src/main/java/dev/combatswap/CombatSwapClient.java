package dev.combatswap;

import net.fabricmc.api.ClientModInitializer;

public class CombatSwapClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SwapConfig.load();
        Keys.init();
        SwapHandler.init();
    }
}
