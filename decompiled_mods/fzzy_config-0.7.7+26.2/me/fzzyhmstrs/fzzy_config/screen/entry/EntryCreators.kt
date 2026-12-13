package me.fzzyhmstrs.fzzy_config.screen.entry

import java.util.ArrayList
import java.util.function.Consumer
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.config.ConfigGroup
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntrySearcher
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.Creator
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContext
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContextKey
import me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig
import me.fzzyhmstrs.fzzy_config.screen.decoration.AbstractDecorationWidget
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreen
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.Ref
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

@SourceDebugExtension(["SMAP\nEntryCreators.kt\nKotlin\n*S Kotlin\n*F\n+ 1 EntryCreators.kt\nme/fzzyhmstrs/fzzy_config/screen/entry/EntryCreators\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,223:1\n31#2:224\n31#2:229\n1586#3:225\n1661#3,3:226\n1586#3:230\n1661#3,3:231\n*S KotlinDebug\n*F\n+ 1 EntryCreators.kt\nme/fzzyhmstrs/fzzy_config/screen/entry/EntryCreators\n*L\n81#1:224\n115#1:229\n74#1:225\n74#1:226,3\n108#1:230\n108#1:231,3\n*E\n"])
public object EntryCreators {
   public final val OPEN_SCREEN: CreatorContextKey<Consumer<String>> = EntryCreator.CreatorContextKey()
   public final val COPY_BUFFER: CreatorContextKey<Ref<Any?>> = EntryCreator.CreatorContextKey()
   public final val CONTENT_BUFFER: CreatorContextKey<Ref<Any>> = EntryCreator.CreatorContextKey()
   public final val CONFIG: CreatorContextKey<Config> = EntryCreator.CreatorContextKey()

   internal fun createConfigEntry(context: CreatorContext): List<Creator> {
      val var10000: EntrySearcher.SearchProvider = EntrySearcher.SearchProvider
      var var10002: Any = context.misc.get(CONFIG)
      if (var10002 == null) {
         var10002 = ""
      }

      var var4: Ref
      run label21@{
         var4 = context.misc.get(CONTENT_BUFFER)
         if (var4 != null) {
            var4 = (Ref)var4.get()
            if (var4 != null) {
               return@label21
            }
         }

         var4 = ""
      }

      var10000./* $VF: Unable to resugar constructor */<init>(var10002, var4, context.scope, context.client)
      return CollectionsKt.listOf(EntryCreator.Creator(context.scope, context.texts, { listWidget: DynamicListWidget, var3: Int ->
         val `$this$map$iv`: java.lang.Iterable = `$context`.actions
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

         for (`item$iv$iv` in `$this$map$iv`) {
            `destination$iv$iv`.add(ConfigEntry.ActionDecorationWidget.Companion.config(`item$iv$iv` as Action))
         }

         val contentBuilder: ConfigEntry.ContentBuilder = ConfigEntry.ContentBuilder(`$context`, `destination$iv$iv` as MutableList<AbstractDecorationWidget>)
         contentBuilder.decoration(TextureDeco.INSTANCE.DECO_OPEN_SCREEN, 2, 2)
         contentBuilder.layoutContent({ contentLayout: LayoutWidget ->
            contentLayout.add("open_screen", CustomButtonWidget.Companion.builder(`$context`.texts.name, { it: CustomButtonWidget ->
               if (SearchConfig.Companion.INSTANCE.willPassSearch()) {
                  val `$this$nullCast$iv`: Any = Minecraft.getInstance().gui.screen()
                  var var10000: ConfigScreen = (ConfigScreen)`$this$nullCast$iv`
                  if (`$this$nullCast$iv` !is ConfigScreen) {
                     var10000 = null
                  }

                  run label44@{
                     var10000 = var10000
                     if (var10000 != null) {
                        var7 = var10000.getCurrentSearch()
                        if (var7 != null) {
                           return@label44
                        }
                     }

                     var7 = ""
                  }

                  if (var7.length() > 0) {
                     val scope: java.lang.String = "${`$context`.scope}.::$var7"
                     val var8: Consumer = `$context`.misc.get(OPEN_SCREEN)
                     if (var8 != null) {
                        var8.accept(scope)
                     }
                  } else {
                     val var9: Consumer = `$context`.misc.get(OPEN_SCREEN)
                     if (var9 != null) {
                        var9.accept(`$context`.scope)
                     }
                  }
               } else {
                  val var10: Consumer = `$context`.misc.get(OPEN_SCREEN)
                  if (var10 != null) {
                     var10.accept(`$context`.scope)
                  }
               }
            }).narrationSupplier({ var1: Boolean, var2: Supplier ->
               val var10000: MutableComponent = `$context`.texts.name.plainCopy()
               var10000
            }).width(110).build() as LayoutElement, LayoutWidget.Position.Impl.ALIGN_JUSTIFY, LayoutWidget.Position.Impl.BELOW)
         })
         contentBuilder.searchResults(`$searchProvider`)
         ConfigEntry(listWidget, contentBuilder.build(), `$context`.texts)
      }))
   }

   internal fun createSectionEntry(context: CreatorContext): List<Creator> {
      val var10000: EntrySearcher.SearchProvider = EntrySearcher.SearchProvider
      var var10002: Any = context.misc.get(CONFIG)
      if (var10002 == null) {
         var10002 = ""
      }

      var var4: Ref
      run label21@{
         var4 = context.misc.get(CONTENT_BUFFER)
         if (var4 != null) {
            var4 = (Ref)var4.get()
            if (var4 != null) {
               return@label21
            }
         }

         var4 = ""
      }

      var10000./* $VF: Unable to resugar constructor */<init>(var10002, var4, context.scope, context.client)
      return CollectionsKt.listOf(EntryCreator.Creator(context.scope, context.texts, { listWidget: DynamicListWidget, var3: Int ->
         val `$this$map$iv`: java.lang.Iterable = `$context`.actions
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

         for (`item$iv$iv` in `$this$map$iv`) {
            `destination$iv$iv`.add(ConfigEntry.ActionDecorationWidget.Companion.section(`item$iv$iv` as Action))
         }

         val contentBuilder: ConfigEntry.ContentBuilder = ConfigEntry.ContentBuilder(`$context`, `destination$iv$iv` as MutableList<AbstractDecorationWidget>)
         contentBuilder.decoration(TextureDeco.INSTANCE.DECO_OPEN_SCREEN, 2, 2)
         contentBuilder.layoutContent({ contentLayout: LayoutWidget ->
            contentLayout.add("open_screen", CustomButtonWidget.Companion.builder(`$context`.texts.name, { it: CustomButtonWidget ->
               if (SearchConfig.Companion.INSTANCE.willPassSearch()) {
                  val `$this$nullCast$iv`: Any = Minecraft.getInstance().gui.screen()
                  var var10000: ConfigScreen = (ConfigScreen)`$this$nullCast$iv`
                  if (`$this$nullCast$iv` !is ConfigScreen) {
                     var10000 = null
                  }

                  run label44@{
                     var10000 = var10000
                     if (var10000 != null) {
                        var7 = var10000.getCurrentSearch()
                        if (var7 != null) {
                           return@label44
                        }
                     }

                     var7 = ""
                  }

                  if (var7.length() > 0) {
                     val scope: java.lang.String = "${`$context`.scope}.::$var7"
                     val var8: Consumer = `$context`.misc.get(OPEN_SCREEN)
                     if (var8 != null) {
                        var8.accept(scope)
                     }
                  } else {
                     val var9: Consumer = `$context`.misc.get(OPEN_SCREEN)
                     if (var9 != null) {
                        var9.accept(`$context`.scope)
                     }
                  }
               } else {
                  val var10: Consumer = `$context`.misc.get(OPEN_SCREEN)
                  if (var10 != null) {
                     var10.accept(`$context`.scope)
                  }
               }
            }).narrationSupplier({ var1: Boolean, var2: Supplier ->
               val var10000: MutableComponent = `$context`.texts.name.plainCopy()
               var10000
            }).width(110).build() as LayoutElement, LayoutWidget.Position.Impl.ALIGN_JUSTIFY, LayoutWidget.Position.Impl.BELOW)
         })
         contentBuilder.searchResults(`$searchProvider`)
         ConfigEntry(listWidget, contentBuilder.build(), `$context`.texts)
      }))
   }

   internal fun createNoPermsEntry(context: CreatorContext, type: String): List<Creator> {
      return CollectionsKt.listOf(
         EntryCreator.Creator(
            context.scope,
            context.texts,
            { listWidget: DynamicListWidget, var4: Int ->
               val contentBuilder: ConfigEntry.ContentBuilder = ConfigEntry.ContentBuilder(`$context`)
               contentBuilder.decoration(TextureDeco.INSTANCE.DECO_LOCKED, 2, 2)
               contentBuilder.layoutContent(
                  { contentLayout: LayoutWidget ->
                     contentLayout.add(
                        "lock_button",
                        CustomButtonWidget.Companion.builder(FcText.INSTANCE.translate("fc.button.$`$type`") as Component, { it: CustomButtonWidget ->
                        }).narrationSupplier({ var0: Boolean, var1: Supplier ->
                           FcText.INSTANCE.empty()
                        }).width(110).active(false).child(`$child`).build() as LayoutElement,
                        LayoutWidget.Position.Impl.ALIGN_JUSTIFY,
                        LayoutWidget.Position.Impl.BELOW
                     )
                  }
               )
               ConfigEntry(listWidget, contentBuilder.build(), `$context`.texts)
            }
         )
      )
   }

   internal fun createHeaderEntry(context: CreatorContext): List<Creator> {
      return CollectionsKt.listOf(EntryCreator.Creator(context.scope, context.texts, { listWidget: DynamicListWidget, var2: Int ->
         val contentBuilder: ConfigEntry.ContentBuilder = ConfigEntry.ContentBuilder(`$context`, SetsKt.emptySet())
         contentBuilder.layoutMain({ var0: LayoutWidget ->
            LayoutWidget.Companion.builder().paddingBoth(0).spacingBoth(0).build()
         }).visibility(DynamicListWidget.Visibility.HEADER_VISIBLE)
         ConfigEntry(listWidget, contentBuilder.build(), `$context`.texts)
      }))
   }

   internal fun createGroupEntry(context: CreatorContext, group: String, closedByDefault: Boolean): List<Creator> {
      return CollectionsKt.listOf(
         EntryCreator.Creator(
            context.scope,
            context.texts,
            { listWidget: DynamicListWidget, var4: Int ->
               val contentBuilder: ConfigEntry.ContentBuilder = ConfigEntry.ContentBuilder(`$context`, SetsKt.emptySet())
               contentBuilder.layoutMain(
                     { var3: LayoutWidget ->
                        val var10000: LayoutWidget = LayoutWidget.Companion.builder().paddingBoth(0).spacingBoth(0).build()
                        var10000.add(
                           "group",
                           ConfigGroup.GroupButtonWidget(`$listWidget`, `$group`, `$context`.texts.name) as LayoutElement,
                           LayoutWidget.Position.Impl.ALIGN_LEFT_AND_JUSTIFY,
                           LayoutWidget.Position.Impl.BELOW
                        )
                     }
                  )
                  .visibility(if (`$closedByDefault`) DynamicListWidget.Visibility.GROUP_VISIBLE_CLOSED else DynamicListWidget.Visibility.GROUP_VISIBLE)
                  if (`$group`.length() > 0) {
                  contentBuilder.group$fzzy_config(`$group`)
               }

               ConfigEntry(listWidget, contentBuilder.build(), `$context`.texts)
            }
         )
      )
   }

   internal fun createActionEntry(context: CreatorContext, decoration: Decorated?, widget: AbstractWidget): List<Creator> {
      return CollectionsKt.listOf(EntryCreator.Creator(context.scope, context.texts, { listWidget: DynamicListWidget, var4: Int ->
         val contentBuilder: ConfigEntry.ContentBuilder = ConfigEntry.ContentBuilder(`$context`, SetsKt.emptySet())
         contentBuilder.layoutContent({ content: LayoutWidget ->
            content.add("action", `$widget` as LayoutElement, LayoutWidget.Position.Impl.ALIGN_LEFT_AND_JUSTIFY, LayoutWidget.Position.Impl.BELOW)
         })
         if (`$decoration` != null) {
            contentBuilder.decoration(`$decoration`, 2, 2)
         }

         ConfigEntry(listWidget, contentBuilder.build(), `$context`.texts)
      }))
   }
}
