package com.arcanum.client;

/**
 * Client-side mirror of the active Mana Rain timer and its lightning flashes, driven by
 * {@link com.arcanum.network.WeatherSyncPacket}.
 */
public final class ClientWeather {
    private static final int FLASH_LENGTH = 8;
    private static int ticks;
    private static int flash;

    private ClientWeather() {
    }

    public static void set(int value) {
        ticks = Math.max(0, value);
        if (ticks == 0) {
            flash = 0;
        }
    }

    public static void tick() {
        if (ticks > 0) {
            ticks--;
        }
        if (flash > 0) {
            flash--;
        }
        if (ticks == 0) {
            flash = 0;
        }
    }

    public static boolean active() {
        return ticks > 0;
    }

    /** Starts a short lightning flash inside the storm. */
    public static void triggerFlash() {
        flash = FLASH_LENGTH;
    }

    /** 0..1 brightness of the current lightning flash. */
    public static float flashStrength() {
        return flash <= 0 ? 0.0F : Math.min(1.0F, flash / (float) FLASH_LENGTH);
    }
}
