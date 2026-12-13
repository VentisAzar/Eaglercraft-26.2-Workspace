package me.fzzyhmstrs.fzzy_config.util

import net.minecraft.network.chat.MutableComponent

public interface EnumTranslatable : Translatable {
   public open fun prefix(): String {
      val var10000: java.lang.String = this.getClass().getSimpleName()
      return var10000
   }

   public override fun translationKey(): String {
      val var10000: java.lang.String = this.prefix()
      return "$var10000.${(this as java.lang.Enum).name()}"
   }

   public override fun descriptionKey(): String {
      val var10000: java.lang.String = this.prefix()
      return "$var10000.${(this as java.lang.Enum).name()}.desc"
   }

   public override fun prefixKey(): String {
      val var10000: java.lang.String = this.prefix()
      return "$var10000.${(this as java.lang.Enum).name()}.prefix"
   }

   public override fun translation(fallback: String?): MutableComponent {
      val var10000: FcText = FcText.INSTANCE
      val var10001: java.lang.String = this.translationKey()
      var var10002: java.lang.String = fallback
      if (fallback == null) {
         var10002 = (this as java.lang.Enum).name()
      }

      return var10000.translatableWithFallback(var10001, var10002)
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun prefix(`$this`: EnumTranslatable): java.lang.String {
         `$this`.prefix()
      }

      @Deprecated
      @JvmStatic
      fun translationKey(`$this`: EnumTranslatable): java.lang.String {
         `$this`.translationKey()
      }

      @Deprecated
      @JvmStatic
      fun descriptionKey(`$this`: EnumTranslatable): java.lang.String {
         `$this`.descriptionKey()
      }

      @Deprecated
      @JvmStatic
      fun prefixKey(`$this`: EnumTranslatable): java.lang.String {
         `$this`.prefixKey()
      }

      @Deprecated
      @JvmStatic
      fun translation(`$this`: EnumTranslatable, fallback: java.lang.String?): MutableComponent {
         `$this`.translation(fallback)
      }

      @Deprecated
      @JvmStatic
      fun description(`$this`: EnumTranslatable, fallback: java.lang.String?): MutableComponent {
         `$this`.description(fallback)
      }

      @Deprecated
      @JvmStatic
      fun prefix(`$this`: EnumTranslatable, fallback: java.lang.String?): MutableComponent {
         `$this`.prefix(fallback)
      }

      @Deprecated
      @JvmStatic
      fun translationOrNull(`$this`: EnumTranslatable, fallback: java.lang.String?): MutableComponent {
         `$this`.translationOrNull(fallback)
      }

      @Deprecated
      @JvmStatic
      fun descriptionOrNull(`$this`: EnumTranslatable, fallback: java.lang.String?): MutableComponent {
         `$this`.descriptionOrNull(fallback)
      }

      @Deprecated
      @JvmStatic
      fun prefixOrNull(`$this`: EnumTranslatable, fallback: java.lang.String?): MutableComponent {
         `$this`.prefixOrNull(fallback)
      }

      @Deprecated
      @JvmStatic
      fun hasTranslation(`$this`: EnumTranslatable): Boolean {
         `$this`.hasTranslation()
      }

      @Deprecated
      @JvmStatic
      fun hasDescription(`$this`: EnumTranslatable): Boolean {
         `$this`.hasDescription()
      }

      @Deprecated
      @JvmStatic
      fun hasPrefix(`$this`: EnumTranslatable): Boolean {
         `$this`.hasPrefix()
      }
   }
}
