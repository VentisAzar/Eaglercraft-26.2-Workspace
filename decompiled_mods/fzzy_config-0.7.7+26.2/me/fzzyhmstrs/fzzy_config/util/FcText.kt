package me.fzzyhmstrs.fzzy_config.util

import com.mojang.brigadier.Message
import java.util.Arrays
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.Font
import net.minecraft.locale.Language
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.ClickEvent.RunCommand
import net.minecraft.network.chat.HoverEvent.ShowText
import net.minecraft.resources.Identifier
import net.minecraft.util.FormattedCharSequence
import net.minecraft.world.level.ChunkPos

@SourceDebugExtension(["SMAP\nFcText.kt\nKotlin\n*S Kotlin\n*F\n+ 1 FcText.kt\nme/fzzyhmstrs/fzzy_config/util/FcText\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,565:1\n14048#2,2:566\n1#3:568\n*S KotlinDebug\n*F\n+ 1 FcText.kt\nme/fzzyhmstrs/fzzy_config/util/FcText\n*L\n90#1:566,2\n*E\n"])
public object FcText {
   internal final val regex: Regex = Regex("(?=\\p{Lu}\\p{Ll})")
   internal final val EMPTY: Component = INSTANCE.empty() as Component

   public fun translatable(key: String, vararg args: Any): MutableComponent {
      val var10000: MutableComponent = Component.translatable(key, Arrays.copyOf(args, args.length))
      return var10000
   }

   public fun translatableWithFallback(key: String, fallback: String?, vararg args: Any): MutableComponent {
      val var10000: MutableComponent = Component.translatableWithFallback(key, fallback, Arrays.copyOf(args, args.length))
      return var10000
   }

   public fun stringified(key: String, vararg args: Any): MutableComponent {
      val var10000: MutableComponent = Component.translatableEscape(key, Arrays.copyOf(args, args.length))
      return var10000
   }

   public fun literal(text: String): MutableComponent {
      val var10000: MutableComponent = Component.literal(text)
      return var10000
   }

   public fun empty(): MutableComponent {
      val var10000: MutableComponent = Component.empty()
      return var10000
   }

   public fun appended(baseText: MutableComponent, vararg appended: Component): MutableComponent {
      for (`element$iv` in appended) {
         baseText.append((Component)`element$iv`)
      }

      return baseText
   }

   public fun Identifier.text(): Component {
      val var10000: Component = Component.translationArg(`$this$text`)
      return var10000
   }

   public fun UUID.text(): Component {
      val var10000: Component = Component.translationArg(`$this$text`)
      return var10000
   }

   public fun Date.text(): Component {
      val var10000: Component = Component.translationArg(`$this$text`)
      return var10000
   }

   public fun Message.text(): Component {
      val var10000: Component = Component.translationArg(`$this$text`)
      return var10000
   }

   public fun ChunkPos.text(): Component {
      val var10000: Component = Component.translationArg(`$this$text`)
      return var10000
   }

   public fun String.lit(): MutableComponent {
      return this.literal(`$this$lit`)
   }

   public fun String.translate(vararg args: Any): MutableComponent {
      return this.translatable(`$this$translate`, Arrays.copyOf(args, args.length))
   }

   public fun Any?.translation(fallback: String): MutableComponent {
      val var10000: MutableComponent
      if (`$this$translation` is Translatable) {
         if ((`$this$translation` as Translatable).hasTranslation()) {
            var10000 = Translatable.translation$default(`$this$translation` as Translatable, null, 1, null)
         } else {
            val var3: MutableComponent = this.translatable(fallback).withStyle(ChatFormatting.ITALIC)
            var10000 = var3
         }
      } else {
         var10000 = this.translatable(fallback).withStyle(ChatFormatting.ITALIC)
      }

      return var10000
   }

   public fun Any?.transLit(literalFallback: String = ""): MutableComponent {
      val var10000: MutableComponent
      if (`$this$transLit` is Translatable) {
         if ((`$this$transLit` as Translatable).hasTranslation()) {
            var10000 = Translatable.translation$default(`$this$transLit` as Translatable, null, 1, null)
         } else {
            val var3: MutableComponent = this.literal(literalFallback).withStyle(ChatFormatting.ITALIC)
            var10000 = var3
         }
      } else if (!(literalFallback == "")) {
         var10000 = this.literal(literalFallback).withStyle(ChatFormatting.ITALIC)
      } else {
         var10000 = this.literal(java.lang.String.valueOf(`$this$transLit`))
      }

      return var10000
   }

   public fun Any?.transSupplied(fallbackSupplier: Supplier<String>): MutableComponent {
      val var10000: MutableComponent
      if (`$this$transSupplied` is Translatable) {
         if ((`$this$transSupplied` as Translatable).hasTranslation()) {
            var10000 = Translatable.translation$default(`$this$transSupplied` as Translatable, null, 1, null)
         } else {
            val var10001: Any = fallbackSupplier.get()
            val fallback: MutableComponent = this.literal(var10001 as java.lang.String).withStyle(ChatFormatting.ITALIC)
            var10000 = fallback
         }
      } else {
         val var5: Any = fallbackSupplier.get()
         val var4: java.lang.String = var5 as java.lang.String
         if (!(var5 as java.lang.String == "")) {
            var10000 = this.literal(var4).withStyle(ChatFormatting.ITALIC)
         } else {
            var10000 = this.empty()
         }
      }

      return var10000
   }

   public fun Any?.description(fallback: String): Component {
      val var4: Component
      if (`$this$description` is Translatable) {
         val var10000: MutableComponent
         if ((`$this$description` as Translatable).hasDescription()) {
            var10000 = Translatable.description$default(`$this$description` as Translatable, null, 1, null)
         } else {
            val var3: MutableComponent = this.translatable(fallback).withStyle(ChatFormatting.ITALIC)
            var10000 = var3
         }

         var4 = var10000 as Component
      } else {
         val var5: MutableComponent = this.translatable(fallback).withStyle(ChatFormatting.ITALIC)
         var4 = var5 as Component
      }

      return var4
   }

   public fun Any?.descLit(literalFallback: String = ""): Component {
      val var4: Component
      if (`$this$descLit` is Translatable) {
         val var10000: MutableComponent
         if ((`$this$descLit` as Translatable).hasDescription()) {
            var10000 = Translatable.description$default(`$this$descLit` as Translatable, null, 1, null)
         } else {
            val var3: MutableComponent = this.literal(literalFallback).withStyle(ChatFormatting.ITALIC)
            var10000 = var3
         }

         var4 = var10000 as Component
      } else if (!(literalFallback == "")) {
         val var5: MutableComponent = this.literal(literalFallback).withStyle(ChatFormatting.ITALIC)
         var4 = var5 as Component
      } else {
         var4 = this.empty() as Component
      }

      return var4
   }

   public fun Any?.descSupplied(fallbackSupplier: Supplier<String>): MutableComponent {
      val var10000: MutableComponent
      if (`$this$descSupplied` is Translatable) {
         if ((`$this$descSupplied` as Translatable).hasDescription()) {
            var10000 = Translatable.description$default(`$this$descSupplied` as Translatable, null, 1, null)
         } else {
            val var10001: Any = fallbackSupplier.get()
            val fallback: MutableComponent = this.literal(var10001 as java.lang.String).withStyle(ChatFormatting.ITALIC)
            var10000 = fallback
         }
      } else {
         val var5: Any = fallbackSupplier.get()
         val var4: java.lang.String = var5 as java.lang.String
         if (!(var5 as java.lang.String == "")) {
            var10000 = this.literal(var4).withStyle(ChatFormatting.ITALIC)
         } else {
            var10000 = this.empty()
         }
      }

      return var10000
   }

   internal fun Any?.prefix(fallback: String): Component? {
      if (`$this$prefix` is Translatable && (`$this$prefix` as Translatable).hasPrefix()) {
         return Translatable.prefix$default(`$this$prefix` as Translatable, null, 1, null) as Component
      } else {
         return if (PortingUtils.INSTANCE.langKeyExists(fallback)) this.translatable(fallback).withStyle(ChatFormatting.ITALIC) as Component else null
      }
   }

   internal fun Any?.prefixLit(literalFallback: String = ...): Component? {
      if (`$this$prefixLit` is Translatable && (`$this$prefixLit` as Translatable).hasPrefix()) {
         return (`$this$prefixLit` as Translatable).prefix(literalFallback) as Component
      } else {
         return if (!(literalFallback == "")) this.literal(literalFallback).withStyle(ChatFormatting.ITALIC) as Component else null
      }
   }

   internal fun Any?.prefixSupplied(fallbackSupplier: Supplier<String>): MutableComponent? {
      if (`$this$prefixSupplied` is Translatable && (`$this$prefixSupplied` as Translatable).hasPrefix()) {
         return (`$this$prefixSupplied` as Translatable).prefix(fallbackSupplier.get() as java.lang.String)
      } else {
         val var10000: Any = fallbackSupplier.get()
         return if (!(var10000 as java.lang.String == "")) this.literal(var10000 as java.lang.String).withStyle(ChatFormatting.ITALIC) else null
      }
   }

   public fun MutableComponent.command(command: String): MutableComponent {
      val var10000: MutableComponent = `$this$command`.withStyle({ s: Style ->
         s.withClickEvent(RunCommand(`$command`) as ClickEvent)
      })
      return var10000
   }

   public fun MutableComponent.tooltip(tooltip: Component): MutableComponent {
      val var10000: MutableComponent = `$this$tooltip`.withStyle({ s: Style ->
         s.withHoverEvent(ShowText(`$tooltip`) as HoverEvent)
      })
      return var10000
   }

   public fun MutableComponent.underline(): MutableComponent {
      val var10000: MutableComponent = `$this$underline`.withStyle(ChatFormatting.UNDERLINE)
      return var10000
   }

   public fun MutableComponent.bold(): MutableComponent {
      val var10000: MutableComponent = `$this$bold`.withStyle(ChatFormatting.BOLD)
      return var10000
   }

   public fun MutableComponent.italic(): MutableComponent {
      val var10000: MutableComponent = `$this$italic`.withStyle(ChatFormatting.ITALIC)
      return var10000
   }

   public fun MutableComponent.strikethrough(): MutableComponent {
      val var10000: MutableComponent = `$this$strikethrough`.withStyle(ChatFormatting.STRIKETHROUGH)
      return var10000
   }

   public fun MutableComponent.colored(color: Int): MutableComponent {
      val var10000: MutableComponent = `$this$colored`.withStyle({ s: Style ->
         s.withColor(`$color`)
      })
      return var10000
   }

   public fun Component.isEmpty(): Boolean {
      val var10000: java.lang.String = `$this$isEmpty`.getString()
      return var10000.length() == 0
   }

   public fun Component.isNotEmpty(): Boolean {
      val var10000: java.lang.String = `$this$isNotEmpty`.getString()
      return var10000.length() > 0
   }

   public fun toLinebreakText(texts: List<Component>): MutableComponent {
      if (texts.isEmpty()) {
         return this.empty()
      } else {
         var text: MutableComponent = null

         for (message in texts) {
            if (text == null) {
               text = message.copy()
            }
         }

         var var10000: MutableComponent = text
         if (text == null) {
            var10000 = this.empty()
         }

         return var10000
      }
   }

   public fun trim(text: Component, width: Int, textRenderer: Font): FormattedCharSequence {
      val var10000: FormattedText = textRenderer.substrByWidth(text as FormattedText, width - textRenderer.width(CommonComponents.ELLIPSIS as FormattedText))
      val var7: FormattedCharSequence = Language.getInstance().getVisualOrder(FormattedText.composite(arrayOf(var10000, CommonComponents.ELLIPSIS)))
      return var7
   }

   public fun concat(str: String, str2: String): String {
      val builder: StringBuilder = StringBuilder(str)
      builder.append(str2)
      val var10000: java.lang.String = builder.toString()
      return var10000
   }

   public fun concat(str: String, str2: String, str3: String): String {
      val builder: StringBuilder = StringBuilder(str)
      builder.append(str2)
      builder.append(str3)
      val var10000: java.lang.String = builder.toString()
      return var10000
   }

   public fun concat(str: String, str2: String, str3: String, str4: String): String {
      val builder: StringBuilder = StringBuilder(str)
      builder.append(str2)
      builder.append(str3)
      builder.append(str4)
      val var10000: java.lang.String = builder.toString()
      return var10000
   }

   public fun String.capital(): Component {
      val var10001: java.lang.String = `$this$capital`.toLowerCase(Locale.ROOT)
      return this.lit(
         CollectionsKt.joinToString$default(
            StringsKt.split$default(StringsKt.replace$default(var10001, '_', ' ', false, 4, null), charArrayOf(' '), false, 0, 6, null),
            " ",
            null,
            null,
            0,
            null,
            { it: java.lang.String ->
               var var10: java.lang.String
               if (it.length() > 0) {
                  val var10000: StringBuilder = StringBuilder()
                  var10 = java.lang.String.valueOf(it.charAt(0))
                  var10 = var10.toUpperCase(Locale.ROOT)
                  val var9: StringBuilder = var10000.append((Object)var10)
                  val var10001: java.lang.String = it.substring(1)
                  var10 = var9.append(var10001).toString()
               } else {
                  var10 = it
               }

               var10 as java.lang.CharSequence
            },
            30,
            null
         )
      ) as Component
   }

   public fun joinToText(texts: List<Component>, separator: Component): Component {
      if (texts.isEmpty()) {
         return this.empty() as Component
      } else if (texts.size() == 1) {
         return texts.get(0) as Component
      } else {
         var var10000: MutableComponent = (texts.get(0) as Component).copy()
         var t: MutableComponent = var10000
         var i: Int = 1
         val var5: Int = CollectionsKt.getLastIndex(texts)
         if (1 <= var5) {
            while (true) {
               var10000 = t.append(separator)
               var10000 = var10000.append(texts.get(i) as Component)
               t = var10000
               if (i == var5) {
                  break
               }

               i++
            }
         }

         return t as Component
      }
   }

   public fun orList(list: List<Component>): Component {
      return this.orList(list, 0)
   }

   private fun orList(list: List<Component>, currentIndex: Int): Component {
      if (list.isEmpty()) {
         return this.empty() as Component
      } else {
         return if (currentIndex == list.size() - 1)
            list.get(currentIndex) as Component
            else
            (
               if (currentIndex == list.size() - 2)
                  this.translatable("fzzy_config.text.or_2", list.get(currentIndex), this.orList(list, currentIndex + 1)) as Component
                  else
                  this.translatable("fzzy_config.text.or_3", list.get(currentIndex), this.orList(list, currentIndex + 1)) as Component
            )
         }
   }

   public fun andList(list: List<Component>): Component {
      return this.andList(list, 0)
   }

   private fun andList(list: List<Component>, currentIndex: Int): Component {
      if (list.isEmpty()) {
         return this.empty() as Component
      } else {
         return if (currentIndex == list.size() - 1)
            list.get(currentIndex) as Component
            else
            (
               if (currentIndex == list.size() - 2)
                  this.translatable("fzzy_config.text.and_2", list.get(currentIndex), this.andList(list, currentIndex + 1)) as Component
                  else
                  this.translatable("fzzy_config.text.or_3", list.get(currentIndex), this.andList(list, currentIndex + 1)) as Component
            )
         }
   }

   public fun createTooltipString(tt: List<FormattedCharSequence>): String {
      val builder: StringBuilder = StringBuilder()

      for (tip in tt) {
         tip.accept({ var1: Int, var2: Style, codepoint: Int ->
            `$builder`.appendCodePoint(codepoint)
            true
         })
         builder.append(". ")
      }

      val var10000: java.lang.String = builder.toString()
      return var10000
   }
}
