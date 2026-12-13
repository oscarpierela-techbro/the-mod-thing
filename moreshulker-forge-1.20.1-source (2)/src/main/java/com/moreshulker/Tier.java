package com.moreshulker;

public enum Tier {
    WOODEN(6, 166, 34, 35),
    COPPER(12, 166, 34, 24),
    IRON(24, 166, 16, 19),
    GOLD(36, 184, 7, 18),
    DIAMOND(45, 202, 7, 18),
    EMERALD(54, 220, 7, 18),
    NETHERITE(63, 238, 7, 18);

    public final int slots, height, gridX, gridY;

    Tier(int slots, int height, int gridX, int gridY) {
        this.slots = slots; this.height = height; this.gridX = gridX; this.gridY = gridY;
    }
    public String id() { return name().toLowerCase(java.util.Locale.ROOT) + "_shulker"; }
    public int columns() { return slots == 6 ? 6 : slots == 12 ? 6 : slots == 24 ? 8 : 9; }
}
