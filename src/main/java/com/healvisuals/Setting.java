package com.healvisuals;

import java.util.Locale;

public final class Setting {
    public enum Type { BOOL, NUM, MODE }

    public final String name;
    public final Type type;
    public boolean bool;
    public double value, min, max, step = 1;
    public String[] options = new String[0];
    public int index;

    private Setting(String name, Type type) {
        this.name = name;
        this.type = type;
    }

    public static Setting ofBool(String name, boolean def) {
        Setting s = new Setting(name, Type.BOOL);
        s.bool = def;
        return s;
    }

    public static Setting ofNum(String name, double def, double min, double max, double step) {
        Setting s = new Setting(name, Type.NUM);
        s.value = def;
        s.min = min;
        s.max = max;
        s.step = step;
        return s;
    }

    public static Setting ofMode(String name, int def, String... options) {
        Setting s = new Setting(name, Type.MODE);
        s.index = def;
        s.options = options;
        return s;
    }

    public String display() {
        return switch (type) {
            case BOOL -> bool ? "ON" : "OFF";
            case NUM -> step >= 1 ? String.valueOf((int) Math.round(value))
                    : String.format(Locale.ROOT, "%.2f", value);
            case MODE -> options[index];
        };
    }
}
