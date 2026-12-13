package me.fzzyhmstrs.fzzy_config.util

import com.mojang.brigadier.ImmutableStringReader
import com.mojang.brigadier.StringReader
import com.mojang.brigadier.exceptions.CommandSyntaxException
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import java.text.DecimalFormat
import java.util.ArrayList
import java.util.Arrays
import java.util.LinkedHashMap
import kotlin.jvm.internal.Reflection
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.math.MathKt
import kotlin.reflect.KCallable
import kotlin.reflect.KClassifier
import kotlin.reflect.KParameter
import kotlin.reflect.KType
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedExpression
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource

@FunctionalInterface
public fun interface Expression {
   @JvmStatic
   Expression.Impl Impl = Expression.Impl.$$INSTANCE;

   @Deprecated(message = "Where possible use safeEval() to avoid throwing exceptions on evaluation failure")
   public abstract fun eval(vars: Map<Char, Double>): Double {
   }

   public open fun evalSafe(vars: Map<Char, Double>, fallback: Double): Double {
      var var4: Double
      try {
         var4 = this.eval(vars)
      } catch (var7: java.lang.Throwable) {
         var4 = fallback
      }

      return var4
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @java.lang.Deprecated
      @JvmStatic
      fun evalSafe(`$this`: Expression, vars: MutableMap<Character, java.lang.Double>, fallback: Double): Double {
         `$this`.evalSafe(vars, fallback)
      }
   }

   @SourceDebugExtension(["SMAP\nExpression.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Expression.kt\nme/fzzyhmstrs/fzzy_config/util/Expression$Impl\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,2228:1\n1300#2,2:2229\n1315#2,4:2231\n1586#2:2235\n1661#2,3:2236\n296#2:2239\n1642#2,10:2240\n1915#2:2250\n1916#2:2252\n1652#2:2253\n297#2:2254\n1#3:2251\n*S KotlinDebug\n*F\n+ 1 Expression.kt\nme/fzzyhmstrs/fzzy_config/util/Expression$Impl\n*L\n173#1:2229,2\n173#1:2231,4\n433#1:2235\n433#1:2236,3\n2174#1:2239\n2175#1:2240,10\n2175#1:2250\n2175#1:2252\n2175#1:2253\n2174#1:2254\n2175#1:2251\n*E\n"])
   public companion object Impl {
      public final val CODEC: Codec<Expression>

      private final val expressions: Map<String, me.fzzyhmstrs.fzzy_config.util.Expression.Impl.NamedExpression> =
         MapsKt.mapOf(arrayOf(TuplesKt.to("sqrt", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val sqrt: Expression = $$INSTANCE.sqrt($$INSTANCE.parseParentheses(reader, context, false))
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, sqrt) else sqrt
         }), TuplesKt.to("ceil", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val ceil: Expression = $$INSTANCE.ceil($$INSTANCE.parseParentheses(reader, context, false))
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, ceil) else ceil
         }), TuplesKt.to("floor", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val floor: Expression = $$INSTANCE.floor($$INSTANCE.parseParentheses(reader, context, false))
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, floor) else floor
         }), TuplesKt.to("round", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val round: Expression = $$INSTANCE.round($$INSTANCE.parseParentheses(reader, context, false))
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, round) else round
         }), TuplesKt.to("ln", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val ln: Expression = $$INSTANCE.ln($$INSTANCE.parseParentheses(reader, context, false))
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, ln) else ln
         }), TuplesKt.to("log", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val params: java.util.List = $$INSTANCE.parseParenthesesMultiple(reader, context, false)
            if (params.size() != 2) {
               throw IllegalStateException("Improper number of log arguments in equation [$context]")
            } else {
               val log: Expression = $$INSTANCE.log(params.get(0) as Expression, params.get(1) as Expression)
               if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, log) else log
            }
         }), TuplesKt.to("log10", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val log: Expression = $$INSTANCE.log10($$INSTANCE.parseParentheses(reader, context, false))
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, log) else log
         }), TuplesKt.to("log2", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val log: Expression = $$INSTANCE.log2($$INSTANCE.parseParentheses(reader, context, false))
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, log) else log
         }), TuplesKt.to("abs", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val abs: Expression = $$INSTANCE.abs($$INSTANCE.parseParentheses(reader, context, false))
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, abs) else abs
         }), TuplesKt.to("sin", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val sin: Expression = $$INSTANCE.sin($$INSTANCE.parseParentheses(reader, context, false))
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, sin) else sin
         }), TuplesKt.to("cos", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val cos: Expression = $$INSTANCE.cos($$INSTANCE.parseParentheses(reader, context, false))
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, cos) else cos
         }), TuplesKt.to("incr", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val parentheses: java.util.List = $$INSTANCE.parseParenthesesMultiple(reader, context, false)
            val incr: Expression = $$INSTANCE.incr(parentheses.get(0) as Expression, parentheses.get(1) as Expression)
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, incr) else incr
         }), TuplesKt.to("min", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val parentheses: java.util.List = $$INSTANCE.parseParenthesesMultiple(reader, context, false)
            val min: Expression = $$INSTANCE.min(parentheses.get(0) as Expression, parentheses.get(1) as Expression)
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, min) else min
         }), TuplesKt.to("max", { reader: StringReader, context: java.lang.String, var2: java.lang.String ->
            val parentheses: java.util.List = $$INSTANCE.parseParenthesesMultiple(reader, context, false)
            val max: Expression = $$INSTANCE.max(parentheses.get(0) as Expression, parentheses.get(1) as Expression)
            if (reader.canRead()) $$INSTANCE.parseExpression(reader, context, 1000, max) else max
         })))

      private final val CONST_FORMAT: DecimalFormat
      private final val doubleType: KType = Reflection.typeOf(double.class)
      private final val randomClassifier: KClassifier? = Reflection.typeOf(RandomSource.class).getClassifier()
      private final val random: RandomSource

      public fun parse(str: String): Expression {
         return this.parse(str, str)
      }

      @Deprecated(message = "Consider using parse(str) to automatically pass the string expression as it's own context")
      public fun parse(str: String, context: String): Expression {
         try {
            return this.parseExpression(StringReader(str), context, 1000)
         } catch (var5: java.lang.Throwable) {
            throw IllegalStateException("Error parsing math equation [$context]", var5)
         }
      }

      public fun tryParse(str: String): ValidationResult<Expression?> {
         var reader: ValidationResult
         try {
            reader = ValidationResult.Companion.success(this.parseExpression(StringReader(str), str, 1000))
         } catch (var4: java.lang.Throwable) {
            reader = ValidationResult.Companion.error(null, ValidationResult.Errors.INSTANCE.PARSE, "Exception parsing expression $str", var4)
         }

         return reader
      }

      public fun tryTest(str: String, vars: Set<Char>): ValidationResult<Expression?> {
         val result: ValidationResult = this.tryParse(str)
         if (!result.isError() && !vars.isEmpty()) {
            val `$this$associateWith$iv`: java.lang.Iterable = vars
            val `destination$iv$iv`: java.util.Map = LinkedHashMap(
               RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(vars, 10)), 16)
            )

            for (`element$iv$iv` in `$this$associateWith$iv`) {
               val it: Char = `element$iv$iv` as Character
               `destination$iv$iv`.put(`element$iv$iv`, 0.0)
            }

            val varMap: java.util.Map = `destination$iv$iv`

            try {
               val var10000: Expression = result.get() as Expression
               if (var10000 != null) {
                  var10000.eval(varMap)
               }

               var19 = result
            } catch (var18: java.lang.Throwable) {
               var19 = ValidationResult.Companion.error$default(
                  ValidationResult.Companion,
                  null,
                  ValidationResult.Errors.INSTANCE.INVALID,
                  "Incorrect variables used in expression: [$str], supplied: [$vars]",
                  null,
                  8,
                  null
               )
            }

            return var19
         } else {
            return result
         }
      }

      public fun validated(str: String, vars: Set<Char> = SetsKt.emptySet()): ValidatedExpression {
         this.parse(str)
         return ValidatedExpression(str, vars, null, 4, null)
      }

      private fun parseExpression(reader: StringReader, context: String, order: Int, vararg inputs: Expression): Expression {
         var var10000: java.lang.String = reader.getString()
         if (var10000.length() == 0) {
            throw IllegalStateException("Empty Expression found in math equation [$context]")
         } else {
            reader.skipWhitespace()
            if (StringReader.isAllowedNumber(reader.peek())) {
               if (reader.peek() != '-') {
                  val var18: Double = reader.readDouble()
                  return if (reader.canRead()) this.parseExpression(reader, context, order, this.constant(var18)) else this.constant(var18)
               } else if (!reader.canRead(1) || !CharsKt.isWhitespace(reader.peek(1)) && StringReader.isAllowedNumber(reader.peek(1))) {
                  if (reader.canRead(1)) {
                     val var17: Double = reader.readDouble()
                     return if (reader.canRead()) this.parseExpression(reader, context, order, this.constant(var17)) else this.constant(var17)
                  } else {
                     val var36: CommandSyntaxException = SimpleCommandExceptionType({ 
                        "trailing '-' found in expression [$`$context`]"
                     }).createWithContext(reader as ImmutableStringReader)
                     throw var36 as java.lang.Throwable
                  }
               } else if (3 > order) {
                  return inputs[0]
               } else {
                  reader.read()
                  return this.minus(inputs[0], this.parseExpression(reader, context, 3))
               }
            } else if (reader.peek() == '(') {
               val var15: Expression = parseParentheses$default(this, reader, context, false, 4, null)
               return if (reader.canRead()) this.parseExpression(reader, context, 1000, var15) else var15
            } else if (reader.peek() == '^') {
               if (1 > order) {
                  return inputs[0]
               } else {
                  reader.read()
                  val var14: Expression = inputs[0]
                  val var24: Expression = this.parseExpression(reader, context, 1)
                  return if (reader.canRead()) this.parseExpression(reader, context, 1000, this.pow(var14, var24)) else this.pow(var14, var24)
               }
            } else if (reader.peek() == '*') {
               if (2 > order) {
                  return inputs[0]
               } else {
                  reader.read()
                  return this.times(inputs[0], this.parseExpression(reader, context, 2))
               }
            } else if (reader.peek() == '/') {
               if (2 > order) {
                  return inputs[0]
               } else {
                  reader.read()
                  return this.divide(inputs[0], this.parseExpression(reader, context, 2))
               }
            } else if (reader.peek() == '%') {
               if (2 > order) {
                  return inputs[0]
               } else {
                  reader.read()
                  return this.mod(inputs[0], this.parseExpression(reader, context, 3))
               }
            } else if (reader.peek() == '+') {
               if (3 > order) {
                  return inputs[0]
               } else {
                  reader.read()
                  return this.plus(inputs[0], this.parseExpression(reader, context, 3))
               }
            } else if (reader.peek() == '-') {
               if (3 > order) {
                  return inputs[0]
               } else {
                  reader.read()
                  return this.minus(inputs[0], this.parseExpression(reader, context, 3))
               }
            } else if (Character.isLetter(reader.peek()) && !reader.canRead(2)) {
               return this.variable(reader.peek())
            } else if (Character.isLetter(reader.peek()) && reader.canRead(2)) {
               val var30: Expression
               if (!Character.isLetter(reader.peek(1))) {
                  val chunk: Expression = this.variable(reader.peek())
                  reader.read()
                  var30 = this.parseExpression(reader, context, order, chunk)
               } else {
                  var10000 = reader.readStringUntil('(')
                  val var8: java.lang.String = StringsKt.trimEnd(var10000).toString()
                  val var32: Expression.Impl.NamedExpression = expressions.get(var8)
                  if (var32 != null) {
                     val var39: Expression = var32.get(reader, context, var8)
                     if (var39 != null) {
                        return var39
                     }
                  }

                  var30 = this.mathHelper(reader, context, var8)
                  if (var30 == null) {
                     val var33: CommandSyntaxException = SimpleCommandExceptionType({ 
                        "Unknown expression '$`$chunk`' in equation [$`$context`]"
                     }).createWithContext(reader as ImmutableStringReader)
                     throw var33 as java.lang.Throwable
                  }
               }

               return var30
            } else {
               val var29: CommandSyntaxException = SimpleCommandExceptionType({ 
                  "Unknown expression '${`$reader`.getRemaining()}' in equation [$`$context`]"
               }).createWithContext(reader as ImmutableStringReader)
               throw var29 as java.lang.Throwable
            }
         }
      }

      private fun parseParentheses(reader: StringReader, context: String, read: Boolean = true): Expression {
         val builder: StringBuilder = StringBuilder()
         if (read) {
            reader.read()
         }

         var count: Int = 1

         while (count != 0 && reader.canRead()) {
            val c: Char = reader.read()
            when (c) {
               40 -> count++
               41 -> count--
               else -> {}
            }

            if (count != 0) {
               builder.append(c)
            }
         }

         if (count != 0) {
            throw IllegalStateException("Unclosed parentheses found in equation [$context] from string $builder")
         } else {
            return this.parentheses(this.parseExpression(StringReader(builder.toString()), context, 1000))
         }
      }

      private fun parseParenthesesMultiple(reader: StringReader, context: String, read: Boolean = true): List<Expression> {
         val builder: StringBuilder = StringBuilder()
         if (read) {
            reader.read()
         }

         var count: Int = 1

         while (count != 0 && reader.canRead()) {
            val str: Char = reader.read()
            when (str) {
               40 -> count++
               41 -> count--
               else -> {}
            }

            if (count != 0) {
               builder.append(str)
            }
         }

         if (count != 0) {
            throw IllegalStateException("Unclosed parentheses found in equation [$context] from string $builder")
         } else {
            val var20: java.util.List = ArrayList()
            var splitIndex: Int = 0
            var count2: Int = 0
            val var10000: java.lang.String = builder.toString()
            val toEat: java.lang.String = var10000
            var `$this$map$iv`: Int = 0

            for (`$i$f$map` in var10000.length()..`$this$map$iv`) {
               when (toEat.charAt(`$this$map$iv`)) {
                  40 -> {
                     count2++
                     continue
                  }
                  41 -> count2--
                  42, 43 -> continue
                  44 -> {
                     if (count2 == 0) {
                        val var10001: java.lang.String = toEat.substring(splitIndex, `$this$map$iv`)
                        var20.add(var10001)
                        splitIndex = `$this$map$iv` + 1
                     }
                  }
                  else -> continue
               }
            }

            val var25: java.lang.String = toEat.substring(splitIndex)
            var20.add(var25)
            val var23: java.lang.Iterable = var20
            val var24: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var20, 10))

            for (`item$iv$iv` in var23) {
               var24.add($$INSTANCE.parseExpression(StringReader(`item$iv$iv` as java.lang.String), context, 1000))
            }

            return var24 as MutableList<Expression>
         }
      }

      private fun constant(constant: Double): Expression {
         return Expression.Impl.Constant(constant)
      }

      private fun parentheses(e1: Expression): Expression {
         return if (e1 is Expression.Impl.Const)
            Expression.Impl.ConstParentheses((e1 as Expression.Impl.Const).c(), e1.toString())
            else
            (
               if (e1 is Expression.Impl.ConstParentheses)
                  Expression.Impl.ConstParentheses((e1 as Expression.Impl.ConstParentheses).c1, (e1 as Expression.Impl.ConstParentheses).s1)
                  else
                  (
                     if (e1 is Expression.Impl.ExpParentheses)
                        Expression.Impl.ExpParentheses((e1 as Expression.Impl.ExpParentheses).e1)
                        else
                        Expression.Impl.ExpParentheses(e1)
                  )
            )
         }

      private fun variable(variable: Char): Expression {
         return Expression.Impl.Variable(variable)
      }

      private fun plus(e1: Expression, e2: Expression): Expression {
         return if (e1 is Expression.Impl.Const)
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstPlus((e1 as Expression.Impl.Const).c(), (e2 as Expression.Impl.Const).c(), e1.toString(), e2.toString())
                  else
                  Expression.Impl.ConstFirstPlus((e1 as Expression.Impl.Const).c(), e2, e1.toString())
            )
            else
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstSecondPlus(e1, (e2 as Expression.Impl.Const).c(), e2.toString())
                  else
                  Expression.Impl.ExpPlus(e1, e2)
            )
         }

      private fun minus(e1: Expression, e2: Expression): Expression {
         return if (e1 is Expression.Impl.Const)
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstMinus((e1 as Expression.Impl.Const).c(), (e2 as Expression.Impl.Const).c(), e1.toString(), e2.toString())
                  else
                  Expression.Impl.ConstFirstMinus((e1 as Expression.Impl.Const).c(), e2, e1.toString())
            )
            else
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstSecondMinus(e1, (e2 as Expression.Impl.Const).c(), e2.toString())
                  else
                  Expression.Impl.ExpMinus(e1, e2)
            )
         }

      private fun times(e1: Expression, e2: Expression): Expression {
         return if (e1 is Expression.Impl.Const)
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstTimes((e1 as Expression.Impl.Const).c(), (e2 as Expression.Impl.Const).c(), e1.toString(), e2.toString())
                  else
                  Expression.Impl.ConstFirstTimes((e1 as Expression.Impl.Const).c(), e2, e1.toString())
            )
            else
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstSecondTimes(e1, (e2 as Expression.Impl.Const).c(), e2.toString())
                  else
                  Expression.Impl.ExpTimes(e1, e2)
            )
         }

      private fun divide(e1: Expression, e2: Expression): Expression {
         return if (e1 is Expression.Impl.Const)
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstDivide((e1 as Expression.Impl.Const).c(), (e2 as Expression.Impl.Const).c(), e1.toString(), e2.toString())
                  else
                  Expression.Impl.ConstFirstDivide((e1 as Expression.Impl.Const).c(), e2, e1.toString())
            )
            else
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstSecondDivide(e1, (e2 as Expression.Impl.Const).c(), e2.toString())
                  else
                  Expression.Impl.ExpDivide(e1, e2)
            )
         }

      private fun mod(e1: Expression, e2: Expression): Expression {
         return if (e1 is Expression.Impl.Const)
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstMod((e1 as Expression.Impl.Const).c(), (e2 as Expression.Impl.Const).c(), e1.toString(), e2.toString())
                  else
                  Expression.Impl.ConstFirstMod((e1 as Expression.Impl.Const).c(), e2, e1.toString())
            )
            else
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstSecondMod(e1, (e2 as Expression.Impl.Const).c(), e2.toString())
                  else
                  Expression.Impl.ExpMod(e1, e2)
            )
         }

      private fun pow(e1: Expression, e2: Expression): Expression {
         val var10000: Expression
         if (e2 is Expression.Impl.Const) {
            val c2: Double = (e2 as Expression.Impl.Const).c()
            var10000 = if (c2 == 0.0)
               Expression.Impl.ZeroPower(e1.toString(), e2.toString())
               else
               (
                  if (c2 == 1.0)
                     (
                        if (e1 is Expression.Impl.Const)
                           Expression.Impl.OneConstPower((e1 as Expression.Impl.Const).c(), e2.toString())
                           else
                           Expression.Impl.OneExpPower(e1, e2.toString())
                     )
                     else
                     (
                        if (e1 is Expression.Impl.Const)
                           Expression.Impl.ConstPower((e1 as Expression.Impl.Const).c(), c2, e1.toString(), e2.toString())
                           else
                           (
                              if (c2 % 1 == 0.0)
                                 Expression.Impl.ExpIntPower(e1, (int)c2, e2.toString())
                                 else
                                 Expression.Impl.ExpConstPower(e1, c2, e2.toString())
                           )
                     )
               )
            } else {
            var10000 = if (e1 is Expression.Impl.Const)
               Expression.Impl.ConstExpPower((e1 as Expression.Impl.Const).c(), e2, e1.toString())
               else
               Expression.Impl.ExpPower(e1, e2)
            }

         return var10000
      }

      private fun sqrt(e1: Expression): Expression {
         val var10000: Expression
         if (e1 is Expression.Impl.ConstParentheses) {
            var10000 = Expression.Impl.ConstSqrt((e1 as Expression.Impl.ConstParentheses).c1, (e1 as Expression.Impl.ConstParentheses).s1)
         } else {
            var10000 = Expression.Impl.ExpSqrt((e1 as Expression.Impl.ExpParentheses).e1)
         }

         return var10000
      }

      private fun ceil(e1: Expression): Expression {
         val var10000: Expression
         if (e1 is Expression.Impl.ConstParentheses) {
            var10000 = Expression.Impl.ConstCeil((e1 as Expression.Impl.ConstParentheses).c1, (e1 as Expression.Impl.ConstParentheses).s1)
         } else {
            var10000 = Expression.Impl.ExpCeil((e1 as Expression.Impl.ExpParentheses).e1)
         }

         return var10000
      }

      private fun floor(e1: Expression): Expression {
         val var10000: Expression
         if (e1 is Expression.Impl.ConstParentheses) {
            var10000 = Expression.Impl.ConstFloor((e1 as Expression.Impl.ConstParentheses).c1, (e1 as Expression.Impl.ConstParentheses).s1)
         } else {
            var10000 = Expression.Impl.ExpFloor((e1 as Expression.Impl.ExpParentheses).e1)
         }

         return var10000
      }

      private fun round(e1: Expression): Expression {
         val var10000: Expression
         if (e1 is Expression.Impl.ConstParentheses) {
            var10000 = Expression.Impl.ConstRound((e1 as Expression.Impl.ConstParentheses).c1, (e1 as Expression.Impl.ConstParentheses).s1)
         } else {
            var10000 = Expression.Impl.ExpRound((e1 as Expression.Impl.ExpParentheses).e1)
         }

         return var10000
      }

      private fun log(e1: Expression, base: Expression): Expression {
         return if (base is Expression.Impl.Const)
            (
               if ((base as Expression.Impl.Const).c() == 2.0)
                  this.log2(e1)
                  else
                  (
                     if ((base as Expression.Impl.Const).c() == 10.0)
                        this.log10(e1)
                        else
                        (
                           if (e1 is Expression.Impl.Const)
                              Expression.Impl.ConstLog((e1 as Expression.Impl.Const).c(), (base as Expression.Impl.Const).c(), e1.toString(), base.toString())
                              else
                              Expression.Impl.ConstBaseLog(e1, (base as Expression.Impl.Const).c(), base.toString())
                        )
                  )
            )
            else
            (
               if (e1 is Expression.Impl.Const)
                  Expression.Impl.ConstOperandLog((e1 as Expression.Impl.Const).c(), base, e1.toString())
                  else
                  Expression.Impl.ExpLog(e1, base)
            )
         }

      private fun log10(e1: Expression): Expression {
         val var10000: Expression
         if (e1 is Expression.Impl.ConstParentheses) {
            var10000 = Expression.Impl.ConstLog10((e1 as Expression.Impl.ConstParentheses).c1, (e1 as Expression.Impl.ConstParentheses).s1)
         } else {
            var10000 = Expression.Impl.ExpLog10((e1 as Expression.Impl.ExpParentheses).e1)
         }

         return var10000
      }

      private fun log2(e1: Expression): Expression {
         val var10000: Expression
         if (e1 is Expression.Impl.ConstParentheses) {
            var10000 = Expression.Impl.ConstLog2((e1 as Expression.Impl.ConstParentheses).c1, (e1 as Expression.Impl.ConstParentheses).s1)
         } else {
            var10000 = Expression.Impl.ExpLog2((e1 as Expression.Impl.ExpParentheses).e1)
         }

         return var10000
      }

      private fun ln(e1: Expression): Expression {
         val var10000: Expression
         if (e1 is Expression.Impl.ConstParentheses) {
            var10000 = Expression.Impl.ConstLn((e1 as Expression.Impl.ConstParentheses).c1, (e1 as Expression.Impl.ConstParentheses).s1)
         } else {
            var10000 = Expression.Impl.ExpLn((e1 as Expression.Impl.ExpParentheses).e1)
         }

         return var10000
      }

      private fun abs(e1: Expression): Expression {
         val var10000: Expression
         if (e1 is Expression.Impl.ConstParentheses) {
            var10000 = Expression.Impl.ConstAbs((e1 as Expression.Impl.ConstParentheses).c1, (e1 as Expression.Impl.ConstParentheses).s1)
         } else {
            var10000 = Expression.Impl.ExpAbs((e1 as Expression.Impl.ExpParentheses).e1)
         }

         return var10000
      }

      private fun sin(e1: Expression): Expression {
         val var10000: Expression
         if (e1 is Expression.Impl.ConstParentheses) {
            var10000 = Expression.Impl.ConstSin((e1 as Expression.Impl.ConstParentheses).c1, (e1 as Expression.Impl.ConstParentheses).s1)
         } else {
            var10000 = Expression.Impl.ExpSin((e1 as Expression.Impl.ExpParentheses).e1)
         }

         return var10000
      }

      private fun cos(e1: Expression): Expression {
         val var10000: Expression
         if (e1 is Expression.Impl.ConstParentheses) {
            var10000 = Expression.Impl.ConstCos((e1 as Expression.Impl.ConstParentheses).c1, (e1 as Expression.Impl.ConstParentheses).s1)
         } else {
            var10000 = Expression.Impl.ExpCos((e1 as Expression.Impl.ExpParentheses).e1)
         }

         return var10000
      }

      private fun incr(e1: Expression, e2: Expression): Expression {
         return if (e1 is Expression.Impl.Const)
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstIncr((e1 as Expression.Impl.Const).c(), (e2 as Expression.Impl.Const).c(), e1.toString(), e2.toString())
                  else
                  Expression.Impl.ConstFirstIncr((e1 as Expression.Impl.Const).c(), e2, e1.toString())
            )
            else
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstSecondIncr(e1, (e2 as Expression.Impl.Const).c(), e2.toString())
                  else
                  Expression.Impl.ExpIncr(e1, e2)
            )
         }

      private fun min(e1: Expression, e2: Expression): Expression {
         return if (e1 is Expression.Impl.Const)
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstMin((e1 as Expression.Impl.Const).c(), (e2 as Expression.Impl.Const).c(), e1.toString(), e2.toString())
                  else
                  Expression.Impl.ConstFirstMin((e1 as Expression.Impl.Const).c(), e2, e1.toString())
            )
            else
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstSecondMin(e1, (e2 as Expression.Impl.Const).c(), e2.toString())
                  else
                  Expression.Impl.ExpMin(e1, e2)
            )
         }

      private fun max(e1: Expression, e2: Expression): Expression {
         return if (e1 is Expression.Impl.Const)
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstMax((e1 as Expression.Impl.Const).c(), (e2 as Expression.Impl.Const).c(), e1.toString(), e2.toString())
                  else
                  Expression.Impl.ConstFirstMax((e1 as Expression.Impl.Const).c(), e2, e1.toString())
            )
            else
            (
               if (e2 is Expression.Impl.Const)
                  Expression.Impl.ConstSecondMax(e1, (e2 as Expression.Impl.Const).c(), e2.toString())
                  else
                  Expression.Impl.ExpMax(e1, e2)
            )
         }

      private fun mathHelper(reader: StringReader, context: String, chunk: String): Expression? {
         val inputs: java.util.Iterator = (Mth::class).getMembers().iterator()

         var var38: Any
         while (true) {
            if (!inputs.hasNext()) {
               var38 = null
               break
            }

            var expressions: Any
            run label121@{
               expressions = inputs.next()
               val param: KCallable = expressions as KCallable
               if ((expressions as KCallable).getName() == chunk) {
                  val `$this$mapNotNullTo$iv$iv`: java.lang.Iterable = param.getParameters()
                  val `destination$iv$iv`: java.util.Collection = ArrayList()

                  for (`element$iv$iv$iv` in `$this$mapNotNullTo$iv$iv`) {
                     val var10000: Any = if (!((`element$iv$iv$iv` as KParameter).getType() == doubleType)
                           && !((`element$iv$iv$iv` as KParameter).getType().getClassifier() == randomClassifier))
                        null
                        else
                        true
                        if (var10000 != null) {
                        `destination$iv$iv`.add(var10000)
                     }
                  }

                  if (!(`destination$iv$iv` as java.util.List).isEmpty()) {
                     var37 = true
                     return@label121
                  }
               }

               var37 = false
            }

            if (var37) {
               var38 = expressions
               break
            }
         }

         val member: KCallable = var38 as KCallable
         if (var38 as KCallable != null) {
            val var39: java.util.List = member.getParameters()
            if (var39 != null) {
               var var27: Int = 0
               val var28: java.util.List = ArrayList()

               for (var32 in var39) {
                  if (var32.getType() == doubleType) {
                     var27++
                  }
               }

               if (var27 > 0) {
                  val var30: java.util.List = this.parseParenthesesMultiple(reader, context, false)
                  var var33: Int = 0

                  for (var36 in var39) {
                     if (var36.getType() == doubleType) {
                        var28.add(var30.get(var33))
                        var33++
                     } else if (var36.getType().getClassifier() == randomClassifier) {
                        var28.add(random)
                     }
                  }

                  if (var30.size() != var27) {
                     throw IllegalStateException("Incorrect number of parameters passed to [$chunk], expected [$var27] found [${var30.size()}]")
                  }
               } else {
                  for (var34 in var39) {
                     var28.add(random)
                  }

                  if (reader.peek() == '(') {
                     reader.read()
                  }
               }

               return object : Expression {
                  public override fun eval(vars: Map<Char, Double>): Double {
                     val `$this$toTypedArray$iv`: java.lang.Iterable = params
                     val `$i$f$toTypedArray`: java.util.List = inputs
                     val var16: KCallable = member
                     val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$toTypedArray$iv`, 10))
                     var `index$iv$iv`: Int = 0

                     for (`item$iv$iv` in `$this$toTypedArray$iv`) {
                        val var12: Int = `index$iv$iv`++
                        if (var12 < 0) {
                           CollectionsKt.throwIndexOverflow()
                        }

                        var var10000: Any
                        if ((`item$iv$iv` as KParameter).getType().getClassifier() == Expression.Impl.randomClassifier) {
                           var10000 = `$i$f$toTypedArray`.get(var12)
                        } else {
                           var10000 = `$i$f$toTypedArray`.get(var12)
                           var10000 = (var10000 as Expression).eval(vars)
                        }

                        `destination$iv$iv`.add(var10000)
                     }

                     val var2: Array<Any> = (`destination$iv$iv` as java.util.List).toArray(arrayOfNulls(0))
                     val var22: Any = var16.call(Arrays.copyOf(var2, var2.length))
                     return var22 as java.lang.Double
                  }

                  public override fun toString(): String {
                     return "$chunk${StringsKt.replace$default(StringsKt.replace$default(inputs.toString(), '[', '(', false, 4, null), ']', ')', false, 4, null)}"
                  }
               }
            }
         }

         return null
      }

      @JvmStatic
      fun {
         val var0: Codec = Codec.STRING.comapFlatMap({ p0: Any ->
            `$tmp0`(p0) as DataResult
         }, { p0: Any ->
            `$tmp0`(p0) as java.lang.String
         })
         CODEC = var0
         val `$this$CONST_FORMAT_u24lambda_u240`: Expression.Impl = $$INSTANCE
         val f: DecimalFormat = DecimalFormat("0")
         f.setMaximumFractionDigits(340)
         CONST_FORMAT = f
         val var10000: RandomSource = RandomSource.createThreadLocalInstance()
         random = var10000
      }

      private interface Const {
         public abstract fun c(): Double {
         }
      }

      private class ConstAbs(c1: Double, s1: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val s1: String
         private final val c2: Double

         init {
            this.c1 = c1
            this.s1 = s1
            this.c2 = Math.abs(this.c1)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c2
         }

         public override fun c(): Double {
            return this.c2
         }

         public override fun toString(): String {
            return "abs(${this.s1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstAbs).c1 && this.s1 == (other as Expression.Impl.ConstAbs).s1
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (java.lang.Double.hashCode(this.c1) + 14) + this.s1.hashCode()
         }
      }

      private class ConstBaseLog(e1: Expression, c2: Double, s2: String) : Expression {
         public final val e1: Expression
         public final val c2: Double
         public final val s2: String

         init {
            this.e1 = e1
            this.c2 = c2
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return MathKt.log(this.e1.eval(vars), this.c2)
         }

         public override fun toString(): String {
            return "log(${this.e1}, ${this.s2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ConstBaseLog).e1
                  && this.c2 == (other as Expression.Impl.ConstBaseLog).c2
                  && this.s2 == (other as Expression.Impl.ConstBaseLog).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * this.e1.hashCode() + java.lang.Double.hashCode(this.c2)) + this.s2.hashCode()
         }
      }

      private class ConstCeil(c1: Double, s1: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val s1: String
         private final val c2: Double

         init {
            this.c1 = c1
            this.s1 = s1
            this.c2 = Math.ceil(this.c1)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c2
         }

         public override fun c(): Double {
            return this.c2
         }

         public override fun toString(): String {
            return "ceil(${this.s1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstCeil).c1 && this.s1 == (other as Expression.Impl.ConstCeil).s1
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (java.lang.Double.hashCode(this.c1) + 7) + this.s1.hashCode()
         }
      }

      private class ConstCos(c1: Double, s1: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val s1: String
         private final val c3: Double

         init {
            this.c1 = c1
            this.s1 = s1
            this.c3 = Mth.cos(this.c1)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c3
         }

         public override fun c(): Double {
            return this.c3
         }

         public override fun toString(): String {
            return "cos(${this.s1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstCos).c1 && this.s1 == (other as Expression.Impl.ConstCos).s1
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (java.lang.Double.hashCode(this.c1) + 16) + this.s1.hashCode()
         }
      }

      private class ConstDivide(c1: Double, c2: Double, s1: String, s2: String) : Expression {
         public final val c1: Double
         public final val c2: Double
         public final val s1: String
         public final val s2: String
         private final val c3: Double

         init {
            this.c1 = c1
            this.c2 = c2
            this.s1 = s1
            this.s2 = s2
            this.c3 = this.c1 / this.c2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c3
         }

         public override fun toString(): String {
            return "${this.s1} / ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstDivide).c1
                  && this.c2 == (other as Expression.Impl.ConstDivide).c2
                  && this.s1 == (other as Expression.Impl.ConstDivide).s1
                  && this.s2 == (other as Expression.Impl.ConstDivide).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 3) + java.lang.Double.hashCode(this.c2)) + this.s1.hashCode())
               + this.s2.hashCode()
            }
      }

      private class ConstExpPower(c1: Double, e2: Expression, s1: String) : Expression {
         public final val c1: Double
         public final val e2: Expression
         public final val s1: String

         init {
            this.c1 = c1
            this.e2 = e2
            this.s1 = s1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.pow(this.c1, this.e2.eval(vars))
         }

         public override fun toString(): String {
            return "${this.s1} ^ ${this.e2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstExpPower).c1
                  && this.e2 == (other as Expression.Impl.ConstExpPower).e2
                  && this.s1 == (other as Expression.Impl.ConstExpPower).s1
               }
         }

         public override fun hashCode(): Int {
            return 95821 * (92821 * (java.lang.Double.hashCode(this.c1) + 5) + this.e2.hashCode()) + this.s1.hashCode()
         }
      }

      private class ConstFirstDivide(c1: Double, e2: Expression, s1: String) : Expression {
         public final val c1: Double
         public final val e2: Expression
         public final val s1: String

         init {
            this.c1 = c1
            this.e2 = e2
            this.s1 = s1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c1 / this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "${this.s1} / ${this.e2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstFirstDivide).c1
                  && this.e2 == (other as Expression.Impl.ConstFirstDivide).e2
                  && this.s1 == (other as Expression.Impl.ConstFirstDivide).s1
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 3) + this.e2.hashCode()) + this.s1.hashCode()
         }
      }

      private class ConstFirstIncr(c1: Double, e2: Expression, s1: String) : Expression {
         public final val c1: Double
         public final val e2: Expression
         public final val s1: String

         init {
            this.c1 = c1
            this.e2 = e2
            this.s1 = s1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c1 - this.c1 % this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "incr(${this.s1}, ${this.e2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstFirstIncr).c1
                  && this.e2 == (other as Expression.Impl.ConstFirstIncr).e2
                  && this.s1 == (other as Expression.Impl.ConstFirstIncr).s1
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 17) + this.e2.hashCode()) + this.s1.hashCode()
         }
      }

      private class ConstFirstMax(c1: Double, e2: Expression, s1: String) : Expression {
         public final val c1: Double
         public final val e2: Expression
         public final val s1: String

         init {
            this.c1 = c1
            this.e2 = e2
            this.s1 = s1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.max(this.c1, this.e2.eval(vars))
         }

         public override fun toString(): String {
            return "max(${this.s1}, ${this.e2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstFirstMax).c1
                  && this.e2 == (other as Expression.Impl.ConstFirstMax).e2
                  && this.s1 == (other as Expression.Impl.ConstFirstMax).s1
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 19) + this.e2.hashCode()) + this.s1.hashCode()
         }
      }

      private class ConstFirstMin(c1: Double, e2: Expression, s1: String) : Expression {
         public final val c1: Double
         public final val e2: Expression
         public final val s1: String

         init {
            this.c1 = c1
            this.e2 = e2
            this.s1 = s1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.min(this.c1, this.e2.eval(vars))
         }

         public override fun toString(): String {
            return "min(${this.s1}, ${this.e2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstFirstMin).c1
                  && this.e2 == (other as Expression.Impl.ConstFirstMin).e2
                  && this.s1 == (other as Expression.Impl.ConstFirstMin).s1
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 18) + this.e2.hashCode()) + this.s1.hashCode()
         }
      }

      private class ConstFirstMinus(c1: Double, e2: Expression, s1: String) : Expression {
         public final val c1: Double
         public final val e2: Expression
         public final val s1: String

         init {
            this.c1 = c1
            this.e2 = e2
            this.s1 = s1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c1 - this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "${this.s1} - ${this.e2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstFirstMinus).c1
                  && this.e2 == (other as Expression.Impl.ConstFirstMinus).e2
                  && this.s1 == (other as Expression.Impl.ConstFirstMinus).s1
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 1) + this.e2.hashCode()) + this.s1.hashCode()
         }
      }

      private class ConstFirstMod(c1: Double, e2: Expression, s1: String) : Expression {
         public final val c1: Double
         public final val e2: Expression
         public final val s1: String

         init {
            this.c1 = c1
            this.e2 = e2
            this.s1 = s1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c1 % this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "${this.s1} % ${this.e2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstFirstMod).c1
                  && this.e2 == (other as Expression.Impl.ConstFirstMod).e2
                  && this.s1 == (other as Expression.Impl.ConstFirstMod).s1
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 4) + this.e2.hashCode()) + this.s1.hashCode()
         }
      }

      private class ConstFirstPlus(c1: Double, e2: Expression, s1: String) : Expression {
         public final val c1: Double
         public final val e2: Expression
         public final val s1: String

         init {
            this.c1 = c1
            this.e2 = e2
            this.s1 = s1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c1 + this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "${this.s1} + ${this.e2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstFirstPlus).c1
                  && this.e2 == (other as Expression.Impl.ConstFirstPlus).e2
                  && this.s1 == (other as Expression.Impl.ConstFirstPlus).s1
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * java.lang.Double.hashCode(this.c1) + this.e2.hashCode()) + this.s1.hashCode()
         }
      }

      private class ConstFirstTimes(c1: Double, e2: Expression, s1: String) : Expression {
         public final val c1: Double
         public final val e2: Expression
         public final val s1: String

         init {
            this.c1 = c1
            this.e2 = e2
            this.s1 = s1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c1 * this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "${this.s1} * ${this.e2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstFirstTimes).c1
                  && this.e2 == (other as Expression.Impl.ConstFirstTimes).e2
                  && this.s1 == (other as Expression.Impl.ConstFirstTimes).s1
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 2) + this.e2.hashCode()) + this.s1.hashCode()
         }
      }

      private class ConstFloor(c1: Double, s1: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val s1: String
         private final val c2: Double

         init {
            this.c1 = c1
            this.s1 = s1
            this.c2 = Math.floor(this.c1)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c2
         }

         public override fun c(): Double {
            return this.c2
         }

         public override fun toString(): String {
            return "floor(${this.s1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstFloor).c1 && this.s1 == (other as Expression.Impl.ConstFloor).s1
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (java.lang.Double.hashCode(this.c1) + 8) + this.s1.hashCode()
         }
      }

      private class ConstIncr(c1: Double, c2: Double, s1: String, s2: String) : Expression {
         public final val c1: Double
         public final val c2: Double
         public final val s1: String
         public final val s2: String
         private final val c3: Double

         init {
            this.c1 = c1
            this.c2 = c2
            this.s1 = s1
            this.s2 = s2
            this.c3 = this.c1 - this.c1 % this.c2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c3
         }

         public override fun toString(): String {
            return "incr(${this.s1}, ${this.s2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstIncr).c1
                  && this.c2 == (other as Expression.Impl.ConstIncr).c2
                  && this.s1 == (other as Expression.Impl.ConstIncr).s1
                  && this.s2 == (other as Expression.Impl.ConstIncr).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 17) + java.lang.Double.hashCode(this.c2)) + this.s1.hashCode())
               + this.s2.hashCode()
            }
      }

      private class ConstLn(c1: Double, s1: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val s1: String
         private final val c2: Double

         init {
            this.c1 = c1
            this.s1 = s1
            this.c2 = Math.log(this.c1)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c2
         }

         public override fun c(): Double {
            return this.c2
         }

         public override fun toString(): String {
            return "ln(${this.s1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstLn).c1 && this.s1 == (other as Expression.Impl.ConstLn).s1
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (java.lang.Double.hashCode(this.c1) + 13) + this.s1.hashCode()
         }
      }

      private class ConstLog(c1: Double, c2: Double, s1: String, s2: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val c2: Double
         public final val s1: String
         public final val s2: String
         private final val c3: Double

         init {
            this.c1 = c1
            this.c2 = c2
            this.s1 = s1
            this.s2 = s2
            this.c3 = MathKt.log(this.c1, this.c2)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c3
         }

         public override fun c(): Double {
            return this.c3
         }

         public override fun toString(): String {
            return "log(${this.s1}, ${this.s2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstLog).c1
                  && this.c2 == (other as Expression.Impl.ConstLog).c2
                  && this.s1 == (other as Expression.Impl.ConstLog).s1
                  && this.s2 == (other as Expression.Impl.ConstLog).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 10) + java.lang.Double.hashCode(this.c2)) + this.s1.hashCode())
               + this.s2.hashCode()
            }
      }

      private class ConstLog10(c1: Double, s1: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val s1: String
         private final val c2: Double

         init {
            this.c1 = c1
            this.s1 = s1
            this.c2 = Math.log10(this.c1)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c2
         }

         public override fun c(): Double {
            return this.c2
         }

         public override fun toString(): String {
            return "log10(${this.s1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstLog10).c1 && this.s1 == (other as Expression.Impl.ConstLog10).s1
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (java.lang.Double.hashCode(this.c1) + 11) + this.s1.hashCode()
         }
      }

      private class ConstLog2(c1: Double, s1: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val s1: String
         private final val c2: Double

         init {
            this.c1 = c1
            this.s1 = s1
            this.c2 = MathKt.log2(this.c1)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c2
         }

         public override fun c(): Double {
            return this.c2
         }

         public override fun toString(): String {
            return "log2(${this.s1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstLog2).c1 && this.s1 == (other as Expression.Impl.ConstLog2).s1
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (java.lang.Double.hashCode(this.c1) + 12) + this.s1.hashCode()
         }
      }

      private class ConstMax(c1: Double, c2: Double, s1: String, s2: String) : Expression {
         public final val c1: Double
         public final val c2: Double
         public final val s1: String
         public final val s2: String
         private final val c3: Double

         init {
            this.c1 = c1
            this.c2 = c2
            this.s1 = s1
            this.s2 = s2
            this.c3 = Math.max(this.c1, this.c2)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c3
         }

         public override fun toString(): String {
            return "max(${this.s1}, ${this.s2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstMax).c1
                  && this.c2 == (other as Expression.Impl.ConstMax).c2
                  && this.s1 == (other as Expression.Impl.ConstMax).s1
                  && this.s2 == (other as Expression.Impl.ConstMax).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 19) + java.lang.Double.hashCode(this.c2)) + this.s1.hashCode())
               + this.s2.hashCode()
            }
      }

      private class ConstMin(c1: Double, c2: Double, s1: String, s2: String) : Expression {
         public final val c1: Double
         public final val c2: Double
         public final val s1: String
         public final val s2: String
         private final val c3: Double

         init {
            this.c1 = c1
            this.c2 = c2
            this.s1 = s1
            this.s2 = s2
            this.c3 = Math.min(this.c1, this.c2)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c3
         }

         public override fun toString(): String {
            return "min(${this.s1}, ${this.s2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstMin).c1
                  && this.c2 == (other as Expression.Impl.ConstMin).c2
                  && this.s1 == (other as Expression.Impl.ConstMin).s1
                  && this.s2 == (other as Expression.Impl.ConstMin).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 18) + java.lang.Double.hashCode(this.c2)) + this.s1.hashCode())
               + this.s2.hashCode()
            }
      }

      private class ConstMinus(c1: Double, c2: Double, s1: String, s2: String) : Expression {
         public final val c1: Double
         public final val c2: Double
         public final val s1: String
         public final val s2: String
         private final val c3: Double

         init {
            this.c1 = c1
            this.c2 = c2
            this.s1 = s1
            this.s2 = s2
            this.c3 = this.c1 - this.c2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c3
         }

         public override fun toString(): String {
            return "${this.s1} - ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstMinus).c1
                  && this.c2 == (other as Expression.Impl.ConstMinus).c2
                  && this.s1 == (other as Expression.Impl.ConstMinus).s1
                  && this.s2 == (other as Expression.Impl.ConstMinus).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 1) + java.lang.Double.hashCode(this.c2)) + this.s1.hashCode())
               + this.s2.hashCode()
            }
      }

      private class ConstMod(c1: Double, c2: Double, s1: String, s2: String) : Expression {
         public final val c1: Double
         public final val c2: Double
         public final val s1: String
         public final val s2: String
         private final val c3: Double

         init {
            this.c1 = c1
            this.c2 = c2
            this.s1 = s1
            this.s2 = s2
            this.c3 = this.c1 % this.c2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c3
         }

         public override fun toString(): String {
            return "${this.s1} % ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstMod).c1
                  && this.c2 == (other as Expression.Impl.ConstMod).c2
                  && this.s1 == (other as Expression.Impl.ConstMod).s1
                  && this.s2 == (other as Expression.Impl.ConstMod).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 4) + java.lang.Double.hashCode(this.c2)) + this.s1.hashCode())
               + this.s2.hashCode()
            }
      }

      private class ConstOperandLog(c1: Double, e2: Expression, s1: String) : Expression {
         public final val c1: Double
         public final val e2: Expression
         public final val s1: String

         init {
            this.c1 = c1
            this.e2 = e2
            this.s1 = s1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return MathKt.log(this.c1, this.e2.eval(vars))
         }

         public override fun toString(): String {
            return "log(${this.s1}, ${this.e2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstOperandLog).c1
                  && this.e2 == (other as Expression.Impl.ConstOperandLog).e2
                  && this.s1 == (other as Expression.Impl.ConstOperandLog).s1
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * java.lang.Double.hashCode(this.c1) + this.e2.hashCode()) + this.s1.hashCode()
         }
      }

      private class ConstParentheses(c1: Double, s1: String) : Expression {
         public final val c1: Double
         public final val s1: String

         init {
            this.c1 = c1
            this.s1 = s1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c1
         }

         public override fun toString(): String {
            return "(${this.s1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstParentheses).c1 && this.s1 == (other as Expression.Impl.ConstParentheses).s1
            }
         }

         public override fun hashCode(): Int {
            return 92821 * java.lang.Double.hashCode(this.c1) + this.s1.hashCode()
         }
      }

      private class ConstPlus(c1: Double, c2: Double, s1: String, s2: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val c2: Double
         public final val s1: String
         public final val s2: String
         private final val c3: Double

         init {
            this.c1 = c1
            this.c2 = c2
            this.s1 = s1
            this.s2 = s2
            this.c3 = this.c1 + this.c2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c3
         }

         public override fun c(): Double {
            return this.c3
         }

         public override fun toString(): String {
            return "${this.s1} + ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstPlus).c1
                  && this.c2 == (other as Expression.Impl.ConstPlus).c2
                  && this.s1 == (other as Expression.Impl.ConstPlus).s1
                  && this.s2 == (other as Expression.Impl.ConstPlus).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (92821 * java.lang.Double.hashCode(this.c1) + java.lang.Double.hashCode(this.c2)) + this.s1.hashCode())
               + this.s2.hashCode()
            }
      }

      private class ConstPower(c1: Double, c2: Double, s1: String, s2: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val c2: Double
         public final val s1: String
         public final val s2: String
         private final val c3: Double

         init {
            this.c1 = c1
            this.c2 = c2
            this.s1 = s1
            this.s2 = s2
            this.c3 = Math.pow(this.c1, this.c2)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c3
         }

         public override fun c(): Double {
            return this.c3
         }

         public override fun toString(): String {
            return "${this.s1} ^ ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.s1 == (other as Expression.Impl.ConstPower).s1 && this.s2 == (other as Expression.Impl.ConstPower).s2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (this.s1.hashCode() + 5) + this.s2.hashCode()
         }
      }

      private class ConstRound(c1: Double, s1: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val s1: String
         private final val c2: Double

         init {
            this.c1 = c1
            this.s1 = s1
            this.c2 = Math.rint(this.c1)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c2
         }

         public override fun c(): Double {
            return this.c2
         }

         public override fun toString(): String {
            return "round(${this.s1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstRound).c1 && this.s1 == (other as Expression.Impl.ConstRound).s1
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (java.lang.Double.hashCode(this.c1) + 9) + this.s1.hashCode()
         }
      }

      private class ConstSecondDivide(e1: Expression, c2: Double, s2: String) : Expression {
         public final val e1: Expression
         public final val c2: Double
         public final val s2: String

         init {
            this.e1 = e1
            this.c2 = c2
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e1.eval(vars) / this.c2
         }

         public override fun toString(): String {
            return "${this.e1} / ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ConstSecondDivide).e1
                  && this.c2 == (other as Expression.Impl.ConstSecondDivide).c2
                  && this.s2 == (other as Expression.Impl.ConstSecondDivide).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (this.e1.hashCode() + 3) + java.lang.Double.hashCode(this.c2)) + this.s2.hashCode()
         }
      }

      private class ConstSecondIncr(e1: Expression, c2: Double, s2: String) : Expression {
         public final val e1: Expression
         public final val c2: Double
         public final val s2: String

         init {
            this.e1 = e1
            this.c2 = c2
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            val base: Double = this.e1.eval(vars)
            return base - base % this.c2
         }

         public override fun toString(): String {
            return "incr(${this.e1}, ${this.s2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ConstSecondIncr).e1
                  && this.c2 == (other as Expression.Impl.ConstSecondIncr).c2
                  && this.s2 == (other as Expression.Impl.ConstSecondIncr).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (this.e1.hashCode() + 17) + java.lang.Double.hashCode(this.c2)) + this.s2.hashCode()
         }
      }

      private class ConstSecondMax(e1: Expression, c2: Double, s2: String) : Expression {
         public final val e1: Expression
         public final val c2: Double
         public final val s2: String

         init {
            this.e1 = e1
            this.c2 = c2
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.max(this.e1.eval(vars), this.c2)
         }

         public override fun toString(): String {
            return "max(${this.e1}, ${this.s2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ConstSecondMax).e1
                  && this.c2 == (other as Expression.Impl.ConstSecondMax).c2
                  && this.s2 == (other as Expression.Impl.ConstSecondMax).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (this.e1.hashCode() + 19) + java.lang.Double.hashCode(this.c2)) + this.s2.hashCode()
         }
      }

      private class ConstSecondMin(e1: Expression, c2: Double, s2: String) : Expression {
         public final val e1: Expression
         public final val c2: Double
         public final val s2: String

         init {
            this.e1 = e1
            this.c2 = c2
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.min(this.e1.eval(vars), this.c2)
         }

         public override fun toString(): String {
            return "min(${this.e1}, ${this.s2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ConstSecondMin).e1
                  && this.c2 == (other as Expression.Impl.ConstSecondMin).c2
                  && this.s2 == (other as Expression.Impl.ConstSecondMin).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (this.e1.hashCode() + 18) + java.lang.Double.hashCode(this.c2)) + this.s2.hashCode()
         }
      }

      private class ConstSecondMinus(e1: Expression, c2: Double, s2: String) : Expression {
         public final val e1: Expression
         public final val c2: Double
         public final val s2: String

         init {
            this.e1 = e1
            this.c2 = c2
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e1.eval(vars) - this.c2
         }

         public override fun toString(): String {
            return "${this.e1} - ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ConstSecondMinus).e1
                  && this.c2 == (other as Expression.Impl.ConstSecondMinus).c2
                  && this.s2 == (other as Expression.Impl.ConstSecondMinus).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (this.e1.hashCode() + 1) + java.lang.Double.hashCode(this.c2)) + this.s2.hashCode()
         }
      }

      private class ConstSecondMod(e1: Expression, c2: Double, s2: String) : Expression {
         public final val e1: Expression
         public final val c2: Double
         public final val s2: String

         init {
            this.e1 = e1
            this.c2 = c2
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e1.eval(vars) % this.c2
         }

         public override fun toString(): String {
            return "${this.e1} % ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ConstSecondMod).e1
                  && this.c2 == (other as Expression.Impl.ConstSecondMod).c2
                  && this.s2 == (other as Expression.Impl.ConstSecondMod).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (this.e1.hashCode() + 4) + java.lang.Double.hashCode(this.c2)) + this.s2.hashCode()
         }
      }

      private class ConstSecondPlus(e1: Expression, c2: Double, s2: String) : Expression {
         public final val e1: Expression
         public final val c2: Double
         public final val s2: String

         init {
            this.e1 = e1
            this.c2 = c2
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e1.eval(vars) + this.c2
         }

         public override fun toString(): String {
            return "${this.e1} + ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ConstSecondPlus).e1
                  && this.c2 == (other as Expression.Impl.ConstSecondPlus).c2
                  && this.s2 == (other as Expression.Impl.ConstSecondPlus).s2
               }
         }

         public override fun hashCode(): Int {
            return 95821 * (92821 * this.e1.hashCode() + java.lang.Double.hashCode(this.c2)) + this.s2.hashCode()
         }
      }

      private class ConstSecondTimes(e1: Expression, c2: Double, s2: String) : Expression {
         public final val e1: Expression
         public final val c2: Double
         public final val s2: String

         init {
            this.e1 = e1
            this.c2 = c2
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e1.eval(vars) * this.c2
         }

         public override fun toString(): String {
            return "${this.e1} * ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ConstSecondTimes).e1
                  && this.c2 == (other as Expression.Impl.ConstSecondTimes).c2
                  && this.s2 == (other as Expression.Impl.ConstSecondTimes).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (this.e1.hashCode() + 2) + java.lang.Double.hashCode(this.c2)) + this.s2.hashCode()
         }
      }

      private class ConstSin(c1: Double, s1: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val s1: String
         private final val c3: Double

         init {
            this.c1 = c1
            this.s1 = s1
            this.c3 = Mth.sin(this.c1)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c3
         }

         public override fun c(): Double {
            return this.c3
         }

         public override fun toString(): String {
            return "sin(${this.s1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstSin).c1 && this.s1 == (other as Expression.Impl.ConstSin).s1
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (java.lang.Double.hashCode(this.c1) + 15) + this.s1.hashCode()
         }
      }

      private class ConstSqrt(c1: Double, s1: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val s1: String
         private final val c2: Double

         init {
            this.c1 = c1
            this.s1 = s1
            this.c2 = Math.sqrt(this.c1)
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c2
         }

         public override fun c(): Double {
            return this.c2
         }

         public override fun toString(): String {
            return "sqrt(${this.s1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstSqrt).c1 && this.s1 == (other as Expression.Impl.ConstSqrt).s1
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (java.lang.Double.hashCode(this.c1) + 6) + this.s1.hashCode()
         }
      }

      private class ConstTimes(c1: Double, c2: Double, s1: String, s2: String) : Expression {
         public final val c1: Double
         public final val c2: Double
         public final val s1: String
         public final val s2: String
         private final val c3: Double

         init {
            this.c1 = c1
            this.c2 = c2
            this.s1 = s1
            this.s2 = s2
            this.c3 = this.c1 * this.c2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c3
         }

         public override fun toString(): String {
            return "${this.s1} * ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.ConstTimes).c1
                  && this.c2 == (other as Expression.Impl.ConstTimes).c2
                  && this.s1 == (other as Expression.Impl.ConstTimes).s1
                  && this.s2 == (other as Expression.Impl.ConstTimes).s2
               }
         }

         public override fun hashCode(): Int {
            return 92821 * (92821 * (92821 * (java.lang.Double.hashCode(this.c1) + 2) + java.lang.Double.hashCode(this.c2)) + this.s1.hashCode())
               + this.s2.hashCode()
            }
      }

      private class Constant(c1: Double) : Expression, Expression.Impl.Const {
         public final val c1: Double

         init {
            this.c1 = c1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c1
         }

         public override fun c(): Double {
            return this.c1
         }

         public override fun toString(): String {
            val var10000: java.lang.String = Expression.Impl.CONST_FORMAT.format(this.c1)
            return var10000
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.Constant).c1
            }
         }

         public override fun hashCode(): Int {
            return java.lang.Double.hashCode(this.c1)
         }
      }

      private class ExpAbs(e1: Expression) : Expression {
         public final val e1: Expression

         init {
            this.e1 = e1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.abs(this.e1.eval(vars))
         }

         public override fun toString(): String {
            return "abs(${this.e1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpAbs).e1
            }
         }

         public override fun hashCode(): Int {
            return this.e1.hashCode() + 14
         }
      }

      private class ExpCeil(e1: Expression) : Expression {
         public final val e1: Expression

         init {
            this.e1 = e1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.ceil(this.e1.eval(vars))
         }

         public override fun toString(): String {
            return "ceil(${this.e1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpCeil).e1
            }
         }

         public override fun hashCode(): Int {
            return this.e1.hashCode() + 7
         }
      }

      private class ExpConstPower(e1: Expression, c2: Double, s2: String) : Expression {
         public final val e1: Expression
         public final val c2: Double
         public final val s2: String

         init {
            this.e1 = e1
            this.c2 = c2
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.pow(this.e1.eval(vars), this.c2)
         }

         public override fun toString(): String {
            return "${this.e1} ^ ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpConstPower).e1
                  && this.c2 == (other as Expression.Impl.ExpConstPower).c2
                  && this.s2 == (other as Expression.Impl.ExpConstPower).s2
               }
         }

         public override fun hashCode(): Int {
            return 95821 * (92821 * (this.e1.hashCode() + 5) + java.lang.Double.hashCode(this.c2)) + this.s2.hashCode()
         }
      }

      private class ExpCos(e1: Expression) : Expression {
         public final val e1: Expression

         init {
            this.e1 = e1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Mth.cos(this.e1.eval(vars))
         }

         public override fun toString(): String {
            return "cos(${this.e1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpCos).e1
            }
         }

         public override fun hashCode(): Int {
            return this.e1.hashCode() + 16
         }
      }

      private class ExpDivide(e1: Expression, e2: Expression) : Expression {
         public final val e1: Expression
         public final val e2: Expression

         init {
            this.e1 = e1
            this.e2 = e2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e1.eval(vars) / this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "${this.e1} / ${this.e2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpDivide).e1 && this.e2 == (other as Expression.Impl.ExpDivide).e2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (this.e1.hashCode() + 3) + this.e2.hashCode()
         }
      }

      private class ExpFloor(e1: Expression) : Expression {
         public final val e1: Expression

         init {
            this.e1 = e1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.floor(this.e1.eval(vars))
         }

         public override fun toString(): String {
            return "floor(${this.e1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpFloor).e1
            }
         }

         public override fun hashCode(): Int {
            return this.e1.hashCode() + 8
         }
      }

      private class ExpIncr(e1: Expression, e2: Expression) : Expression {
         public final val e1: Expression
         public final val e2: Expression

         init {
            this.e1 = e1
            this.e2 = e2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            val base: Double = this.e1.eval(vars)
            return base - base % this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "incr(${this.e1}, ${this.e2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpIncr).e1 && this.e2 == (other as Expression.Impl.ExpIncr).e2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (this.e1.hashCode() + 17) + this.e2.hashCode()
         }
      }

      private class ExpIntPower(e1: Expression, c2: Int, s2: String) : Expression {
         public final val e1: Expression
         public final val c2: Int
         public final val s2: String
         public final val e2: Expression

         init {
            this.e1 = e1
            this.c2 = c2
            this.s2 = s2
            var exp: Expression = Expression.Impl.$$INSTANCE.times(this.e1, this.e1)
            var i: Int = 2

            for (var6 in this.c2..i) {
               exp = Expression.Impl.$$INSTANCE.times(exp, this.e1)
            }

            this.e2 = exp
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "${this.e1} ^ ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpIntPower).e1
                  && this.c2 == (other as Expression.Impl.ExpIntPower).c2
                  && this.s2 == (other as Expression.Impl.ExpIntPower).s2
               }
         }

         public override fun hashCode(): Int {
            return 95821 * (92821 * (this.e1.hashCode() + 5) + Integer.hashCode(this.c2)) + this.s2.hashCode()
         }
      }

      private class ExpLn(e1: Expression) : Expression {
         public final val e1: Expression

         init {
            this.e1 = e1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.log(this.e1.eval(vars))
         }

         public override fun toString(): String {
            return "ln(${this.e1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpLn).e1
            }
         }

         public override fun hashCode(): Int {
            return this.e1.hashCode() + 13
         }
      }

      private class ExpLog(e1: Expression, e2: Expression) : Expression {
         public final val e1: Expression
         public final val e2: Expression

         init {
            this.e1 = e1
            this.e2 = e2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return MathKt.log(this.e1.eval(vars), this.e2.eval(vars))
         }

         public override fun toString(): String {
            return "log(${this.e1}, ${this.e2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpLog).e1 && this.e2 == (other as Expression.Impl.ExpLog).e2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * this.e1.hashCode() + this.e2.hashCode()
         }
      }

      private class ExpLog10(e1: Expression) : Expression {
         public final val e1: Expression

         init {
            this.e1 = e1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.log10(this.e1.eval(vars))
         }

         public override fun toString(): String {
            return "log10(${this.e1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpLog10).e1
            }
         }

         public override fun hashCode(): Int {
            return this.e1.hashCode() + 11
         }
      }

      private class ExpLog2(e1: Expression) : Expression {
         public final val e1: Expression

         init {
            this.e1 = e1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return MathKt.log2(this.e1.eval(vars))
         }

         public override fun toString(): String {
            return "log2(${this.e1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpLog2).e1
            }
         }

         public override fun hashCode(): Int {
            return this.e1.hashCode() + 12
         }
      }

      private class ExpMax(e1: Expression, e2: Expression) : Expression {
         public final val e1: Expression
         public final val e2: Expression

         init {
            this.e1 = e1
            this.e2 = e2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.max(this.e1.eval(vars), this.e2.eval(vars))
         }

         public override fun toString(): String {
            return "max(${this.e1}, ${this.e2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpMax).e1 && this.e2 == (other as Expression.Impl.ExpMax).e2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (this.e1.hashCode() + 19) + this.e2.hashCode()
         }
      }

      private class ExpMin(e1: Expression, e2: Expression) : Expression {
         public final val e1: Expression
         public final val e2: Expression

         init {
            this.e1 = e1
            this.e2 = e2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.min(this.e1.eval(vars), this.e2.eval(vars))
         }

         public override fun toString(): String {
            return "min(${this.e1}, ${this.e2})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpMin).e1 && this.e2 == (other as Expression.Impl.ExpMin).e2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (this.e1.hashCode() + 18) + this.e2.hashCode()
         }
      }

      private class ExpMinus(e1: Expression, e2: Expression) : Expression {
         public final val e1: Expression
         public final val e2: Expression

         init {
            this.e1 = e1
            this.e2 = e2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e1.eval(vars) - this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "${this.e1} - ${this.e2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpMinus).e1 && this.e2 == (other as Expression.Impl.ExpMinus).e2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (this.e1.hashCode() + 1) + this.e2.hashCode()
         }
      }

      private class ExpMod(e1: Expression, e2: Expression) : Expression {
         public final val e1: Expression
         public final val e2: Expression

         init {
            this.e1 = e1
            this.e2 = e2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e1.eval(vars) % this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "${this.e1} % ${this.e2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpMod).e1 && this.e2 == (other as Expression.Impl.ExpMod).e2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (this.e1.hashCode() + 4) + this.e2.hashCode()
         }
      }

      private class ExpParentheses(e1: Expression) : Expression {
         public final val e1: Expression

         init {
            this.e1 = e1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e1.eval(vars)
         }

         public override fun toString(): String {
            return "(${this.e1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpParentheses).e1
            }
         }

         public override fun hashCode(): Int {
            return this.e1.hashCode()
         }
      }

      private class ExpPlus(e1: Expression, e2: Expression) : Expression {
         public final val e1: Expression
         public final val e2: Expression

         init {
            this.e1 = e1
            this.e2 = e2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e1.eval(vars) + this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "${this.e1} + ${this.e2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpPlus).e1 && this.e2 == (other as Expression.Impl.ExpPlus).e2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * this.e1.hashCode() + this.e2.hashCode()
         }
      }

      private class ExpPower(e1: Expression, e2: Expression) : Expression {
         public final val e1: Expression
         public final val e2: Expression

         init {
            this.e1 = e1
            this.e2 = e2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.pow(this.e1.eval(vars), this.e2.eval(vars))
         }

         public override fun toString(): String {
            return "${this.e1} ^ ${this.e2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpPower).e1 && this.e2 == (other as Expression.Impl.ExpPower).e2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (this.e1.hashCode() + 5) + this.e2.hashCode()
         }
      }

      private class ExpRound(e1: Expression) : Expression {
         public final val e1: Expression

         init {
            this.e1 = e1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.rint(this.e1.eval(vars))
         }

         public override fun toString(): String {
            return "round(${this.e1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpRound).e1
            }
         }

         public override fun hashCode(): Int {
            return this.e1.hashCode() + 9
         }
      }

      private class ExpSin(e1: Expression) : Expression {
         public final val e1: Expression

         init {
            this.e1 = e1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Mth.sin(this.e1.eval(vars))
         }

         public override fun toString(): String {
            return "sin(${this.e1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpSin).e1
            }
         }

         public override fun hashCode(): Int {
            return this.e1.hashCode() + 15
         }
      }

      private class ExpSqrt(e1: Expression) : Expression {
         public final val e1: Expression

         init {
            this.e1 = e1
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return Math.sqrt(this.e1.eval(vars))
         }

         public override fun toString(): String {
            return "sqrt(${this.e1})"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpSqrt).e1
            }
         }

         public override fun hashCode(): Int {
            return this.e1.hashCode() + 6
         }
      }

      private class ExpTimes(e1: Expression, e2: Expression) : Expression {
         public final val e1: Expression
         public final val e2: Expression

         init {
            this.e1 = e1
            this.e2 = e2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e1.eval(vars) * this.e2.eval(vars)
         }

         public override fun toString(): String {
            return "${this.e1} * ${this.e2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.ExpTimes).e1 && this.e2 == (other as Expression.Impl.ExpTimes).e2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (this.e1.hashCode() + 2) + this.e2.hashCode()
         }
      }

      public fun interface NamedExpression {
         public abstract fun get(reader: StringReader, context: String, chunk: String): Expression {
         }
      }

      private class OneConstPower(c1: Double, s2: String) : Expression, Expression.Impl.Const {
         public final val c1: Double
         public final val s2: String

         init {
            this.c1 = c1
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.c1
         }

         public override fun c(): Double {
            return this.c1
         }

         public override fun toString(): String {
            return "${this.c1} ^ ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.c1 == (other as Expression.Impl.OneConstPower).c1 && this.s2 == (other as Expression.Impl.OneConstPower).s2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (java.lang.Double.hashCode(this.c1) + 5) + this.s2.hashCode()
         }
      }

      private class OneExpPower(e1: Expression, s2: String) : Expression {
         public final val e1: Expression
         public final val s2: String

         init {
            this.e1 = e1
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return this.e1.eval(vars)
         }

         public override fun toString(): String {
            return "${this.e1} ^ ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.e1 == (other as Expression.Impl.OneExpPower).e1 && this.s2 == (other as Expression.Impl.OneExpPower).s2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (this.e1.hashCode() + 5) + this.s2.hashCode()
         }
      }

      private class Variable(variable: Char) : Expression {
         public final val variable: Char

         init {
            this.variable = variable
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            val var10000: java.lang.Double = vars.get(this.variable) as java.lang.Double
            if (var10000 != null) {
               return var10000
            } else {
               throw IllegalStateException("Expected variable '${this.variable}', didn't find")
            }
         }

         public override fun toString(): String {
            return java.lang.String.valueOf(this.variable)
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.variable == (other as Expression.Impl.Variable).variable
            }
         }

         public override fun hashCode(): Int {
            return Character.hashCode(this.variable)
         }
      }

      private class ZeroPower(s1: String, s2: String) : Expression, Expression.Impl.Const {
         public final val s1: String
         public final val s2: String

         init {
            this.s1 = s1
            this.s2 = s2
         }

         public override fun eval(vars: Map<Char, Double>): Double {
            return 1.0
         }

         public override fun c(): Double {
            return 1.0
         }

         public override fun toString(): String {
            return "${this.s1} ^ ${this.s2}"
         }

         public override operator fun equals(other: Any?): Boolean {
            if (this === other) {
               return true
            } else if (!(this.getClass() == (if (other != null) other.getClass() else null))) {
               return false
            } else {
               return this.s1 == (other as Expression.Impl.ZeroPower).s1 && this.s2 == (other as Expression.Impl.ZeroPower).s2
            }
         }

         public override fun hashCode(): Int {
            return 92821 * (this.s1.hashCode() + 5) + this.s2.hashCode()
         }
      }
   }
}
