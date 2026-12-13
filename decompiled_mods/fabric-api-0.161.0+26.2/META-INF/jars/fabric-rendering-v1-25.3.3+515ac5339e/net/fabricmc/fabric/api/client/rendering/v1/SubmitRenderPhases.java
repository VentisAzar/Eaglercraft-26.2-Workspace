package net.fabricmc.fabric.api.client.rendering.v1;

import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;

public final class SubmitRenderPhases {
   public static final SubmitRenderPhase<SubmitNode> SOLID = new SubmitRenderPhase<>(x -> x.solid);
   public static final SubmitRenderPhase<SubmitNode> SHADOWS = new SubmitRenderPhase<>(x -> x.shadows);
   public static final SubmitRenderPhase<SubmitNode> NAME_TAGS = new SubmitRenderPhase<>(x -> x.nameTags);
   public static final SubmitRenderPhase<TranslucentSubmit> SEE_THROUGH_NAME_TAGS = new SubmitRenderPhase(x -> x.seeThroughNameTags);
   public static final SubmitRenderPhase<SubmitNode> TEXTS = new SubmitRenderPhase<>(x -> x.texts);
   public static final SubmitRenderPhase<SubmitNode> SHAPE_OUTLINES = new SubmitRenderPhase<>(x -> x.shapeOutlines);
   public static final SubmitRenderPhase<TranslucentSubmit> TRANSLUCENT_BLOCKS_AND_ITEMS = new SubmitRenderPhase(x -> x.translucentBlocksAndItems);
   public static final SubmitRenderPhase<TranslucentSubmit> TRANSLUCENT_MODELS = new SubmitRenderPhase(x -> x.translucentModels);
   public static final SubmitRenderPhase<SubmitNode> TRANSLUCENT_CUSTOM_GEOMETRY = new SubmitRenderPhase<>(x -> x.translucentCustomGeometry);
   public static final SubmitRenderPhase<SubmitNode> GIZMOS = new SubmitRenderPhase<>(x -> x.gizmos);
   public static final SubmitRenderPhase<SubmitNode> BREAKING_OVERLAY = new SubmitRenderPhase<>(x -> x.breakingOverlay);
   public static final SubmitRenderPhase<SubmitNode> WATER_MASK = new SubmitRenderPhase<>(x -> x.waterMask);
   public static final SubmitRenderPhase<SubmitNode> AFTER_TERRAIN = new SubmitRenderPhase<>(x -> x.afterTerrain);
   public static final SubmitRenderPhase<SubmitNode> ALWAYS_ON_TOP = new SubmitRenderPhase<>(x -> x.alwaysOnTop);
   public static final SubmitRenderPhase<SubmitNode> OUTLINE = new SubmitRenderPhase<>(x -> x.outline);

   private SubmitRenderPhases() {
   }
}
