package com.bawnorton.mixinsquared.adjuster.tools;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableDefinitionsNode extends AdjustableAnnotationNode {
   public AdjustableDefinitionsNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableDefinitionsNode defaultNode(List<AdjustableDefinitionNode> value) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.DEFINITIONS.desc());
      AdjustableDefinitionsNode defaultNode = new AdjustableDefinitionsNode(node);
      defaultNode.setValue(value);
      return defaultNode;
   }

   public List<AdjustableDefinitionNode> getValue() {
      return this.<List>get("value")
         .map(nodes -> AdjustableAnnotationNode.fromList((List<AnnotationNode>)nodes, AdjustableDefinitionNode::new))
         .orElse(new ArrayList<>());
   }

   public void setValue(List<AdjustableDefinitionNode> value) {
      if (value == null) {
         throw new IllegalArgumentException("value cannot be null");
      }

      this.set("value", value);
   }

   public AdjustableDefinitionsNode withValue(UnaryOperator<List<AdjustableDefinitionNode>> value) {
      this.setValue(value.apply(this.getValue()));
      return this;
   }
}
