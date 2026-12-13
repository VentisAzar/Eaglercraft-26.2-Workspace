package com.bawnorton.mixinsquared.adjuster.tools.type;

import com.bawnorton.mixinsquared.adjuster.tools.AdjustableAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.AdjustableSliceNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.AnnotationNode;

public interface SliceListAnnotationNode extends RemappableAnnotationNode {
   default List<AdjustableSliceNode> getSlice() {
      return this.<List>get("slice").map(nodes -> {
         List<AdjustableSliceNode> sliceNodes = AdjustableAnnotationNode.fromList((List<AnnotationNode>)nodes, AdjustableSliceNode::new);
         sliceNodes.forEach(slice -> slice.withFrom(from -> {
            from.setRemapper(this.getRemapper());
            return from;
         }).withTo(to -> {
            to.setRemapper(this.getRemapper());
            return to;
         }));
         return sliceNodes;
      }).orElse(new ArrayList<>());
   }

   default void setSlice(List<AdjustableSliceNode> slice) {
      this.set("slice", slice);
   }

   default SliceListAnnotationNode withSlice(UnaryOperator<List<AdjustableSliceNode>> slice) {
      this.setSlice(slice.apply(this.getSlice()));
      return this;
   }

   @Internal
   @Override
   default void applyRefmap(UnaryOperator<String> refmapApplicator) {
      this.withSlice(slices -> {
         for (AdjustableSliceNode slice : slices) {
            slice.withFrom(from -> {
               from.applyRefmap(refmapApplicator);
               return from;
            }).withTo(to -> {
               to.applyRefmap(refmapApplicator);
               return to;
            });
         }

         return slices;
      });
   }
}
