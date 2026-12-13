package com.ishland.c2me.opts.dfc.common.ast;

import com.ishland.c2me.opts.dfc.common.ast.binary.AddNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.DivNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MaxNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MaxShortNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MinNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MinShortNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MulNode;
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
import com.ishland.c2me.opts.dfc.common.ast.misc.YClampedGradientNode;
import com.ishland.c2me.opts.dfc.common.ast.noise.GenericShiftedNoiseNode;
import com.ishland.c2me.opts.dfc.common.ast.spline.SplineAstNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.AbsNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.CubeNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.NegMulNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.SquareNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.SqueezeNode;
import com.ishland.c2me.opts.dfc.common.ducks.IFastCacheLike;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions.BeardifierMarker;
import net.minecraft.world.level.levelgen.DensityFunctions.Clamp;
import net.minecraft.world.level.levelgen.DensityFunctions.Constant;
import net.minecraft.world.level.levelgen.DensityFunctions.EndIslandDensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions.FindTopSurface;
import net.minecraft.world.level.levelgen.DensityFunctions.HolderHolder;
import net.minecraft.world.level.levelgen.DensityFunctions.IntervalSelect;
import net.minecraft.world.level.levelgen.DensityFunctions.Mapped;
import net.minecraft.world.level.levelgen.DensityFunctions.Marker;
import net.minecraft.world.level.levelgen.DensityFunctions.Noise;
import net.minecraft.world.level.levelgen.DensityFunctions.RangeChoice;
import net.minecraft.world.level.levelgen.DensityFunctions.Shift;
import net.minecraft.world.level.levelgen.DensityFunctions.ShiftA;
import net.minecraft.world.level.levelgen.DensityFunctions.ShiftB;
import net.minecraft.world.level.levelgen.DensityFunctions.ShiftedNoise;
import net.minecraft.world.level.levelgen.DensityFunctions.Spline;
import net.minecraft.world.level.levelgen.DensityFunctions.TwoArgumentSimpleFunction;
import net.minecraft.world.level.levelgen.DensityFunctions.YClampedGradient;
import net.minecraft.world.level.levelgen.DensityFunctions.Marker.Type;
import net.minecraft.world.level.levelgen.NoiseChunk.BlendAlpha;
import net.minecraft.world.level.levelgen.NoiseChunk.BlendOffset;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;

public class McToAst {
   private static final ConcurrentHashMap<Class<?>, LongAdder> delegateStatistics = new ConcurrentHashMap<>();

   public static AstNode toAst(DensityFunction df) {
      Objects.requireNonNull(df);

      return switch (df) {
         case BlendAlpha f -> new ConstantNode(1.0);
         case BlendOffset f -> new ConstantNode(0.0);
         case net.minecraft.world.level.levelgen.DensityFunctions.BlendAlpha f -> new ConstantNode(1.0);
         case net.minecraft.world.level.levelgen.DensityFunctions.BlendOffset f -> new ConstantNode(0.0);
         case TwoArgumentSimpleFunction f -> {
            switch (f.type()) {
               case ADD:
                  yield new AddNode(toAst(f.argument1()), toAst(f.argument2()));
               case MUL:
                  yield new MulNode(toAst(f.argument1()), toAst(f.argument2()));
               case MIN:
                  double rightMin = f.argument2().minValue();
                  yield f.argument1().minValue() < rightMin
                     ? new MinShortNode(toAst(f.argument1()), toAst(f.argument2()), rightMin)
                     : new MinNode(toAst(f.argument1()), toAst(f.argument2()));
               case MAX:
                  double rightMax = f.argument2().maxValue();
                  yield f.argument1().maxValue() > rightMax
                     ? new MaxShortNode(toAst(f.argument1()), toAst(f.argument2()), rightMax)
                     : new MaxNode(toAst(f.argument1()), toAst(f.argument2()));
               default:
                  throw new MatchException(null, null);
            }
         }
         case Clamp f -> new MinNode(new ConstantNode(f.maxValue()), new MaxNode(new ConstantNode(f.minValue()), toAst(f.input())));
         case Constant f -> new ConstantNode(f.value());
         case HolderHolder f -> toAst((DensityFunction)f.function().value());
         case Mapped f -> {
            switch (f.type()) {
               case ABS:
                  yield new AbsNode(toAst(f.input()));
               case SQUARE:
                  yield new SquareNode(toAst(f.input()));
               case CUBE:
                  yield new CubeNode(toAst(f.input()));
               case HALF_NEGATIVE:
                  yield new NegMulNode(toAst(f.input()), 0.5);
               case QUARTER_NEGATIVE:
                  yield new NegMulNode(toAst(f.input()), 0.25);
               case INVERT:
                  yield new DivNode(new ConstantNode(1.0), toAst(f.input()));
               case SQUEEZE:
                  yield new SqueezeNode(toAst(f.input()));
               default:
                  throw new MatchException(null, null);
            }
         }
         case RangeChoice f -> new RangeChoiceNode(toAst(f.input()), f.minInclusive(), f.maxExclusive(), toAst(f.whenInRange()), toAst(f.whenOutOfRange()));
         case IFastCacheLike f -> {
            if (f instanceof Marker wrapping && wrapping.type() == Type.BlendDensity) {
               yield toAst(f.c2me$getDelegate());
            }

            yield new CacheLikeNode(f, toAst(f.c2me$getDelegate()));
         }
         case ShiftedNoise f -> new GenericShiftedNoiseNode(
            new AddNode(new MulNode(CoordinateNode.AXIS_X, new ConstantNode(f.xzScale())), toAst(f.shiftX())),
            new AddNode(new MulNode(CoordinateNode.AXIS_Y, new ConstantNode(f.yScale())), toAst(f.shiftY())),
            new AddNode(new MulNode(CoordinateNode.AXIS_Z, new ConstantNode(f.xzScale())), toAst(f.shiftZ())),
            f.noise()
         );
         case Noise f -> new GenericShiftedNoiseNode(
            new MulNode(CoordinateNode.AXIS_X, new ConstantNode(f.xzScale())),
            new MulNode(CoordinateNode.AXIS_Y, new ConstantNode(f.yScale())),
            new MulNode(CoordinateNode.AXIS_Z, new ConstantNode(f.xzScale())),
            f.noise()
         );
         case Shift f -> new MulNode(
            new GenericShiftedNoiseNode(
               new MulNode(CoordinateNode.AXIS_X, new ConstantNode(0.25)),
               new MulNode(CoordinateNode.AXIS_Y, new ConstantNode(0.25)),
               new MulNode(CoordinateNode.AXIS_Z, new ConstantNode(0.25)),
               f.offsetNoise()
            ),
            new ConstantNode(4.0)
         );
         case ShiftA f -> new MulNode(
            new GenericShiftedNoiseNode(
               new MulNode(CoordinateNode.AXIS_X, new ConstantNode(0.25)),
               new ConstantNode(0.0),
               new MulNode(CoordinateNode.AXIS_Z, new ConstantNode(0.25)),
               f.offsetNoise()
            ),
            new ConstantNode(4.0)
         );
         case ShiftB f -> new MulNode(
            new GenericShiftedNoiseNode(
               new MulNode(CoordinateNode.AXIS_Z, new ConstantNode(0.25)),
               new MulNode(CoordinateNode.AXIS_X, new ConstantNode(0.25)),
               new ConstantNode(0.0),
               f.offsetNoise()
            ),
            new ConstantNode(4.0)
         );
         case YClampedGradient f -> new YClampedGradientNode(f.fromY(), f.toY(), f.fromValue(), f.toValue());
         case IntervalSelect f -> new IntervalSelectNode(
            toAst(f.input()), f.thresholds().toDoubleArray(), f.functions().stream().map(McToAst::toAst).toArray(AstNode[]::new)
         );
         case Spline f -> new SplineAstNode(f.spline());
         case FindTopSurface f -> new FindTopSurfaceNode(toAst(f.density()), toAst(f.upperBound()), new ConstantNode(f.lowerBound()), f.cellHeight());
         case EndIslandDensityFunction f -> new EndIslandsNode(f);
         case BlendedNoise f -> new InterpolatedNoiseSamplerNode(f);
         case BeardifierMarker f -> new BeardifierNode(f);
         default -> {
            delegateStatistics.computeIfAbsent(df.getClass(), unused -> new LongAdder()).increment();
            yield new DelegateNode(df);
         }
      };
   }
}
