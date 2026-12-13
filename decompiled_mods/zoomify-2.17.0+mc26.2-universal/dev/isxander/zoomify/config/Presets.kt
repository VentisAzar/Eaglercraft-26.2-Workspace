package dev.isxander.zoomify.config

import dev.isxander.yacl3.config.v3.ConfigEntry
import dev.isxander.yacl3.config.v3.KotlinExtsKt
import dev.isxander.zoomify.utils.TransitionType
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

@SourceDebugExtension(["SMAP\nPresets.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Presets.kt\ndev/isxander/zoomify/config/Presets\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n*L\n1#1,44:1\n16144#2,2:45\n*S KotlinDebug\n*F\n+ 1 Presets.kt\ndev/isxander/zoomify/config/Presets\n*L\n17#1:45,2\n*E\n"])
public enum class Presets(displayName: Component, apply: (ZoomifySettings) -> Unit) {
   Default("zoomify.gui.preset.default", { var0: ZoomifySettings ->
      for (`element$iv` in var0.allSettings) {
         PresetsKt.access$setToDefault((ConfigEntry)`element$iv`)
      }

      Unit.INSTANCE
   }),
   Optifine("zoomify.gui.preset.optifine", { var0: ZoomifySettings ->
      Default.apply(var0)
      KotlinExtsKt.setValue(var0.zoomInTransition, TransitionType.INSTANT)
      KotlinExtsKt.setValue(var0.zoomOutTransition, TransitionType.INSTANT)
      KotlinExtsKt.setValue(var0.scrollZoom, false)
      KotlinExtsKt.setValue(var0.relativeSensitivity, 0)
      KotlinExtsKt.setValue(var0.relativeViewBobbing, false)
      KotlinExtsKt.setValue(var0.cinematicCamera, 100)
      Unit.INSTANCE
   }),
   OkZoomer("zoomify.gui.preset.ok_zoomer", { var0: ZoomifySettings ->
      Default.apply(var0)
      KotlinExtsKt.setValue(var0.zoomInTime, 0.25)
      KotlinExtsKt.setValue(var0.zoomOutTime, 0.25)
      KotlinExtsKt.setValue(var0.relativeSensitivity, 50)
      KotlinExtsKt.setValue(var0.relativeViewBobbing, false)
      KotlinExtsKt.setValue(var0.scrollZoomSmoothness, 25)
      Unit.INSTANCE
   });

   public final val displayName: Component
   public final val apply: (ZoomifySettings) -> Unit

   init {
      this.displayName = displayName
      this.apply = apply
   }

   private constructor(displayName: String, apply: (ZoomifySettings) -> Unit)  {
      val var10003: MutableComponent = Component.translatable(displayName)
      this(var10003 as Component, apply)
   }

   @JvmStatic
   fun getEntries(): EnumEntries<Presets> {
      $ENTRIES
   }
}
