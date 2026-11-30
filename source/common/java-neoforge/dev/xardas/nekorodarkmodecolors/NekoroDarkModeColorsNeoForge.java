package dev.xardas.nekorodarkmodecolors;

import net.minecraft.server.packs.PackType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@Mod(value = NekoroDarkModeColors.MOD_ID, dist = Dist.CLIENT)
public class NekoroDarkModeColorsNeoForge {
    public NekoroDarkModeColorsNeoForge(IEventBus modBus, ModContainer container) {
        modBus.addListener((AddPackFindersEvent event) -> {
            if (event.getPackType() == PackType.CLIENT_RESOURCES) event.addRepositorySource(NekoroDarkModeColors.SOURCE);
        });
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ColorScreen(parent));
    }
}
