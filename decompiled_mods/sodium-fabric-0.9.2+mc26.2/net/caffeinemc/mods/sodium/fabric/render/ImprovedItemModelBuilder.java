package net.caffeinemc.mods.sodium.fabric.render;

import com.mojang.math.Quadrant;
import net.caffeinemc.mods.sodium.client.render.immediate.model.ImprovedItemModelBuilderBase;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker.Interner;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.cuboid.CuboidFace.UVs;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo;
import net.minecraft.core.Direction;
import org.joml.Vector3fc;

public class ImprovedItemModelBuilder extends ImprovedItemModelBuilderBase<Void> {
   public BakedQuad bakeQuad(
      Interner interner, Vector3fc from, Vector3fc to, UVs uvs, MaterialInfo materialInfo, Direction normal, ModelState modelState, Void extraFaceData
   ) {
      return FaceBakery.bakeQuad(interner, from, to, uvs, Quadrant.R0, materialInfo, normal, modelState, null);
   }
}
