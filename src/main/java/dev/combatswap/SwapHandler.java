package dev.combatswap;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public final class SwapHandler {
    public enum Kind { SWORD, AXE, MACE, SPEAR, OTHER }

    private static int tick = 0;
    private static int returnSlot = -1;   // slot to go back to
    private static int swappedSlot = -1;  // slot we swapped into
    private static int returnAt = -1;

    public static void init() {
        AttackEntityCallback.EVENT.register(SwapHandler::onAttack);
        ClientTickEvents.END_CLIENT_TICK.register(SwapHandler::onTick);
    }

    // ---------- item helpers ----------

    public static Kind kindOf(ItemStack stack) {
        if (stack.isEmpty()) return Kind.OTHER;
        String p = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (p.equals("mace")) return Kind.MACE;
        if (p.endsWith("_sword")) return Kind.SWORD;
        if (p.endsWith("_axe")) return Kind.AXE;
        if (p.endsWith("_spear")) return Kind.SPEAR;
        return Kind.OTHER;
    }

    public static boolean hasBreach(ItemStack stack) {
        for (Holder<Enchantment> h : stack.getEnchantments().keySet()) {
            if (h.is(Enchantments.BREACH)) return true;
        }
        return false;
    }

    /** Hotbar slot of the first axe, or -1. */
    public static int findAxe(Inventory inv) {
        for (int i = 0; i < 9; i++) if (kindOf(inv.getItem(i)) == Kind.AXE) return i;
        return -1;
    }

    /** Hotbar slot of the first Breach mace, or -1. */
    public static int findBreachMace(Inventory inv) {
        for (int i = 0; i < 9; i++) {
            ItemStack s = inv.getItem(i);
            if (kindOf(s) == Kind.MACE && hasBreach(s)) return i;
        }
        return -1;
    }

    // ---------- attack hook ----------

    private static InteractionResult onAttack(Player player, Level level, InteractionHand hand,
                                              Entity entity, EntityHitResult hit) {
        Minecraft mc = Minecraft.getInstance();
        SwapConfig c = SwapConfig.get();
        if (!c.enabled || player != mc.player || hand != InteractionHand.MAIN_HAND || player.isSpectator())
            return InteractionResult.PASS;
        if (!(entity instanceof LivingEntity target)) return InteractionResult.PASS;
        if (c.playersOnly && !(entity instanceof Player)) return InteractionResult.PASS;

        Inventory inv = player.getInventory();
        int cur = inv.getSelectedSlot();

        // keep the swap-back timer alive while we're still fighting
        if (returnSlot >= 0 && cur == swappedSlot) returnAt = tick + c.swapBackTicks;

        Kind k = kindOf(player.getMainHandItem());
        boolean fromAllowed = (k == Kind.SWORD && c.fromSword)
                || (k == Kind.MACE && c.fromMace)
                || (k == Kind.SPEAR && c.fromSpear);

        // 1) Shield up -> axe (priority)
        if (c.shieldSwap && fromAllowed && target.isBlocking()) {
            int s = findAxe(inv);
            if (s >= 0 && s != cur) {
                swapTo(mc, inv, cur, s, "Axe (shield)", ChatFormatting.GOLD);
                return InteractionResult.PASS;
            }
        }

        // 2) Armored target -> Breach mace (sword/spear only)
        boolean breachFrom = (k == Kind.SWORD && c.fromSword) || (k == Kind.SPEAR && c.fromSpear);
        if (c.breachSwap && breachFrom && target.getArmorValue() >= c.armorThreshold) {
            int s = findBreachMace(inv);
            if (s >= 0 && s != cur) {
                swapTo(mc, inv, cur, s, "Breach Mace", ChatFormatting.AQUA);
                return InteractionResult.PASS;
            }
        }
        return InteractionResult.PASS;
    }

    private static void swapTo(Minecraft mc, Inventory inv, int from, int to, String label, ChatFormatting color) {
        SwapConfig c = SwapConfig.get();
        if (returnSlot < 0) returnSlot = from;       // remember the ORIGINAL slot only
        swappedSlot = to;
        returnAt = tick + c.swapBackTicks;
        inv.setSelectedSlot(to);
        if (c.notify && mc.player != null) {
            mc.player.displayClientMessage(
                    Component.literal("Swapped -> ").withStyle(ChatFormatting.GRAY)
                            .append(Component.literal(label).withStyle(color)), true);
        }
    }

    // ---------- tick: swap back + keybinds ----------

    private static void onTick(Minecraft mc) {
        tick++;
        SwapConfig c = SwapConfig.get();

        if (mc.player == null) { returnSlot = swappedSlot = returnAt = -1; return; }

        if (returnSlot >= 0 && tick >= returnAt) {
            Inventory inv = mc.player.getInventory();
            if (c.swapBack && inv.getSelectedSlot() == swappedSlot) inv.setSelectedSlot(returnSlot);
            returnSlot = swappedSlot = returnAt = -1;
        }

        while (Keys.MENU.consumeClick()) mc.gui.setScreen(new SwapConfigScreen(null));
        while (Keys.MASTER.consumeClick())   { c.enabled = !c.enabled;       flash(mc, "Combat Swap", c.enabled); }
        while (Keys.SHIELD.consumeClick())   { c.shieldSwap = !c.shieldSwap; flash(mc, "Shield -> Axe", c.shieldSwap); }
        while (Keys.BREACH.consumeClick())   { c.breachSwap = !c.breachSwap; flash(mc, "Breach Swap", c.breachSwap); }
        while (Keys.SWAPBACK.consumeClick()) { c.swapBack = !c.swapBack;     flash(mc, "Swap Back", c.swapBack); }
    }

    private static void flash(Minecraft mc, String name, boolean on) {
        SwapConfig.save();
        mc.player.displayClientMessage(
                Component.literal(name + ": ").withStyle(ChatFormatting.WHITE)
                        .append(Component.literal(on ? "ON" : "OFF")
                                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED)), true);
    }

    private SwapHandler() {}
}
