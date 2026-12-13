package com.bawnorton.mixinsquared;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface TargetHandler {
   String name();

   String mixin();

   String prefix() default "";

   boolean print() default false;
}
