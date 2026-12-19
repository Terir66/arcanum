package com.arcanum.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/**
 * Client-only entry points invoked through DistExecutor so the dedicated server never loads
 * client classes.
 */
public final class ClientHooks {
    private ClientHooks() {
    }

    public static void openGrimoire() {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new GrimoireScreen());
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
    }

    public static void openUpgradeTree() {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new UpgradeScreen());
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.2F));
    }
}
