package com.bawnorton.mixinsquared.adjuster.tools.type;

import java.util.Optional;
import org.objectweb.asm.Type;

public interface MutableAnnotationNode {
   <T> Optional<T> get(String var1);

   <T> void set(String var1, T var2);

   default <T extends Enum<T>> Optional<T> getEnum(String key, Class<T> enumType) {
      return this.<String[]>get(key).map(value -> {
         if (value.length < 2) {
            return null;
         } else {
            return enumType.getName().equals(Type.getType(value[0]).getClassName()) ? Enum.valueOf(enumType, value[1]) : null;
         }
      });
   }
}
