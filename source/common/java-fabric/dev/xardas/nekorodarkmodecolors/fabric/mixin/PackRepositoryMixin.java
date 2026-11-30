package dev.xardas.nekorodarkmodecolors.fabric.mixin;

import com.google.common.collect.ImmutableSet;
import dev.xardas.nekorodarkmodecolors.NekoroDarkModeColors;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

/** Fabric has no API for a pack made in code, so the client pack repository gets the source directly. */
@Mixin(PackRepository.class)
public abstract class PackRepositoryMixin {
    @Shadow @Final @Mutable
    private Set<RepositorySource> sources;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void nekorodarkmodecolors$addSource(RepositorySource[] given, CallbackInfo ci) {
        if (sources.stream().anyMatch(s -> s instanceof ClientPackSource)) {
            sources = ImmutableSet.<RepositorySource>builder().addAll(sources).add(NekoroDarkModeColors.SOURCE).build();
        }
    }
}
