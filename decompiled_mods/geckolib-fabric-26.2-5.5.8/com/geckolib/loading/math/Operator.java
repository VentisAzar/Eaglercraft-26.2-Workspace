package com.geckolib.loading.math;

import it.unimi.dsi.fastutil.chars.CharOpenHashSet;
import it.unimi.dsi.fastutil.chars.CharSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

public record Operator(String symbol, int precedence, Operator.Operation operation) implements Comparable<Operator> {
   private static final Map<String, Operator> OPERATORS = new Object2ObjectOpenHashMap(14);
   private static final CharSet OPERATOR_SYMBOLS = (CharSet)Util.make(new CharOpenHashSet(15), set -> set.addAll(Arrays.asList('?', ':', ',')));
   private static int LONGEST_OPERATOR;
   public static final Operator ASSIGN_VARIABLE = register("=", 1, (a, b) -> 0.0);
   public static final Operator OR = registerAlias(register("||", 2, (a, b) -> a == 0.0 && b == 0.0 ? 0.0 : 1.0), "|");
   public static final Operator AND = registerAlias(register("&&", 3, (a, b) -> a != 0.0 && b != 0.0 ? 1.0 : 0.0), "&");
   public static final Operator EQUAL = register("==", 4, (a, b) -> Math.abs(a - b) < 1.0E-5 ? 1.0 : 0.0);
   public static final Operator NOT_EQUAL = register("!=", 4, (a, b) -> Math.abs(a - b) >= 1.0E-5 ? 1.0 : 0.0);
   public static final Operator LT = register("<", 5, (a, b) -> a < b ? 1.0 : 0.0);
   public static final Operator LTE = register("<=", 5, (a, b) -> a <= b ? 1.0 : 0.0);
   public static final Operator GT = register(">", 5, (a, b) -> a > b ? 1.0 : 0.0);
   public static final Operator GTE = register(">=", 5, (a, b) -> a >= b ? 1.0 : 0.0);
   public static final Operator ADD = register("+", 6, Double::sum);
   public static final Operator SUB = register("-", 6, (a, b) -> a - b);
   public static final Operator MUL = register("*", 7, (a, b) -> a * b);
   public static final Operator DIV = register("/", 7, (a, b) -> b == 0.0 ? a : a / b);
   public static final Operator MOD = register("%", 7, (a, b) -> b == 0.0 ? a : a % b);
   public static final Operator POW = register("^", 8, Math::pow);

   public static Operator register(String symbol, int precedence, Operator.Operation operation) {
      Operator operator = new Operator(symbol, precedence, operation);
      if (OPERATORS.put(symbol, operator) != null) {
         throw new IllegalArgumentException("Attempting to register an already existing operator! '" + symbol + "'");
      }

      for (char symbolChar : symbol.toCharArray()) {
         OPERATOR_SYMBOLS.add(symbolChar);
      }

      LONGEST_OPERATOR = Math.max(LONGEST_OPERATOR, symbol.length());
      return operator;
   }

   public static Operator registerAlias(Operator original, String... aliases) {
      for (String alias : aliases) {
         if (OPERATORS.put(alias, original) != null) {
            throw new IllegalArgumentException("Attempting to register an already existing operator! '" + alias + "'");
         }

         for (char symbolChar : alias.toCharArray()) {
            OPERATOR_SYMBOLS.add(symbolChar);
         }

         LONGEST_OPERATOR = Math.max(LONGEST_OPERATOR, alias.length());
      }

      return original;
   }

   public static boolean isOperator(String symbol) {
      return OPERATORS.containsKey(symbol);
   }

   public static Optional<Operator> getOperatorFor(String symbol) {
      return Optional.ofNullable(OPERATORS.get(symbol));
   }

   public static int maxOperatorLength() {
      return LONGEST_OPERATOR;
   }

   public static boolean isOperativeSymbol(char symbol) {
      return OPERATOR_SYMBOLS.contains(symbol);
   }

   public double compute(double argA, double argB) {
      return this.operation.compute(argA, argB);
   }

   public int compareTo(Operator operator) {
      return Integer.compare(this.precedence, operator.precedence);
   }

   public boolean takesPrecedenceOver(@Nullable Operator operator) {
      return operator == null || this.compareTo(operator) > 0;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.symbol);
   }

   @FunctionalInterface
   public interface Operation {
      double compute(double var1, double var3);
   }
}
