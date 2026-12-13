package me.fzzyhmstrs.fzzy_config.annotations

import java.lang.annotation.ElementType
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy

@Target(allowedTargets = [AnnotationTarget.PROPERTY, AnnotationTarget.FIELD])
@Retention(RetentionPolicy.RUNTIME)
@java.lang.annotation.Target([ElementType.FIELD])
annotation class ConfigDeprecated(
   val value: String = ""
)
