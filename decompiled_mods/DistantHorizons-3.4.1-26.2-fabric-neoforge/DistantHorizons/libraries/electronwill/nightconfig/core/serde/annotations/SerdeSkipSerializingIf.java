package DistantHorizons.libraries.electronwill.nightconfig.core.serde.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface SerdeSkipSerializingIf {
   SerdeSkipSerializingIf.SkipSerIf[] value();

   Class<?> customClass() default Object.class;

   String customCheck() default "";

   enum SkipSerIf {
      IS_NULL,
      IS_EMPTY,
      CUSTOM;
   }
}
