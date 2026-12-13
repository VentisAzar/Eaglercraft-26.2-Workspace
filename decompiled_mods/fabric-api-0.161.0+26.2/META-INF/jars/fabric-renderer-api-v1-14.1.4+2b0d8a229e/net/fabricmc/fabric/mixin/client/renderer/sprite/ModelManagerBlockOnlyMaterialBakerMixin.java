package net.fabricmc.fabric.mixin.client.renderer.sprite;

import net.fabricmc.fabric.api.client.renderer.v1.sprite.FabricMaterialBaker;
import net.fabricmc.fabric.api.client.renderer.v1.sprite.SpriteFinder;
import net.fabricmc.fabric.impl.client.renderer.MissingSpriteFinderImpl;
import net.minecraft.client.renderer.texture.SpriteLoader.Preparations;
import net.minecraft.client.resources.model.ModelManager.BlockOnlyMaterialBaker;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockOnlyMaterialBaker.class)
abstract class ModelManagerBlockOnlyMaterialBakerMixin implements FabricMaterialBaker {
   @Shadow
   @Final
   private Preparations blockAtlas;
   @Unique
   private volatile @Nullable MissingSpriteFinderImpl missingSpriteFinder;

   @Override
   public SpriteFinder spriteFinder(Identifier atlasId) {
      if (atlasId.equals(AtlasIds.BLOCKS)) {
         return this.blockAtlas.spriteFinder();
      }

      MissingSpriteFinderImpl result = this.missingSpriteFinder;
      if (result == null) {
         synchronized (this) {
            result = this.missingSpriteFinder;
            if (result == null) {
               this.missingSpriteFinder = result = new MissingSpriteFinderImpl(this.blockAtlas.missing());
            }
         }
      }

      return result;
   }
}
