package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.OptionalIdAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.OrdinalAnnotationNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.spongepowered.asm.mixin.injection.At.Shift;

public class AdjustableAtNode extends RemapperHolderAnnotationNode implements OptionalIdAnnotationNode, OrdinalAnnotationNode {
   public AdjustableAtNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableAtNode defaultNode(AdjustableAtNode.InjectionPoint point) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.AT.desc());
      AdjustableAtNode defaultNode = new AdjustableAtNode(node);
      defaultNode.setValue(point.name());
      return defaultNode;
   }

   public AdjustableAtNode withId(UnaryOperator<String> id) {
      return (AdjustableAtNode)OptionalIdAnnotationNode.super.withId(id);
   }

   public String getValue() {
      return this.<String>get("value").orElse(null);
   }

   public void setValue(String value) {
      if (value == null) {
         throw new IllegalArgumentException("Value cannot be null");
      }

      this.set("value", value);
   }

   public AdjustableAtNode withValue(UnaryOperator<String> value) {
      this.setValue(value.apply(this.getValue()));
      return this;
   }

   public String getSlice() {
      return this.<String>get("slice").orElse("");
   }

   public void setSlice(String slice) {
      this.set("slice", slice);
   }

   public AdjustableAtNode withSlice(UnaryOperator<String> slice) {
      this.setSlice(slice.apply(this.getSlice()));
      return this;
   }

   public Shift getShift() {
      return this.getEnum("shift", Shift.class).orElse(Shift.NONE);
   }

   public void setShift(Shift shift) {
      this.set("shift", new String[]{Type.getDescriptor(Shift.class), shift.name()});
   }

   public AdjustableAtNode withShift(UnaryOperator<Shift> shift) {
      this.setShift(shift.apply(this.getShift()));
      return this;
   }

   public int getBy() {
      return this.<Integer>get("by").orElse(0);
   }

   public void setBy(int by) {
      this.set("by", by);
   }

   public AdjustableAtNode withBy(UnaryOperator<Integer> by) {
      this.setBy(by.apply(this.getBy()));
      return this;
   }

   public List<String> getArgs() {
      return this.<ArrayList<String>>get("args").orElse(new ArrayList<>());
   }

   public void setArgs(List<String> args) {
      this.set("args", args);
   }

   public AdjustableAtNode withArgs(UnaryOperator<List<String>> args) {
      this.setArgs(args.apply(this.getArgs()));
      return this;
   }

   public String getTarget() {
      return this.<String>get("target").orElse("");
   }

   public void setTarget(String target) {
      this.set("target", target);
   }

   public AdjustableAtNode withTarget(UnaryOperator<String> target) {
      this.setTarget(target.apply(this.getTarget()));
      return this;
   }

   public AdjustableDescNode getDesc() {
      return this.<AnnotationNode>get("desc").map(AdjustableDescNode::new).orElse(AdjustableDescNode.defaultNode(""));
   }

   public void setDesc(AdjustableDescNode desc) {
      this.set("desc", desc);
   }

   public AdjustableAtNode withDesc(UnaryOperator<AdjustableDescNode> desc) {
      this.setDesc(desc.apply(this.getDesc()));
      return this;
   }

   public AdjustableAtNode withOrdinal(UnaryOperator<Integer> ordinal) {
      return (AdjustableAtNode)OrdinalAnnotationNode.super.withOrdinal(ordinal);
   }

   public int getOpcode() {
      return this.<Integer>get("opcode").orElse(-1);
   }

   public void setOpcode(int opcode) {
      this.set("opcode", opcode);
   }

   public AdjustableAtNode withOpcode(UnaryOperator<Integer> opcode) {
      this.setOpcode(opcode.apply(this.getOpcode()));
      return this;
   }

   public boolean getUnsafe() {
      return this.<Boolean>get("unsafe").orElse(false);
   }

   public void setUnsafe(boolean unsafe) {
      this.set("unsafe", unsafe);
   }

   public AdjustableAtNode withUnsafe(UnaryOperator<Boolean> unsafe) {
      this.setUnsafe(unsafe.apply(this.getUnsafe()));
      return this;
   }

   @Internal
   @Override
   public void applyRefmap(UnaryOperator<String> refmapApplicator) {
      this.withTarget(refmapApplicator);
      this.withArgs(args -> {
         List<String> remappedArgs = new ArrayList<>();

         for (String arg : args) {
            remappedArgs.add(refmapApplicator.apply(arg));
         }

         return remappedArgs;
      });
   }

   public enum InjectionPoint {
      HEAD,
      TAIL,
      INVOKE,
      INVOKE_ASSIGN,
      INVOKE_STRING,
      FIELD,
      NEW,
      CONSTANT,
      JUMP,
      CUSTOM;

      private String customName;

      public static AdjustableAtNode.InjectionPoint custom(String name) {
         AdjustableAtNode.InjectionPoint point = CUSTOM;
         point.customName = name;
         return point;
      }

      public AdjustableAtNode toNode() {
         return this != CUSTOM ? AdjustableAtNode.defaultNode(this) : AdjustableAtNode.defaultNode(this).withValue(v -> {
            if (this.customName == null) {
               throw new IllegalStateException("Custom InjectionPoint name not set");
            } else {
               return this.customName;
            }
         });
      }
   }
}
