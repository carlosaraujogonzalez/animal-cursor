package com.animalcursor;

enum Personality {
    CALM("Tranquilo", .8, 20000, 0),
    NORMAL("Curioso", 1, 30000, .15),
    PLAYFUL("Juguetón", 1.25, 45000, .45);

    final String label;
    final double speed, happyChance;
    final long sleepMs;

    Personality(String label, double speed, long sleepMs, double happyChance) {
        this.label = label;
        this.speed = speed;
        this.sleepMs = sleepMs;
        this.happyChance = happyChance;
    }

    static Personality from(String name) {
        for (var profile : values()) if (profile.name().equals(name)) return profile;
        return NORMAL;
    }

    @Override public String toString() { return label; }
}
