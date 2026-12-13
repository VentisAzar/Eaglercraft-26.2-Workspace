package me.fzzyhmstrs.fzzy_config.validation.misc

import java.util.Comparator
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.world.item.DyeColor

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nComparisons.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Comparisons.kt\nkotlin/comparisons/ComparisonsKt__ComparisonsKt$compareBy$2\n+ 2 ValidatedColor.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor\n*L\n1#1,328:1\n198#2:329\n*E\n"])
internal class `ValidatedColor$withFireworkColorPresets$$inlined$sortedBy$2`<T> : Comparator {
   override final fun compare(a: T, b: T): Int {
      ComparisonsKt.compareValues(
         ValidatedColor.Companion
            .hue(
               (a as DyeColor).getFireworkColor(),
               DyeColor.WHITE.getFireworkColor(),
               DyeColor.LIGHT_GRAY.getFireworkColor(),
               DyeColor.GRAY.getFireworkColor(),
               DyeColor.BLACK.getFireworkColor()
            ),
         ValidatedColor.Companion
            .hue(
               (b as DyeColor).getFireworkColor(),
               DyeColor.WHITE.getFireworkColor(),
               DyeColor.LIGHT_GRAY.getFireworkColor(),
               DyeColor.GRAY.getFireworkColor(),
               DyeColor.BLACK.getFireworkColor()
            )
      )
   }
}
