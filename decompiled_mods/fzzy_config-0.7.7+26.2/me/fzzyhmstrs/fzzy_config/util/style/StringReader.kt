package me.fzzyhmstrs.fzzy_config.util.style

import java.util.ArrayList
import java.util.function.Predicate
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.util.StringRepresentable

@SourceDebugExtension(["SMAP\nStringReader.kt\nKotlin\n*S Kotlin\n*F\n+ 1 StringReader.kt\nme/fzzyhmstrs/fzzy_config/util/style/StringReader\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,166:1\n777#2:167\n873#2,2:168\n777#2:170\n873#2,2:171\n*S KotlinDebug\n*F\n+ 1 StringReader.kt\nme/fzzyhmstrs/fzzy_config/util/style/StringReader\n*L\n88#1:167\n88#1:168,2\n92#1:170\n92#1:171,2\n*E\n"])
public class StringReader(input: String, currentLine: Int = 1, last: Boolean = false) {
   private final val input: String
   private final var currentLine: Int
   public final val last: Boolean
   private final var currentIndex: Int
   private final var offset: Int

   init {
      this.input = input
      this.currentLine = currentLine
      this.last = last
   }

   public fun getLine(): Int {
      return this.currentLine
   }

   private fun setOffset(offset: Int): StringReader {
      this.offset = offset
      return this
   }

   public fun getColumn(): Int {
      return this.currentIndex + 1 + this.offset
   }

   public fun isEmpty(): Boolean {
      return this.input.length() == 0
   }

   public fun canRead(length: Int = 1): Boolean {
      return this.currentIndex + length <= this.input.length()
   }

   public fun peek(offset: Int = 0): Char {
      return this.input.charAt(this.currentIndex + offset)
   }

   public fun peekFromToFor(startIndex: Int, sequence: CharSequence): Int? {
      var i: Int = startIndex
      val var4: Int = this.input.length() - sequence.length()
      if (startIndex <= var4) {
         while (true) {
            val chrs: java.lang.CharSequence = this.input.subSequence(i, i + sequence.length())
            var match: Boolean = true
            var ii: Int = 0

            for (var8 in chrs.length()..ii) {
               if (chrs.charAt(ii) != sequence.charAt(ii)) {
                  match = false
               }
            }

            if (match) {
               return i
            }

            if (i == var4) {
               break
            }

            i++
         }
      }

      return null
   }

   public fun peekFromTo(startIndex: Int, predicate: Predicate<Char>): Int? {
      var i: Int = startIndex
      val var4: Int = StringsKt.getLastIndex(this.input)
      if (startIndex <= var4) {
         while (true) {
            if (predicate.test(this.input.charAt(i))) {
               return i
            }

            if (i == var4) {
               break
            }

            i++
         }
      }

      return null
   }

   public fun peekTo(predicate: Predicate<Char>): Int? {
      return this.peekFromTo(this.currentIndex, predicate)
   }

   public fun peekFor(sequence: CharSequence): Boolean {
      if (!this.canRead(sequence.length())) {
         return false
      } else {
         var i: Int = 0

         for (var3 in sequence.length()..i) {
            if (this.peek(i) != sequence.charAt(i)) {
               return false
            }
         }

         return true
      }
   }

   public fun peekToFor(sequence: CharSequence): Int? {
      return this.peekFromToFor(this.currentIndex, sequence)
   }

   public fun peekTotal(test: String): Boolean {
      return this.currentIndex == 0 && this.input == test
   }

   public fun <T : StringRepresentable> peekCandidate(candidates: List<T>): T? {
      if (!canRead$default(this, 0, 1, null)) {
         return null
      } else {
         val `$this$filter$iv`: java.lang.Iterable = candidates
         val `$i$f$filter`: java.util.Collection = ArrayList()

         for (`$i$f$filterTo` in `$this$filter$iv`) {
            if (this.canRead((`$i$f$filterTo` as StringRepresentable).getSerializedName().length())) {
               `$i$f$filter`.add(`$i$f$filterTo`)
            }
         }

         var c: java.util.List = `$i$f$filter` as java.util.List

         // $VF: Unable to resugar Kotlin loop from Java for loop
         var var14: Int = 0
         while (true) {
            if (this.canRead(var14 + 1) && c.size() > 1) break
            val var15: Char = this.peek(var14)
            val var18: java.lang.Iterable = c
            val `destination$iv$ivx`: java.util.Collection = ArrayList()

            for (var22 in var18) {
               if ((var22 as StringRepresentable).getSerializedName().charAt(var14) == var15) {
                  `destination$iv$ivx`.add(var22)
               }
            }

            c = `destination$iv$ivx` as java.util.List

            var14++
         }

         return (T)(CollectionsKt.firstOrNull(c) as StringRepresentable)
      }
   }

   public fun peekRemainingHas(predicate: Predicate<Char>): Boolean {
      var i: Int = this.currentIndex
      val var3: Int = StringsKt.getLastIndex(this.input)
      if (i <= var3) {
         while (true) {
            if (predicate.test(this.input.charAt(i))) {
               return true
            }

            if (i == var3) {
               break
            }

            i++
         }
      }

      return false
   }

   public fun peekRemainingIs(predicate: Predicate<Char>): Boolean {
      var i: Int = this.currentIndex
      val var3: Int = StringsKt.getLastIndex(this.input)
      if (i <= var3) {
         while (true) {
            if (!predicate.test(this.input.charAt(i))) {
               return false
            }

            if (i == var3) {
               break
            }

            i++
         }
      }

      return true
   }

   public fun readTo(finalIndex: Int, action: (Char) -> Unit) {
      while (this.currentIndex <= finalIndex && canRead$default(this, 0, 1, null)) {
         action(this.input.charAt(this.currentIndex++))
      }
   }

   public fun readTo(finalIndex: Int): String {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
      //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
      //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
      //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:770)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:736)
      //
      // Bytecode:
      // 00: new java/lang/StringBuilder
      // 03: dup
      // 04: invokespecial java/lang/StringBuilder.<init> ()V
      // 07: astore 2
      // 08: aload 0
      // 09: iload 1
      // 0a: new me/fzzyhmstrs/fzzy_config/util/style/StringReader$readTo$1
      // 0d: dup
      // 0e: aload 2
      // 0f: invokespecial me/fzzyhmstrs/fzzy_config/util/style/StringReader$readTo$1.<init> (Ljava/lang/Object;)V
      // 12: checkcast kotlin/jvm/functions/Function1
      // 15: invokevirtual me/fzzyhmstrs/fzzy_config/util/style/StringReader.readTo (ILkotlin/jvm/functions/Function1;)V
      // 18: aload 2
      // 19: invokevirtual java/lang/StringBuilder.toString ()Ljava/lang/String;
      // 1c: dup
      // 1d: ldc "toString(...)"
      // 1f: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 22: areturn
   }

   public fun read(): Char {
      return this.input.charAt(this.currentIndex++)
   }

   public fun skip(len: Int = 1) {
      this.currentIndex += len
   }

   public fun skipWhitespace() {
      while (canRead$default(this, 0, 1, null) && CharsKt.isWhitespace(peek$default(this, 0, 1, null))) {
         skip$default(this, 0, 1, null)
      }
   }

   public fun skipIf(predicate: Predicate<Char>) {
      while (canRead$default(this, 0, 1, null) && predicate.test(peek$default(this, 0, 1, null))) {
         skip$default(this, 0, 1, null)
      }
   }

   public fun complete(): String {
      val var10000: java.lang.String = this.input.substring(this.currentIndex)
      this.currentIndex = this.input.length()
      return var10000
   }

   public fun subReader(finalIndex: Int, l: Boolean = this.last): StringReader {
      val var10000: java.lang.String = this.input.substring(this.currentIndex, finalIndex + 1)
      val len: Int = var10000.length()
      val reader: StringReader = StringReader(var10000, this.currentLine, l).setOffset(this.currentIndex)
      this.currentIndex += len
      return reader
   }

   public fun subReader(l: Boolean = this.last): StringReader {
      val var10000: java.lang.String = this.input.substring(this.currentIndex)
      val len: Int = var10000.length()
      val reader: StringReader = StringReader(var10000, this.currentLine, l).setOffset(this.currentIndex)
      this.currentIndex += len
      return reader
   }
}
