package com.ishland.c2me.opts.dfc.common.ast.opto.passes;

import com.ishland.c2me.opts.dfc.common.ast.AstNode;
import com.ishland.c2me.opts.dfc.common.ast.AstTransformer;
import com.ishland.c2me.opts.dfc.common.ast.binary.AddNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MaxNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MaxShortNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MinNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MinShortNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MulNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.CacheLikeNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.ConstantNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.AbsNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.CubeNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.NegMulNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.SquareNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.SqueezeNode;
import com.ishland.c2me.opts.dfc.common.util.ZeroUtils;
import net.minecraft.util.Mth;

public class FoldConstants implements AstTransformer {
   public static final FoldConstants INSTANCE = new FoldConstants();

   private FoldConstants() {
   }

   @Override
   public AstNode transform(AstNode astNode) {
      return switch (astNode) {
         case null -> throw new NullPointerException();
         case AddNode addNode -> {
            if (addNode.left instanceof ConstantNode c1 && addNode.right instanceof ConstantNode c2) {
               yield new ConstantNode(c1.getValue() + c2.getValue());
            } else {
               if (addNode.left instanceof ConstantNode c && c.getValue() == 0.0 && !ZeroUtils.isPositiveZero(c.getValue())) {
                  yield addNode.right;
               }

               yield addNode;
            }
         }
         case MulNode mulNode -> {
            if (mulNode.left instanceof ConstantNode c1 && mulNode.right instanceof ConstantNode c2) {
               yield new ConstantNode(c1.getValue() * c2.getValue());
            } else if (mulNode.left instanceof ConstantNode c && c.getValue() == 0.0) {
               yield new ConstantNode(0.0);
            } else {
               if (mulNode.left instanceof ConstantNode c && c.getValue() == 1.0) {
                  yield mulNode.right;
               }

               yield mulNode;
            }
         }
         case MaxNode maxNode -> {
            if (maxNode.left instanceof ConstantNode c1 && maxNode.right instanceof ConstantNode c2) {
               yield new ConstantNode(Math.max(c1.getValue(), c2.getValue()));
            }

            yield maxNode;
         }
         case MaxShortNode maxShortNode -> {
            if (maxShortNode.left instanceof ConstantNode c1 && c1.getValue() >= maxShortNode.rightMax) {
               yield c1;
            }

            yield !(maxShortNode.left instanceof ConstantNode) && !(maxShortNode.right instanceof ConstantNode)
               ? maxShortNode
               : new MaxNode(maxShortNode.left, maxShortNode.right);
         }
         case MinNode minNode -> {
            if (minNode.left instanceof ConstantNode c1 && minNode.right instanceof ConstantNode c2) {
               yield new ConstantNode(Math.min(c1.getValue(), c2.getValue()));
            }

            yield minNode;
         }
         case MinShortNode minShortNode -> {
            if (minShortNode.left instanceof ConstantNode c1 && c1.getValue() <= minShortNode.rightMin) {
               yield c1;
            }

            yield !(minShortNode.left instanceof ConstantNode) && !(minShortNode.right instanceof ConstantNode)
               ? minShortNode
               : new MinNode(minShortNode.left, minShortNode.right);
         }
         case AbsNode absNode -> absNode.operand instanceof ConstantNode c ? new ConstantNode(Math.abs(c.getValue())) : absNode;
         case CubeNode cubeNode -> cubeNode.operand instanceof ConstantNode c ? new ConstantNode(c.getValue() * c.getValue() * c.getValue()) : cubeNode;
         case NegMulNode negMulNode -> negMulNode.operand instanceof ConstantNode c
            ? new ConstantNode(c.getValue() > 0.0 ? c.getValue() : c.getValue() * negMulNode.negMul)
            : negMulNode;
         case SquareNode squareNode -> squareNode.operand instanceof ConstantNode c ? new ConstantNode(c.getValue() * c.getValue()) : squareNode;
         case SqueezeNode squeezeNode -> {
            if (squeezeNode.operand instanceof ConstantNode c) {
               double v = Mth.clamp(c.getValue(), -1.0, 1.0);
               yield new ConstantNode(v / 2.0 - v * v * v / 24.0);
            } else {
               yield squeezeNode;
            }
         }
         case CacheLikeNode cacheLikeNode -> {
            if (cacheLikeNode.getCacheLike().c2me$isActualCache() && cacheLikeNode.getDelegate() instanceof ConstantNode c) {
               yield c;
            }

            yield cacheLikeNode;
         }
         default -> astNode;
      };
   }
}
