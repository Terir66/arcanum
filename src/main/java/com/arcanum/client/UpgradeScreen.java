package com.arcanum.client;

import com.arcanum.Arcanum;
import com.arcanum.network.BuyUpgradePacket;
import com.arcanum.network.Network;
import com.arcanum.network.ResetUpgradesPacket;
import com.arcanum.registry.ModItems;
import com.arcanum.upgrade.UpgradeNode;
import com.arcanum.upgrade.UpgradeStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * "Arcanum Upgrade Tree" screen: five branches (Mana, Regeneration, Power, Mastery, Visual) with
 * three ranks each. Ranks are bought with upgrade points earned from mastery experience; the
 * Reset button refunds every spent point. The painted leather book background is shared with the
 * Grimoire so both screens look like parts of the same book.
 */
public class UpgradeScreen extends Screen {
    private static final int PANEL_WIDTH = 380;
    private static final int PANEL_HEIGHT = 236;
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation(Arcanum.MOD_ID, "textures/gui/grimoire.png");
    private static final int NODE_SIZE = 24;
    // Node grid (relative to the panel origin): five columns, three tiers per column.
    private static final int[] COLUMN_X = {86, 147, 208, 269, 330};
    private static final int[] ROW_Y = {48, 86, 124};
    private static final int[] BRANCH_COLORS = {0xFFB58CFF, 0xFF6BE6FF, 0xFFFF8A5A, 0xFFFFD86B, 0xFFFF8FE0};

    private int hoveredBranch = -1;
    private int hoveredTier = -1;

    public UpgradeScreen() {
        super(Component.translatable("gui.arcanum.tree.title"));
    }

    private static Item branchIcon(UpgradeNode node) {
        return switch (node) {
            case MANA -> ModItems.ARCANIC_CRYSTAL.get();
            case REGEN -> ModItems.ARCANE_ELIXIR.get();
            case POWER -> ModItems.STAFF_EMBER.get();
            case MASTERY -> ModItems.RUNE_ARCANE.get();
            case VISUAL -> ModItems.ASTRAL_STAFF.get();
        };
    }

    @Override
    protected void init() {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        int buttonY = top + PANEL_HEIGHT - 28;
        Button reset = Button.builder(Component.translatable("gui.arcanum.tree.reset"), b -> {
            Network.CHANNEL.sendToServer(new ResetUpgradesPacket());
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 0.8F));
        }).bounds(left + 58, buttonY, 100, 18).build();
        Button close = Button.builder(Component.translatable("gui.arcanum.tree.close"), b -> onClose())
                .bounds(left + PANEL_WIDTH - 154, buttonY, 96, 18).build();
        addRenderableWidget(reset);
        addRenderableWidget(close);
    }

    @Override
    public void renderBackground(GuiGraphics graphics) {
        // The tree draws its own dim backdrop in render().
    }

    private void drawNode(GuiGraphics graphics, int x, int y, int color, boolean learned, boolean next, boolean affordable, long time) {
        if (learned) {
            graphics.fill(x - 2, y - 2, x + NODE_SIZE + 2, y + NODE_SIZE + 2, 0xAA000000);
            graphics.fillGradient(x, y, x + NODE_SIZE, y + NODE_SIZE, 0xFF3A2470, 0xFF241548);
            graphics.renderOutline(x, y, NODE_SIZE, NODE_SIZE, color);
            graphics.renderOutline(x - 2, y - 2, NODE_SIZE + 4, NODE_SIZE + 4, 0xFF2A1B52);
        } else if (next) {
            boolean pulse = ((time / (affordable ? 240L : 520L)) % 2) == 0;
            int border = affordable ? (pulse ? 0xFFFFF0A0 : color) : 0xFF7A6AA8;
            graphics.fill(x - 2, y - 2, x + NODE_SIZE + 2, y + NODE_SIZE + 2, 0x77000000);
            graphics.fillGradient(x, y, x + NODE_SIZE, y + NODE_SIZE, 0xFF2A1B52, 0xFF191030);
            graphics.renderOutline(x, y, NODE_SIZE, NODE_SIZE, border);
            graphics.renderOutline(x - 2, y - 2, NODE_SIZE + 4, NODE_SIZE + 4, affordable ? 0x88FFE08A : 0x443A2A66);
        } else {
            graphics.fill(x - 2, y - 2, x + NODE_SIZE + 2, y + NODE_SIZE + 2, 0x55000000);
            graphics.fill(x, y, x + NODE_SIZE, y + NODE_SIZE, 0xFF120B26);
            graphics.renderOutline(x, y, NODE_SIZE, NODE_SIZE, 0xFF3A2C60);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xB8060310);
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        long time = System.currentTimeMillis();

        // Soft violet halo behind the painted book panel (same look as the Grimoire).
        int halo = (int) (26 + 14 * (0.5 + 0.5 * Math.sin(time / 520.0D)));
        graphics.fill(left - 8, top - 8, left + PANEL_WIDTH + 8, top + PANEL_HEIGHT + 8, (halo << 24) | 0x5A32B4);
        graphics.fill(left - 4, top - 4, left + PANEL_WIDTH + 4, top + PANEL_HEIGHT + 4, (halo << 24) | 0x7A4DE0);
        graphics.blit(BACKGROUND, left, top, 0, 0.0F, 0.0F, PANEL_WIDTH, PANEL_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT);

        // Pulsing runes down the spine.
        int pulse = (int) (170 + 72 * Math.sin(time / 420.0D));
        int runeColor = 0xFF000000 | (pulse << 16) | ((pulse / 3) << 8) | 0xFF;
        for (int i = 0; i < 7; i++) {
            graphics.drawString(font, "✦", left + 18, top + 26 + i * 24, runeColor, true);
        }

        // Header: icon, title and divider.
        int contentX = left + 60;
        graphics.renderItem(new ItemStack(ModItems.ARCANIC_CRYSTAL.get()), contentX - 2, top + 12);
        graphics.drawString(font, title, contentX + 20, top + 16, 0xFFFFE08A, true);
        int dividerY = top + 36;
        graphics.fillGradient(contentX, dividerY, left + PANEL_WIDTH - 20, dividerY + 1, 0xFFD9B45A, 0x00D9B45A);

        int points = ClientUpgrades.points();
        hoveredBranch = -1;
        hoveredTier = -1;

        for (int b = 0; b < UpgradeNode.values().length; b++) {
            UpgradeNode node = UpgradeNode.values()[b];
            int cx = left + COLUMN_X[b];
            int rank = ClientUpgrades.rank(node);
            int color = BRANCH_COLORS[b];

            // Connector lines between the tiers of this branch.
            for (int tier = 0; tier < 2; tier++) {
                int y1 = top + ROW_Y[tier] + NODE_SIZE;
                int y2 = top + ROW_Y[tier + 1];
                if (rank > tier) {
                    graphics.fill(cx - 1, y1, cx + 2, y2, color);
                    graphics.fill(cx, y1, cx + 1, y2, 0x88FFFFFF);
                } else {
                    graphics.fill(cx - 1, y1, cx + 2, y2, 0x55383066);
                }
            }

            // Branch name under the column.
            graphics.drawCenteredString(font, Component.translatable(node.branchKey()), cx, top + 157, color);

            for (int tier = 0; tier < node.maxRank; tier++) {
                int nx = cx - NODE_SIZE / 2;
                int ny = top + ROW_Y[tier];
                boolean learned = rank > tier;
                boolean next = rank == tier;
                boolean affordable = next && points > 0;
                drawNode(graphics, nx, ny, color, learned, next, affordable, time);
                graphics.renderItem(new ItemStack(branchIcon(node)), nx + 4, ny + 4);
                if (!learned) {
                    graphics.fill(nx + 2, ny + 2, nx + NODE_SIZE - 2, ny + NODE_SIZE - 2, next ? 0x55000000 : 0xAA000000);
                }
                if (mouseX >= nx && mouseX < nx + NODE_SIZE && mouseY >= ny && mouseY < ny + NODE_SIZE) {
                    hoveredBranch = b;
                    hoveredTier = tier;
                }
            }
        }

        // Mastery experience bar, experience text and available points.
        int barX = contentX;
        int barY = top + 185;
        int barW = PANEL_WIDTH - 60 - 20;
        int barH = 5;
        graphics.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xCC0C0720);
        graphics.fill(barX, barY, barX + barW, barY + barH, 0xFF1B1236);
        int xp = ClientUpgrades.masteryXp();
        int fillW = Math.round(barW * Math.min(1.0F, xp / (float) UpgradeStore.XP_PER_POINT));
        if (fillW > 0) {
            graphics.fillGradient(barX, barY, barX + fillW, barY + barH, 0xFF8A4DFF, 0xFF4FD8FF);
            graphics.fill(barX, barY, barX + fillW, barY + 1, 0x66FFFFFF);
        }
        graphics.renderOutline(barX - 1, barY - 1, barW + 2, barH + 2, 0xFF8A63E8);
        graphics.drawString(font, Component.translatable("gui.arcanum.tree.xp", xp), barX, barY + 10, 0xFFC9B8F0, false);
        Component pointsText = Component.translatable("gui.arcanum.tree.points", points);
        graphics.drawString(font, pointsText, barX + barW - font.width(pointsText), barY + 10,
                points > 0 ? 0xFFFFE08A : 0xFFB8A8D8, true);

        super.render(graphics, mouseX, mouseY, partialTick);

        if (hoveredBranch >= 0) {
            drawTooltip(graphics, mouseX, mouseY);
        }
    }

    private void drawTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        UpgradeNode node = UpgradeNode.values()[hoveredBranch];
        int tierRank = hoveredTier + 1;
        int rank = ClientUpgrades.rank(node);
        int color = BRANCH_COLORS[hoveredBranch];
        int maxWidth = 200;
        Component title = Component.translatable(node.nameKey(tierRank));
        Component rankLine = Component.translatable("gui.arcanum.tree.rank", rank, node.maxRank);
        Component desc = Component.translatable(node.descKey(tierRank));
        List<FormattedCharSequence> descLines = font.split(desc, maxWidth - 16);
        Component status;
        int statusColor;
        if (hoveredTier < rank) {
            status = Component.translatable("gui.arcanum.tree.learned");
            statusColor = 0xFF9CFF9C;
        } else if (hoveredTier == rank) {
            if (ClientUpgrades.points() > 0) {
                status = Component.translatable("gui.arcanum.tree.click_buy");
                statusColor = 0xFFFFE08A;
            } else {
                status = Component.translatable("gui.arcanum.tree.no_points");
                statusColor = 0xFFFF8A7A;
            }
        } else {
            status = Component.translatable("gui.arcanum.tree.locked");
            statusColor = 0xFF9A8AB8;
        }
        int lineH = 10;
        int boxW = maxWidth;
        int boxH = 5 + lineH * (3 + descLines.size()) + 4;
        int bx = mouseX + 12;
        int by = mouseY - 12;
        if (bx + boxW > width - 4) {
            bx = mouseX - boxW - 12;
        }
        if (by + boxH > height - 4) {
            by = height - boxH - 4;
        }
        if (by < 4) {
            by = 4;
        }
        if (bx < 4) {
            bx = 4;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 400.0F);
        graphics.fill(bx, by, bx + boxW, by + boxH, 0xF4100826);
        graphics.renderOutline(bx, by, boxW, boxH, color);
        int ty = by + 5;
        graphics.drawString(font, title, bx + 8, ty, color, true);
        ty += lineH;
        graphics.drawString(font, rankLine, bx + 8, ty, 0xFFCFC2F0, false);
        ty += lineH;
        for (FormattedCharSequence line : descLines) {
            graphics.drawString(font, line, bx + 8, ty, 0xFFEDE6FF, false);
            ty += lineH;
        }
        ty += 2;
        graphics.drawString(font, status, bx + 8, ty, statusColor, false);
        graphics.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int left = (width - PANEL_WIDTH) / 2;
            int top = (height - PANEL_HEIGHT) / 2;
            for (int b = 0; b < UpgradeNode.values().length; b++) {
                UpgradeNode node = UpgradeNode.values()[b];
                int cx = left + COLUMN_X[b];
                int rank = ClientUpgrades.rank(node);
                for (int tier = 0; tier < node.maxRank; tier++) {
                    int nx = cx - NODE_SIZE / 2;
                    int ny = top + ROW_Y[tier];
                    if (mouseX >= nx && mouseX < nx + NODE_SIZE && mouseY >= ny && mouseY < ny + NODE_SIZE) {
                        if (tier == rank && ClientUpgrades.points() > 0) {
                            Network.CHANNEL.sendToServer(new BuyUpgradePacket(node.ordinal()));
                            Minecraft.getInstance().getSoundManager().play(
                                    SimpleSoundInstance.forUI(SoundEvents.ENCHANTMENT_TABLE_USE, 1.3F));
                        } else {
                            Minecraft.getInstance().getSoundManager().play(
                                    SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS.value(), 0.6F));
                        }
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (Keybinds.OPEN_TREE.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
