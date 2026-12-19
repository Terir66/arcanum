package com.arcanum.client;

import com.arcanum.Arcanum;
import com.arcanum.registry.ModItems;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * The Grimoire: an illustrated, page-turning guide and tutorial book.
 */
public class GrimoireScreen extends Screen {
    private static final int PAGE_COUNT = 8;
    private static final int PANEL_WIDTH = 380;
    private static final int PANEL_HEIGHT = 236;
    private static final ResourceLocation GRIMOIRE_BG =
            new ResourceLocation(Arcanum.MOD_ID, "textures/gui/grimoire.png");

    private static final Item[] PAGE_ICONS = {
            ModItems.GRIMOIRE.get(),
            ModItems.ARCANIC_CRYSTAL.get(),
            ModItems.APPRENTICE_WAND.get(),
            ModItems.ARCANE_ALTAR.get(),
            ModItems.RUNE_BLANK.get(),
            ModItems.RUNE_TEMPEST.get(),
            ModItems.STAFF_EMBER.get(),
            ModItems.RIFT_KEY.get()
    };

    private static final int[] PAGE_COLORS = {
            0xFFFFE08A, 0xFFB58CFF, 0xFF7FE3FF, 0xFFFFC46B, 0xFFE08AFF, 0xFFFFF27A,
            0xFFFFB45A, 0xFF8FE6FF
    };

    private int page;

    public GrimoireScreen() {
        super(Component.translatable("gui.arcanum.grimoire.title"));
    }

    @Override
    protected void init() {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        int buttonY = top + PANEL_HEIGHT - 28;

        Button previous = Button.builder(Component.literal("<"), b -> turnPage(-1))
                .bounds(left + PANEL_WIDTH - 122, buttonY, 24, 18).build();
        previous.active = page > 0;

        Button next = Button.builder(Component.literal(">"), b -> turnPage(1))
                .bounds(left + PANEL_WIDTH - 94, buttonY, 24, 18).build();
        next.active = page < PAGE_COUNT - 1;

        Button close = Button.builder(Component.translatable("gui.arcanum.grimoire.close"), b -> onClose())
                .bounds(left + 58, buttonY, 64, 18).build();

        Button tree = Button.builder(Component.translatable("gui.arcanum.grimoire.tree"), b -> {
            Minecraft.getInstance().setScreen(new UpgradeScreen());
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.2F));
        }).bounds(left + 128, buttonY, 82, 18).build();

        addRenderableWidget(previous);
        addRenderableWidget(next);
        addRenderableWidget(close);
        addRenderableWidget(tree);
    }

    private void turnPage(int delta) {
        int nextPage = Mth.clamp(page + delta, 0, PAGE_COUNT - 1);
        if (nextPage == page) {
            return;
        }
        page = nextPage;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
        clearWidgets();
        init();
    }

    @Override
    public void renderBackground(GuiGraphics graphics) {
        // The grimoire draws its own dim backdrop in render().
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xB8060310);

        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        long time = System.currentTimeMillis();

        // Soft violet halo behind the painted book panel.
        int halo = (int) (26 + 14 * (0.5 + 0.5 * Math.sin(time / 520.0D)));
        graphics.fill(left - 8, top - 8, left + PANEL_WIDTH + 8, top + PANEL_HEIGHT + 8, (halo << 24) | 0x5A32B4);
        graphics.fill(left - 4, top - 4, left + PANEL_WIDTH + 4, top + PANEL_HEIGHT + 4, (halo << 24) | 0x7A4DE0);
        // Painted leather cover, spine, gold borders and corner ornaments (textures/gui/grimoire.png).
        graphics.blit(GRIMOIRE_BG, left, top, 0, 0.0F, 0.0F, PANEL_WIDTH, PANEL_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT);

        // Vertical rune string pulsing down the spine.
        int pulse = (int) (170 + 72 * Math.sin(time / 420.0D));
        int runeColor = 0xFF000000 | (pulse << 16) | ((pulse / 3) << 8) | 0xFF;
        for (int i = 0; i < 7; i++) {
            graphics.drawString(font, "✦", left + 18, top + 26 + i * 24, runeColor, true);
        }

        // Header
        int contentX = left + 60;
        int contentWidth = PANEL_WIDTH - 60 - 20;
        ItemStack pageIcon = new ItemStack(PAGE_ICONS[page]);
        graphics.renderItem(pageIcon, contentX - 2, top + 12);
        graphics.drawString(font, Component.translatable("gui.arcanum.page." + page + ".title"),
                contentX + 20, top + 16, PAGE_COLORS[page], true);

        // Divider
        int dividerY = top + 36;
        graphics.fillGradient(contentX, dividerY, left + PANEL_WIDTH - 20, dividerY + 1, 0xFFD9B45A, 0x00D9B45A);

        // Body (long pages are scaled down slightly so they never collide with the item strip below)
        Component body = Component.translatable("gui.arcanum.page." + page + ".body");
        int bodyTop = top + 42;
        int stripY = top + PANEL_HEIGHT - 52;
        int available = stripY - 4 - bodyTop;
        List<FormattedCharSequence> lines = font.split(body, contentWidth);
        if (lines.size() * 9 <= available) {
            graphics.drawWordWrap(font, body, contentX, bodyTop, contentWidth, 0xFFE9E2FF);
        } else {
            float scale = Math.max(0.6F, (float) available / (float) (lines.size() * 9));
            List<FormattedCharSequence> fitted = font.split(body, Math.max(60, (int) (contentWidth / scale)));
            if (fitted.size() * 9 * scale > available) {
                scale = Math.max(0.5F, (float) available / (float) (fitted.size() * 9));
            }
            graphics.pose().pushPose();
            graphics.pose().translate(contentX, bodyTop, 0.0F);
            graphics.pose().scale(scale, scale, 1.0F);
            int lineY = 0;
            for (FormattedCharSequence line : fitted) {
                graphics.drawString(font, line, 0, lineY, 0xFFE9E2FF, false);
                lineY += 9;
            }
            graphics.pose().popPose();
        }

        // Page-specific item strip
        Item[] strip = stripFor(page);
        if (strip.length > 0) {
            int stripX = contentX;
            for (Item item : strip) {
                graphics.renderItem(new ItemStack(item), stripX, stripY);
                stripX += 20;
            }
        }

        // Page counter
        Component counter = Component.literal((page + 1) + " / " + PAGE_COUNT);
        graphics.drawString(font, counter,
                left + PANEL_WIDTH / 2 + 46 - font.width(counter) / 2, top + PANEL_HEIGHT - 25,
                0xFFC9A8FF, false);

        super.render(graphics, mouseX, mouseY, partialTick);
        RenderSystem.enableBlend();
    }

    private Item[] stripFor(int page) {
        return switch (page) {
            case 1 -> new Item[]{ModItems.RUNE_EMBER.get(), ModItems.RUNE_FROST.get(), ModItems.RUNE_ARCANE.get(),
                    ModItems.RUNE_VOID.get(), ModItems.RUNE_VERDANT.get(), ModItems.RUNE_TEMPEST.get(),
                    ModItems.RUNE_LIGHT.get(), ModItems.RUNE_SHADOW.get(), ModItems.RUNE_EARTH.get()};
            case 2 -> new Item[]{ModItems.CRYSTAL_SHARD.get(), ModItems.ARCANIC_CRYSTAL.get(),
                    ModItems.APPRENTICE_WAND.get(), ModItems.GRIMOIRE.get()};
            case 3 -> new Item[]{ModItems.RUNIC_STONE.get(), ModItems.ARCANE_ALTAR.get(),
                    ModItems.ARCANIC_CRYSTAL_BLOCK.get(), ModItems.ARCHMAGE_STAFF.get()};
            case 4 -> new Item[]{ModItems.RUNE_BLANK.get(), ModItems.RUNE_EMBER.get(), ModItems.RUNE_FROST.get(),
                    ModItems.RUNE_ARCANE.get(), ModItems.RUNE_VOID.get(), ModItems.RUNE_VERDANT.get(),
                    ModItems.RUNE_TEMPEST.get(), ModItems.RUNE_LIGHT.get(), ModItems.RUNE_SHADOW.get(),
                    ModItems.RUNE_EARTH.get()};
            case 6 -> new Item[]{ModItems.STAFF_EMBER.get(), ModItems.STAFF_FROST.get(), ModItems.STAFF_ARCANE.get(),
                    ModItems.STAFF_VOID.get(), ModItems.STAFF_VERDANT.get(), ModItems.STAFF_TEMPEST.get(),
                    ModItems.STAFF_LIGHT.get(), ModItems.STAFF_SHADOW.get(), ModItems.STAFF_EARTH.get(),
                    ModItems.ASTRAL_STAFF.get()};
            case 7 -> new Item[]{ModItems.AETHER_ORE.get(), ModItems.AETHER_SHARD.get(), ModItems.RIFT_KEY.get(),
                    ModItems.RIFT_GATEWAY.get(), ModItems.ARCLIGHT_BLADE.get(), ModItems.CRYSTAL_HAMMER.get(),
                    ModItems.VOIDFANG_DAGGER.get(), ModItems.VERDANT_SCYTHE.get(), ModItems.MANA_TOTEM.get()};
            default -> new Item[0];
        };
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_LEFT) {
            turnPage(-1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT) {
            turnPage(1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
