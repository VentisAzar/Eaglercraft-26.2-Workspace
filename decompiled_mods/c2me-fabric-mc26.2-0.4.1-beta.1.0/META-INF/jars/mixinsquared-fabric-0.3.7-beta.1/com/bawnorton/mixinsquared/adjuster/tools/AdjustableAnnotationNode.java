package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.MutableAnnotationNode;
import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.util.Annotations;
import org.spongepowered.asm.util.asm.ASM;

public abstract class AdjustableAnnotationNode extends AnnotationNode implements MutableAnnotationNode {
   protected AdjustableAnnotationNode(AnnotationNode node) {
      super(ASM.API_VERSION, node.desc);
      node.accept(this);
   }

   public static AdjustableAnnotationNode fromNode(AnnotationNode annotationNode) {
      return AdjustableAnnotationNode.KnownAnnotations.fromNode(annotationNode);
   }

   public static <T extends AdjustableAnnotationNode> List<T> fromList(
      List<AnnotationNode> nodes, AdjustableAnnotationNode.AdjustableAnnotationNodeFactory<T> factory
   ) {
      List<T> list = new ArrayList<>(nodes.size());

      for (AnnotationNode node : nodes) {
         list.add(factory.create(node));
      }

      return list;
   }

   public boolean is(Class<? extends Annotation> annotation) {
      return this.desc.equals(Type.getDescriptor(annotation));
   }

   public <T extends AdjustableAnnotationNode> T as(Class<T> type) {
      if (type.isInstance(this)) {
         return type.cast(this);
      } else {
         throw new ClassCastException(String.format("Cannot cast %s to %s", this.getClass().getSimpleName(), type.getSimpleName()));
      }
   }

   @Override
   public <T> Optional<T> get(String key) {
      return Optional.ofNullable((T)Annotations.getValue(this, key));
   }

   @Override
   public <T> void set(String key, T value) {
      Annotations.setValue(this, key, value);
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder();
      sb.append('@').append(this.desc);
      sb.append('(');
      if (this.values == null) {
         sb.append(')');
         return sb.toString();
      }

      Map<String, Object> valueMap = new HashMap<>();

      for (int i = 0; i < this.values.size(); i += 2) {
         String key = (String)this.values.get(i);
         Object value = this.values.get(i + 1);
         if (value instanceof String) {
            valueMap.put(key, '"' + value.toString() + '"');
         } else if (value instanceof Type) {
            valueMap.put(key, ((Type)value).getClassName() + ".class");
         } else if (value instanceof AnnotationNode) {
            valueMap.put(key, fromNode((AnnotationNode)value).toString());
         } else if (value instanceof Iterable) {
            valueMap.put(key, this.iterableToString((Iterable<?>)value));
         } else if (value instanceof Object[]) {
            valueMap.put(key, this.iterableToString(Arrays.asList((Object[])value)));
         } else {
            valueMap.put(key, value);
         }
      }

      for (Entry<String, Object> entry : valueMap.entrySet()) {
         sb.append(entry.getKey()).append('=').append(entry.getValue());
         sb.append(", ");
      }

      if (!valueMap.isEmpty()) {
         sb.delete(sb.length() - 2, sb.length());
      }

      sb.append(')');
      return sb.toString();
   }

   private StringBuilder iterableToString(Iterable<?> iterable) {
      StringBuilder iterableBuilder = new StringBuilder();
      iterableBuilder.append('{');

      for (Object element : iterable) {
         if (element instanceof String) {
            iterableBuilder.append('"').append(element).append('"');
         } else if (element instanceof Type) {
            iterableBuilder.append(((Type)element).getClassName()).append(".class");
         } else if (element instanceof AnnotationNode) {
            iterableBuilder.append(fromNode((AnnotationNode)element).toString());
         } else if (element instanceof Iterable) {
            iterableBuilder.append(this.iterableToString((Iterable<?>)element));
         } else if (element instanceof Object[]) {
            iterableBuilder.append(this.iterableToString(Arrays.asList((Object[])element)));
         } else {
            iterableBuilder.append(element);
         }
      }

      iterableBuilder.append('}');
      return iterableBuilder;
   }

   public AdjustableAnnotationNode copy() {
      AnnotationNode copy = new AnnotationNode(ASM.API_VERSION, this.desc);
      this.accept(copy);
      return fromNode(copy);
   }

   public interface AdjustableAnnotationNodeFactory<T extends AdjustableAnnotationNode> {
      T create(AnnotationNode var1);
   }

   protected enum KnownAnnotations {
      AT(AdjustableAtNode::new, At.class),
      CONSTANT(AdjustableConstantNode::new, Constant.class),
      DESC(AdjustableDescNode::new, Desc.class),
      NEXT(AdjustableNextNode::new, "Lorg/spongepowered/asm/mixin/injection/Next"),
      SLICE(AdjustableSliceNode::new, Slice.class),
      INJECT(AdjustableInjectNode::new, Inject.class),
      MODIFY_ARG(AdjustableModifyArgNode::new, ModifyArg.class),
      MODIFY_ARGS(AdjustableModifyArgsNode::new, ModifyArgs.class),
      MODIFY_CONSTANT(AdjustableModifyConstantNode::new, ModifyConstant.class),
      MODIFY_EXPRESSION_VALUE(AdjustableModifyExpressionValueNode::new, "Lcom/llamalad7/mixinextras/injector/ModifyExpressionValue;"),
      MODIFY_RECIEVER(AdjustableModifyReceiverNode::new, "Lcom/llamalad7/mixinextras/injector/ModifyReceiver;"),
      MODIFY_RETURN_VALUE(AdjustableModifyReturnValueNode::new, "Lcom/llamalad7/mixinextras/injector/ModifyReturnValue;"),
      MODIFY_VARIABLE(AdjustableModifyVariableNode::new, ModifyVariable.class),
      OVERWRITE(AdjustableOverwriteNode::new, Overwrite.class),
      REDIRECT(AdjustableRedirectNode::new, Redirect.class),
      WRAP_METHOD(AdjustableWrapMethodNode::new, "com/llamalad7/mixinextras/injector/wrapmethod/WrapMethod;"),
      WRAP_OPERATION(AdjustableWrapOperationNode::new, "Lcom/llamalad7/mixinextras/injector/wrapoperation/WrapOperation;"),
      WRAP_WITH_CONDITION(AdjustableWrapWithConditionNode::new, "Lcom/llamalad7/mixinextras/injector/v2/WrapWithCondition;"),
      INVOKER(AdjustableInvokerNode::new, Invoker.class),
      ACCESSOR(AdjustableAccessorNode::new, Accessor.class),
      EXPRESSION(AdjustableExpressionNode::new, "Lcom/llamalad7/mixinextras/expression/Expression;"),
      DEFINITION(AdjustableDefinitionNode::new, "Lcom/llamalad7/mixinextras/expression/Definition;"),
      EXPRESSIONS(AdjustableExpressionsNode::new, "Lcom/llamalad7/mixinextras/expression/Expressions;"),
      DEFINITIONS(AdjustableDefinitionsNode::new, "Lcom/llamalad7/mixinextras/expression/Definitions;"),
      LOCAL(AdjustableLocalNode::new, "Lcom/llamalad7/mixinextras/sugar/Local;");

      private final AdjustableAnnotationNode.AdjustableAnnotationNodeFactory<?> factory;
      private final String annotationClassDesc;

      KnownAnnotations(AdjustableAnnotationNode.AdjustableAnnotationNodeFactory<?> factory, Class<? extends Annotation> annotationClass) {
         this(factory, Type.getDescriptor(annotationClass));
      }

      KnownAnnotations(AdjustableAnnotationNode.AdjustableAnnotationNodeFactory<?> factory, String annotationClassDesc) {
         this.factory = factory;
         this.annotationClassDesc = annotationClassDesc;
      }

      public static AdjustableAnnotationNode fromNode(AnnotationNode node) {
         for (AdjustableAnnotationNode.KnownAnnotations annotation : values()) {
            if (node.desc.equals(annotation.annotationClassDesc)) {
               return annotation.create(node);
            }
         }

         return new AdjustableAnnotationNode(node) {};
      }

      public AdjustableAnnotationNode create(AnnotationNode node) {
         return this.factory.create(node);
      }

      public String desc() {
         return this.annotationClassDesc;
      }
   }
}
