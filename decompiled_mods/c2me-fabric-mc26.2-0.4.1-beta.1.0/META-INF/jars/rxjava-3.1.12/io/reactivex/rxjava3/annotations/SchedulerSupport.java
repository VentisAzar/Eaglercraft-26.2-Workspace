package io.reactivex.rxjava3.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Documented
@Target({ElementType.CONSTRUCTOR, ElementType.METHOD, ElementType.TYPE})
public @interface SchedulerSupport {
   String NONE = "none";
   String CUSTOM = "custom";
   String COMPUTATION = "io.reactivex:computation";
   String IO = "io.reactivex:io";
   String NEW_THREAD = "io.reactivex:new-thread";
   String TRAMPOLINE = "io.reactivex:trampoline";
   String SINGLE = "io.reactivex:single";

   String value();
}
