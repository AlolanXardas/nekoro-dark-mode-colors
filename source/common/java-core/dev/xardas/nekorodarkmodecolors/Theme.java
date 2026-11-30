package dev.xardas.nekorodarkmodecolors;

import java.util.Arrays;
import java.util.Locale;

/** The seven colors a player picks. Purple is the base every texture is recolored from. */
public final class Theme {
    public enum Role {
        OUTLINE("Outline", "Black edges", 0x000000),
        FRAME("Frame", "Window edges", 0x160a1f),
        BACKGROUND("Background", "Window background", 0x231338),
        FILL("Fill", "Slots, buttons and fields", 0x331c51),
        ACCENT("Accent", "Slot sides and highlights", 0x9951ca),
        LIGHT("Light", "Borders and full HUD icons", 0xc7a4eb),
        TEXT("Text", "Window text", 0xc7a4eb);

        public final String label, help;
        /** The color in the Purple base. */
        public final int purple;

        Role(String label, String help, int purple) {
            this.label = label;
            this.help = help;
            this.purple = purple;
        }
    }

    public static final Role[] ROLES = Role.values();
    public static final Theme PURPLE = new Theme(Arrays.stream(ROLES).mapToInt(r -> r.purple).toArray());
    private static final String CODE_PREFIX = "NDMC:";

    private final int[] colors;

    public Theme(int[] colors) {
        this.colors = colors.clone();
    }

    public int get(Role role) {
        return colors[role.ordinal()];
    }

    public Theme with(Role role, int color) {
        int[] c = colors.clone();
        c[role.ordinal()] = color & 0xffffff;
        return new Theme(c);
    }

    /** The colors in reverse order (Outline <-> Text, Frame <-> Light, Background <-> Accent): mostly a light theme. */
    public Theme inverted() {
        int[] c = new int[colors.length];
        for (int i = 0; i < c.length; i++) c[i] = colors[c.length - 1 - i];
        return new Theme(c);
    }

    /** A code to share: NDMC:000000.160a1f.231338.331c51.9951ca.c7a4eb.c7a4eb */
    public String code() {
        StringBuilder sb = new StringBuilder(CODE_PREFIX);
        for (int i = 0; i < colors.length; i++) {
            if (i > 0) sb.append('.');
            sb.append(String.format(Locale.ROOT, "%06x", colors[i]));
        }
        return sb.toString();
    }

    /** Reads a code (spaces, '#' and a missing prefix are fine); null when it is not one. */
    public static Theme parse(String code) {
        if (code == null) return null;
        String s = code.trim().replace("#", "").replace(" ", "");
        if (s.regionMatches(true, 0, CODE_PREFIX, 0, CODE_PREFIX.length())) s = s.substring(CODE_PREFIX.length());
        String[] parts = s.split("[.,;-]");
        if (parts.length != ROLES.length) return null;
        int[] c = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            int v = Palette.parseHex(parts[i]);
            if (v < 0) return null;
            c[i] = v;
        }
        return new Theme(c);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Theme t && Arrays.equals(colors, t.colors);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(colors);
    }
}
