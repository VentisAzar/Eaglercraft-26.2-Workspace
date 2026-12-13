package me.fzzyhmstrs.fzzy_config.util.platform.impl

import java.util.Comparator
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KProperty1

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nComparisons.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Comparisons.kt\nkotlin/comparisons/ComparisonsKt__ComparisonsKt$compareBy$2\n+ 2 PlatformApiImpl.kt\nme/fzzyhmstrs/fzzy_config/util/platform/impl/PlatformApiImpl\n*L\n1#1,328:1\n94#2:329\n*E\n"])
internal class `PlatformApiImpl$buildRegistryTranslations$$inlined$sortedBy$1`<T> : Comparator {
   fun `PlatformApiImpl$buildRegistryTranslations$$inlined$sortedBy$1`(var1: java.util.Map) {
      this.$orderById$inlined = var1
   }

   override final fun compare(a: T, b: T): Int {
      ComparisonsKt.compareValues(
         this.$orderById$inlined.get((a as KProperty1).getName()) as Int, this.$orderById$inlined.get((b as KProperty1).getName()) as Int
      )
   }
}
