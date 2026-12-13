package me.fzzyhmstrs.fzzy_config.screen.context

import java.util.LinkedHashMap
import java.util.Map.Entry
import java.util.function.UnaryOperator
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.screen.context.ContextAction.Builder

@SourceDebugExtension(["SMAP\nContextResultBuilder.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ContextResultBuilder.kt\nme/fzzyhmstrs/fzzy_config/screen/context/ContextResultBuilder\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n+ 4 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,157:1\n1#2:158\n493#3:159\n442#3:160\n493#3:165\n442#3:166\n1266#4,4:161\n1266#4,4:167\n*S KotlinDebug\n*F\n+ 1 ContextResultBuilder.kt\nme/fzzyhmstrs/fzzy_config/screen/context/ContextResultBuilder\n*L\n107#1:159\n107#1:160\n119#1:165\n119#1:166\n107#1:161,4\n119#1:167,4\n*E\n"])
public class ContextResultBuilder(position: Position) {
   private final var position: Position
   private final val actions: LinkedHashMap<String, MutableMap<ContextType, Builder>>

   init {
      this.position = position
      this.actions = LinkedHashMap<>()
   }

   public fun add(group: String, type: ContextType, builder: Builder) {
      val var10000: Any = this.actions.computeIfAbsent(group, { p0: Any ->
         `$tmp0`(p0) as java.util.Map
      })
      (var10000 as java.util.Map).put(type, builder)
   }

   public fun addAll(group: String, builders: Map<ContextType, Builder>) {
      this.actions.computeIfAbsent(group, { p0: Any ->
         `$tmp0`(p0) as java.util.Map
      }).putAll(builders)
   }

   public fun apply(group: String, type: ContextType, operator: UnaryOperator<Builder>) {
      var var8: ContextAction.Builder
      run label21@{
         val var10000: java.util.Map = this.actions.get(group)
         if (var10000 != null) {
            var8 = var10000.get(type) as ContextAction.Builder
            if (var8 != null) {
               var8 = operator.apply(var8)
               return@label21
            }
         }

         var8 = null
      }

      if (var8 != null) {
         this.add(group, type, var8)
      }
   }

   public fun apply(group: String, operator: UnaryOperator<MutableMap<ContextType, Builder>>) {
      var var10000: java.util.Map = this.actions.get(group)
      var10000 = if (var10000 != null) operator.apply(var10000) else null
      if (var10000 != null) {
         this.actions.put(group, var10000)
      }
   }

   public fun move(operator: UnaryOperator<Position>) {
      val var10001: Any = operator.apply(this.position)
      this.position = var10001 as Position
   }

   public fun isNotEmpty(): Boolean {
      return !this.actions.isEmpty()
   }

   public fun build(): Map<String, Map<ContextType, ContextAction>> {
      val `$this$mapValuesTo$iv$iv`: java.util.Map = this.actions
      val `destination$iv$iv`: java.util.Map = LinkedHashMap(MapsKt.mapCapacity(this.actions.size()))
      val `$this$associateByTo$iv$iv$iv`: java.lang.Iterable = `$this$mapValuesTo$iv$iv`.entrySet()
      val `destination$iv$iv$iv`: java.util.Map = `destination$iv$iv`

      for (`element$iv$iv$iv` in `$this$associateByTo$iv$iv$iv`) {
         val var10001: Any = (`element$iv$iv$iv` as Entry).getKey()
         val `$this$mapValues$iv`: java.util.Map = (`element$iv$iv$iv` as Entry).getValue() as java.util.Map
         val `destination$iv$ivx`: java.util.Map = LinkedHashMap(MapsKt.mapCapacity(`$this$mapValues$iv`.size()))
         val `$this$associateByTo$iv$iv$ivx`: java.lang.Iterable = `$this$mapValues$iv`.entrySet()
         val `destination$iv$iv$ivx`: java.util.Map = `destination$iv$ivx`

         for (`element$iv$iv$ivx` in `$this$associateByTo$iv$iv$ivx`) {
            `destination$iv$iv$ivx`.put((`element$iv$iv$ivx` as Entry).getKey(), ((`element$iv$iv$ivx` as Entry).getValue() as ContextAction.Builder).build())
         }

         `destination$iv$iv$iv`.put(var10001, `destination$iv$iv$ivx`)
      }

      return `destination$iv$iv$iv`
   }

   public fun flatBuild(): Map<ContextType, ContextAction> {
      val var1: Any = this.actions.entrySet().stream().collect({ 
         LinkedHashMap() as java.util.Map
      }, { p0: java.util.Map, p1: Any ->
         `$tmp0`(p0, p1)
      }, { m1: java.util.Map, m2: java.util.Map ->
         m1.putAll(m2)
      })
      return var1 as MutableMap<ContextType, ContextAction>
   }

   public fun position(): Position {
      return this.position
   }

   public companion object {
      public const val ENTRY: String = "entry"
      public const val COLLECTION: String = "collection"
      public const val CONFIG: String = "config"
   }
}
