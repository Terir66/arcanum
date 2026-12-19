package com.arcanum.event;

import com.arcanum.Arcanum;
import com.arcanum.Config;
import com.arcanum.item.WandItem;
import com.arcanum.mana.ManaStore;
import com.arcanum.registry.ModDimensions;
import com.arcanum.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The step-by-step onboarding quest. It walks the player from their first crystal through the
 * first ritual and spell all the way to the Aether Rift, sending styled chat hints and granting
 * advancements along the way.
 */
public final class TutorialHandler {
    public static final int STAGE_DONE = 8;
    private static final int ALL_SPELLS_MASK = 0x1FF;

    private TutorialHandler() {
    }

    public static void award(ServerPlayer player, String name) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        Advancement advancement = server.getAdvancements().getAdvancement(new ResourceLocation(Arcanum.MOD_ID, name));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "code");
        }
    }

    public static void onLogin(ServerPlayer player) {
        award(player, "root");
    }

    public static void onAltarPlaced(ServerPlayer player) {
        ManaStore.setFlag(player, "AltarPlaced");
        award(player, "arcane_altar");
    }

    public static void onRitualStarted(ServerPlayer player) {
        ManaStore.setFlag(player, "RitualDone");
        award(player, "first_ritual");
    }

    public static void onSpellCast(ServerPlayer player, int spellIndex) {
        award(player, "first_spell");
        if ((ManaStore.getCastMask(player) & ALL_SPELLS_MASK) == ALL_SPELLS_MASK) {
            award(player, "master_of_six");
        }
    }

    public static void onEnterRift(ServerPlayer player) {
        ManaStore.setFlag(player, "EnteredRift");
        award(player, "aether_rift");
    }

    public static void onManaRain(ServerPlayer player) {
        award(player, "storm_caller");
    }

    /** Called once per second for every online player. */
    public static void tick(ServerPlayer player) {
        if (has(player, ModItems.ARCHMAGE_STAFF.get())) {
            award(player, "archmage");
        }
        if (hasAetherGear(player)) {
            award(player, "aether_forged");
        }
        if (player.level().dimension().equals(ModDimensions.AETHER_RIFT) && !ManaStore.hasFlag(player, "EnteredRift")) {
            onEnterRift(player);
        }
        if (!Config.TUTORIAL.get()) {
            return;
        }

        int stage = ManaStore.getTutorialStage(player);
        switch (stage) {
            case 0 -> {
                send(player, "tutorial.arcanum.welcome");
                ManaStore.setTutorialStage(player, 1);
            }
            case 1 -> {
                if (has(player, ModItems.ARCANIC_CRYSTAL.get(), ModItems.CRYSTAL_SHARD.get(),
                        ModItems.ARCANIC_ORE.get(), ModItems.ARCANIC_CRYSTAL_BLOCK.get())) {
                    award(player, "arcanic_crystal");
                    send(player, "tutorial.arcanum.step1");
                    ManaStore.setTutorialStage(player, 2);
                }
            }
            case 2 -> {
                if (hasWand(player)) {
                    award(player, "apprentice_wand");
                    send(player, "tutorial.arcanum.step2");
                    ManaStore.setTutorialStage(player, 3);
                }
            }
            case 3 -> {
                if (ManaStore.hasFlag(player, "AltarPlaced")) {
                    send(player, "tutorial.arcanum.step3");
                    ManaStore.setTutorialStage(player, 4);
                }
            }
            case 4 -> {
                if (ManaStore.hasFlag(player, "RitualDone")) {
                    send(player, "tutorial.arcanum.step4");
                    ManaStore.setTutorialStage(player, 5);
                }
            }
            case 5 -> {
                if (ManaStore.getCastMask(player) != 0) {
                    send(player, "tutorial.arcanum.step5");
                    ManaStore.setTutorialStage(player, 6);
                }
            }
            case 6 -> {
                send(player, "tutorial.arcanum.step6");
                ManaStore.setTutorialStage(player, 7);
            }
            case 7 -> {
                if (ManaStore.hasFlag(player, "EnteredRift")) {
                    send(player, "tutorial.arcanum.step7");
                    ManaStore.setTutorialStage(player, STAGE_DONE);
                }
            }
            default -> {
                // tutorial finished
            }
        }
    }

    public static void restart(ServerPlayer player) {
        ManaStore.clearFlag(player, "AltarPlaced");
        ManaStore.clearFlag(player, "RitualDone");
        ManaStore.clearFlag(player, "EnteredRift");
        ManaStore.setTutorialStage(player, 0);
        player.sendSystemMessage(Component.translatable("tutorial.arcanum.restarted").withStyle(ChatFormatting.GOLD));
    }

    private static void send(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.literal("✦ ").withStyle(ChatFormatting.LIGHT_PURPLE)
                .append(Component.translatable(key).withStyle(ChatFormatting.WHITE)));
        player.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6F, 1.4F);
    }

    private static boolean hasWand(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof WandItem) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.getItem() instanceof WandItem) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasAetherGear(ServerPlayer player) {
        return has(player,
                ModItems.AETHER_SHARD.get(), ModItems.AETHER_ORE.get(),
                ModItems.ARCHMAGE_STAFF.get(), ModItems.ASTRAL_STAFF.get(),
                ModItems.STAFF_EMBER.get(), ModItems.STAFF_FROST.get(), ModItems.STAFF_ARCANE.get(),
                ModItems.STAFF_VOID.get(), ModItems.STAFF_VERDANT.get(), ModItems.STAFF_TEMPEST.get(),
                ModItems.STAFF_LIGHT.get(), ModItems.STAFF_SHADOW.get(), ModItems.STAFF_EARTH.get(),
                ModItems.ARCLIGHT_BLADE.get(), ModItems.CRYSTAL_HAMMER.get(),
                ModItems.VOIDFANG_DAGGER.get(), ModItems.VERDANT_SCYTHE.get());
    }

    private static boolean has(ServerPlayer player, Item... items) {
        for (ItemStack stack : player.getInventory().items) {
            for (Item item : items) {
                if (stack.is(item)) {
                    return true;
                }
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            for (Item item : items) {
                if (stack.is(item)) {
                    return true;
                }
            }
        }
        return false;
    }
}
