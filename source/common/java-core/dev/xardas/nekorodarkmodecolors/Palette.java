package dev.xardas.nekorodarkmodecolors;

import dev.xardas.nekorodarkmodecolors.Theme.Role;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns a Theme into the exact color replacements for the Purple base. Shades that are not picked directly
 * (half-transparent hotbar, Curios gradient, pumpkin overlay ...) follow their main color in OKLCH, like the build
 * script Tools\nekoro-dark-mode\nekoro_kolory.py does. The colors of the released packs are copied from that script,
 * so a preset left as it is gives exactly the same textures as its resource pack.
 */
public final class Palette {
    /** Shades of Purple and the main color each follows. */
    static final int[][] EXTRA = {
        {0x0e060f, 0x160a1f}, {0x0e0714, 0x160a1f}, {0x10091b, 0x160a1f}, {0x1e1124, 0x231338},
        {0xc189c9, 0x9951ca}, {0x871fc4, 0x9951ca}, {0xb8a3e3, 0xc7a4eb},
    };
    static final Role[] MAIN = {Role.FRAME, Role.BACKGROUND, Role.FILL, Role.ACCENT, Role.LIGHT};

    public static final class Preset {
        public final String id, name, on;
        public final Theme theme;
        final Map<Integer, Integer> table = new LinkedHashMap<>();

        Preset(String id, String name, String on, String table) {
            this.id = id;
            this.name = name;
            this.on = on;
            for (String pair : table.split(" ")) {
                if (pair.isEmpty()) continue;
                String[] ab = pair.split(":");
                this.table.put(Integer.parseInt(ab[0], 16), Integer.parseInt(ab[1], 16));
            }
            Theme t = Theme.PURPLE;
            for (Role r : MAIN) t = t.with(r, this.table.getOrDefault(r.purple, r.purple));
            this.theme = t.with(Role.TEXT, t.get(Role.LIGHT));
        }

        Preset(String id, String name, Theme theme) {
            this.id = id;
            this.name = name;
            this.on = "§f";
            this.theme = theme;
        }
    }

    /** Gray first: the look before the player picks anything. */
    public static final Preset[] PRESETS = {
        new Preset("gray", "Gray", oneColor(0xe6e6e6)),
        new Preset("purple", "Purple", "§d", ""),
        new Preset("blue", "Blue", "§b", "160a1f:001418 231338:002225 331c51:003235 9951ca:00b0c7 c7a4eb:96f0ff 0e060f:030b0f 0e0714:020d0f 10091b:011112 1e1124:0a1a1e c189c9:93d1e9 871fc4:0096a8 b8a3e3:9ae9ef"),
        new Preset("dark_blue", "Dark Blue", "§9", "160a1f:0b0e24 231338:0f1a3d 331c51:172658 9951ca:5156d1 c7a4eb:8fa0e7 0e060f:090813 0e0714:070917 10091b:060c1e 1e1124:141529 c189c9:8e84cf 871fc4:3b2ecf b8a3e3:849ed9"),
        new Preset("green", "Green", "§a", "160a1f:021505 231338:082401 331c51:0d3400 9951ca:37c159 c7a4eb:b8f8b9 0e060f:020c06 0e0714:030d04 10091b:051103 1e1124:061c0e c189c9:88e3b5 871fc4:00a839 b8a3e3:c1eeb1"),
        new Preset("orange", "Orange", "§6", "160a1f:1f0900 231338:360e00 331c51:4c1700 9951ca:d96600 c7a4eb:ffb894 0e060f:100701 0e0714:140602 10091b:1a0702 1e1124:251104 c189c9:e2a770 871fc4:b85300 b8a3e3:f5b39b"),
        new Preset("pink", "Pink", "§d", "160a1f:1c0817 231338:2e0e2c 331c51:431540 9951ca:ca4fab c7a4eb:f2abe0 0e060f:11060a 0e0714:12060f 10091b:160715 1e1124:240f1c c189c9:e491b6 871fc4:bb0b9d b8a3e3:e2aade"),
        new Preset("red", "Red", "§c", "160a1f:2d0303 231338:480505 331c51:5f0606 9951ca:ff2d2d c7a4eb:ff7575 c189c9:ff2d2d 0e060f:1a0702 0e0714:1f0504 10091b:260407 1e1124:331206 871fc4:de001d b8a3e3:ee7683"),
        new Preset("yellow", "Yellow", "§e", "160a1f:131100 231338:241d00 331c51:342a00 9951ca:beb000 c7a4eb:faee9a 0e060f:080a03 0e0714:0c0b02 10091b:110d00 1e1124:181909 c189c9:d2df98 871fc4:a59700 b8a3e3:f9e59d"),
    };

    /** Purple color -> new color, for textures. */
    public final Map<Integer, Integer> map;
    /** The same without the outline (the enchantment glint is drawn additively: its black must stay black). */
    public final Map<Integer, Integer> mapNoOutline;
    /** Color code that replaces §d (ON) in language files. */
    public final String on;
    /** Text colors for the text shader. */
    public final int text, hint;

    private Palette(Map<Integer, Integer> map, Map<Integer, Integer> mapNoOutline, String on, int text, int hint) {
        this.map = map;
        this.mapNoOutline = mapNoOutline;
        this.on = on;
        this.text = text;
        this.hint = hint;
    }

    public static Preset preset(String id) {
        for (Preset p : PRESETS) if (p.id.equals(id)) return p;
        return null;
    }

    /** The preset with exactly these colors, or null. */
    public static Preset presetOf(Theme theme) {
        for (Preset p : PRESETS) if (p.theme.equals(theme)) return p;
        return null;
    }

    public static Palette of(Theme theme) {
        Map<Integer, Integer> m = new LinkedHashMap<>();
        for (Role r : MAIN) m.put(r.purple, theme.get(r));
        for (int[] e : EXTRA) {
            Role anchor = roleOf(e[1]);
            int to = theme.get(anchor);
            Integer exact = null;
            for (Preset p : PRESETS) {
                if (!p.table.isEmpty() && p.theme.get(anchor) == to) { exact = p.table.get(e[0]); break; }
            }
            if (to == anchor.purple) exact = e[0];
            m.put(e[0], exact != null ? exact : derive(e[0], e[1], to));
        }
        m.entrySet().removeIf(en -> en.getKey().intValue() == en.getValue().intValue());
        Map<Integer, Integer> noOutline = new LinkedHashMap<>(m);
        if (theme.get(Role.OUTLINE) != 0) m.put(0x000000, theme.get(Role.OUTLINE));
        Preset p = presetOf(theme.with(Role.OUTLINE, 0).with(Role.TEXT, theme.get(Role.LIGHT)));
        int light = theme.get(Role.LIGHT);
        String on = p != null ? p.on : oklch(light)[1] < 0.03 ? "§f" : nearestCode(light);
        return new Palette(m, noOutline, on, theme.get(Role.TEXT), theme.get(Role.ACCENT));
    }

    private static Role roleOf(int purple) {
        for (Role r : MAIN) if (r.purple == purple) return r;
        throw new IllegalArgumentException(Integer.toHexString(purple));
    }

    public static int parseHex(String s) {
        if (s == null) return -1;
        s = s.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (!s.matches("[0-9a-fA-F]{6}")) return -1;
        return Integer.parseInt(s, 16);
    }

    /**
     * A whole theme from one color, which becomes the Light color: every color turns by its hue, saturation follows
     * it (white or gray gives a gray theme), and the lighter a color is, the more its lightness moves with it
     * (backgrounds stay dark). #c7a4eb gives Purple.
     */
    public static Theme oneColor(int target) {
        double[] t = oklch(target), light = oklch(Role.LIGHT.purple);
        double chroma = Math.min(1.6, t[1] / light[1]);
        double darkL = oklch(Role.BACKGROUND.purple)[0];
        Theme out = Theme.PURPLE;
        for (Role r : MAIN) {
            double[] lch = oklch(r.purple);
            double weight = Math.max(0, Math.min(1, (lch[0] - darkL) / (light[0] - darkL)));
            double L = lch[0] + weight * (t[0] - light[0]);
            if (weight > 0) L = Math.max(L, darkL + 0.12 * weight);
            out = out.with(r, r == Role.LIGHT ? target : fromOklch(Math.max(0, Math.min(1, L)), lch[1] * chroma, lch[2] + (t[2] - light[2])));
        }
        return out.with(Role.TEXT, target);
    }

    // --- OKLCH (the same math as nekoro_kolory.py) ---

    private static int derive(int src, int anchorSrc, int anchorDst) {
        double[] s = oklch(src), a = oklch(anchorSrc), b = oklch(anchorDst);
        return fromOklch(Math.max(0, s[0] + b[0] - a[0]), s[1] * (a[1] != 0 ? b[1] / a[1] : 1), b[2] + (s[2] - a[2]));
    }

    /** The Minecraft color code closest in hue, for ON in language files. */
    private static String nearestCode(int color) {
        String[] codes = {"§c", "§6", "§e", "§a", "§b", "§9", "§d"};
        int[] colors = {0xff5555, 0xffaa00, 0xffff55, 0x55ff55, 0x55ffff, 0x5555ff, 0xff55ff};
        double h = oklch(color)[2];
        String best = "§d";
        double bestD = 999;
        for (int i = 0; i < codes.length; i++) {
            double d = Math.abs(((oklch(colors[i])[2] - h) % 360 + 540) % 360 - 180);
            if (d < bestD) { bestD = d; best = codes[i]; }
        }
        return best;
    }

    private static double lin(int v) {
        double x = v / 255.0;
        return x <= 0.04045 ? x / 12.92 : Math.pow((x + 0.055) / 1.055, 2.4);
    }

    private static double gam(double v) {
        v = v <= 0.0031308 ? 12.92 * v : 1.055 * Math.pow(v, 1 / 2.4) - 0.055;
        return v * 255;
    }

    static double[] oklch(int c) {
        double r = lin(c >> 16 & 255), g = lin(c >> 8 & 255), b = lin(c & 255);
        double l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b);
        double m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b);
        double s = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b);
        double L = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s;
        double A = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s;
        double B = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s;
        return new double[]{L, Math.hypot(A, B), ((Math.toDegrees(Math.atan2(B, A)) % 360) + 360) % 360};
    }

    private static double[] rgbRaw(double L, double C, double H) {
        double a = C * Math.cos(Math.toRadians(H)), b = C * Math.sin(Math.toRadians(H));
        double l = Math.pow(L + 0.3963377774 * a + 0.2158037573 * b, 3);
        double m = Math.pow(L - 0.1055613458 * a - 0.0638541728 * b, 3);
        double s = Math.pow(L - 0.0894841775 * a - 1.2914855480 * b, 3);
        return new double[]{4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
            -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
            -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s};
    }

    private static boolean inGamut(double L, double C, double H) {
        for (double v : rgbRaw(L, C, H)) if (v < -1e-6 || v > 1 + 1e-6) return false;
        return true;
    }

    private static int fromOklch(double L, double C, double H) {
        double lo = 0, hi = C;
        if (inGamut(L, C, H)) lo = C;
        else for (int i = 0; i < 30; i++) {
            double mid = (lo + hi) / 2;
            if (inGamut(L, mid, H)) lo = mid; else hi = mid;
        }
        double[] rgb = rgbRaw(L, lo, H);
        int out = 0;
        for (double v : rgb) out = out << 8 | (int) Math.max(0, Math.min(255, Math.round(gam(Math.max(0, Math.min(1, v))))));
        return out;
    }
}
