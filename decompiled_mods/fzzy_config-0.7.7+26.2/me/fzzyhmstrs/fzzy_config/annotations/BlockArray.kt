package me.fzzyhmstrs.fzzy_config.annotations

import java.lang.annotation.ElementType
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
import kotlinx.serialization.SerialInfo

@Target(allowedTargets = [AnnotationTarget.FIELD, AnnotationTarget.PROPERTY])
@Retention(RetentionPolicy.RUNTIME)
@java.lang.annotation.Target([ElementType.FIELD])
@SerialInfo
annotation class BlockArray(
   val itemsPerLine: Int = 1
) {
   // $VF: Class flags could not be determined
   @JvmSynthetic
   internal class Impl : BlockArray {
      fun Impl(itemsPerLine: Int) {
         this.itemsPerLine = itemsPerLine
      }
   }
}
