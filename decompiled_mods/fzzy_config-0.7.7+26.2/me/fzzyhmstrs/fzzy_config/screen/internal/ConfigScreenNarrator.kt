package me.fzzyhmstrs.fzzy_config.screen.internal

import com.google.common.collect.Maps
import java.util.ArrayList
import java.util.Comparator
import java.util.HashSet
import java.util.Locale
import java.util.TreeMap
import java.util.function.Consumer
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenNarrator.Companion##Lambda_0_35
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.narration.NarrationThunk
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.util.StringDecomposer

@SourceDebugExtension(["SMAP\nConfigScreenNarrator.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigScreenNarrator.kt\nme/fzzyhmstrs/fzzy_config/screen/internal/ConfigScreenNarrator\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n+ 3 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n*L\n1#1,152:1\n11693#2:153\n12040#2,3:154\n221#3,2:157\n*S KotlinDebug\n*F\n+ 1 ConfigScreenNarrator.kt\nme/fzzyhmstrs/fzzy_config/screen/internal/ConfigScreenNarrator\n*L\n25#1:153\n25#1:154,3\n90#1:157,2\n*E\n"])
internal class ConfigScreenNarrator(vararg narrateOnceStrings: String) {
   private final val narrateOnce: Set<String>
   private final val narrations: MutableMap<
      me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenNarrator.PartIndex,
      me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenNarrator.Message
   >
   private final var currentMessageIndex: Int
   private final var seenOnce: MutableSet<String>

   init {
      val `destination$iv$iv`: java.util.Collection = ArrayList(narrateOnceStrings.length)

      for (`item$iv$iv` in narrateOnceStrings) {
         val var10000: java.lang.String = `item$iv$iv`.toLowerCase(Locale.ROOT)
         `destination$iv$iv`.add(var10000)
      }

      this.narrateOnce = CollectionsKt.toSet(`destination$iv$iv` as java.util.List)
      val var14: TreeMap = Maps.newTreeMap(Comparator.comparing({ p0: Any ->
         `$tmp0`(p0) as NarratedElementType
      }).thenComparing({ p0: Any ->
         `$tmp0`(p0) as Int
      }))
      this.narrations = var14
      this.seenOnce = HashSet<>()
   }

   public fun resetNarrateOnce() {
      this.seenOnce.clear()
   }

   public fun buildNarrations(builderConsumer: Consumer<NarrationElementOutput>) {
      val var2: Int = this.currentMessageIndex++
      builderConsumer.accept(ConfigScreenNarrator.MessageBuilder(0))
   }

   public fun buildNarratorText(includeUnchanged: Boolean): String {
      val stringBuilder: StringBuilder = StringBuilder()
      val consumer: Consumer = object : Consumer<String> {
         private final var first: Boolean = true
         private final val seen: MutableSet<String> = HashSet() as java.util.Set

         public open fun accept(string: String) {
            if (!this.first) {
               stringBuilder.append(". ")
            }

            val var10000: java.lang.String = string.toLowerCase(Locale.ROOT)
            if (!this.seen.contains(var10000) && !ConfigScreenNarrator.this.seenOnce.contains(var10000)) {
               this.seen.add(var10000)
               if (ConfigScreenNarrator.this.narrateOnce.contains(var10000)) {
                  ConfigScreenNarrator.this.seenOnce.add(var10000)
               }

               this.first = false
               stringBuilder.append(string)
            }
         }
      }

      for (`element$iv` in this.narrations.entrySet()) {
         val index: ConfigScreenNarrator.PartIndex = `element$iv`.getKey() as ConfigScreenNarrator.PartIndex
         val message: ConfigScreenNarrator.Message = `element$iv`.getValue() as ConfigScreenNarrator.Message
         if (message.index == this.currentMessageIndex && (includeUnchanged || !message.used)) {
            message.narration.getText(consumer)
            message.used = true
         }
      }

      val var10000: java.lang.String = stringBuilder.toString()
      return var10000
   }

   private companion object {
      private fun printNarration(narration: NarrationThunk<*>): String {
         val builder: StringBuilder = StringBuilder()
         narration.getText(builder.me/fzzyhmstrs/fzzy_config/screen/internal/ConfigScreenNarrator$Companion##Lambda_0_35(builder))
         val var10000: java.lang.String = builder.toString()
         return var10000
      }
   }

   @Environment(EnvType.CLIENT)
   private class Message {
      public final var narration: NarrationThunk<*>
         internal set

      public final var index: Int
         internal set

      public final var used: Boolean
         internal set

      init {
         val var10001: NarrationThunk = NarrationThunk.EMPTY
         this.narration = var10001
         this.index = -1
      }

      public fun setNarration(index: Int, narration: NarrationThunk<*>): me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenNarrator.Message {
         if (!(this.narration == narration)) {
            this.narration = narration
            this.used = false
         } else if (this.index + 1 != index) {
            this.used = false
         }

         this.index = index
         return this
      }

      public override fun toString(): String {
         return "Message(narration=${ConfigScreenNarrator.Companion.printNarration(this.narration)}, index=${this.index}, used=${this.used})"
      }
   }

   @Environment(EnvType.CLIENT)
   public inner class MessageBuilder internal constructor(depth: Int) : NarrationElementOutput {
      private final val depth: Int

      init {
         this.depth = depth
      }

      public open fun add(part: NarratedElementType, narration: NarrationThunk<*>) {
         ConfigScreenNarrator.this.narrations.computeIfAbsent(ConfigScreenNarrator.PartIndex(part, this.depth), { p0: Any ->
            `$tmp0`(p0) as ConfigScreenNarrator.Message
         }).setNarration(ConfigScreenNarrator.this.currentMessageIndex, narration)
      }

      public open fun add(part: NarratedElementType, text: Component) {
         val var10002: NarrationThunk = NarrationThunk.from(StringDecomposer.getPlainText(text as FormattedText))
         this.add(part, var10002)
      }

      public open fun add(part: NarratedElementType, vararg texts: Component) {
         val collector: StringBuilder = StringBuilder()

         for (text in texts) {
            collector.append(StringDecomposer.getPlainText(text as FormattedText))
            collector.append(" ")
         }

         val var10002: NarrationThunk = NarrationThunk.from(collector.toString())
         this.add(part, var10002)
      }

      public open fun nest(): NarrationElementOutput {
         return ConfigScreenNarrator.this.MessageBuilder(this.depth + 1)
      }
   }

   private data class PartIndex(part: NarratedElementType, depth: Int) {
      public final val part: NarratedElementType
      public final val depth: Int

      init {
         this.part = part
         this.depth = depth
      }

      public operator fun component1(): NarratedElementType {
         return this.part
      }

      public operator fun component2(): Int {
         return this.depth
      }

      public fun copy(part: NarratedElementType = this.part, depth: Int = this.depth): me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreenNarrator.PartIndex {
         return ConfigScreenNarrator.PartIndex(part, depth)
      }

      public override fun toString(): String {
         return "PartIndex(part=${this.part}, depth=${this.depth})"
      }

      public override fun hashCode(): Int {
         return this.part.hashCode() * 31 + Integer.hashCode(this.depth)
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is ConfigScreenNarrator.PartIndex
               && this.part === (other as ConfigScreenNarrator.PartIndex).part
               && this.depth == (other as ConfigScreenNarrator.PartIndex).depth
            }
      }
   }
}
