package dev.combatswap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class SwapConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static SwapConfig instance;

    // Features
    public boolean enabled = true;
    public boolean shieldSwap = true;     // enemy blocking -> axe
    public boolean breachSwap = true;     // enemy armored  -> Breach mace
    public boolean swapBack = true;       // return to original slot afterwards
    public boolean notify = true;         // action-bar message on swap
    public boolean playersOnly = false;   // ignore mobs

    // Which weapons trigger swaps
    public boolean fromSword = true;
    public boolean fromMace = true;       // shield swap only (a mace never breach-swaps to a mace)
    public boolean fromSpear = true;

    // Tuning
    public int swapBackTicks = 10;        // 20 ticks = 1 second
    public int armorThreshold = 1;        // min armor points on target for Breach swap

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("combatswap.json");
    }

    public static SwapConfig get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                instance = GSON.fromJson(Files.readString(p), SwapConfig.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (instance == null) instance = new SwapConfig();
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(get()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
