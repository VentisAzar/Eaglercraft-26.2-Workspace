package com.ishland.c2me.opts.dfc.common.ast.opto.passes;

import com.ishland.c2me.opts.dfc.common.ast.AstNode;
import com.ishland.c2me.opts.dfc.common.ast.AstTransformer;
import com.ishland.c2me.opts.dfc.common.ast.misc.ConstantNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.RangeChoiceNode;

public class BranchElimination implements AstTransformer {
   public static final BranchElimination INSTANCE = new BranchElimination();

   private BranchElimination() {
   }

   @Override
   public AstNode transform(AstNode astNode) {
      return switch (astNode) {
         case RangeChoiceNode rangeChoiceNode -> rangeChoiceNode.input instanceof ConstantNode c
            ? (
               c.getValue() >= rangeChoiceNode.minInclusive && c.getValue() < rangeChoiceNode.maxExclusive
                  ? rangeChoiceNode.whenInRange
                  : rangeChoiceNode.whenOutOfRange
            )
            : (rangeChoiceNode.whenInRange.equals(rangeChoiceNode.whenOutOfRange) ? rangeChoiceNode.whenInRange : rangeChoiceNode);
         default -> astNode;
      };
   }
}
