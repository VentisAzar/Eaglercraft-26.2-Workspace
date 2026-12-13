package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.MethodListAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.RequiredIdAnnotationNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableDefinitionNode extends RemapperHolderAnnotationNode implements MethodListAnnotationNode, RequiredIdAnnotationNode {
   public AdjustableDefinitionNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableDefinitionNode defaultNode(String id) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.DEFINITION.desc());
      AdjustableDefinitionNode defaultNode = new AdjustableDefinitionNode(node);
      defaultNode.setId(id);
      return defaultNode;
   }

   public AdjustableDefinitionNode withId(UnaryOperator<String> id) {
      return (AdjustableDefinitionNode)RequiredIdAnnotationNode.super.withId(id);
   }

   public List<String> getField() {
      return this.<ArrayList<String>>get("field").orElse(new ArrayList<>());
   }

   public void setField(List<String> field) {
      this.set("field", field);
   }

   public AdjustableDefinitionNode withField(UnaryOperator<List<String>> field) {
      this.setField(field.apply(this.getField()));
      return this;
   }

   public List<Class<?>> getType() {
      return this.<ArrayList<Class<?>>>get("type").orElse(new ArrayList<>());
   }

   public void setType(List<Class<?>> type) {
      this.set("type", type);
   }

   public AdjustableDefinitionNode withType(UnaryOperator<List<Class<?>>> type) {
      this.setType(type.apply(this.getType()));
      return this;
   }

   public List<AdjustableLocalNode> getLocal() {
      return this.<List>get("local")
         .map(nodes -> AdjustableAnnotationNode.fromList((List<AnnotationNode>)nodes, AdjustableLocalNode::new))
         .orElse(new ArrayList<>());
   }

   public void setLocal(List<AdjustableLocalNode> locals) {
      this.set("local", locals);
   }

   public AdjustableDefinitionNode withLocal(UnaryOperator<List<AdjustableLocalNode>> locals) {
      this.setLocal(locals.apply(this.getLocal()));
      return this;
   }
}
