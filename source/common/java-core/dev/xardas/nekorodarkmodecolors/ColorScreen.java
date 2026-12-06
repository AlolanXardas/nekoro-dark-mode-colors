package dev.xardas.nekorodarkmodecolors;

import dev.xardas.nekorodarkmodecolors.Theme.Role;
import dev.xardas.nekorolibrary.client.FlatButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.Locale;
import java.util.Random;

/**
 * Picks the colors of Nekoro Dark Mode: ready themes, each of the seven colors (hex field or color picker), one color
 * for a whole theme, a random theme, share codes and five saved themes. A live preview shows a piece of a window;
 * the game itself changes on Apply (one resource reload, only when the colors changed); the X and Esc change nothing.
 * Flat buttons and the panel come from Nekoro Library, so Nekoro Dark Mode and this mod recolor them too.
 */
public class ColorScreen extends Screen {
    private static final int SV = 66, HUE_W = 8, PANEL_W = 322, PANEL_H = 224;
    private static final Random RANDOM = new Random();

    private final Screen parent;
    private final String before;
    private boolean enabled;
    private Theme theme;
    private final Theme[] slots = new Theme[ColorsConfig.SLOTS];
    /** The color the picker changes; null = the One color field. */
    private Role selected = Role.LIGHT;
    private final FlatButton[] labels = new FlatButton[Theme.ROLES.length];
    private String oneColorText = "";
    private float hue, sat, val;
    private int dragging; // 0 none, 1 square, 2 hue bar
    private final EditBox[] boxes = new EditBox[Theme.ROLES.length];
    private EditBox oneColor;
    private String status = "";
    private long statusUntil;
    private int left, right, rowsTop, top;

    public ColorScreen(Screen parent) {
        super(Component.literal("Nekoro Dark Mode Colors"));
        this.parent = parent;
        this.before = ColorsConfig.key();
        this.enabled = ColorsConfig.enabled();
        this.theme = ColorsConfig.theme();
        for (int i = 0; i < slots.length; i++) slots[i] = ColorsConfig.saved(i);
        pickerFrom(theme.get(selected));
    }

    @Override
    protected void init() {
        top = Math.max(4, (this.height - 214) / 2);
        int cx = this.width / 2;
        left = cx - 154;
        right = cx + 4;
        rowsTop = top + 60;

        // ready themes and Off
        int i = 0;
        for (Palette.Preset p : Palette.PRESETS) {
            addTop(i++, Component.literal(p.name).withColor(p.theme.get(Role.LIGHT)), () -> {
                enabled = true;
                theme = p.theme;
                refresh();
            });
        }
        addTop(i, Component.literal("Off").withColor(0xaaaaaa), () -> {
            enabled = false;
            refresh();
        });

        // the seven colors
        for (Role r : Theme.ROLES) {
            int y = rowsTop + r.ordinal() * 18;
            labels[r.ordinal()] = button(left + 14, y, 70, 16, Component.literal(r.label), r.help, () -> select(r));
            labels[r.ordinal()].selected = r == selected;
            EditBox box = new EditBox(this.font, left + 88, y, 58, 16, Component.literal(r.label));
            box.setMaxLength(7);
            box.setValue(hex(theme.get(r)));
            box.setResponder(text -> {
                int c = Palette.parseHex(text);
                if (c >= 0 && c != theme.get(r)) {
                    theme = theme.with(r, c);
                    enabled = true;
                    if (r == selected) pickerFrom(c);
                }
            });
            boxes[r.ordinal()] = box;
            addRenderableWidget(box);
        }

        // one color, random
        int y = rowsTop + SV + 6;
        oneColor = new EditBox(this.font, right, y, 70, 16, Component.literal("One color"));
        oneColor.setMaxLength(7);
        oneColor.setHint(Component.literal("One color"));
        oneColor.setTooltip(Tooltip.create(Component.literal("A whole theme from one color")));
        oneColor.setValue(oneColorText);
        oneColor.setResponder(text -> {
            oneColorText = text;
            int c = Palette.parseHex(text);
            if (c >= 0 && selected == null) pickerFrom(c);
        });
        addRenderableWidget(oneColor);
        button(right + 72, y, 34, 16, Component.literal("Use"), null, () -> {
            int c = Palette.parseHex(oneColor.getValue());
            if (c < 0) { say("Not a color"); return; }
            enabled = true;
            theme = Palette.oneColor(c).with(Role.OUTLINE, theme.get(Role.OUTLINE));
            refresh();
        });
        button(right + 108, y, 42, 16, Component.literal("Random"), null, () -> {
            int c = Mth.hsvToRgb(RANDOM.nextFloat(), 0.25F + RANDOM.nextFloat() * 0.6F, 0.8F + RANDOM.nextFloat() * 0.2F);
            enabled = true;
            theme = Palette.oneColor(c & 0xffffff);
            oneColorText = hex(c & 0xffffff);
            refresh();
        });

        // share codes
        y += 20;
        button(right, y, 48, 16, Component.literal("Copy"), "Copy a code to share your colors", () -> {
            this.minecraft.keyboardHandler.setClipboard(theme.code());
            say("Copied");
        });
        button(right + 50, y, 48, 16, Component.literal("Paste"), "Paste a shared code", () -> {
            Theme t = Theme.parse(this.minecraft.keyboardHandler.getClipboard());
            if (t == null) { say("Not a code"); return; }
            enabled = true;
            theme = t;
            refresh();
            say("Pasted");
        });
        button(right + 100, y, 50, 16, Component.literal("Invert"), "Reverse the order of the colors", () -> {
            enabled = true;
            theme = theme.inverted();
            refresh();
        });

        // saved themes
        y += 20;
        for (int s = 0; s < slots.length; s++) {
            int slot = s;
            Theme saved = slots[s];
            Component label = Component.literal(String.valueOf(s + 1)).withColor(saved == null ? 0x777777 : saved.get(Role.LIGHT));
            button(right + 52 + s * 20, y, 18, 16, label,
                saved == null ? "Click: save" : "Click: load. Shift+click: save", () -> {
                if (slots[slot] == null || hasShiftDown()) {
                    slots[slot] = theme;
                    ColorsConfig.saveSlot(slot, theme);
                    say("Saved to " + (slot + 1));
                    rebuildWidgets();
                } else {
                    enabled = true;
                    theme = slots[slot];
                    refresh();
                    say("Loaded " + (slot + 1));
                }
            });
        }

        button(cx - 60, rowsTop + 7 * 18 + 8, 120, 20, Component.literal("Apply"), "Use these colors in the game", this::apply);
        // the close button: rightmost at the top, like on every Nekoro screen; it changes nothing, like Esc
        addRenderableWidget(FlatButton.close(FlatButton.fromRight(left + 310, 0, 12), top + 1, 12,
            Component.literal("Close without changes"), b -> onClose()));
    }

    private FlatButton button(int x, int y, int w, int h, Component label, String tooltip, Runnable action) {
        FlatButton b = new FlatButton(x, y, w, h, label, button -> action.run());
        if (tooltip != null) b.setTooltip(Tooltip.create(Component.literal(tooltip)));
        return addRenderableWidget(b);
    }

    private void addTop(int index, Component label, Runnable action) {
        button(left + (index % 5) * 62, top + 16 + (index / 5) * 20, 60, 18, label, null, action);
    }

    private void refresh() {
        select(selected);
        rebuildWidgets();
    }

    /** Points the picker at a color (or at the One color field with null), without rebuilding the screen. */
    private void select(Role r) {
        selected = r;
        if (r != null) pickerFrom(theme.get(r));
        else if (Palette.parseHex(oneColorText) >= 0) pickerFrom(Palette.parseHex(oneColorText));
        for (Role role : Theme.ROLES) if (labels[role.ordinal()] != null) labels[role.ordinal()].selected = role == r;
    }

    private void say(String text) {
        status = text;
        statusUntil = System.currentTimeMillis() + 2500;
    }

    private static String hex(int c) {
        return String.format(Locale.ROOT, "#%06x", c & 0xffffff);
    }

    private void pickerFrom(int rgb) {
        float[] hsv = java.awt.Color.RGBtoHSB(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, null);
        if (hsv[1] > 0 && hsv[2] > 0) hue = hsv[0];
        sat = hsv[1];
        val = hsv[2];
    }

    private void pickerTo() {
        int c = Mth.hsvToRgb(hue, sat, val) & 0xffffff;
        if (selected == null) {
            oneColor.setValue(hex(c));
            return;
        }
        theme = theme.with(selected, c);
        enabled = true;
        boxes[selected.ordinal()].setValue(hex(c));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && inSquare(mx, my)) { dragging = 1; pick(mx, my); return true; }
        if (button == 0 && inHue(mx, my)) { dragging = 2; pick(mx, my); return true; }
        for (Role r : Theme.ROLES) {
            int y = rowsTop + r.ordinal() * 18;
            if (mx >= left && mx < left + 14 && my >= y && my < y + 16) { select(r); return true; }
            if (boxes[r.ordinal()].isMouseOver(mx, my)) select(r);
        }
        if (oneColor.isMouseOver(mx, my)) select(null);
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != 0) { pick(mx, my); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = 0;
        return super.mouseReleased(mx, my, button);
    }

    private boolean inSquare(double mx, double my) {
        return mx >= right && mx < right + SV && my >= rowsTop && my < rowsTop + SV;
    }

    private boolean inHue(double mx, double my) {
        return mx >= right + SV + 4 && mx < right + SV + 4 + HUE_W && my >= rowsTop && my < rowsTop + SV;
    }

    private void pick(double mx, double my) {
        if (dragging == 1) {
            sat = (float) Mth.clamp((mx - right) / (SV - 1), 0, 1);
            val = (float) Mth.clamp(1 - (my - rowsTop) / (SV - 1), 0, 1);
        } else {
            hue = (float) Mth.clamp((my - rowsTop) / (SV - 1), 0, 0.999);
        }
        pickerTo();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        FlatButton.box(g, FlatButton.PANEL, left - 6, top - 4, PANEL_W, PANEL_H);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(this.font, enabled ? this.title : Component.literal("Nekoro Dark Mode Colors: Off"),
            this.width / 2, top + 4, 0xffffff);

        for (Role r : Theme.ROLES) {
            int y = rowsTop + r.ordinal() * 18 + 2;
            g.fill(left, y, left + 12, y + 12, 0xff777777);
            g.fill(left + 1, y + 1, left + 11, y + 11, 0xff000000 | theme.get(r));
        }

        // color picker for the selected color
        for (int i = 0; i < SV; i++) {
            int topColor = 0xff000000 | Mth.hsvToRgb(hue, i / (float) (SV - 1), 1);
            g.fillGradient(right + i, rowsTop, right + i + 1, rowsTop + SV, topColor, 0xff000000);
            g.fill(right + SV + 4, rowsTop + i, right + SV + 4 + HUE_W, rowsTop + i + 1, 0xff000000 | Mth.hsvToRgb(i / (float) (SV - 1), 1, 1));
        }
        int sx = right + Math.round(sat * (SV - 1)), sy = rowsTop + Math.round((1 - val) * (SV - 1));
        outline(g, sx - 2, sy - 2, 5, 5, val > 0.5 ? 0xff000000 : 0xffffffff);
        int hy = rowsTop + Math.round(hue * (SV - 1));
        outline(g, right + SV + 3, hy - 1, HUE_W + 2, 3, 0xffffffff);

        preview(g, right + SV + 16, rowsTop);
        if (selected == null) outline(g, oneColor.getX() - 2, oneColor.getY() - 2, oneColor.getWidth() + 4, oneColor.getHeight() + 4, 0xffffffff);

        boolean showStatus = !status.isEmpty() && System.currentTimeMillis() < statusUntil;
        g.drawString(this.font, showStatus ? status : "Saved:", right, rowsTop + SV + 46 + 4, showStatus ? 0xffffff : 0xaaaaaa);
    }

    private static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    /** A piece of a window in the chosen colors. */
    private void preview(GuiGraphics g, int x, int y) {
        int w = 66, h = SV;
        int outline = 0xff000000 | theme.get(Role.OUTLINE), frame = 0xff000000 | theme.get(Role.FRAME);
        int bg = 0xff000000 | theme.get(Role.BACKGROUND), fill = 0xff000000 | theme.get(Role.FILL);
        int accent = 0xff000000 | theme.get(Role.ACCENT), light = 0xff000000 | theme.get(Role.LIGHT);
        if (!enabled) {
            outline = 0xff000000; frame = 0xffffffff; bg = 0xffc6c6c6; fill = 0xff8b8b8b; accent = 0xff373737; light = 0xff373737;
        }
        g.fill(x, y, x + w, y + h, outline);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, frame);
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, bg);
        g.drawString(this.font, "Text", x + 6, y + 6, enabled ? theme.get(Role.TEXT) : 0x404040, false);
        g.drawString(this.font, "Hint", x + 36, y + 6, enabled ? theme.get(Role.ACCENT) : 0x555555, false);
        for (int i = 0; i < 3; i++) {
            int sx = x + 6 + i * 18, sy = y + 18;
            g.fill(sx, sy, sx + 16, sy + 16, fill);
            g.fill(sx, sy, sx + 16, sy + 1, light);
            g.fill(sx, sy + 15, sx + 16, sy + 16, light);
            g.fill(sx, sy + 1, sx + 1, sy + 15, accent);
            g.fill(sx + 15, sy + 1, sx + 16, sy + 15, accent);
        }
        int bx = x + 6, by = y + 40;
        g.fill(bx, by, bx + 52, by + 18, outline);
        g.fill(bx + 1, by + 1, bx + 51, by + 17, bg);
        g.fill(bx + 2, by + 2, bx + 50, by + 16, fill);
        g.drawCenteredString(this.font, "Button", bx + 26, by + 5, 0xffffff);
    }

    /**
     * Apply: save, and reload resources at most once, only when something changed. Opened from Resource Packs, it
     * closes that screen too (and keeps its changes), so its own Done does not reload a second time.
     */
    private void apply() {
        ColorsConfig.set(enabled, theme, slots);
        boolean colorsChanged = !ColorsConfig.key().equals(before);
        if (parent instanceof PackSelectionScreen packs) {
            java.util.List<String> packsBefore = java.util.List.copyOf(this.minecraft.options.resourcePacks);
            packs.onClose(); // commits the pack list and opens the screen before it; reloads if the list changed
            boolean listChanged = !packsBefore.equals(this.minecraft.options.resourcePacks);
            if (colorsChanged && !listChanged) this.minecraft.reloadResourcePacks();
        } else {
            this.minecraft.setScreen(parent);
            if (colorsChanged) this.minecraft.reloadResourcePacks();
        }
    }

    /** The X and Esc: nothing changes, nothing reloads (saved slots stay saved). */
    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
