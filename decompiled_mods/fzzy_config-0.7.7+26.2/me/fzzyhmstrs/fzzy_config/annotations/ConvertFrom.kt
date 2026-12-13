package me.fzzyhmstrs.fzzy_config.annotations

import java.lang.annotation.ElementType
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy

@Target(allowedTargets = [AnnotationTarget.CLASS])
@Retention(RetentionPolicy.RUNTIME)
@java.lang.annotation.Target([ElementType.TYPE])
annotation class ConvertFrom(
   val fileName: String,
   val folder: String = "",
   val subfolder: String = ""
)
