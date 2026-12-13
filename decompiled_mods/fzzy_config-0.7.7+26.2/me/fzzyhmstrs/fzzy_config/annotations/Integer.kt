package me.fzzyhmstrs.fzzy_config.annotations

import java.lang.annotation.ElementType
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
import kotlinx.serialization.SerialInfo
import net.peanuuutz.tomlkt.TomlInteger.Base

@Target(allowedTargets = [AnnotationTarget.FIELD, AnnotationTarget.PROPERTY])
@Retention(RetentionPolicy.RUNTIME)
@java.lang.annotation.Target([ElementType.FIELD])
@SerialInfo
annotation class Integer(
   val base: Base = Base.Dec,
   val group: Int = 0
) {
   // $VF: Class flags could not be determined
   @JvmSynthetic
   internal class Impl : Integer {
      fun Impl(base: Base, group: Int) {
         this.base = base
         this.group = group
      }
   }
}
