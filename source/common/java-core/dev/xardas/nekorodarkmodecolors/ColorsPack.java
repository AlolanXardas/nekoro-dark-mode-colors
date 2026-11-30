package dev.xardas.nekorodarkmodecolors;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.resources.IoSupplier;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Nekoro Dark Mode Purple (nekorodarkmodecolors/base.zip in the jar), recolored in memory to the chosen color.
 * The recolored files are kept until the color changes, so a resource reload does not repeat the work.
 */
public final class ColorsPack implements PackResources {
    private static final String BASE = "/nekorodarkmodecolors/base.zip";
    private static final String OVERLAY = "nekoro_text_18-62/";
    /** The user's own lunchbox stays purple in every color (as in the released packs). */
    private static final Set<String> SKIP = Set.of("assets/nutritionalbalance/textures/item/lunchbox.png");
    private static final Pattern VEC3 = Pattern.compile("vec3\\([^)]*\\)");

    private static Map<String, byte[]> base;
    private static String cachedColor;
    private static Map<String, byte[]> cached;

    private final PackLocationInfo location;
    private final Map<String, byte[]> files;

    ColorsPack(PackLocationInfo location) {
        this.location = location;
        this.files = files(ColorsConfig.key());
    }

    private static synchronized Map<String, byte[]> files(String color) {
        if (color.equals(cachedColor)) return cached;
        long start = System.nanoTime();
        Map<String, byte[]> out = new HashMap<>();
        if (!color.equals("off")) {
            Palette palette = Palette.of(ColorsConfig.theme());
            for (Map.Entry<String, byte[]> e : base().entrySet()) {
                out.put(e.getKey(), recolor(e.getKey(), e.getValue(), palette));
            }
        }
        cachedColor = color;
        cached = out;
        NekoroDarkModeColors.LOG.info("Nekoro Dark Mode in {}: {} files in {} ms", color, out.size(),
            (System.nanoTime() - start) / 1_000_000);
        return out;
    }

    private static Map<String, byte[]> base() {
        if (base != null) return base;
        base = new HashMap<>();
        try (InputStream in = ColorsPack.class.getResourceAsStream(BASE)) {
            if (in == null) throw new IOException(BASE + " is missing from the jar");
            try (ZipInputStream zip = new ZipInputStream(in)) {
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    if (entry.isDirectory()) continue;
                    String name = entry.getName();
                    if (name.startsWith(OVERLAY)) name = name.substring(OVERLAY.length());
                    if (name.startsWith("assets/") || name.equals("pack.png")) base.put(name, zip.readAllBytes());
                }
            }
        } catch (IOException e) {
            NekoroDarkModeColors.LOG.error("Could not read the base pack", e);
        }
        return base;
    }

    private static byte[] recolor(String name, byte[] data, Palette palette) {
        try {
            if (name.endsWith(".png") && !SKIP.contains(name)) {
                return recolorPng(data, name.contains("/misc/enchanted_glint") ? palette.mapNoOutline : palette.map);
            }
            if (name.startsWith("assets/minecraft/lang/") && name.endsWith(".json")) {
                String text = new String(data, StandardCharsets.UTF_8);
                if (palette.on.equals("§c")) text = text.replace("§c", "§4");
                return text.replace("§d", palette.on).getBytes(StandardCharsets.UTF_8);
            }
            if (name.endsWith(".fsh")) return recolorShader(data, palette);
        } catch (Exception e) {
            NekoroDarkModeColors.LOG.warn("Could not recolor {}", name, e);
        }
        return data;
    }

    private static byte[] recolorPng(byte[] data, Map<Integer, Integer> map) throws IOException {
        if (map.isEmpty()) return data;
        try (NativeImage image = NativeImage.read(new ByteArrayInputStream(data))) {
            boolean changed = false;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int abgr = image.getPixelRGBA(x, y);
                    if ((abgr >>> 24) == 0) continue;
                    int rgb = (abgr & 255) << 16 | (abgr >> 8 & 255) << 8 | (abgr >> 16 & 255);
                    Integer to = map.get(rgb);
                    if (to == null) continue;
                    image.setPixelRGBA(x, y, (abgr & 0xff000000) | (to & 255) << 16 | (to >> 8 & 255) << 8 | (to >> 16 & 255));
                    changed = true;
                }
            }
            return changed ? image.asByteArray() : data;
        }
    }

    private static byte[] recolorShader(byte[] data, Palette palette) {
        String[] lines = new String(data, StandardCharsets.UTF_8).split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].stripTrailing();
            int c = line.endsWith("// nekoro dark text color") ? palette.hint
                : line.endsWith("// nekoro text color") ? palette.text : -1;
            if (c < 0) continue;
            String vec = String.format(java.util.Locale.ROOT, "vec3(%.4f, %.4f, %.4f)",
                (c >> 16 & 255) / 255.0, (c >> 8 & 255) / 255.0, (c & 255) / 255.0);
            lines[i] = VEC3.matcher(lines[i]).replaceAll(Matcher.quoteReplacement(vec));
        }
        return String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] packMeta() {
        String name;
        if (!ColorsConfig.enabled()) name = "Off";
        else {
            Palette.Preset p = Palette.presetOf(ColorsConfig.theme());
            name = p != null ? p.name : "Custom";
        }
        return ("{\"pack\":{\"pack_format\":34,\"description\":\"§7Nekoro Dark Mode Colors\\n§8" + name + "\"}}")
            .getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] icon() {
        try (InputStream in = ColorsPack.class.getResourceAsStream("/nekorodarkmodecolors/pack.png")) {
            return in == null ? null : in.readAllBytes();
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public IoSupplier<InputStream> getRootResource(String... elements) {
        String name = String.join("/", elements);
        if (name.equals("pack.mcmeta")) return () -> new ByteArrayInputStream(packMeta());
        byte[] data = name.equals("pack.png") ? icon() : null;
        return data == null ? null : () -> new ByteArrayInputStream(data);
    }

    @Override
    public IoSupplier<InputStream> getResource(PackType type, ResourceLocation id) {
        if (type != PackType.CLIENT_RESOURCES) return null;
        byte[] data = files.get("assets/" + id.getNamespace() + "/" + id.getPath());
        return data == null ? null : () -> new ByteArrayInputStream(data);
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        if (type != PackType.CLIENT_RESOURCES) return;
        String prefix = "assets/" + namespace + "/" + path + "/";
        for (Map.Entry<String, byte[]> e : files.entrySet()) {
            if (!e.getKey().startsWith(prefix)) continue;
            ResourceLocation id = ResourceLocation.tryBuild(namespace, e.getKey().substring(("assets/" + namespace + "/").length()));
            byte[] data = e.getValue();
            if (id != null) output.accept(id, () -> new ByteArrayInputStream(data));
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        Set<String> out = new HashSet<>();
        if (type != PackType.CLIENT_RESOURCES) return out;
        for (String name : files.keySet()) {
            if (!name.startsWith("assets/")) continue;
            int slash = name.indexOf('/', 7);
            if (slash > 7) out.add(name.substring(7, slash));
        }
        return out;
    }

    @Override
    public <T> T getMetadataSection(MetadataSectionSerializer<T> serializer) throws IOException {
        return AbstractPackResources.getMetadataFromStream(serializer, new ByteArrayInputStream(packMeta()));
    }

    @Override
    public PackLocationInfo location() {
        return location;
    }

    @Override
    public void close() {}
}
