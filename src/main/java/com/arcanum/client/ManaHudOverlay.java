package com.arcanum.client;

import com.arcanum.spell.Spell;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.ForgeGui;

/**
 * Compact mana HUD: a slim 60x4 bar with the selected spell icon on the left, a smoothed fill
 * with quarter tick marks and the current mana value on the right. The bar turns crimson when
 * the selected spell is unaffordable and gets a pulsing outline while mana is full.
 */
public final class ManaHudOverlay {
    private static final int BAR_WIDTH = 60;
    private static final int BAR_HEIGHT = 4;
    private static float displayMana = -1.0F;

    private ManaHudOverlay() {
    }

    public static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) {
            if (mc.player == null) {
                displayMana = -1.0F;
            }
            return;
        }

        float target = ClientMana.mana;
        if (displayMana < 0.0F || Math.abs(displayMana - target) > 40.0F) {
            displayMana = target;
        }
        displayMana += (target - displayMana) * Math.min(1.0F, 0.2F + 0.4F * partialTick);
        if (Math.abs(displayMana - target) < 0.03F) {
            displayMana = target;
        }

        int x = width / 2 - BAR_WIDTH / 2;
        // Sits well above the health/armour rows so it never collides with them.
        int y = height - 60;
        long time = System.currentTimeMillis();

        Spell spell = Spell.byIndex(ClientMana.selected);
        boolean flash = ClientMana.flashTicks > 0;
        int masteryRank = ClientUpgrades.rank(com.arcanum.upgrade.UpgradeNode.MASTERY);
        int effectiveCost = (int) Math.max(1L, Math.round(spell.manaCost * (1.0D - 0.08D * masteryRank)));
        boolean low = ClientMana.mana < effectiveCost;
        boolean full = ClientMana.mana >= ClientMana.maxMana;
        float ratio = Mth.clamp(displayMana / (float) Math.max(1, ClientMana.maxMana), 0.0F, 1.0F);

        // Upgrade tree Visual rank III "Aura & HUD": a soft pulsing halo behind the bar.
        boolean halo = ClientUpgrades.visualRank() >= 3;
        if (halo) {
            int glow = (int) (46 + 40 * (0.5 + 0.5 * Math.sin(time / 300.0D)));
            graphics.fill(x - 6, y - 6, x + BAR_WIDTH + 6, y + BAR_HEIGHT + 6, (glow << 24) | 0xC9A2FF);
            graphics.fill(x - 4, y - 4, x + BAR_WIDTH + 4, y + BAR_HEIGHT + 4, ((glow + 30) << 24) | 0xE6D4FF);
        }

        // Soft drop shadow and rounded dark track.
        int cut = 0xCC0C0720;
        graphics.fill(x - 2, y - 2, x + BAR_WIDTH + 2, y + BAR_HEIGHT + 2, 0x88000000);
        graphics.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, cut);
        graphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, 0xFF1B1236);
        graphics.fillGradient(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, 0xCC1B1236, 0xCC2B1C52);
        graphics.fill(x, y, x + 1, y + 1, cut);
        graphics.fill(x + BAR_WIDTH - 1, y, x + BAR_WIDTH, y + 1, cut);
        graphics.fill(x, y + BAR_HEIGHT - 1, x + 1, y + BAR_HEIGHT, cut);
        graphics.fill(x + BAR_WIDTH - 1, y + BAR_HEIGHT - 1, x + BAR_WIDTH, y + BAR_HEIGHT, cut);

        int fill = Math.round(BAR_WIDTH * ratio);
        if (fill > 0) {
            int colorFrom;
            int colorTo;
            if (flash) {
                colorFrom = 0xFFFFFFFF;
                colorTo = 0xFFE3D4FF;
            } else if (low) {
                colorFrom = 0xFFE2584A;
                colorTo = 0xFFFF9E55;
            } else {
                colorFrom = 0xFF8A4DFF;
                colorTo = 0xFF4FD8FF;
            }
            graphics.fillGradient(x, y, x + fill, y + BAR_HEIGHT, colorFrom, colorTo);
            graphics.fill(x, y, x + fill, y + 1, 0x66FFFFFF);
            graphics.fill(x, y + BAR_HEIGHT - 1, x + fill, y + BAR_HEIGHT, 0x33000000);
            // Travelling glint on the filled part.
            int sweep = (int) ((time / 14L) % (BAR_WIDTH + 18L)) - 9;
            int gx = Math.max(x, x + sweep);
            int gxEnd = Math.min(x + fill, x + sweep + 5);
            if (gxEnd > gx) {
                graphics.fillGradient(gx, y + 1, gxEnd, y + BAR_HEIGHT - 1, 0x55FFFFFF, 0x00FFFFFF);
            }
            // Quarter tick marks on the filled portion.
            for (int q = 1; q <= 3; q++) {
                int tx = x + BAR_WIDTH * q / 4;
                if (tx < x + fill) {
                    graphics.fill(tx, y + 1, tx + 1, y + BAR_HEIGHT - 1, 0x44000000);
                }
            }
        }

        // Outline: white flash, red when the spell is unaffordable, pulsing when full, else violet.
        int outline;
        if (flash) {
            outline = 0xFFFFFFFF;
        } else if (low) {
            outline = 0xFFE0796B;
        } else if (full) {
            int pulse = (int) (60.0F * (0.5F + 0.5F * Math.sin(time / 260.0D)));
            outline = 0xFF000000 | ((0x63 + pulse / 2) << 16) | ((0x4F + pulse) << 8) | 0xE8;
        } else {
            outline = 0xFF8A63E8;
        }
        graphics.renderOutline(x - 2, y - 2, BAR_WIDTH + 4, BAR_HEIGHT + 4, outline);

        // Selected spell icon (left of the bar) with cooldown veil and seconds.
        int iconX = x - 20;
        int iconY = y - 10;
        ItemStack icon = new ItemStack(spell.icon.get());
        graphics.renderItem(icon, iconX, iconY);
        if (ClientMana.cooldown > 0) {
            graphics.fill(iconX + 1, iconY + 1, iconX + 15, iconY + 15, 0xA6000000);
            String seconds = String.valueOf((ClientMana.cooldown + 19) / 20);
            graphics.drawString(mc.font, seconds, iconX + 8 - mc.font.width(seconds) / 2, iconY + 4, 0xFFFFA0A0, true);
        }

        // Current mana value, right of the bar.
        String manaText = String.valueOf(ClientMana.mana);
        int textColor = flash ? 0xFFFFFFFF : (low ? 0xFFFFB0A0 : (halo ? 0xFFFFF0C8 : 0xFFD9C8FF));
        graphics.drawString(mc.font, manaText, x + BAR_WIDTH + 5, y - 2, textColor, true);
    }
}
