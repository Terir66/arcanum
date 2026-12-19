package com.arcanum.client;

/**
 * Client-side mirror of the player's mana state, updated by {@link com.arcanum.network.ManaSyncPacket}.
 */
public final class ClientMana {
    public static int mana = 100;
    public static int maxMana = 100;
    public static int selected = 0;
    public static int cooldown = 0;
    public static int flashTicks = 0;

    private ClientMana() {
    }

    public static void update(int mana, int maxMana, int selected, int cooldown) {
        if (mana < ClientMana.mana) {
            flashTicks = 12;
        }
        ClientMana.mana = mana;
        ClientMana.maxMana = Math.max(1, maxMana);
        ClientMana.selected = Math.floorMod(selected, com.arcanum.spell.Spell.values().length);
        ClientMana.cooldown = Math.max(0, cooldown);
    }

    public static void tick() {
        if (flashTicks > 0) {
            flashTicks--;
        }
    }
}
