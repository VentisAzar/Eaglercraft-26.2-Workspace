package com.electronwill.nightconfig.core.conversion;

import com.electronwill.nightconfig.core.EnumGetMethod;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface SpecEnum {
   EnumGetMethod method();
}
