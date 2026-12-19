package com.arcanum.upgrade;

/**
 * The five branches of the Arcanum upgrade tree. Every branch has three ranks that are bought
 * one after another with upgrade points earned by casting spells.
 */
public enum UpgradeNode {
    /** +15 / +25 / +40 maximum mana (100 -> 180 in total). */
    MANA("mana", 3),
    /** +0.5 / +0.75 / +1.0 mana regeneration per second. */
    REGEN("regen", 3),
    /** +8% / +8% / +12% spell power. */
    POWER("power", 3),
    /** -8% / -8% / -8% mana cost and cooldown. */
    MASTERY("mastery", 3),
    /** Cosmetic upgrades: brighter particles, trails, aura and HUD glow. */
    VISUAL("visual", 3);

    public final String id;
    public final int maxRank;

    UpgradeNode(String id, int maxRank) {
        this.id = id;
        this.maxRank = maxRank;
    }

    public static UpgradeNode byOrdinal(int ordinal) {
        UpgradeNode[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : null;
    }

    public String nameKey(int rank) {
        return "upgrade.arcanum." + id + ".name." + rank;
    }

    public String descKey(int rank) {
        return "upgrade.arcanum." + id + ".desc." + rank;
    }

    public String branchKey() {
        return "upgrade.arcanum." + id + ".branch";
    }
}
