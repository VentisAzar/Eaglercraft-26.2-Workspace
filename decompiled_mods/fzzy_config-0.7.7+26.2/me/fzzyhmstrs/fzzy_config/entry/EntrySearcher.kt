package me.fzzyhmstrs.fzzy_config.entry

import java.util.ArrayList
import java.util.function.Function
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KMutableProperty
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImplClient
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.Walkable
import me.fzzyhmstrs.fzzy_config.util.Translatable.Result
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

@FunctionalInterface
public fun interface EntrySearcher {
   public abstract fun searchEntry(config: Any, scope: String, client: Boolean): Function<String, List<Result>> {
   }

   @SourceDebugExtension(["SMAP\nEntrySearcher.kt\nKotlin\n*S Kotlin\n*F\n+ 1 EntrySearcher.kt\nme/fzzyhmstrs/fzzy_config/entry/EntrySearcher$SearchProvider\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,100:1\n777#2:101\n873#2,2:102\n1586#2:106\n1661#2,3:107\n31#3:104\n27#3:105\n*S KotlinDebug\n*F\n+ 1 EntrySearcher.kt\nme/fzzyhmstrs/fzzy_config/entry/EntrySearcher$SearchProvider\n*L\n61#1:101\n61#1:102,2\n90#1:106\n90#1:107,3\n69#1:104\n79#1:105\n*E\n"])
   public class SearchProvider(config: Any, content: Any, prefix: String, client: Boolean) :
      Function<java.lang.String, java.util.List<? extends Translatable.Result>> {
      private final val delegate: Function<String, List<Result>>
         private final get() {
            return this.delegate$delegate.getValue() as Function<java.lang.String, java.util.List<Translatable.Result>>
         }


      init {
         this.delegate$delegate = LazyKt.lazy(
            { 
               val list: java.util.List = ArrayList()
               val nestedSearchers: java.util.List = ArrayList()
               ConfigApiImpl.INSTANCE
                  .walk$fzzy_config(
                     `$content`,
                     `$prefix`,
                     (byte)1,
                     { var5: Any, var6: java.lang.String, var7: java.lang.String, thing: Any, var9: KMutableProperty, annotations: java.util.List, globalAnnotations: java.util.List, var12: ConfigApiImpl.WalkCallback ->
                        val var10000: java.util.List
                        if (thing is EntryFlag) {
                           val texts: java.lang.Iterable = EntryFlag.Flag.getEntries() as java.lang.Iterable
                           val `$this$cast$iv`: java.util.Collection = ArrayList()

                           for (`element$iv$iv` in texts) {
                              if ((thing as EntryFlag).hasFlag(`element$iv$iv` as EntryFlag.Flag)) {
                                 `$this$cast$iv`.add(`element$iv$iv`)
                              }
                           }

                           var10000 = `$this$cast$iv` as java.util.List
                        } else {
                           var10000 = EntryFlag.Flag.Companion.NONE
                        }

                        val var30: ConfigApiImplClient = ConfigApiImplClient.INSTANCE
                        val var10002: Int = ConfigApiImplClient.INSTANCE.getPlayerPermissionLevel$fzzy_config()
                        var var10004: Config = (Config)`$config`
                        if (`$config` !is Config) {
                           var10004 = null
                        }

                        run label62@{
                           var10004 = var10004
                           if (var10004 != null) {
                              val var32: Identifier = var10004.getId()
                              if (var32 != null) {
                                 var33 = var32.toLanguageKey()
                                 if (var33 != null) {
                                    return@label62
                                 }
                              }
                           }

                           var33 = ""
                        }

                        if (var30.hasNeededPermLevel$fzzy_config(
                              thing, var10002, `$config`, var33, var7, annotations, `$client`, var10000, ConfigApiImplClient.INSTANCE.getPerms$fzzy_config()
                           ).success
                           && thing != null) {
                           val var26: Translatable.Result = ConfigApiImplClient.getText$fzzy_config$default(
                              ConfigApiImplClient.INSTANCE,
                              thing,
                              var7,
                              StringsKt.substringAfterLast$default(var7, '.', null, 2, null),
                              annotations,
                              globalAnnotations,
                              null,
                              32,
                              null
                           )
                           if (thing is EntrySearcher) {
                              val var10001: Pair = Pair
                              if (var26 == null) {
                                 throw NullPointerException("null cannot be cast to non-null type me.fzzyhmstrs.fzzy_config.util.Translatable.Result")
                              }

                              var10001./* $VF: Unable to resugar constructor */<init>(var26, (thing as EntrySearcher).searchEntry(`$config`, var7, `$client`))
                              `$nestedSearchers`.add(var10001)
                           } else if (thing is Walkable) {
                              `$nestedSearchers`.add(Pair(var26, EntrySearcher.SearchProvider(`$config`, thing, `$prefix`, `$client`)))
                           }

                           `$list`.add(var26)
                        }
                     }
                  )
                  { s: java.lang.String ->
                  val l: java.util.List = CollectionsKt.toMutableList(`$searcher`.search(s))

                  for (nested in `$nestedSearchers`) {
                     val var10001: Any = (nested.getSecond() as Function).apply(s)
                     val `$this$map$iv`: java.lang.Iterable = var10001 as java.lang.Iterable
                     val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var10001 as java.lang.Iterable, 10))

                     for (`item$iv$iv` in `$this$map$iv`) {
                        `destination$iv$iv`.add(
                           Translatable.Utils.createResult$default(
                              Translatable.Utils,
                              FcText.INSTANCE
                                 .translatable("fc.search.child", (nested.getFirst() as Translatable.Result).name, (`item$iv$iv` as Translatable.Result).name) as Component,
                              null,
                              null,
                              6,
                              null
                           )
                        )
                     }

                     l.addAll(`destination$iv$iv` as java.util.List)
                  }

                  l
               }
            }
         )
      }

      public open fun apply(t: String): List<Result> {
         val var10000: Any = this.delegate.apply(t)
         return var10000 as MutableList<Translatable.Result>
      }
   }
}
