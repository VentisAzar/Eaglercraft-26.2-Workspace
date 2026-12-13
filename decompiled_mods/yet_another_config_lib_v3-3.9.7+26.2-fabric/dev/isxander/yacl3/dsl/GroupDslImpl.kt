package dev.isxander.yacl3.dsl

import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.OptionGroup
import dev.isxander.yacl3.api.OptionGroup.Builder
import java.util.LinkedHashMap
import java.util.concurrent.CompletableFuture
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.network.chat.Component

@SourceDebugExtension(["SMAP\nImpl.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Impl.kt\ndev/isxander/yacl3/dsl/GroupDslImpl\n+ 2 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n+ 3 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 4 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,310:1\n507#2,7:311\n221#3,2:318\n1#4:320\n*S KotlinDebug\n*F\n+ 1 Impl.kt\ndev/isxander/yacl3/dsl/GroupDslImpl\n*L\n217#1:311,7\n218#1:318,2\n*E\n"])
public class GroupDslImpl(groupId: String, parent: CategoryDsl) : GroupDsl {
   public open val groupId: String
   private final val parent: CategoryDsl
   public open val groupKey: String
   public open val thisGroup: CompletableFuture<OptionGroup>
   public open val built: CompletableFuture<OptionGroup>
   private final val builder: Builder
   private final val optionFutures: MutableMap<String, CompletableFuture<Option<*>>>

   public open var collapsed: Boolean
      public open set(value) {
         this.collapsed = value
         this.builder.collapsed(value)
      }


   public open val options: OptionRegistrar

   init {
      this.groupId = groupId
      this.parent = parent
      this.groupKey = "${this.parent.categoryKey}.group.${this.groupId}"
      this.thisGroup = CompletableFuture<>()
      this.built = this.thisGroup
      this.builder = OptionGroup.createBuilder()
      this.optionFutures = LinkedHashMap<>()
      this.builder.name(Component.translatable(this.groupKey) as Component)
      this.collapsed = false
      this.options = OptionRegistrarImpl({ option: Option, id: java.lang.String ->
         val var3: OptionGroup.Builder = `this$0`.builder.option(option)
         `this$0`.createOptionFuture(id).complete(option)
         Unit.INSTANCE
      }, { id: java.lang.String ->
         `this$0`.createOptionFuture(id)
      }, this.groupKey)
   }

   private fun createOptionFuture(id: String): CompletableFuture<Option<*>> {
      val var10000: Any = this.optionFutures.computeIfAbsent(id, { p0: Any ->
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

   public override fun description(description: OptionDescription) {
      this.builder.description(description)
   }

   public override fun descriptionBuilder(block: (dev.isxander.yacl3.api.OptionDescription.Builder) -> Unit) {
      val var10000: OptionGroup.Builder = this.builder
      val var2: OptionDescription.Builder = OptionDescription.createBuilder()
      block(var2)
      var10000.description(var2.build())
   }

   public override fun dev.isxander.yacl3.api.OptionDescription.Builder.addDefaultText(lines: Int?) {
      ExtensionsKt.addDefaultText(`$this$addDefaultText`, "${this.groupKey}.description", lines)
   }

   public override fun collapsed(collapsed: Boolean) {
      this.collapsed = collapsed
   }

   public open fun build(): OptionGroup {
      val var1: OptionGroup = this.builder.build()
      this.thisGroup.complete(var1)
      this.checkUnresolvedFutures()
      return var1
   }

   private fun checkUnresolvedFutures() {
      val `$this$forEach$iv`: java.util.Map = this.optionFutures
      val `result$iv`: LinkedHashMap = LinkedHashMap()

      for (it in `$this$forEach$iv`.entrySet()) {
         if (!(it.getValue() as CompletableFuture).isDone()) {
            `result$iv`.put(it.getKey(), it.getValue())
         }
      }

      for (var11 in `result$iv`.entrySet()) {
         ImplKt.access$getLOGGER$p().error("Future option ${this.parent.categoryId}/${this.groupId}/${var11.getKey()} was referenced but was never built.")
      }
   }
}
