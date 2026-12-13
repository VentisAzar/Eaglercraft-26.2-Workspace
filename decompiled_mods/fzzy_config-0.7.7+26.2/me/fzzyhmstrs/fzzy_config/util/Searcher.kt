package me.fzzyhmstrs.fzzy_config.util

import java.util.ArrayList
import java.util.HashMap
import java.util.Locale
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.util.Translatable.Result
import net.minecraft.client.searchtree.SuffixArray
import net.minecraft.network.chat.Component

@SourceDebugExtension(["SMAP\nSearcher.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Searcher.kt\nme/fzzyhmstrs/fzzy_config/util/Searcher\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,205:1\n777#2:206\n873#2,2:207\n777#2:209\n873#2,2:210\n777#2:212\n873#2,2:213\n777#2:215\n873#2,2:216\n777#2:218\n873#2,2:219\n777#2:221\n873#2,2:222\n777#2:224\n873#2,2:225\n777#2:227\n873#2,2:228\n*S KotlinDebug\n*F\n+ 1 Searcher.kt\nme/fzzyhmstrs/fzzy_config/util/Searcher\n*L\n141#1:206\n141#1:207,2\n145#1:209\n145#1:210,2\n149#1:212\n149#1:213,2\n157#1:215\n157#1:216,2\n161#1:218\n161#1:219,2\n165#1:221\n165#1:222,2\n168#1:224\n168#1:225,2\n53#1:227\n53#1:228,2\n*E\n"])
public class Searcher<C extends Searcher.SearchContent>(searchEntries: List<Any>) {
   private final val searchEntries: List<Any>

   private final val search: SuffixArray<Any>
      private final get() {
         return this.search$delegate.getValue() as SuffixArray<C>
      }


   private final val searchExact: Map<String, Any>
      private final get() {
         return this.searchExact$delegate.getValue() as MutableMap<java.lang.String, C>
      }


   private final val searchDesc: SuffixArray<Any>
      private final get() {
         return this.searchDesc$delegate.getValue() as SuffixArray<C>
      }


   init {
      this.searchEntries = searchEntries
      this.search$delegate = LazyKt.lazy({ 
         val array: SuffixArray = SuffixArray()

         for (entry in `this$0`.searchEntries) {
            var var10002: java.lang.String = entry.content.name.getString()
            val var5: Locale = Locale.ROOT
            var10002 = var10002.toLowerCase(var5)
            array.add(entry, var10002)
         }

         array.generate()
         array
      })
      this.searchExact$delegate = LazyKt.lazy({ 
         val map: java.util.Map = HashMap()

         for (entry in `this$0`.searchEntries) {
            var var10000: java.lang.String = entry.content.name.getString()
            val var7: Locale = Locale.ROOT
            var10000 = var10000.toLowerCase(var7)
            map.put(var10000, entry)
         }

         map
      })
      this.searchDesc$delegate = LazyKt.lazy({ 
         val array: SuffixArray = SuffixArray()
         val desc: java.lang.Iterable = `this$0`.searchEntries
         val str: java.util.Collection = ArrayList()

         for (`element$iv$iv` in desc) {
            if ((`element$iv$iv` as Searcher.SearchContent).content.desc != null || (`element$iv$iv` as Searcher.SearchContent).content.prefix != null) {
               str.add(`element$iv$iv`)
            }
         }

         for (var12 in str as java.util.List) {
            var var19: java.lang.String
            run label72@{
               val var10000: Component = var12.content.prefix
               if (var10000 != null) {
                  var19 = var10000.getString()
                  if (var19 != null) {
                     val var20: Locale = Locale.ROOT
                     var19 = var19.toLowerCase(var20)
                     return@label72
                  }
               }

               var19 = null
            }

            run label75@{
               val var21: Component = var12.content.desc
               if (var21 != null) {
                  var19 = var21.getString()
                  if (var19 != null) {
                     val var24: Locale = Locale.ROOT
                     var19 = var19.toLowerCase(var24)
                     return@label75
                  }
               }

               var19 = null
            }

            if (var19 == null) {
               var19 = var19
               if (var19 == null) {
                  var19 = ""
               }
            } else {
               var19 = if (var19 == null) var19 else "$var19 $var19"
            }

            array.add(var12, var19)
         }

         array.generate()
         array
      })
   }

   public fun search(searchInput: String): List<Any> {
      val var16: Searcher.SearchType
      val var10000: java.lang.String
      if (StringsKt.startsWith$default(searchInput, '$', false, 2, null)) {
         var16 = Searcher.SearchType.DESCRIPTION
         if (searchInput.length() == 1) {
            var10000 = ""
         } else {
            var10000 = searchInput.substring(1)
         }
      } else if (StringsKt.startsWith$default(searchInput, '-', false, 2, null)) {
         if (StringsKt.startsWith$default(searchInput, "-$", false, 2, null)) {
            var16 = Searcher.SearchType.NEGATE_DESCRIPTION
            if (searchInput.length() == 2) {
               var10000 = ""
            } else {
               var10000 = searchInput.substring(2)
            }
         } else if (StringsKt.startsWith$default(searchInput, "-\"", false, 2, null)) {
            if (searchInput.length() > 2 && StringsKt.endsWith$default(searchInput, '"', false, 2, null)) {
               var16 = Searcher.SearchType.NEGATE_EXACT
               if (searchInput.length() == 3) {
                  var10000 = ""
               } else {
                  var10000 = searchInput.substring(2, StringsKt.getLastIndex(searchInput))
               }
            } else {
               var16 = Searcher.SearchType.NEGATION
               if (searchInput.length() == 2) {
                  var10000 = ""
               } else {
                  var10000 = searchInput.substring(2)
               }
            }
         } else if (StringsKt.startsWith$default(searchInput, "-/", false, 2, null)) {
            if (searchInput.length() > 2 && StringsKt.endsWith$default(searchInput, '/', false, 2, null)) {
               var16 = Searcher.SearchType.NEGATE_REGEX
               if (searchInput.length() == 3) {
                  var10000 = ""
               } else {
                  var10000 = searchInput.substring(2, StringsKt.getLastIndex(searchInput))
               }
            } else {
               var16 = Searcher.SearchType.NEGATION
               if (searchInput.length() == 2) {
                  var10000 = ""
               } else {
                  var10000 = searchInput.substring(2)
               }
            }
         } else {
            var16 = Searcher.SearchType.NEGATION
            if (searchInput.length() == 1) {
               var10000 = ""
            } else {
               var10000 = searchInput.substring(1)
            }
         }
      } else if (StringsKt.startsWith$default(searchInput, '"', false, 2, null)) {
         if (searchInput.length() > 1 && StringsKt.endsWith$default(searchInput, '"', false, 2, null)) {
            var16 = Searcher.SearchType.EXACT
            if (searchInput.length() == 2) {
               var10000 = ""
            } else {
               var10000 = searchInput.substring(1, StringsKt.getLastIndex(searchInput))
            }
         } else {
            var16 = Searcher.SearchType.NORMAL
            if (searchInput.length() == 1) {
               var10000 = ""
            } else {
               var10000 = searchInput.substring(1)
            }
         }
      } else if (StringsKt.startsWith$default(searchInput, '/', false, 2, null)) {
         if (searchInput.length() > 1 && StringsKt.endsWith$default(searchInput, '/', false, 2, null)) {
            var16 = Searcher.SearchType.REGEX
            if (searchInput.length() == 2) {
               var10000 = ""
            } else {
               var10000 = searchInput.substring(1, StringsKt.getLastIndex(searchInput))
            }
         } else {
            var16 = Searcher.SearchType.NORMAL
            if (searchInput.length() == 1) {
               var10000 = ""
            } else {
               var10000 = searchInput.substring(1)
            }
         }
      } else {
         var16 = Searcher.SearchType.NORMAL
         var10000 = searchInput
      }

      if (var10000 == "") {
         return this.searchEntries
      } else {
         var var17: java.util.List
         when (Searcher.WhenMappings.$EnumSwitchMapping$0[var16.ordinal()]) {
            1 -> {
               val var92: SuffixArray = this.searchDesc
               val var109: Locale = Locale.ROOT
               val var110: java.lang.String = var10000.toLowerCase(var109)
               val var93: java.util.List = var92.search(var110)
               val var42: java.lang.Iterable = var93
               val var48: java.util.Collection = ArrayList()

               for (var66 in var42) {
                  if (!(var66 as Searcher.SearchContent).skip) {
                     var48.add(var66)
                  }
               }

               var17 = var48 as java.util.List
               break
            }
            2 -> {
               val var90: SuffixArray = this.search
               val var107: Locale = Locale.ROOT
               val var108: java.lang.String = var10000.toLowerCase(var107)
               val var91: java.util.List = var90.search(var108)
               val var23: java.util.List = var91
               val var47: java.lang.Iterable = this.searchEntries
               val var53: java.util.Collection = ArrayList()

               for (var71 in var47) {
                  if (!var23.contains(var71 as Searcher.SearchContent) && !(var71 as Searcher.SearchContent).skip) {
                     var53.add(var71)
                  }
               }

               var17 = var53 as java.util.List
               break
            }
            3 -> {
               val var88: SuffixArray = this.searchDesc
               val var105: Locale = Locale.ROOT
               val var106: java.lang.String = var10000.toLowerCase(var105)
               val var89: java.util.List = var88.search(var106)
               val var22: java.util.List = var89
               val var46: java.lang.Iterable = this.searchEntries
               val var52: java.util.Collection = ArrayList()

               for (var70 in var46) {
                  if (!var22.contains(var70 as Searcher.SearchContent) && !(var70 as Searcher.SearchContent).skip) {
                     var52.add(var70)
                  }
               }

               var17 = var52 as java.util.List
               break
            }
            4 -> {
               val var87: java.util.Map = this.searchExact
               val var103: Locale = Locale.ROOT
               val var104: java.lang.String = var10000.toLowerCase(var103)
               val var21: Searcher.SearchContent = var87.get(var104) as Searcher.SearchContent
               var17 = if (var21 != null && !var21.skip) CollectionsKt.listOf(var21) else CollectionsKt.emptyList()
            }
            5 -> {
               val var86: java.util.Map = this.searchExact
               val var101: Locale = Locale.ROOT
               val var102: java.lang.String = var10000.toLowerCase(var101)
               val var20: Searcher.SearchContent = var86.get(var102) as Searcher.SearchContent
               val var45: java.lang.Iterable = this.searchEntries
               val var51: java.util.Collection = ArrayList()

               for (var69 in var45) {
                  if (!(var69 as Searcher.SearchContent == var20) && !(var69 as Searcher.SearchContent).skip) {
                     var51.add(var69)
                  }
               }

               var17 = var51 as java.util.List
               break
            }
            6 -> {
               val var19: Regex = Regex(var10000)
               val var44: java.lang.Iterable = this.searchEntries
               val var50: java.util.Collection = ArrayList()

               for (var68 in var44) {
                  var var98: java.lang.String = (var68 as Searcher.SearchContent).content.name.getString()
                  val var99: Locale = Locale.ROOT
                  var98 = var98.toLowerCase(var99)
                  if (var19.containsMatchIn(var98)) {
                     var50.add(var68)
                  }
               }

               var17 = var50 as java.util.List
               break
            }
            7 -> {
               val var18: Regex = Regex(var10000)
               val var43: java.lang.Iterable = this.searchEntries
               val var49: java.util.Collection = ArrayList()

               for (var67 in var43) {
                  var var95: java.lang.String = (var67 as Searcher.SearchContent).content.name.getString()
                  val var96: Locale = Locale.ROOT
                  var95 = var95.toLowerCase(var96)
                  if (!var18.containsMatchIn(var95)) {
                     var49.add(var67)
                  }
               }

               var17 = var49 as java.util.List
               break
            }
            8 -> {
               val var84: SuffixArray = this.search
               val var10001: Locale = Locale.ROOT
               val var94: java.lang.String = var10000.toLowerCase(var10001)
               val var85: java.util.List = var84.search(var94)
               val `$this$filterTo$iv$iv`: java.lang.Iterable = var85
               val `destination$iv$iv`: java.util.Collection = ArrayList()

               for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
                  if (!(`element$iv$iv` as Searcher.SearchContent).skip) {
                     `destination$iv$iv`.add(`element$iv$iv`)
                  }
               }

               var17 = `destination$iv$iv` as java.util.List
               break
            }
            else -> throw NoWhenBranchMatchedException()
         }

         return var17
      }
   }

   public interface SearchContent {
      public val content: Result

      public val skip: Boolean
   }

   private enum class SearchType {
      DESCRIPTION,
      NEGATION,
      NEGATE_DESCRIPTION,
      EXACT,
      NEGATE_EXACT,
      REGEX,
      NEGATE_REGEX,
      NORMAL;

      @JvmStatic
      fun getEntries(): EnumEntries<Searcher.SearchType> {
         $ENTRIES
      }
   }
}
