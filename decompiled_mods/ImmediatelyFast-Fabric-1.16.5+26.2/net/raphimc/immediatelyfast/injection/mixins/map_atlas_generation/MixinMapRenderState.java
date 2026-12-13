package net.raphimc.immediatelyfast.injection.mixins.map_atlas_generation;

import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.resources.Identifier;
import net.raphimc.immediatelyfast.injection.interfaces.IMapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MapRenderState.class)
public abstract class MixinMapRenderState implements IMapRenderState {
   @Unique
   private Identifier immediatelyFast$atlasTextureId;
   @Unique
   private int immediatelyFast$atlasX;
   @Unique
   private int immediatelyFast$atlasY;

   @Override
   public Identifier immediatelyFast$getAtlasTextureId() {
      return this.immediatelyFast$atlasTextureId;
   }

   @Override
   public void immediatelyFast$setAtlasTextureId(Identifier identifier) {
      this.immediatelyFast$atlasTextureId = identifier;
   }

   @Override
   public int immediatelyFast$getAtlasX() {
      return this.immediatelyFast$atlasX;
   }

   @Override
   public void immediatelyFast$setAtlasX(int x) {
      this.immediatelyFast$atlasX = x;
   }

   @Override
   public int immediatelyFast$getAtlasY() {
      return this.immediatelyFast$atlasY;
   }

   @Override
   public void immediatelyFast$setAtlasY(int y) {
      this.immediatelyFast$atlasY = y;
   }
}
