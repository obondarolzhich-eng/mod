package com.healvisuals;

import java.util.ArrayList;
import java.util.List;

public final class Features {
    public static final String[] CATEGORIES = {"Visuals", "HUD", "Performance"};
    public static final List<Feature> ALL = new ArrayList<>();

    public static final Feature FULLBRIGHT = add(new Feature("Full Bright", "Visuals",
            "Full brightness everywhere, even in caves and at night."));

    public static final Feature JUMP = add(new Feature("Jump Circles", "Visuals",
            "A glowing ring expands under your feet when you jump.")
            .bool("Rainbow", true).num("Hue", 0.75, 0, 1, 0.05).num("Size", 1.0, 0.5, 2.5, 0.1));

    public static final Feature TRAIL = add(new Feature("Trail", "Visuals",
            "Particle trail behind you while moving (visible in third person).")
            .mode("Style", 0, "Color", "Stars", "Flames").bool("Rainbow", true).num("Hue", 0.55, 0, 1, 0.05));

    public static final Feature HIT = add(new Feature("Hit Particles", "Visuals",
            "Particles around any living target you hit.")
            .mode("Style", 0, "Crit", "Magic", "Flame", "Hearts", "Soul").num("Amount", 12, 3, 40, 1));

    public static final Feature KILL = add(new Feature("Kill Effect", "Visuals",
            "When a player dies, the body rises, burns away and the ash falls to the floor.")
            .bool("Only my kills", true).num("Burn time", 3.0, 1.5, 8, 0.5));

    public static final Feature KEYS = add(new Feature("Keystrokes", "HUD",
            "WASD and Space overlay on screen.")
            .num("X", 8, 0, 600, 1).num("Y", 8, 0, 400, 1));

    public static final Feature POTS = add(new Feature("Potions", "HUD",
            "Active potion effects with timers.")
            .num("X", 8, 0, 600, 1).num("Y", 90, 0, 400, 1));

    public static final Feature FPS = add(new Feature("FPS Boost", "Performance",
            "Lowers heavy graphics options to raise FPS. Your old settings are restored when you turn it off.")
            .num("Render distance", 8, 4, 16, 1)
            .bool("Fast graphics", true).bool("No clouds", true).bool("Minimal particles", true)
            .bool("No entity shadows", true).bool("Low quality tweaks", true).bool("Unlimited FPS", true));

    private static Feature add(Feature f) {
        ALL.add(f);
        return f;
    }

    private Features() {}
}
