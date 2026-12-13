package me.fzzyhmstrs.fzzy_config.screen.internal

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.ArrayList
import java.util.SortedMap
import java.util.Map.Entry
import java.util.function.BiFunction
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import net.minecraft.network.chat.Component

@SourceDebugExtension(["SMAP\nConfigRootUpdateManager.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigRootUpdateManager.kt\nme/fzzyhmstrs/fzzy_config/screen/internal/ConfigRootUpdateManager\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,81:1\n1807#2,3:82\n1807#2,3:85\n1807#2,3:88\n1391#2:91\n1480#2,5:92\n*S KotlinDebug\n*F\n+ 1 ConfigRootUpdateManager.kt\nme/fzzyhmstrs/fzzy_config/screen/internal/ConfigRootUpdateManager\n*L\n20#1:82,3\n44#1:85,3\n54#1:88,3\n79#1:91\n79#1:92,5\n*E\n"])
public class ConfigRootUpdateManager : ConfigBaseUpdateManager {
   private final var managers: MutableList<ConfigBaseUpdateManager> = ArrayList() as java.util.List

   public fun addChild(manager: ConfigBaseUpdateManager) {
      this.managers.add(manager)
   }

   public override fun hasChanges(): Boolean {
      val `$this$any$iv`: java.lang.Iterable = this.managers
      var var10000: Boolean
      if (this.managers is java.util.Collection && this.managers.isEmpty()) {
         var10000 = false
      } else {
         val var3: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var3.hasNext()) {
               var10000 = false
               break
            }

            if ((var3.next() as ConfigBaseUpdateManager).hasChanges()) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   public override fun changeCount(): Int {
      var count: Int = 0

      for (manager in this.managers) {
         count += manager.changeCount()
      }

      return count
   }

   public override fun apply(final: Boolean) {
      for (manager in this.managers) {
         manager.apply(var1)
      }
   }

   public override fun revert() {
      for (manager in this.managers) {
         manager.revert()
      }
   }

   public override fun hasRestores(scope: String): Boolean {
      val `$this$any$iv`: java.lang.Iterable = this.managers
      var var10000: Boolean
      if (this.managers is java.util.Collection && this.managers.isEmpty()) {
         var10000 = false
      } else {
         val var4: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var4.hasNext()) {
               var10000 = false
               break
            }

            if ((var4.next() as ConfigBaseUpdateManager).hasRestores(scope)) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   public override fun restore(scope: String) {
      for (manager in this.managers) {
         manager.restore(scope)
      }
   }

   public override fun hasChangeHistory(): Boolean {
      val `$this$any$iv`: java.lang.Iterable = this.managers
      var var10000: Boolean
      if (this.managers is java.util.Collection && this.managers.isEmpty()) {
         var10000 = false
      } else {
         val var3: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var3.hasNext()) {
               var10000 = false
               break
            }

            if ((var3.next() as ConfigBaseUpdateManager).hasChangeHistory()) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   public override fun changeHistory(): List<String> {
      val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
      val changes: SortedMap = MapsKt.sortedMapOf(arrayOfNulls(0))

      for (manager in this.managers) {
         val var5: java.util.Iterator = manager.getHistory().entrySet().iterator()

         while (var5.hasNext()) {
            for (var8 in ((var5.next() as Entry).getValue() as SortedMap).entrySet()) {
               val time: java.lang.Long = var8.getKey() as java.lang.Long
               val updates: Component = var8.getValue() as Component
               val var10000: java.util.List = changes.computeIfAbsent(time, { p0: Any ->
                  `$tmp0`(p0) as java.util.List
               })
               var10000.add(
                  "[${formatter.format(LocalDateTime.ofInstant(Instant.ofEpochMilli(time), ZoneId.systemDefault()))}]: <${manager.managerId()}> ${updates.getString()}"
               )
            }
         }
      }

      val var11: java.util.Collection = changes.values()
      return CollectionsKt.flatten(var11)
   }

   public override fun forwardsCount(): Int {
      var count: Int = 0

      for (manager in this.managers) {
         count += manager.forwardsCount()
      }

      return count
   }

   public override fun forwardHandlerEntries(): List<BiFunction<DynamicListWidget, Int, out me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry>> {
      val `$this$flatMapTo$iv$iv`: java.lang.Iterable = this.managers
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in `$this$flatMapTo$iv$iv`) {
         CollectionsKt.addAll(`destination$iv$iv`, (`element$iv$iv` as ConfigBaseUpdateManager).forwardHandlerEntries())
      }

      return `destination$iv$iv` as MutableList<BiFunction<DynamicListWidget, Integer, ? extends DynamicListWidget.Entry>>
   }
}
