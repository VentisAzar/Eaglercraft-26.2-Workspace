package me.fzzyhmstrs.fzzy_config.entry

import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreen
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import org.jetbrains.annotations.ApiStatus.Internal

@Internal
public interface EntryAnchor {
   public open fun anchorEntry(anchor: me.fzzyhmstrs.fzzy_config.entry.EntryAnchor.Anchor): me.fzzyhmstrs.fzzy_config.entry.EntryAnchor.Anchor {
      return anchor
   }

   public open fun anchorId(scope: String): String {
      return scope
   }

   public class Anchor internal constructor(layer: Int, name: Component) {
      internal final var layer: Int
      internal final var name: Component
      internal final var type: me.fzzyhmstrs.fzzy_config.entry.EntryAnchor.AnchorType
      internal final var decoration: Decorated?
      internal final var offsetX: Int
      internal final var offsetY: Int

      init {
         this.layer = layer
         this.name = name
         this.type = EntryAnchor.AnchorType.CONFIG
      }

      public fun type(type: me.fzzyhmstrs.fzzy_config.entry.EntryAnchor.AnchorType): me.fzzyhmstrs.fzzy_config.entry.EntryAnchor.Anchor {
         this.type = type
         return this
      }

      public fun name(name: Component): me.fzzyhmstrs.fzzy_config.entry.EntryAnchor.Anchor {
         this.name = name
         return this
      }

      public fun decoration(decorated: Decorated, offsetX: Int = 0, offsetY: Int = 0): me.fzzyhmstrs.fzzy_config.entry.EntryAnchor.Anchor {
         this.decoration = decorated
         this.offsetX = offsetX
         this.offsetY = offsetY
         return this
      }
   }

   public enum class AnchorType {
      CONFIG,
      SECTION,
      INLINE;

      public abstract fun action(scope: String, anchorId: String): Runnable {
      }

      @JvmStatic
      fun getEntries(): EnumEntries<EntryAnchor.AnchorType> {
         $ENTRIES
      }

      // $VF: local visibility outside of methodSupplier
internal class CONFIG : EntryAnchor.AnchorType {
         fun CONFIG(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun action(scope: String, anchorId: String): Runnable {
            return { 
               ConfigApi.INSTANCE.openScreen(`$anchorId`)
            }
         }
      }

      @SourceDebugExtension(["SMAP\nEntryAnchor.kt\nKotlin\n*S Kotlin\n*F\n+ 1 EntryAnchor.kt\nme/fzzyhmstrs/fzzy_config/entry/EntryAnchor$AnchorType$INLINE\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,106:1\n31#2:107\n*S KotlinDebug\n*F\n+ 1 EntryAnchor.kt\nme/fzzyhmstrs/fzzy_config/entry/EntryAnchor$AnchorType$INLINE\n*L\n99#1:107\n*E\n"])
      // $VF: local visibility outside of methodSupplier
internal class INLINE : EntryAnchor.AnchorType {
         fun INLINE(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun action(scope: String, anchorId: String): Runnable {
            return { 
               ConfigApi.INSTANCE.openScreen(`$scope`)
               var var10000: Any = Minecraft.getInstance().gui.screen()
               if (var10000 != null) {
                  var10000 = var10000
                  if (var10000 !is ConfigScreen) {
                     var10000 = null
                  }

                  var10000 = var10000 as ConfigScreen
                  if (var10000 as ConfigScreen != null) {
                     ((ConfigScreen)var10000).scrollToGroup(`$anchorId`)
                  }
               }
            }
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class SECTION : EntryAnchor.AnchorType {
         fun SECTION(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun action(scope: String, anchorId: String): Runnable {
            return { 
               ConfigApi.INSTANCE.openScreen(`$anchorId`)
            }
         }
      }
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun anchorEntry(`$this`: EntryAnchor, anchor: EntryAnchor.Anchor): EntryAnchor.Anchor {
         `$this`.anchorEntry(anchor)
      }

      @Deprecated
      @JvmStatic
      fun anchorId(`$this`: EntryAnchor, scope: java.lang.String): java.lang.String {
         `$this`.anchorId(scope)
      }
   }
}
