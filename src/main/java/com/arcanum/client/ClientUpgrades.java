package com.arcanum.client;

import com.arcanum.upgrade.UpgradeNode;

/**
 * Client-side mirror of the player's upgrade tree, updated by
 * {@link com.arcanum.network.UpgradeSyncPacket}.
 */
public final class ClientUpgrades {
    private static int points;
    private static int masteryXp;
    private static final int[] RANKS = new int[UpgradeNode.values().length];

    private ClientUpgrades() {
    }

    public static void update(int points, int masteryXp, int[] ranks) {
        ClientUpgrades.points = Math.max(0, points);
        ClientUpgrades.masteryXp = Math.max(0, masteryXp);
        for (int i = 0; i < RANKS.length; i++) {
            RANKS[i] = i < ranks.length ? Math.max(0, ranks[i]) : 0;
        }
    }

    public static int points() {
        return points;
    }

    public static int masteryXp() {
        return masteryXp;
    }

    public static int rank(UpgradeNode node) {
        return RANKS[node.ordinal()];
    }

    public static int visualRank() {
        return RANKS[UpgradeNode.VISUAL.ordinal()];
    }
}
