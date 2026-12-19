package com.healvisuals;

import java.util.ArrayList;
import java.util.List;

public final class Feature {
    public final String name, category, description;
    public boolean enabled;
    public final List<Setting> settings = new ArrayList<>();

    public Feature(String name, String category, String description) {
        this.name = name;
        this.category = category;
        this.description = description;
    }

    public Feature bool(String n, boolean def) { settings.add(Setting.ofBool(n, def)); return this; }
    public Feature num(String n, double def, double min, double max, double step) { settings.add(Setting.ofNum(n, def, min, max, step)); return this; }
    public Feature mode(String n, int def, String... options) { settings.add(Setting.ofMode(n, def, options)); return this; }

    public Setting get(String n) {
        for (Setting s : settings) if (s.name.equals(n)) return s;
        throw new IllegalArgumentException("No setting " + n + " in " + name);
    }

    public boolean getBool(String n) { return get(n).bool; }
    public double getNum(String n) { return get(n).value; }
    public int getInt(String n) { return (int) Math.round(get(n).value); }
    public int getMode(String n) { return get(n).index; }
}
