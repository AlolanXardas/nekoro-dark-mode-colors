package dev.xardas.nekorodarkmodecolors.mixin;

import dev.xardas.nekorodarkmodecolors.ColorScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A "Color" button in the top right corner of the Resource Packs screen (not in the data pack screen). */
@Mixin(PackSelectionScreen.class)
public abstract class PackSelectionScreenMixin extends Screen {
    protected PackSelectionScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void nekorodarkmodecolors$colorButton(CallbackInfo ci) {
        if (!(getTitle().getContents() instanceof TranslatableContents t) || !t.getKey().equals("resourcePack.title")) return;
        Screen self = this;
        addRenderableWidget(Button.builder(Component.literal("Color"), b -> minecraft.setScreen(new ColorScreen(self)))
            .bounds(width - 56, 6, 50, 20)
            .tooltip(Tooltip.create(Component.literal("Nekoro Dark Mode color")))
            .build());
    }
}
