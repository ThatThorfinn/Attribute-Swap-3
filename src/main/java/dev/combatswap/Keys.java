package dev.combatswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class Keys {
    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("combatswap", "main"));

    public static KeyMapping MENU, MASTER, SHIELD, BREACH, SWAPBACK;

    private static KeyMapping make(String name, int key) {
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.combatswap." + name, InputConstants.Type.KEYSYM, key, CATEGORY));
    }

    public static void init() {
        MENU     = make("menu",     InputConstants.KEY_K);
        MASTER   = make("master",   InputConstants.KEY_H);
        SHIELD   = make("shield",   InputConstants.KEY_J);
        BREACH   = make("breach",   InputConstants.KEY_N);
        SWAPBACK = make("swapback", InputConstants.KEY_M);
    }

    private Keys() {}
}
