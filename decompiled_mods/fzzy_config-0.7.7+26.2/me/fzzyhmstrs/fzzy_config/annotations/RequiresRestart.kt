package me.fzzyhmstrs.fzzy_config.annotations

import java.lang.annotation.ElementType
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy

@Deprecated(message = "Use RequiresAction instead. If your setting or config doesn't require a full restart, consider one of the other Action options.", replaceWith = @ReplaceWith(expression = "@RequiresAction(Action.RESTART)", imports = ["me.fzzyhmstrs.fzzy_config.config.Action"]))
@Target(allowedTargets = [AnnotationTarget.PROPERTY, AnnotationTarget.FIELD, AnnotationTarget.CLASS])
@Retention(RetentionPolicy.RUNTIME)
@java.lang.annotation.Target([ElementType.TYPE, ElementType.FIELD])
annotation class RequiresRestart(

)
