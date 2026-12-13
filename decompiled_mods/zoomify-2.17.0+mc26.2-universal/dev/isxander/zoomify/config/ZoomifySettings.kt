package dev.isxander.zoomify.config

import dev.isxander.yacl3.config.v3.ConfigEntry
import dev.isxander.yacl3.config.v3.JsonFileCodecConfig
import dev.isxander.yacl3.config.v3.KotlinExtsKt
import dev.isxander.zoomify.platform.ZoomifyPlatform
import dev.isxander.zoomify.utils.TransitionType

public open class ZoomifySettings : JsonFileCodecConfig(ZoomifyPlatform.Companion.instance.configDir.resolve("zoomify.json")) {
   public final val initialZoom: ConfigEntry<Int>
      public final get() {
         return this.initialZoom$delegate.getValue(this, $$delegatedProperties[0]) as ConfigEntry<Integer>
      }


   public final val zoomInTime: ConfigEntry<Double>
      public final get() {
         return this.zoomInTime$delegate.getValue(this, $$delegatedProperties[1]) as ConfigEntry<java.lang.Double>
      }


   public final val zoomOutTime: ConfigEntry<Double>
      public final get() {
         return this.zoomOutTime$delegate.getValue(this, $$delegatedProperties[2]) as ConfigEntry<java.lang.Double>
      }


   public final val zoomInTransition: ConfigEntry<TransitionType>
      public final get() {
         return this.zoomInTransition$delegate.getValue(this, $$delegatedProperties[3]) as ConfigEntry<TransitionType>
      }


   public final val zoomOutTransition: ConfigEntry<TransitionType>
      public final get() {
         return this.zoomOutTransition$delegate.getValue(this, $$delegatedProperties[4]) as ConfigEntry<TransitionType>
      }


   public final val affectHandFov: ConfigEntry<Boolean>
      public final get() {
         return this.affectHandFov$delegate.getValue(this, $$delegatedProperties[5]) as ConfigEntry<java.lang.Boolean>
      }


   public final val retainZoomSteps: ConfigEntry<Boolean>
      public final get() {
         return this.retainZoomSteps$delegate.getValue(this, $$delegatedProperties[6]) as ConfigEntry<java.lang.Boolean>
      }


   public final val scrollZoom: ConfigEntry<Boolean>
      public final get() {
         return this.scrollZoom$delegate.getValue(this, $$delegatedProperties[7]) as ConfigEntry<java.lang.Boolean>
      }


   public final val scrollStepCount: ConfigEntry<Int>
      public final get() {
         return this.scrollStepCount$delegate.getValue(this, $$delegatedProperties[8]) as ConfigEntry<Integer>
      }


   public final val zoomPerStep: ConfigEntry<Int>
      public final get() {
         return this.zoomPerStep$delegate.getValue(this, $$delegatedProperties[9]) as ConfigEntry<Integer>
      }


   public final val scrollZoomSmoothness: ConfigEntry<Int>
      public final get() {
         return this.scrollZoomSmoothness$delegate.getValue(this, $$delegatedProperties[10]) as ConfigEntry<Integer>
      }


   public final val zoomKeyBehaviour: ConfigEntry<ZoomKeyBehaviour>
      public final get() {
         return this.zoomKeyBehaviour$delegate.getValue(this, $$delegatedProperties[11]) as ConfigEntry<ZoomKeyBehaviour>
      }


   public final var keybindScrolling: Boolean
      internal set

   public final val _keybindScrolling: ConfigEntry<Boolean>
      public final get() {
         return this._keybindScrolling$delegate.getValue(this, $$delegatedProperties[12]) as ConfigEntry<java.lang.Boolean>
      }


   public final val relativeSensitivity: ConfigEntry<Int>
      public final get() {
         return this.relativeSensitivity$delegate.getValue(this, $$delegatedProperties[13]) as ConfigEntry<Integer>
      }


   public final val relativeViewBobbing: ConfigEntry<Boolean>
      public final get() {
         return this.relativeViewBobbing$delegate.getValue(this, $$delegatedProperties[14]) as ConfigEntry<java.lang.Boolean>
      }


   public final val cinematicCamera: ConfigEntry<Int>
      public final get() {
         return this.cinematicCamera$delegate.getValue(this, $$delegatedProperties[15]) as ConfigEntry<Integer>
      }


   public final val spyglassBehaviour: ConfigEntry<SpyglassBehaviour>
      public final get() {
         return this.spyglassBehaviour$delegate.getValue(this, $$delegatedProperties[16]) as ConfigEntry<SpyglassBehaviour>
      }


   public final val spyglassOverlayVisibility: ConfigEntry<OverlayVisibility>
      public final get() {
         return this.spyglassOverlayVisibility$delegate.getValue(this, $$delegatedProperties[17]) as ConfigEntry<OverlayVisibility>
      }


   public final val spyglassSoundBehaviour: ConfigEntry<SoundBehaviour>
      public final get() {
         return this.spyglassSoundBehaviour$delegate.getValue(this, $$delegatedProperties[18]) as ConfigEntry<SoundBehaviour>
      }


   public final val secondaryZoomAmount: ConfigEntry<Int>
      public final get() {
         return this.secondaryZoomAmount$delegate.getValue(this, $$delegatedProperties[19]) as ConfigEntry<Integer>
      }


   public final val secondaryZoomInTime: ConfigEntry<Double>
      public final get() {
         return this.secondaryZoomInTime$delegate.getValue(this, $$delegatedProperties[20]) as ConfigEntry<java.lang.Double>
      }


   public final val secondaryZoomOutTime: ConfigEntry<Double>
      public final get() {
         return this.secondaryZoomOutTime$delegate.getValue(this, $$delegatedProperties[21]) as ConfigEntry<java.lang.Double>
      }


   public final val secondaryHideHUDOnZoom: ConfigEntry<Boolean>
      public final get() {
         return this.secondaryHideHUDOnZoom$delegate.getValue(this, $$delegatedProperties[22]) as ConfigEntry<java.lang.Boolean>
      }


   public final var firstLaunch: Boolean
      internal set

   public final val _firstLaunch: ConfigEntry<Boolean>
      public final get() {
         return this._firstLaunch$delegate.getValue(this, $$delegatedProperties[23]) as ConfigEntry<java.lang.Boolean>
      }


   public final val allSettings: Array<out ConfigEntry<out Any>>

   public constructor(settings: ZoomifySettings) : this() {
      KotlinExtsKt.setValue(this.initialZoom, KotlinExtsKt.getValue(settings.initialZoom))
      KotlinExtsKt.setValue(this.zoomInTime, KotlinExtsKt.getValue(settings.zoomInTime))
      KotlinExtsKt.setValue(this.zoomOutTime, KotlinExtsKt.getValue(settings.zoomOutTime))
      KotlinExtsKt.setValue(this.zoomInTransition, KotlinExtsKt.getValue(settings.zoomInTransition))
      KotlinExtsKt.setValue(this.zoomOutTransition, KotlinExtsKt.getValue(settings.zoomOutTransition))
      KotlinExtsKt.setValue(this.affectHandFov, KotlinExtsKt.getValue(settings.affectHandFov))
      KotlinExtsKt.setValue(this.retainZoomSteps, KotlinExtsKt.getValue(settings.retainZoomSteps))
      KotlinExtsKt.setValue(this.scrollZoom, KotlinExtsKt.getValue(settings.scrollZoom))
      KotlinExtsKt.setValue(this.scrollStepCount, KotlinExtsKt.getValue(settings.scrollStepCount))
      KotlinExtsKt.setValue(this.zoomPerStep, KotlinExtsKt.getValue(settings.zoomPerStep))
      KotlinExtsKt.setValue(this.scrollZoomSmoothness, KotlinExtsKt.getValue(settings.scrollZoomSmoothness))
      KotlinExtsKt.setValue(this.zoomKeyBehaviour, KotlinExtsKt.getValue(settings.zoomKeyBehaviour))
      this.keybindScrolling = settings.keybindScrolling
      KotlinExtsKt.setValue(this._keybindScrolling, KotlinExtsKt.getValue(settings._keybindScrolling))
      KotlinExtsKt.setValue(this.relativeSensitivity, KotlinExtsKt.getValue(settings.relativeSensitivity))
      KotlinExtsKt.setValue(this.relativeViewBobbing, KotlinExtsKt.getValue(settings.relativeViewBobbing))
      KotlinExtsKt.setValue(this.cinematicCamera, KotlinExtsKt.getValue(settings.cinematicCamera))
      KotlinExtsKt.setValue(this.spyglassBehaviour, KotlinExtsKt.getValue(settings.spyglassBehaviour))
      KotlinExtsKt.setValue(this.spyglassOverlayVisibility, KotlinExtsKt.getValue(settings.spyglassOverlayVisibility))
      KotlinExtsKt.setValue(this.spyglassSoundBehaviour, KotlinExtsKt.getValue(settings.spyglassSoundBehaviour))
      KotlinExtsKt.setValue(this.secondaryZoomAmount, KotlinExtsKt.getValue(settings.secondaryZoomAmount))
      KotlinExtsKt.setValue(this.secondaryZoomInTime, KotlinExtsKt.getValue(settings.secondaryZoomInTime))
      KotlinExtsKt.setValue(this.secondaryZoomOutTime, KotlinExtsKt.getValue(settings.secondaryZoomOutTime))
      KotlinExtsKt.setValue(this.secondaryHideHUDOnZoom, KotlinExtsKt.getValue(settings.secondaryHideHUDOnZoom))
      this.firstLaunch = settings.firstLaunch
      KotlinExtsKt.setValue(this._firstLaunch, KotlinExtsKt.getValue(settings._firstLaunch))
   }

   @JvmStatic
   fun {
      if (!Companion.loadFromFile()) {
         Companion.saveToFile()
      }

      if (KotlinExtsKt.getValue(Companion.get_firstLaunch()) as java.lang.Boolean) {
         Companion.setFirstLaunch(true)
         KotlinExtsKt.setValue(Companion.get_firstLaunch(), false)
         Companion.saveToFile()
      }

      KotlinExtsKt.setValue(Companion.get_keybindScrolling(), Companion.getKeybindScrolling())
   }

   public companion object : ZoomifySettings
}
