package team.creative.ambientsounds.mixin;

import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SoundBufferLibrary.class)
public interface SoundBufferLibraryAccessor {
   @Accessor
   ResourceProvider getResourceManager();
}
