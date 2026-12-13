package com.ishland.c2me.opts.dfc.common.gen.dot.emitters;

import com.ishland.c2me.opts.dfc.common.ast.AstNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.AbsNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.AbstractUnaryNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.CubeNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.NegMulNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.SquareNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.SqueezeNode;
import com.ishland.c2me.opts.dfc.common.gen.CodeGenRegistry;
import com.ishland.c2me.opts.dfc.common.gen.dot.DotEmitter;
import com.ishland.c2me.opts.dfc.common.gen.dot.DotGen;
import java.util.Objects;
import java.util.function.Function;

public class UnaryNodeDotEmitters {
   public static void register(CodeGenRegistry<DotEmitter<? extends AstNode>> registry) {
      registry.registerExactMatch(AbsNode.class, new UnaryNodeDotEmitters.UnaryNodeEmitter<>(node -> "abs"));
      registry.registerExactMatch(CubeNode.class, new UnaryNodeDotEmitters.UnaryNodeEmitter<>(node -> "cube"));
      registry.registerExactMatch(NegMulNode.class, new UnaryNodeDotEmitters.UnaryNodeEmitter<>(node -> "NegMul" + node.negMul));
      registry.registerExactMatch(SquareNode.class, new UnaryNodeDotEmitters.UnaryNodeEmitter<>(node -> "square"));
      registry.registerExactMatch(SqueezeNode.class, new UnaryNodeDotEmitters.UnaryNodeEmitter<>(node -> "squeeze"));
   }

   public static class UnaryNodeEmitter<T extends AbstractUnaryNode> implements DotEmitter<T> {
      private final Function<T, String> description;

      public UnaryNodeEmitter(Function<T, String> description) {
         this.description = Objects.requireNonNull(description);
      }

      public int doDotGen(T node, DotGen.Context context, DotGen.Context.Builder builder) {
         return builder.circleShape().label(this.description.apply(node)).edge(context.generate(node.operand)).label("operand").finish().build();
      }
   }
}
