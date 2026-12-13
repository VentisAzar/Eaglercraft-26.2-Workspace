package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.RemappableAnnotationNode;
import java.util.function.Consumer;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.AnnotationNode;

abstract class RemapperHolderAnnotationNode extends AdjustableAnnotationNode implements RemappableAnnotationNode {
   private Consumer<RemappableAnnotationNode> remapper;

   protected RemapperHolderAnnotationNode(AnnotationNode node) {
      super(node);
   }

   @Internal
   @Override
   public Consumer<RemappableAnnotationNode> getRemapper() {
      return this.remapper;
   }

   @Internal
   @Override
   public void setRemapper(Consumer<RemappableAnnotationNode> remapper) {
      this.remapper = remapper;
   }
}
