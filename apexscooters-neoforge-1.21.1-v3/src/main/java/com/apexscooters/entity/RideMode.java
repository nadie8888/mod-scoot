package com.apexscooters.entity;

public enum RideMode {
    ECO(0, "ECO", 0xFF2ECC71, 0.58F, 0.62F, 0.55F),
    DRIVE(1, "DRIVE", 0xFF00D2FF, 0.84F, 0.86F, 0.88F),
    RACE(2, "RACE", 0xFFFF2E43, 1.00F, 1.10F, 1.16F);

    private final int id;
    private final String label;
    private final int color;
    private final float speedMultiplier;
    private final float accelMultiplier;
    private final float torqueMultiplier;

    RideMode(int id, String label, int color, float speedMultiplier, float accelMultiplier, float torqueMultiplier) {
        this.id = id;
        this.label = label;
        this.color = color;
        this.speedMultiplier = speedMultiplier;
        this.accelMultiplier = accelMultiplier;
        this.torqueMultiplier = torqueMultiplier;
    }

    public int getId() { return id; }
    public String getLabel() { return label; }
    public int getColor() { return color; }
    public float getSpeedMultiplier() { return speedMultiplier; }
    public float getAccelMultiplier() { return accelMultiplier; }
    public float getTorqueMultiplier() { return torqueMultiplier; }

    public RideMode next() {
        RideMode[] values = values();
        return values[(this.id + 1) % values.length];
    }

    public static RideMode byId(int id) {
        RideMode[] values = values();
        if (id < 0 || id >= values.length) return DRIVE;
        return values[id];
    }
}
