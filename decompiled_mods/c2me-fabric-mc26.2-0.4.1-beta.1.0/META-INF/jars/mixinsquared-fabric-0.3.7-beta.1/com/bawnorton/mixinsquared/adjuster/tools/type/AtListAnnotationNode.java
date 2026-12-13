package com.bawnorton.mixinsquared.adjuster.tools.type;

import com.bawnorton.mixinsquared.adjuster.tools.AdjustableAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.AdjustableAtNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.AnnotationNode;

public interface AtListAnnotationNode extends RemappableAnnotationNode {
   default List<AdjustableAtNode> getAt() {
      return this.<List>get("at").map(nodes -> {
         List<AdjustableAtNode> atNodes = AdjustableAnnotationNode.fromList((List<AnnotationNode>)nodes, AdjustableAtNode::new);
         atNodes.forEach(at -> at.setRemapper(this.getRemapper()));
         return atNodes;
      }).orElse(new ArrayList<>());
   }

   default void setAt(List<AdjustableAtNode> at) {
      this.set("at", at);
   }

   default AtListAnnotationNode withAt(UnaryOperator<List<AdjustableAtNode>> at) {
      this.setAt(at.apply(this.getAt()));
      return this;
   }

   @Internal
   @Override
   default void applyRefmap(UnaryOperator<String> refmapApplicator) {
      this.withAt(ats -> {
         for (AdjustableAtNode at : ats) {
            at.applyRefmap(refmapApplicator);
         }

         return ats;
      });
   }
}
