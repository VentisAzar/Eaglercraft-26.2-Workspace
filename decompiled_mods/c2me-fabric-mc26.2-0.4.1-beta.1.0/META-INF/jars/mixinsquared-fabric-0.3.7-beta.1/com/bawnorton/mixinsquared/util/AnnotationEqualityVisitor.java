package com.bawnorton.mixinsquared.util;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.tree.AnnotationNode;

@Internal
public final class AnnotationEqualityVisitor extends AnnotationVisitor {
   private final AnnotationNode other;
   private boolean isEqual = true;
   private int index = 0;

   public AnnotationEqualityVisitor(AnnotationNode other) {
      super(327680);
      this.other = other;
   }

   private static boolean deepEquals(Object o1, Object o2) {
      if (o1 == o2) {
         return true;
      } else if (o1 == null || o2 == null) {
         return false;
      } else if (!o1.getClass().isArray() || !o2.getClass().isArray()) {
         return o1.equals(o2);
      } else if (o1 instanceof Object[] && o2 instanceof Object[]) {
         return Objects.deepEquals(o1, o2);
      } else if (o1 instanceof byte[] && o2 instanceof byte[]) {
         return Arrays.equals((byte[])o1, (byte[])o2);
      } else if (o1 instanceof short[] && o2 instanceof short[]) {
         return Arrays.equals((short[])o1, (short[])o2);
      } else if (o1 instanceof int[] && o2 instanceof int[]) {
         return Arrays.equals((int[])o1, (int[])o2);
      } else if (o1 instanceof long[] && o2 instanceof long[]) {
         return Arrays.equals((long[])o1, (long[])o2);
      } else if (o1 instanceof char[] && o2 instanceof char[]) {
         return Arrays.equals((char[])o1, (char[])o2);
      } else if (o1 instanceof float[] && o2 instanceof float[]) {
         return Arrays.equals((float[])o1, (float[])o2);
      } else if (o1 instanceof double[] && o2 instanceof double[]) {
         return Arrays.equals((double[])o1, (double[])o2);
      } else {
         return o1 instanceof boolean[] && o2 instanceof boolean[] ? Arrays.equals((boolean[])o1, (boolean[])o2) : false;
      }
   }

   public boolean isEqual() {
      return this.isEqual;
   }

   public void visit(AnnotationNode annotationNode) {
      if (annotationNode == null) {
         this.isEqual = false;
      } else {
         annotationNode.accept(this);
      }
   }

   public void visit(String name, Object value) {
      if (this.isEqual) {
         Object expectedValue = this.getExpectedValue(name);
         if (!deepEquals(value, expectedValue)) {
            this.isEqual = false;
         }
      }
   }

   public void visitEnum(String name, String desc, String value) {
      if (this.isEqual) {
         Object expectedValue = this.getExpectedValue(name);
         this.compareEnum(desc, value, expectedValue);
      }
   }

   public AnnotationVisitor visitAnnotation(String name, String desc) {
      if (!this.isEqual) {
         return null;
      } else {
         Object expectedValue = this.getExpectedValue(name);
         if (!(expectedValue instanceof AnnotationNode)) {
            this.isEqual = false;
            return null;
         } else {
            return new AnnotationEqualityVisitor((AnnotationNode)expectedValue);
         }
      }
   }

   public AnnotationVisitor visitArray(String name) {
      if (!this.isEqual) {
         return null;
      } else {
         Object expectedValue = this.getExpectedValue(name);
         if (!(expectedValue instanceof List)) {
            this.isEqual = false;
            return null;
         } else {
            final List<?> expectedList = (List<?>)expectedValue;
            return new AnnotationVisitor(this.api) {
               int arrayIndex = 0;

               public void visit(String name, Object value) {
                  if (AnnotationEqualityVisitor.this.isEqual) {
                     if (this.arrayIndex >= expectedList.size()) {
                        AnnotationEqualityVisitor.this.isEqual = false;
                     } else {
                        Object expectedElement = expectedList.get(this.arrayIndex++);
                        if (!AnnotationEqualityVisitor.deepEquals(value, expectedElement)) {
                           AnnotationEqualityVisitor.this.isEqual = false;
                        }
                     }
                  }
               }

               public void visitEnum(String name, String desc, String value) {
                  if (AnnotationEqualityVisitor.this.isEqual) {
                     if (this.arrayIndex >= expectedList.size()) {
                        AnnotationEqualityVisitor.this.isEqual = false;
                     } else {
                        Object expectedElement = expectedList.get(this.arrayIndex++);
                        AnnotationEqualityVisitor.this.compareEnum(desc, value, expectedElement);
                     }
                  }
               }

               public AnnotationVisitor visitAnnotation(String name, String desc) {
                  if (!AnnotationEqualityVisitor.this.isEqual) {
                     return null;
                  } else if (this.arrayIndex >= expectedList.size()) {
                     AnnotationEqualityVisitor.this.isEqual = false;
                     return null;
                  } else {
                     Object expectedElement = expectedList.get(this.arrayIndex++);
                     if (!(expectedElement instanceof AnnotationNode)) {
                        AnnotationEqualityVisitor.this.isEqual = false;
                        return null;
                     } else {
                        return new AnnotationEqualityVisitor((AnnotationNode)expectedElement);
                     }
                  }
               }

               public void visitEnd() {
                  if (this.arrayIndex != expectedList.size()) {
                     AnnotationEqualityVisitor.this.isEqual = false;
                  }
               }
            };
         }
      }
   }

   private void compareEnum(String desc, String value, Object expectedElement) {
      if (!(expectedElement instanceof String[])) {
         this.isEqual = false;
      } else {
         String[] expectedEnum = (String[])expectedElement;
         if (expectedEnum.length != 2 || !desc.equals(expectedEnum[0]) || !value.equals(expectedEnum[1])) {
            this.isEqual = false;
         }
      }
   }

   public void visitEnd() {
      if (this.index != (this.other.values == null ? 0 : this.other.values.size())) {
         this.isEqual = false;
      }
   }

   private Object getExpectedValue(String name) {
      if (this.other.values != null && this.index < this.other.values.size()) {
         Object expectedName = this.other.values.get(this.index++);
         Object expectedValue = this.other.values.get(this.index++);
         if (name != null && !name.equals(expectedName)) {
            this.isEqual = false;
            return null;
         } else {
            return expectedValue;
         }
      } else {
         this.isEqual = false;
         return null;
      }
   }
}
