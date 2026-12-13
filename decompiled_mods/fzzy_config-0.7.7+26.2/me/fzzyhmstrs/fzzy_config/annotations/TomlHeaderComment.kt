package me.fzzyhmstrs.fzzy_config.annotations

import java.lang.annotation.ElementType
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
import kotlinx.serialization.SerialInfo

@Repeatable
@Target(allowedTargets = [AnnotationTarget.CLASS])
@Retention(RetentionPolicy.RUNTIME)
@java.lang.annotation.Target([ElementType.TYPE])
@SerialInfo
annotation class TomlHeaderComment(
   val text: String
) {
   // $VF: Class flags could not be determined
   @JvmSynthetic
   internal class Impl : TomlHeaderComment {
      fun Impl(text: java.lang.String) {
         this.text = text
      }
   }
}
