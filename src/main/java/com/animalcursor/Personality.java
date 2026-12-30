package com.animalcursor;

enum Personality {
    CALM("Tranquilo", .8, 20000, 0, .05),
    NORMAL("Curioso", 1, 30000, .15, .30),
    PLAYFUL("Juguetón", 1.25, 45000, .45, .80);

    final String label;
    final double speed, happyChance, jumpChance;
    final long sleepMs;

    Personality(String label, double speed, long sleepMs, double happyChance, double jumpChance) {
        this.label = label;
        this.speed = speed;
        this.sleepMs = sleepMs;
        this.happyChance = happyChance;
        this.jumpChance = jumpChance;
    }

    static Personality from(String name) {
        for (var profile : values()) if (profile.name().equals(name)) return profile;
        return NORMAL;
    }

    @Override public String toString() { return label; }
}
