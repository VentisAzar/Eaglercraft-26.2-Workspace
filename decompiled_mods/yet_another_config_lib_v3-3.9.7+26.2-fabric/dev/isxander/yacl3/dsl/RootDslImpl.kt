package dev.isxander.yacl3.dsl

import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.OptionGroup
import dev.isxander.yacl3.api.YetAnotherConfigLib
import dev.isxander.yacl3.api.YetAnotherConfigLib.Builder
import dev.isxander.yacl3.gui.YACLScreen
import java.util.LinkedHashMap
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.network.chat.Component

@SourceDebugExtension(["SMAP\nImpl.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Impl.kt\ndev/isxander/yacl3/dsl/RootDslImpl\n+ 2 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n+ 3 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 4 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,310:1\n507#2,7:311\n221#3,2:318\n1#4:320\n*S KotlinDebug\n*F\n+ 1 Impl.kt\ndev/isxander/yacl3/dsl/RootDslImpl\n*L\n88#1:311,7\n89#1:318,2\n*E\n"])
public class RootDslImpl(rootId: String) : RootDsl, Buildable<YetAnotherConfigLib> {
   public open val rootId: String
   public open val rootKey: String
   public open val thisRoot: CompletableFuture<YetAnotherConfigLib>
   public open val built: CompletableFuture<YetAnotherConfigLib>
   private final val builder: Builder
   private final val categoryFutures: MutableMap<String, CompletableFuture<CategoryDsl>>
   public open val categories: ParentRegistrar<ConfigCategory, CategoryDsl, ParentRegistrar<OptionGroup, GroupDsl, OptionRegistrar>>

   init {
      this.rootId = rootId
      this.rootKey = "yacl3.config.${this.rootId}"
      this.thisRoot = CompletableFuture<>()
      this.built = this.thisRoot
      this.builder = YetAnotherConfigLib.createBuilder()
      this.categoryFutures = LinkedHashMap<>()
      this.builder.title(Component.translatable("${this.rootKey}.title") as Component)
      this.categories = ParentRegistrarImpl<>({ category: ConfigCategory, var2: java.lang.String ->
         `this$0`.builder.category(category)
         Unit.INSTANCE
      }, { id: java.lang.String ->
         val var2: CategoryDslImpl = CategoryDslImpl(id, `this$0`)
         `this$0`.createFuture(id).complete(var2)
         var2 as CategoryDsl
      }, { id: java.lang.String ->
         val var10000: CompletableFuture = `this$0`.createFuture(id).thenCompose({ p0: Any ->
            `$tmp0`(p0) as CompletionStage
         })
         var10000
      }, { id: java.lang.String ->
         val var10000: CompletableFuture = `this$0`.createFuture(id).thenApply({ p0: Any ->
            `$tmp0`(p0) as ParentRegistrar
         })
         var10000
      })
   }

   private fun createFuture(id: String): CompletableFuture<CategoryDsl> {
      val var10000: Any = this.categoryFutures.computeIfAbsent(id, { p0: Any ->
         `$tmp0`(p0) as CompletableFuture
      })
      return var10000 as CompletableFuture<CategoryDsl>
   }

   public override fun title(component: Component) {
      this.builder.title(component)
   }

   public override fun title(block: () -> Component) {
      this.title(block() as Component)
   }

   public override fun screenInit(block: () -> Unit) {
      this.builder.screenInit({ it: YACLScreen ->
         `$block`()
      })
   }

   public override fun save(block: () -> Unit) {
      this.builder.save({ 
         `$block`()
      })
   }

   public open fun build(): YetAnotherConfigLib {
      val var1: YetAnotherConfigLib = this.builder.build()
      this.thisRoot.complete(var1)
      this.checkUnresolvedFutures()
      return var1
   }

   private fun checkUnresolvedFutures() {
      val `$this$forEach$iv`: java.util.Map = this.categoryFutures
      val `result$iv`: LinkedHashMap = LinkedHashMap()

      for (it in `$this$forEach$iv`.entrySet()) {
         if (!(it.getValue() as CompletableFuture).isDone()) {
            `result$iv`.put(it.getKey(), it.getValue())
         }
      }

      for (var11 in `result$iv`.entrySet()) {
         ImplKt.access$getLOGGER$p().error("Future category ${var11.getKey()} was referenced but was never built.")
      }
   }
}
