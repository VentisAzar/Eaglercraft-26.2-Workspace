package com.bawnorton.mixinsquared.reflection;

import java.util.function.Consumer;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.ClassNode;

@Internal
public final class StateExtension {
   private final Object reference;
   private final FieldReference<ClassNode> classNodeField;

   private StateExtension(Object reference) {
      this.reference = reference;
      this.classNodeField = new FieldReference<>(reference.getClass(), "classNode");
   }

   public static void tryAs(Object object, Consumer<StateExtension> consumer) {
      if (object.getClass().getName().equals("org.spongepowered.asm.mixin.transformer.MixinInfo$State")) {
         consumer.accept(new StateExtension(object));
      }
   }

   public void setClassNode(ClassNode classNode) {
      this.classNodeField.set(this.reference, classNode);
   }
}
