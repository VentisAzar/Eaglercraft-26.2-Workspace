package net.fabricmc.fabric.mixin.client.rendering;

import java.util.List;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.AtlasManager.AtlasConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AtlasManager.class)
public interface AtlasManagerAccessor {
   @Accessor("KNOWN_ATLASES")
   static List<AtlasConfig> getKnownAtlases() {
      throw new AssertionError("Implemented via mixin");
   }
}
