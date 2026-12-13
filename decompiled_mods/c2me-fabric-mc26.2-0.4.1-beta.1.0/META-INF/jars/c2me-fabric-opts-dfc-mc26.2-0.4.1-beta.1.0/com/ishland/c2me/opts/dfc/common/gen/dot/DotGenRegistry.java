package com.ishland.c2me.opts.dfc.common.gen.dot;

import com.ishland.c2me.opts.dfc.common.ast.AstNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.BeardifierNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.CacheLikeNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.ConstantNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.CoordinateNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.DelegateNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.EndIslandsNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.FindTopSurfaceNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.InterpolatedNoiseSamplerNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.IntervalSelectNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.RangeChoiceNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.RootNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.YClampedGradientNode;
import com.ishland.c2me.opts.dfc.common.ast.noise.GenericShiftedNoiseNode;
import com.ishland.c2me.opts.dfc.common.ast.spline.SplineAstNode;
import com.ishland.c2me.opts.dfc.common.gen.CodeGenRegistry;
import com.ishland.c2me.opts.dfc.common.gen.dot.emitters.BinaryNodeDotEmitters;
import com.ishland.c2me.opts.dfc.common.gen.dot.emitters.UnaryNodeDotEmitters;
import com.ishland.c2me.opts.dfc.common.gen.dot.emitters.misc.SplineAstNodeDotEmitter;
import java.util.Arrays;

public class DotGenRegistry {
   public static final CodeGenRegistry<DotEmitter<? extends AstNode>> REGISTRY = new CodeGenRegistry<>();

   public static <T extends AstNode> int doDotGen(T node, DotGen.Context context, DotGen.Context.Builder builder) {
      DotEmitter<T> emitter = REGISTRY.get(node.getClass());
      return emitter.doDotGen(node, context, builder);
   }

   static {
      BinaryNodeDotEmitters.register(REGISTRY);
      UnaryNodeDotEmitters.register(REGISTRY);
      REGISTRY.registerExactMatch(
         CacheLikeNode.class,
         (node, context, builder) -> builder.folderShape()
            .label("CacheLike\\n" + node.getCacheLike().c2me$describeCacheLike())
            .edge(context.generate(node.getDelegate()))
            .label("delegate")
            .finish()
            .build()
      );
      REGISTRY.registerExactMatch(ConstantNode.class, (node, context, builder) -> builder.triangleShape().label(String.valueOf(node.getValue())).build());
      REGISTRY.registerExactMatch(CoordinateNode.class, (node, context, builder) -> builder.triangleShape().label("Coordinate " + node.axis).build());
      REGISTRY.registerExactMatch(
         FindTopSurfaceNode.class,
         (node, context, builder) -> builder.cdsShape()
            .label("FindTopSurface\\ncellHeight=" + node.cellHeight)
            .edge(context.generate(node.upperBound))
            .label("upper bound")
            .finish()
            .edge(context.generate(node.lowerBound))
            .label("lower bound")
            .finish()
            .edge(context.generate(node.density))
            .label("density")
            .finish()
            .build()
      );
      REGISTRY.registerExactMatch(
         GenericShiftedNoiseNode.class,
         (node, context, builder) -> builder.hexagonShape()
            .label("GenericShiftedNoise")
            .edge(context.generate(node.inputX))
            .label("inputX")
            .finish()
            .edge(context.generate(node.inputY))
            .label("inputY")
            .finish()
            .edge(context.generate(node.inputZ))
            .label("inputZ")
            .finish()
            .build()
      );
      REGISTRY.registerExactMatch(
         RangeChoiceNode.class,
         (node, context, builder) -> builder.diamondShape()
            .label("RangeChoice [" + node.minInclusive + ", " + node.maxExclusive + ")")
            .edge(context.generate(node.input))
            .label("input")
            .color("blue")
            .finish()
            .edge(context.generate(node.whenInRange))
            .label("true")
            .finish()
            .edge(context.generate(node.whenOutOfRange))
            .label("false")
            .finish()
            .build()
      );
      REGISTRY.registerExactMatch(
         RootNode.class, (node, context, builder) -> builder.triangleShape().label("identity").edge(context.generate(node.next)).label("next").finish().build()
      );
      REGISTRY.registerExactMatch(
         YClampedGradientNode.class,
         (node, context, builder) -> builder.boxShape()
            .label("YClampedGradient\\ny=(" + node.fromY + "," + node.toY + ")\\nvalue=(" + node.fromValue + "," + node.toValue + ")")
            .build()
      );
      REGISTRY.registerExactMatch(IntervalSelectNode.class, (node, context, builder) -> {
         builder.boxShape().label("IntervalSelect\\nthresholds=" + Arrays.toString(node.thresholds));
         AstNode[] functions = node.functions;
         int i = 0;

         for (int functionsLength = functions.length; i < functionsLength; i++) {
            AstNode function = functions[i];
            builder.edge(context.generate(function)).label(String.valueOf(i)).finish();
         }

         return builder.build();
      });
      REGISTRY.registerExactMatch(SplineAstNode.class, SplineAstNodeDotEmitter.INSTANCE);
      REGISTRY.registerExactMatch(
         DelegateNode.class, (node, context, builder) -> builder.trapeziumShape().label(String.format("delegate %s", node.getDelegate())).build()
      );
      REGISTRY.registerExactMatch(BeardifierNode.class, (node, context, builder) -> builder.trapeziumShape().label("Beardifier").build());
      REGISTRY.registerExactMatch(EndIslandsNode.class, (node, context, builder) -> builder.trapeziumShape().label("EndIslands").build());
      REGISTRY.registerExactMatch(InterpolatedNoiseSamplerNode.class, (node, context, builder) -> {
         StringBuilder sb = new StringBuilder();
         node.sampler.parityConfigString(sb);
         return builder.trapeziumShape().label("InterpolatedNoiseSampler").tooltip(sb.toString()).build();
      });
   }
}
