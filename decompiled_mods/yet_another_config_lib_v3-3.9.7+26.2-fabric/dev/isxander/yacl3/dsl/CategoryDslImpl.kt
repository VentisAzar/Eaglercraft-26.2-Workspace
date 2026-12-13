package dev.isxander.yacl3.dsl

import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionGroup
import dev.isxander.yacl3.api.ConfigCategory.Builder
import java.util.LinkedHashMap
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.network.chat.Component

@SourceDebugExtension(["SMAP\nImpl.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Impl.kt\ndev/isxander/yacl3/dsl/CategoryDslImpl\n+ 2 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n+ 3 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 4 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 5 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n*L\n1#1,310:1\n507#2,7:311\n507#2,7:320\n221#3,2:318\n221#3,2:327\n1#4:329\n14060#5,2:330\n*S KotlinDebug\n*F\n+ 1 Impl.kt\ndev/isxander/yacl3/dsl/CategoryDslImpl\n*L\n150#1:311,7\n152#1:320,7\n151#1:318,2\n153#1:327,2\n140#1:330,2\n*E\n"])
public class CategoryDslImpl(categoryId: String, parent: RootDsl) : CategoryDsl {
   public open val categoryId: String
   private final val parent: RootDsl
   public open val categoryKey: String
   public open val thisCategory: CompletableFuture<ConfigCategory>
   public open val built: CompletableFuture<ConfigCategory>
   private final val builder: Builder
   private final val groupFutures: MutableMap<String, CompletableFuture<GroupDsl>>
   private final val rootOptFutures: MutableMap<String, CompletableFuture<Option<*>>>
   public open val groups: ParentRegistrar<OptionGroup, GroupDsl, OptionRegistrar>
   public open val rootOptions: OptionRegistrar

   init {
      this.categoryId = categoryId
      this.parent = parent
      this.categoryKey = "${this.parent.rootKey}.category.${this.categoryId}"
      this.thisCategory = CompletableFuture<>()
      this.built = this.thisCategory
      this.builder = ConfigCategory.createBuilder()
      this.groupFutures = LinkedHashMap<>()
      this.rootOptFutures = LinkedHashMap<>()
      this.builder.name(Component.translatable(this.categoryKey) as Component)
      this.groups = ParentRegistrarImpl<>({ group: OptionGroup, var2: java.lang.String ->
         `this$0`.builder.group(group)
         Unit.INSTANCE
      }, { id: java.lang.String ->
         val var2: GroupDslImpl = GroupDslImpl(id, `this$0`)
         `this$0`.createGroupFuture(id).complete(var2)
         var2 as GroupDsl
      }, { id: java.lang.String ->
         val var10000: CompletableFuture = `this$0`.createGroupFuture(id).thenCompose({ p0: Any ->
            `$tmp0`(p0) as CompletionStage
         })
         var10000
      }, { id: java.lang.String ->
         val var10000: CompletableFuture = `this$0`.createGroupFuture(id).thenApply({ p0: Any ->
            `$tmp0`(p0) as OptionRegistrar
         })
         var10000
      })
      this.rootOptions = OptionRegistrarImpl({ option: Option, id: java.lang.String ->
         val var3: ConfigCategory.Builder = `this$0`.builder.option(option)
         `this$0`.createRootOptFuture(id).complete(option)
         Unit.INSTANCE
      }, { id: java.lang.String ->
         `this$0`.createRootOptFuture(id)
      }, "${this.categoryKey}.root")
   }

   private fun createGroupFuture(id: String): CompletableFuture<GroupDsl> {
      val var10000: Any = this.groupFutures.computeIfAbsent(id, { p0: Any ->
         `$tmp0`(p0) as CompletableFuture
      })
      return var10000 as CompletableFuture<GroupDsl>
   }

   private fun createRootOptFuture(id: String): CompletableFuture<Option<*>> {
      val var10000: Any = this.rootOptFutures.computeIfAbsent(id, { p0: Any ->
         `$tmp0`(p0) as CompletableFuture
      })
      return var10000 as CompletableFuture<Option<?>>
   }

   public override fun name(component: Component) {
      this.builder.name(component)
   }

   public override fun name(block: () -> Component) {
      this.name(block() as Component)
   }

   public override fun tooltip(block: (TextLineBuilderDsl) -> Unit) {
      this.builder.tooltip(TextLineBuilderDsl.Companion.createText(block))
   }

   public override fun tooltip(vararg component: Component) {
      this.tooltip({ $this$tooltip: TextLineBuilderDsl ->
         for (`element$iv` in `$component`) {
            `$this$tooltip`.unaryPlus((Component)`element$iv`)
         }

         Unit.INSTANCE
      })
   }

   public open fun build(): ConfigCategory {
      val var1: ConfigCategory = this.builder.build()
      this.thisCategory.complete(var1)
      this.checkUnresolvedFutures()
      return var1
   }

   private fun checkUnresolvedFutures() {
      var `$this$forEach$iv`: java.util.Map = this.groupFutures
      var `result$iv`: LinkedHashMap = LinkedHashMap()

      for (it in `$this$forEach$iv`.entrySet()) {
         if (!(it.getValue() as CompletableFuture).isDone()) {
            `result$iv`.put(it.getKey(), it.getValue())
         }
      }

      for (var17 in `result$iv`.entrySet()) {
         ImplKt.access$getLOGGER$p().error("Future group ${this.categoryId}/${var17.getKey()} was referenced but was never built.")
      }

      `$this$forEach$iv` = this.rootOptFutures
      `result$iv` = LinkedHashMap()

      for (var21 in `$this$forEach$iv`.entrySet()) {
         if (!(var21.getValue() as CompletableFuture).isDone()) {
            `result$iv`.put(var21.getKey(), var21.getValue())
         }
      }

      for (var19 in `result$iv`.entrySet()) {
         ImplKt.access$getLOGGER$p().error("Future option ${this.categoryId}/root/${var19.getKey()} was referenced but was never built.")
      }
   }
}
