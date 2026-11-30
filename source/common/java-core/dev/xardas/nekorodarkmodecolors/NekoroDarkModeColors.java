package dev.xardas.nekorodarkmodecolors;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public final class NekoroDarkModeColors {
    public static final String MOD_ID = "nekorodarkmodecolors";
    public static final Logger LOG = LoggerFactory.getLogger("Nekoro Dark Mode Colors");

    /** The built-in resource pack; always on and above other packs at first, "Off" in the color screen empties it. */
    public static final RepositorySource SOURCE = onLoad -> {
        PackLocationInfo info = new PackLocationInfo(MOD_ID, Component.literal("Nekoro Dark Mode Colors"),
            PackSource.BUILT_IN, Optional.empty());
        Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
            @Override
            public PackResources openPrimary(PackLocationInfo location) {
                return new ColorsPack(location);
            }

            @Override
            public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
                return new ColorsPack(location);
            }
        };
        Pack pack = Pack.readMetaAndCreate(info, supplier, PackType.CLIENT_RESOURCES,
            new PackSelectionConfig(true, Pack.Position.TOP, false));
        if (pack != null) onLoad.accept(pack);
    };

    private NekoroDarkModeColors() {}
}
