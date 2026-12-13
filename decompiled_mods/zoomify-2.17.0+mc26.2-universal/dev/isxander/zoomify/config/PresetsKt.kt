package dev.isxander.zoomify.config

import dev.isxander.yacl3.config.v3.ConfigEntry
import dev.isxander.yacl3.config.v3.KotlinExtsKt

private fun <T> ConfigEntry<T>.setToDefault() {
   `$this$setToDefault`.set(KotlinExtsKt.getDefault(`$this$setToDefault`))
}
