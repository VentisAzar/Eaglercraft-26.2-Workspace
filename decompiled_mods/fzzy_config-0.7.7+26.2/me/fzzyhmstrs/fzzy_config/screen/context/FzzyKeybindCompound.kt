package me.fzzyhmstrs.fzzy_config.screen.context

import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.util.FcText
import net.minecraft.network.chat.MutableComponent

@SourceDebugExtension(["SMAP\nFzzyKeybindCompound.kt\nKotlin\n*S Kotlin\n*F\n+ 1 FzzyKeybindCompound.kt\nme/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindCompound\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,65:1\n1807#2,3:66\n1807#2,3:69\n1807#2,3:72\n1807#2,3:75\n1807#2,3:78\n1586#2:81\n1661#2,3:82\n*S KotlinDebug\n*F\n+ 1 FzzyKeybindCompound.kt\nme/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindCompound\n*L\n25#1:66,3\n29#1:69,3\n33#1:72,3\n37#1:75,3\n41#1:78,3\n63#1:81\n63#1:82,3\n*E\n"])
public data class FzzyKeybindCompound(keybinds: List<FzzyKeybind>) : FzzyKeybind {
   public final val keybinds: List<FzzyKeybind>

   init {
      this.keybinds = keybinds
   }

   public override fun relevant(inputCode: Int, ctrl: Boolean, shift: Boolean, alt: Boolean): Boolean {
      val `$this$any$iv`: java.lang.Iterable = this.keybinds
      var var10000: Boolean
      if (this.keybinds is java.util.Collection && this.keybinds.isEmpty()) {
         var10000 = false
      } else {
         val var7: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var7.hasNext()) {
               var10000 = false
               break
            }

            if ((var7.next() as FzzyKeybind).relevant(inputCode, ctrl, shift, alt)) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   public override fun isPressed(): Boolean {
      val `$this$any$iv`: java.lang.Iterable = this.keybinds
      var var10000: Boolean
      if (this.keybinds is java.util.Collection && this.keybinds.isEmpty()) {
         var10000 = false
      } else {
         val var3: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var3.hasNext()) {
               var10000 = false
               break
            }

            if ((var3.next() as FzzyKeybind).isPressed()) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   public override fun needsCtrl(): Boolean {
      val `$this$any$iv`: java.lang.Iterable = this.keybinds
      var var10000: Boolean
      if (this.keybinds is java.util.Collection && this.keybinds.isEmpty()) {
         var10000 = false
      } else {
         val var3: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var3.hasNext()) {
               var10000 = false
               break
            }

            if ((var3.next() as FzzyKeybind).needsAlt()) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   public override fun needsShift(): Boolean {
      val `$this$any$iv`: java.lang.Iterable = this.keybinds
      var var10000: Boolean
      if (this.keybinds is java.util.Collection && this.keybinds.isEmpty()) {
         var10000 = false
      } else {
         val var3: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var3.hasNext()) {
               var10000 = false
               break
            }

            if ((var3.next() as FzzyKeybind).needsShift()) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   public override fun needsAlt(): Boolean {
      val `$this$any$iv`: java.lang.Iterable = this.keybinds
      var var10000: Boolean
      if (this.keybinds is java.util.Collection && this.keybinds.isEmpty()) {
         var10000 = false
      } else {
         val var3: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var3.hasNext()) {
               var10000 = false
               break
            }

            if ((var3.next() as FzzyKeybind).needsAlt()) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   public override fun keybind(): MutableComponent {
      var var7: MutableComponent
      when (this.keybinds.size()) {
         0 -> var7 = FcText.INSTANCE.translatable("key.keyboard.unknown")
         1 -> var7 = this.keybinds.get(0).keybind()
         else -> {
            var t: MutableComponent = FcText.INSTANCE.translatable("fc.keybind.or", this.keybinds.get(0).keybind(), this.keybinds.get(1).keybind())
            var var5: Int = 2

            for (var3 in this.keybinds.size()..var5) {
               t = FcText.INSTANCE.translatable("fc.keybind.or", t, this.keybinds.get(var5).keybind())
            }

            var7 = t
         }
      }

      return var7
   }

   public override fun clone(): FzzyKeybind {
      val `$this$mapTo$iv$iv`: java.lang.Iterable = this.keybinds
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.keybinds, 10))

      for (`item$iv$iv` in `$this$mapTo$iv$iv`) {
         `destination$iv$iv`.add((`item$iv$iv` as FzzyKeybind).clone())
      }

      return FzzyKeybindCompound(CollectionsKt.toList(`destination$iv$iv` as java.util.List))
   }

   public operator fun component1(): List<FzzyKeybind> {
      return this.keybinds
   }

   public fun copy(keybinds: List<FzzyKeybind> = this.keybinds): FzzyKeybindCompound {
      return FzzyKeybindCompound(keybinds)
   }

   public override fun toString(): String {
      return "FzzyKeybindCompound(keybinds=${this.keybinds})"
   }

   public override fun hashCode(): Int {
      return this.keybinds.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is FzzyKeybindCompound && this.keybinds == (other as FzzyKeybindCompound).keybinds
      }
   }
}
