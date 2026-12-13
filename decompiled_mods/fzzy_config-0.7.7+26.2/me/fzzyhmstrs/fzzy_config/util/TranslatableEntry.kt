package me.fzzyhmstrs.fzzy_config.util

import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.entry.EntryKeyed
import net.minecraft.network.chat.MutableComponent

@SourceDebugExtension(["SMAP\nTranslatableEntry.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TranslatableEntry.kt\nme/fzzyhmstrs/fzzy_config/util/TranslatableEntry\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,59:1\n31#2:60\n31#2:61\n31#2:62\n*S KotlinDebug\n*F\n+ 1 TranslatableEntry.kt\nme/fzzyhmstrs/fzzy_config/util/TranslatableEntry\n*L\n48#1:60\n52#1:61\n56#1:62\n*E\n"])
public interface TranslatableEntry : Translatable, EntryKeyed {
   public var translatableEntryKey: String
      internal final set

   public override fun setEntryKey(key: String) {
      this.translatableEntryKey = key
   }

   public override fun getEntryKey(): String {
      return this.translatableEntryKey
   }

   public override fun translationKey(): String {
      return this.getEntryKey()
   }

   public override fun descriptionKey(): String {
      return "${this.getEntryKey()}.desc"
   }

   public override fun prefixKey(): String {
      return "${this.getEntryKey()}.prefix"
   }

   public override fun translation(fallback: String?): MutableComponent {
      val var10000: Translatable.Result = Translatable.Utils.getScopedResult(this.getEntryKey())
      if (var10000 != null) {
         val var4: Any = var10000.name
         if (var4 != null) {
            var var5: MutableComponent = (MutableComponent)var4
            if (var4 !is MutableComponent) {
               var5 = null
            }

            var5 = var5
            if (var5 != null) {
               return var5
            }
         }
      }

      return Translatable.super.translation(fallback)
   }

   public override fun description(fallback: String?): MutableComponent {
      val var10000: Translatable.Result = Translatable.Utils.getScopedResult(this.getEntryKey())
      if (var10000 != null) {
         val var4: Any = var10000.desc
         if (var4 != null) {
            var var5: MutableComponent = (MutableComponent)var4
            if (var4 !is MutableComponent) {
               var5 = null
            }

            var5 = var5
            if (var5 != null) {
               return var5
            }
         }
      }

      return Translatable.super.description(fallback)
   }

   public override fun prefix(fallback: String?): MutableComponent {
      val var10000: Translatable.Result = Translatable.Utils.getScopedResult(this.getEntryKey())
      if (var10000 != null) {
         val var4: Any = var10000.prefix
         if (var4 != null) {
            var var5: MutableComponent = (MutableComponent)var4
            if (var4 !is MutableComponent) {
               var5 = null
            }

            var5 = var5
            if (var5 != null) {
               return var5
            }
         }
      }

      return Translatable.super.prefix(fallback)
   }
}
