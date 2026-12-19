package com.arcanum.client;

import com.arcanum.Arcanum;
import com.arcanum.network.Network;
import com.arcanum.network.SelectSpellPacket;
import com.arcanum.registry.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Arcanum.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private static final float[] RAIN_FOG = {0.40F, 0.24F, 0.78F};

    private ClientForgeEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ClientMana.tick();
        ClientWeather.tick();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.player != null && ClientWeather.active()
                && mc.level.random.nextInt(170) == 0) {
            // A soft lightning flash and distant thunder roll inside the Mana Rain storm.
            ClientWeather.triggerFlash();
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY() + 10.0D, mc.player.getZ(),
                    SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 0.45F, 1.5F, false);
        }
        if (mc.level != null && mc.player != null && mc.screen == null) {
            spawnRain(mc);
            spawnAura(mc);
        }
        if (mc.player == null || mc.screen != null) {
            // Drain queued clicks so keys do not fire after a screen closes.
            while (Keybinds.CYCLE_SPELL.consumeClick()) {
            }
            while (Keybinds.PREV_SPELL.consumeClick()) {
            }
            while (Keybinds.OPEN_GRIMOIRE.consumeClick()) {
            }
            while (Keybinds.OPEN_TREE.consumeClick()) {
            }
            return;
        }
        while (Keybinds.CYCLE_SPELL.consumeClick()) {
            selectRelative(1);
        }
        while (Keybinds.PREV_SPELL.consumeClick()) {
            selectRelative(-1);
        }
        while (Keybinds.OPEN_GRIMOIRE.consumeClick()) {
            ClientHooks.openGrimoire();
        }
        while (Keybinds.OPEN_TREE.consumeClick()) {
            ClientHooks.openUpgradeTree();
        }
    }

    /**
     * Upgrade tree Visual rank III "Aura": two spell-coloured motes orbiting the caster. Purely
     * client-side, so no packets or server particles are involved.
     */
    private static void spawnAura(Minecraft mc) {
        if (ClientUpgrades.visualRank() < 3) {
            return;
        }
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (level == null || player == null) {
            return;
        }
        int color = com.arcanum.spell.Spell.byIndex(ClientMana.selected).color;
        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        net.minecraft.core.particles.DustParticleOptions dust =
                new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(red, green, blue), 1.15F);
        float base = player.tickCount * 0.14F;
        for (int i = 0; i < 2; i++) {
            float angle = base + i * (float) Math.PI;
            double x = player.getX() + Math.cos(angle) * 0.85D;
            double z = player.getZ() + Math.sin(angle) * 0.85D;
            double y = player.getY() + 1.05D + Math.sin(angle * 1.7D) * 0.3D;
            level.addParticle(dust, x, y, z, -Math.sin(angle) * 0.02D, 0.015D, Math.cos(angle) * 0.02D);
        }
    }

    /** Mana Rain visuals: glowing drops falling around the player plus drifting motes. */
    private static void spawnRain(Minecraft mc) {
        if (!ClientWeather.active()) {
            return;
        }
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (level == null || player == null) {
            return;
        }
        for (int i = 0; i < 18; i++) {
            double dx = (level.random.nextDouble() - 0.5D) * 28.0D;
            double dz = (level.random.nextDouble() - 0.5D) * 28.0D;
            double dy = 6.0D + level.random.nextDouble() * 10.0D;
            double x = player.getX() + dx;
            double y = player.getY() + dy;
            double z = player.getZ() + dz;
            if (!level.isLoaded(net.minecraft.core.BlockPos.containing(x, y, z))) {
                continue;
            }
            if (i % 4 == 0) {
                level.addParticle(ModParticles.ARCANE_SPARK.get(), x, y, z, dx * 0.01D, -0.7D, dz * 0.01D);
            } else if (i % 4 == 1) {
                level.addParticle(ModParticles.LUMEN_SPARK.get(), x, y, z, 0.0D, -0.95D, 0.0D);
            } else if (i % 4 == 2) {
                level.addParticle(ModParticles.UMBRA_SPARK.get(), x, y, z, dx * 0.015D, -0.6D, dz * 0.015D);
            } else {
                level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, -1.2D, 0.0D);
            }
        }
        if (level.random.nextInt(16) == 0) {
            double ox = (level.random.nextDouble() - 0.5D) * 14.0D;
            double oz = (level.random.nextDouble() - 0.5D) * 14.0D;
            level.addParticle(ModParticles.ARCANE_SPARK.get(),
                    player.getX() + ox, player.getY() + 0.2D, player.getZ() + oz, 0.0D, 0.35D, 0.0D);
        }
        // During a lightning flash the storm throws down extra bright streaks.
        if (ClientWeather.flashStrength() > 0.35F) {
            for (int i = 0; i < 6; i++) {
                double x = player.getX() + (level.random.nextDouble() - 0.5D) * 32.0D;
                double z = player.getZ() + (level.random.nextDouble() - 0.5D) * 32.0D;
                double y = player.getY() + 8.0D + level.random.nextDouble() * 8.0D;
                if (level.isLoaded(net.minecraft.core.BlockPos.containing(x, y, z))) {
                    level.addParticle(ModParticles.LUMEN_SPARK.get(), x, y, z, 0.0D, -1.5D, 0.0D);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (!ClientWeather.active()) {
            return;
        }
        float flash = ClientWeather.flashStrength();
        float r = lerp(event.getRed(), RAIN_FOG[0], 0.6F);
        float g = lerp(event.getGreen(), RAIN_FOG[1], 0.6F);
        float b = lerp(event.getBlue(), RAIN_FOG[2], 0.6F);
        if (flash > 0.0F) {
            r = lerp(r, 0.88F, 0.65F * flash);
            g = lerp(g, 0.82F, 0.65F * flash);
            b = lerp(b, 1.0F, 0.65F * flash);
        }
        event.setRed(r);
        event.setGreen(g);
        event.setBlue(b);
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (!ClientWeather.active() || event.getType() != FogType.NONE) {
            return;
        }
        if (event.getMode() == net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN) {
            event.scaleFarPlaneDistance(0.75F);
        }
    }

    private static float lerp(float from, float to, float amount) {
        return from + (to - from) * amount;
    }

    private static void selectRelative(int direction) {
        Network.CHANNEL.sendToServer(new SelectSpellPacket(direction));
        int size = com.arcanum.spell.Spell.values().length;
        ClientMana.selected = Math.floorMod(ClientMana.selected + direction, size);
    }
}
