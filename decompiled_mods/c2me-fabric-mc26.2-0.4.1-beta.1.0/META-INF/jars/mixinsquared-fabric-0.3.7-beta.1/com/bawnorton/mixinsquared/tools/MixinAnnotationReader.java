package com.bawnorton.mixinsquared.tools;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.service.IClassBytecodeProvider;
import org.spongepowered.asm.service.MixinService;
import org.spongepowered.asm.util.Annotations;

public final class MixinAnnotationReader {
   private static final IClassBytecodeProvider bytecodeProvider = MixinService.getService().getBytecodeProvider();
   private final AnnotationNode mixinAnnotation;

   public MixinAnnotationReader(String mixinClassName) {
      try {
         ClassNode classNode = bytecodeProvider.getClassNode(mixinClassName);
         this.mixinAnnotation = Annotations.getInvisible(classNode, Mixin.class);
      } catch (ClassNotFoundException | IOException e) {
         throw new RuntimeException(e);
      }
   }

   public MixinAnnotationReader(ClassNode mixinClassNode) {
      this.mixinAnnotation = Annotations.getInvisible(mixinClassNode, Mixin.class);
   }

   public static List<Type> getValue(String mixinClassName) {
      return new MixinAnnotationReader(mixinClassName).getValue();
   }

   public static List<String> getTargets(String mixinClassName) {
      return new MixinAnnotationReader(mixinClassName).getTargets();
   }

   public static int getPriority(String mixinClassName) {
      return new MixinAnnotationReader(mixinClassName).getPriority();
   }

   public static boolean getRemap(String mixinClassName) {
      return new MixinAnnotationReader(mixinClassName).getRemap();
   }

   public static List<Type> getValue(ClassNode mixinClassNode) {
      return new MixinAnnotationReader(mixinClassNode).getValue();
   }

   public static List<String> getTargets(ClassNode mixinClassNode) {
      return new MixinAnnotationReader(mixinClassNode).getTargets();
   }

   public static int getPriority(ClassNode mixinClassNode) {
      return new MixinAnnotationReader(mixinClassNode).getPriority();
   }

   public static boolean getRemap(ClassNode mixinClassNode) {
      return new MixinAnnotationReader(mixinClassNode).getRemap();
   }

   public List<Type> getValue() {
      return (List<Type>)Annotations.getValue(this.mixinAnnotation, "value", Collections.emptyList());
   }

   public List<String> getTargets() {
      return (List<String>)Annotations.getValue(this.mixinAnnotation, "targets", Collections.emptyList());
   }

   public int getPriority() {
      return (Integer)Annotations.getValue(this.mixinAnnotation, "priority", 1000);
   }

   public boolean getRemap() {
      return (Boolean)Annotations.getValue(this.mixinAnnotation, "remap", Boolean.TRUE);
   }
}
