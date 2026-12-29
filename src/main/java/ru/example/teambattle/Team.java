package ru.example.teambattle;

import net.kyori.adventure.text.format.NamedTextColor;

public enum Team {
    RED("Красные", NamedTextColor.RED),
    BLUE("Синие", NamedTextColor.BLUE);

    private final String displayName;
    private final NamedTextColor color;

    Team(String displayName, NamedTextColor color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String displayName() { return displayName; }
    public NamedTextColor color() { return color; }
}
