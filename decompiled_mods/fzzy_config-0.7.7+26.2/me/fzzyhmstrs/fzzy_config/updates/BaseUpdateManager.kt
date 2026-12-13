package me.fzzyhmstrs.fzzy_config.updates

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.SortedMap
import java.util.Map.Entry
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KCallable
import kotlin.reflect.KMutableProperty
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.entry.EntryKeyed
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImplClient
import me.fzzyhmstrs.fzzy_config.screen.internal.ConfigBaseUpdateManager
import net.minecraft.network.chat.Component

@SourceDebugExtension(["SMAP\nBaseUpdateManager.kt\nKotlin\n*S Kotlin\n*F\n+ 1 BaseUpdateManager.kt\nme/fzzyhmstrs/fzzy_config/updates/BaseUpdateManager\n+ 2 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n+ 3 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,166:1\n567#2:167\n552#2,6:168\n31#3:174\n*S KotlinDebug\n*F\n+ 1 BaseUpdateManager.kt\nme/fzzyhmstrs/fzzy_config/updates/BaseUpdateManager\n*L\n99#1:167\n99#1:168,6\n162#1:174\n*E\n"])
public open class BaseUpdateManager : UpdateManager, BasicValidationProvider {
   protected final var updateMap: LinkedHashMap<String, Updatable> = LinkedHashMap()
      internal set

   protected final var changeHistory: MutableMap<Updatable, SortedMap<Long, Component>> = LinkedHashMap() as java.util.Map
      internal set

   public override fun update(updatable: Updatable, updateMessage: Component) {
      this.updateMap.computeIfAbsent(updatable.getEntryKey(), { p0: Any ->
         `$tmp0`(p0) as Updatable
      })
      this.addUpdateMessage(updatable, updateMessage)
   }

   public override fun hasUpdate(scope: String): Boolean {
      val var10000: Updatable = this.updateMap.get(scope)
      return var10000 != null && var10000.popState()
   }

   public override fun getUpdate(scope: String): Updatable? {
      return this.updateMap.get(scope)
   }

   public override fun addUpdateMessage(key: Updatable, text: Component) {
      val var10000: Any = this.changeHistory.computeIfAbsent(key, { p0: Any ->
         `$tmp0`(p0) as SortedMap
      })
      val updateLog: SortedMap = var10000 as SortedMap
      var baseTime: Long = System.currentTimeMillis()

      while (updateLog.containsKey(baseTime)) {
         baseTime += 1L
      }

      updateLog.put(baseTime, text)
   }

   public fun getHistory(): Map<Updatable, SortedMap<Long, Component>> {
      return this.changeHistory
   }

   public override fun hasChangeHistory(): Boolean {
      return !this.changeHistory.isEmpty()
   }

   public override fun changeHistory(): List<String> {
      val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
      val list: java.util.List = ArrayList()
      val var3: java.util.Iterator = this.changeHistory.entrySet().iterator()

      while (var3.hasNext()) {
         for (var6 in ((var3.next() as Entry).getValue() as SortedMap).entrySet()) {
            val time: java.lang.Long = var6.getKey() as java.lang.Long
            val updates: Component = var6.getValue() as Component
            list.add("[${formatter.format(LocalDateTime.ofInstant(Instant.ofEpochMilli(time), ZoneId.systemDefault()))}]: ${updates.getString()}")
         }
      }

      return list
   }

   public override fun changeCount(): Int {
      val `$this$filterTo$iv$iv`: java.util.Map = this.updateMap
      val `destination$iv$iv`: java.util.Map = LinkedHashMap()

      for (`element$iv$iv` in `$this$filterTo$iv$iv`.entrySet()) {
         if ((`element$iv$iv`.getValue() as Updatable).peekState()) {
            `destination$iv$iv`.put(`element$iv$iv`.getKey(), `element$iv$iv`.getValue())
         }
      }

      return `destination$iv$iv`.size()
   }

   public override fun restoreCount(scope: String): Int {
      return 0
   }

   public override fun restore(scope: String) {
   }

   public override fun forwardsCount(): Int {
      return 0
   }

   public override fun forwardsHandler() {
   }

   public override fun revert() {
      for (var10000 in this.updateMap.values()) {
         (var10000 as Updatable).revert()
      }
   }

   public override fun revertLast() {
      val var10000: java.util.Set = this.updateMap.entrySet()

      for (var3 in CollectionsKt.reversed(var10000)) {
         var3 = (var3 as Entry).getValue()
         val update: Updatable = var3 as Updatable
         if ((var3 as Updatable).peekState()) {
            update.revert()
            return
         }
      }
   }

   public override fun apply(final: Boolean) {
   }

   public override fun flush(): List<String> {
      this.updateMap = LinkedHashMap<>()
      val updates: java.util.List = this.buildChangeHistoryLog()
      this.changeHistory = LinkedHashMap<>()
      return updates
   }

   private fun buildChangeHistoryLog(): List<String> {
      val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yy HH:mm")
      val list: java.util.List = ArrayList()

      for (var4 in this.changeHistory.entrySet()) {
         val updatable: Updatable = var4.getKey() as Updatable

         for (var8 in (var4.getValue() as SortedMap).entrySet()) {
            val time: java.lang.Long = var8.getKey() as java.lang.Long
            val updates: Component = var8.getValue() as Component
            val var10001: java.lang.String = updatable.getEntryKey()
            list.add(
               "Updated scope [$var10001] at [${formatter.format(LocalDateTime.ofInstant(Instant.ofEpochMilli(time), ZoneId.systemDefault()))}]: ${updates.getString()}"
            )
         }
      }

      return list
   }

   public fun applyKeys(config: Config) {
      val var10000: ConfigApiImpl = ConfigApiImpl.INSTANCE
      val var10002: java.lang.String = config.getId().toLanguageKey()
      var10000.walk$fzzy_config(
         config,
         var10002,
         (byte)1,
         { var0: Any, var1: java.lang.String, str: java.lang.String, v: Any, var4: KMutableProperty, var5: java.util.List, var6: java.util.List, var7: ConfigApiImpl.WalkCallback ->
            if (v is EntryKeyed) {
               (v as EntryKeyed).setEntryKey(str)
            }
         }
      )
   }

   public fun pushStates(config: Config) {
      val var10000: ConfigApiImpl = ConfigApiImpl.INSTANCE
      val var10002: java.lang.String = config.getId().toLanguageKey()
      var10000.walk$fzzy_config(
         config,
         var10002,
         (byte)1,
         { var0: Any, var1: java.lang.String, var2: java.lang.String, v: Any, var4: KMutableProperty, var5: java.util.List, var6: java.util.List, var7: ConfigApiImpl.WalkCallback ->
            if (v is Updatable) {
               (v as Updatable).pushState()
            }
         }
      )
   }

   public fun getValidation(input: Any?, inputType: KCallable<*>, fieldName: String, configScope: String, isClient: Boolean): me.fzzyhmstrs.fzzy_config.entry.Entry<
         *,
         *
      >? {
      var var9: me.fzzyhmstrs.fzzy_config.entry.Entry
      if (isClient) {
         val var10000: ConfigBaseUpdateManager = ConfigApiImplClient.INSTANCE.getScreenUpdateManager$fzzy_config(configScope)
         val `$this$nullCast$iv`: Any = if (var10000 != null) var10000.getUpdatableEntry(fieldName) else null
         var9 = (me.fzzyhmstrs.fzzy_config.entry.Entry)`$this$nullCast$iv`
         if (`$this$nullCast$iv` !is me.fzzyhmstrs.fzzy_config.entry.Entry) {
            var9 = null
         }

         var9 = var9
         if (var9 == null) {
            var9 = this.basicValidationStrategy(input, inputType, fieldName)
         }
      } else {
         var9 = this.basicValidationStrategy(input, inputType, fieldName)
      }

      return var9
   }
}
