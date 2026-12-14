package dev.combatswap;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class SwapConfigScreen extends Screen {
    private final Screen parent;
    private final SwapConfig c = SwapConfig.get();

    public SwapConfigScreen(Screen parent) {
        super(Component.literal("Combat Swap"));
        this.parent = parent;
    }

    private static Component onOff(String label, boolean on) {
        return Component.literal(label + ": ").append(
                Component.literal(on ? "ON" : "OFF").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    private void toggle(int x, int y, int w, String label, String tip, BooleanSupplier get, Consumer<Boolean> set) {
        Button b = Button.builder(onOff(label, get.getAsBoolean()), btn -> {
            set.accept(!get.getAsBoolean());
            btn.setMessage(onOff(label, get.getAsBoolean()));
        }).bounds(x, y, w, 20).tooltip(Tooltip.create(Component.literal(tip))).build();
        addRenderableWidget(b);
    }

    private void text(int centerX, int y, Component t) {
        int tw = this.font.width(t);
        addRenderableWidget(new StringWidget(centerX - tw / 2, y, tw, 10, t, this.font));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int lx = cx - 155, rx = cx + 5, w = 150;

        text(cx, 8, Component.literal("Combat Swap").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
        toggle(cx - 75, 24, 150, "Combat Swap", "Master switch for everything. Keybind: H.",
                () -> c.enabled, v -> c.enabled = v);

        int y0 = 66;
        text(lx + 75, y0 - 12, Component.literal("Features").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        toggle(lx, y0,       w, "Shield -> Axe", "Enemy blocking with a shield: swap to your axe. Keybind: J.",
                () -> c.shieldSwap, v -> c.shieldSwap = v);
        toggle(lx, y0 + 24,  w, "Breach Swap", "Armored enemy: swap to your Breach mace. Keybind: N.",
                () -> c.breachSwap, v -> c.breachSwap = v);
        toggle(lx, y0 + 48,  w, "Swap Back", "Return to your original slot after the fight. Keybind: M.",
                () -> c.swapBack, v -> c.swapBack = v);
        toggle(lx, y0 + 72,  w, "Action Bar Msg", "Show a message when a swap happens.",
                () -> c.notify, v -> c.notify = v);
        toggle(lx, y0 + 96,  w, "Players Only", "Ignore mobs, only swap against players.",
                () -> c.playersOnly, v -> c.playersOnly = v);

        text(rx + 75, y0 - 12, Component.literal("Swap From").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        toggle(rx, y0,       w, "Sword", "Swap when you hit with a sword.",
                () -> c.fromSword, v -> c.fromSword = v);
        toggle(rx, y0 + 24,  w, "Mace", "Swap to axe (shield) when you hit with a mace.",
                () -> c.fromMace, v -> c.fromMace = v);
        toggle(rx, y0 + 48,  w, "Spear", "Swap when you hit with a spear.",
                () -> c.fromSpear, v -> c.fromSpear = v);
        addRenderableWidget(new IntSlider(rx, y0 + 72, w, 20, "Swap Back Delay (ticks)", 2, 60,
                c.swapBackTicks, v -> c.swapBackTicks = v));
        addRenderableWidget(new IntSlider(rx, y0 + 96, w, 20, "Min Target Armor", 0, 20,
                c.armorThreshold, v -> c.armorThreshold = v));

        String axe = "not found", mace = "not found";
        boolean axeOk = false, maceOk = false;
        if (this.minecraft != null && this.minecraft.player != null) {
            int a = SwapHandler.findAxe(this.minecraft.player.getInventory());
            int m = SwapHandler.findBreachMace(this.minecraft.player.getInventory());
            if (a >= 0) { axe = "hotbar slot " + (a + 1); axeOk = true; }
            if (m >= 0) { mace = "hotbar slot " + (m + 1); maceOk = true; }
        }
        text(cx, y0 + 126, Component.literal("Hotbar Scan").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        text(cx, y0 + 140, Component.literal("Axe: " + axe)
                .withStyle(axeOk ? ChatFormatting.GREEN : ChatFormatting.RED));
        text(cx, y0 + 152, Component.literal("Breach mace: " + mace)
                .withStyle(maceOk ? ChatFormatting.GREEN : ChatFormatting.RED));
        text(cx, y0 + 170, Component.literal("Keybinds: Options > Controls > Combat Swap (K menu, H/J/N/M toggles)")
                .withStyle(ChatFormatting.GRAY));

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(cx - 75, this.height - 28, 150, 20).build());
    }

    @Override
    public void onClose() {
        SwapConfig.save();
        if (this.minecraft != null) this.minecraft.gui.setScreen(parent);
    }

    private static class IntSlider extends AbstractSliderButton {
        private final String label;
        private final int min, max;
        private final IntConsumer set;

        IntSlider(int x, int y, int w, int h, String label, int min, int max, int val, IntConsumer set) {
            super(x, y, w, h, Component.empty(), (val - min) / (double) (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.set = set;
            updateMessage();
        }

        private int current() {
            return min + (int) Math.round(this.value * (max - min));
        }

        @Override
        protected void updateMessage() {
            if (label == null) return;
            setMessage(Component.literal(label + ": " + current()));
        }

        @Override
        protected void applyValue() {
            set.accept(current());
        }
    }
}
