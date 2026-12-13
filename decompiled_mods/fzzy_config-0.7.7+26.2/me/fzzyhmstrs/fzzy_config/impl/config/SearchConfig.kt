package me.fzzyhmstrs.fzzy_config.impl.config

import java.util.function.BooleanSupplier
import java.util.function.Predicate
import java.util.function.Supplier
import kotlin.enums.EnumEntries
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.annotations.Comment
import me.fzzyhmstrs.fzzy_config.annotations.Translation
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.util.EnumTranslatable
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.function.CompositingSupplier
import me.fzzyhmstrs.fzzy_config.util.function.ConstFunction
import me.fzzyhmstrs.fzzy_config.util.function.ConstPredicate
import me.fzzyhmstrs.fzzy_config.util.function.FunctionSupplier
import me.fzzyhmstrs.fzzy_config.util.function.SuppliedFunctionSupplier
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedCondition
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

@Translation(prefix = "fc.search")
internal class SearchConfig : Config(Fzzy_configKt.fcId("search"), null, null, null, 14) {
   @Comment("Modifier key relevant to the search-passing behavior. Not relevant if the behavior is ALWAYS or NEVER")
   public final var modifier: ValidatedCondition<me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig.Modifier> =
      ValidatedCondition.withFailTitle$default(ValidatedEnum<>(SearchConfig.Modifier.ALT, ValidatedEnum.WidgetType.POPUP).toCondition({ 
         (`this$0`.behavior.get() as SearchConfig.SearchBehavior).needsMod
      }, FcText.INSTANCE.translate("fc.search.modifier.disabled.desc") as Component, { 
         SearchConfig.Modifier.ALT
      }), FcText.INSTANCE.translate("fc.search.modifier.disabled") as Component, null, 2, null)

   @Comment(
      "How to pass the current search query to a child entry. When satisfied, the child screen will open with the current search term pre-loaded in its search bar."
   )
   public final var behavior: ValidatedEnum<me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig.SearchBehavior> =
      ValidatedEnum(SearchConfig.SearchBehavior.HOLD_MODIFIER, ValidatedEnum.WidgetType.POPUP)

   @Comment("When true a config GUI will clear its search query when opened, otherwise it will cache and maintain the query.")
   public final var clearSearch: ValidatedBoolean = ValidatedBoolean()

   public fun willPassSearch(): Boolean {
      return this.behavior.get().willPassSearch(this.modifier.get())
   }

   public fun prefixText(suffix: List<Component>): Supplier<List<Component>> {
      return CompositingSupplier.Companion.of({ 
         `this$0`.behavior.get().textPrefix().get() as java.util.List
      }, suffix, { l1: java.util.List, l2: java.util.List ->
         CollectionsKt.plus(l1, l2)
      })
   }

   public companion object {
      public final val INSTANCE: SearchConfig
   }

   public enum class Modifier(tester: BooleanSupplier) : EnumTranslatable {
      ALT({ 
         PortingUtils.INSTANCE.isAltDown()
      }),
      SHIFT({ 
         PortingUtils.INSTANCE.isShiftDown()
      }),
      CTRL({ 
         PortingUtils.INSTANCE.isControlDown()
      });

      private final val tester: BooleanSupplier

      init {
         this.tester = tester
      }

      public fun test(): Boolean {
         return this.tester.getAsBoolean()
      }

      public override fun prefix(): String {
         return "fc.search.modifier"
      }

      @JvmStatic
      fun getEntries(): EnumEntries<SearchConfig.Modifier> {
         $ENTRIES
      }
   }

   public enum class SearchBehavior(needsMod: Boolean,
         testModifier: Predicate<me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig.Modifier>,
         prefix: FunctionSupplier<me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig.Modifier, List<Component>>
      ) :
      EnumTranslatable {
      HOLD_MODIFIER(
         true,
         { it: SearchConfig.Modifier ->
            it.test()
         },
         SuppliedFunctionSupplier<>(
            { 
               SearchConfig.Companion.INSTANCE.modifier.get() as SearchConfig.Modifier
            },
            { it: SearchConfig.Modifier ->
               if (it.test())
                  CollectionsKt.listOf(
                     arrayOf(
                        FcText.INSTANCE
                           .translate("fc.search.behavior.HOLD_MODIFIER.desc", Translatable.translation$default(it, null, 1, null))
                           .withStyle(ChatFormatting.ITALIC),
                        FcText.INSTANCE.empty(),
                        FcText.INSTANCE.translate("fc.search.indirect")
                     )
                  )
                  else
                  CollectionsKt.listOf(
                     arrayOf(
                        FcText.INSTANCE
                           .translate("fc.search.behavior.ALWAYS.desc", Translatable.translation$default(it, null, 1, null))
                           .withStyle(arrayOf(ChatFormatting.YELLOW, ChatFormatting.ITALIC)),
                        FcText.INSTANCE.empty(),
                        FcText.INSTANCE.translate("fc.search.indirect")
                     )
                  )
               }
         )
      ),
      DONT_HOLD_MODIFIER(
         true,
         { it: SearchConfig.Modifier ->
            !it.test()
         },
         SuppliedFunctionSupplier<>(
            { 
               SearchConfig.Companion.INSTANCE.modifier.get() as SearchConfig.Modifier
            },
            { it: SearchConfig.Modifier ->
               if (it.test())
                  CollectionsKt.listOf(
                     arrayOf(
                        FcText.INSTANCE
                           .translate("fc.search.behavior.DONT_HOLD_MODIFIER.desc", Translatable.translation$default(it, null, 1, null))
                           .withStyle(arrayOf(ChatFormatting.YELLOW, ChatFormatting.ITALIC)),
                        FcText.INSTANCE.empty(),
                        FcText.INSTANCE.translate("fc.search.indirect")
                     )
                  )
                  else
                  CollectionsKt.listOf(
                     arrayOf(
                        FcText.INSTANCE
                           .translate("fc.search.behavior.NEVER.desc", Translatable.translation$default(it, null, 1, null))
                           .withStyle(ChatFormatting.ITALIC),
                        FcText.INSTANCE.empty(),
                        FcText.INSTANCE.translate("fc.search.indirect")
                     )
                  )
               }
         )
      ),
      ALWAYS(
         false,
         ConstPredicate<>(true),
         ConstFunction<>(
            CollectionsKt.listOf(
               arrayOf(
                  FcText.INSTANCE.translate("fc.search.behavior.ALWAYS.desc").withStyle(arrayOf(ChatFormatting.YELLOW, ChatFormatting.ITALIC)),
                  FcText.INSTANCE.empty(),
                  FcText.INSTANCE.translate("fc.search.indirect")
               )
            )
         )
      ),
      NEVER(
         false,
         ConstPredicate<>(false),
         ConstFunction<>(
            CollectionsKt.listOf(
               arrayOf(
                  FcText.INSTANCE.translate("fc.search.behavior.NEVER.desc").withStyle(ChatFormatting.ITALIC),
                  FcText.INSTANCE.empty(),
                  FcText.INSTANCE.translate("fc.search.indirect")
               )
            )
         )
      );

      public final val needsMod: Boolean
      private final val testModifier: Predicate<me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig.Modifier>
      private final val prefix: FunctionSupplier<me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig.Modifier, List<Component>>

      init {
         this.needsMod = needsMod
         this.testModifier = testModifier
         this.prefix = prefix
      }

      public fun willPassSearch(modifier: me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig.Modifier): Boolean {
         return this.testModifier.test(modifier)
      }

      public fun textPrefix(): Supplier<List<Component>> {
         return this.prefix as Supplier<java.util.List<Component>>
      }

      public override fun prefix(): String {
         return "fc.search.behavior"
      }

      public override fun translation(fallback: String?): MutableComponent {
         val var10000: FcText = FcText.INSTANCE
         val var10001: java.lang.String = this.translationKey()
         var var10002: java.lang.String = fallback
         if (fallback == null) {
            var10002 = this.name()
         }

         return var10000.translatableWithFallback(var10001, var10002, SearchConfig.Companion.INSTANCE.modifier.get().translation("fc.search.modifier.fallback"))
      }

      public override fun description(fallback: String?): MutableComponent {
         val var10000: FcText = FcText.INSTANCE
         val var10001: java.lang.String = this.descriptionKey()
         var var10002: java.lang.String = fallback
         if (fallback == null) {
            var10002 = ""
         }

         return var10000.translatableWithFallback(var10001, var10002, SearchConfig.Companion.INSTANCE.modifier.get().translation("fc.search.modifier.fallback"))
      }

      @JvmStatic
      fun getEntries(): EnumEntries<SearchConfig.SearchBehavior> {
         $ENTRIES
      }
   }
}
