package com.geckolib.loading.math;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.definition.animation.DoubleOrString;
import com.geckolib.loading.math.function.MathFunction;
import com.geckolib.loading.math.function.generic.ACosFunction;
import com.geckolib.loading.math.function.generic.ASinFunction;
import com.geckolib.loading.math.function.generic.ATan2Function;
import com.geckolib.loading.math.function.generic.ATanFunction;
import com.geckolib.loading.math.function.generic.AbsFunction;
import com.geckolib.loading.math.function.generic.CosFunction;
import com.geckolib.loading.math.function.generic.ExpFunction;
import com.geckolib.loading.math.function.generic.LogFunction;
import com.geckolib.loading.math.function.generic.ModFunction;
import com.geckolib.loading.math.function.generic.PowFunction;
import com.geckolib.loading.math.function.generic.SinFunction;
import com.geckolib.loading.math.function.generic.SqrtFunction;
import com.geckolib.loading.math.function.limit.ClampFunction;
import com.geckolib.loading.math.function.limit.MaxFunction;
import com.geckolib.loading.math.function.limit.MinFunction;
import com.geckolib.loading.math.function.misc.PiFunction;
import com.geckolib.loading.math.function.misc.ToDegFunction;
import com.geckolib.loading.math.function.misc.ToRadFunction;
import com.geckolib.loading.math.function.random.DieRollFunction;
import com.geckolib.loading.math.function.random.DieRollIntegerFunction;
import com.geckolib.loading.math.function.random.RandomFunction;
import com.geckolib.loading.math.function.random.RandomIntegerFunction;
import com.geckolib.loading.math.function.round.CeilFunction;
import com.geckolib.loading.math.function.round.FloorFunction;
import com.geckolib.loading.math.function.round.HermiteBlendFunction;
import com.geckolib.loading.math.function.round.LerpFunction;
import com.geckolib.loading.math.function.round.LerpRotFunction;
import com.geckolib.loading.math.function.round.MinAngleFunction;
import com.geckolib.loading.math.function.round.RoundFunction;
import com.geckolib.loading.math.function.round.TruncateFunction;
import com.geckolib.loading.math.value.BooleanNegate;
import com.geckolib.loading.math.value.Calculation;
import com.geckolib.loading.math.value.CompoundValue;
import com.geckolib.loading.math.value.Constant;
import com.geckolib.loading.math.value.Group;
import com.geckolib.loading.math.value.Negative;
import com.geckolib.loading.math.value.Ternary;
import com.geckolib.loading.math.value.Variable;
import com.geckolib.loading.math.value.VariableAssignment;
import com.geckolib.object.CompoundException;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import net.minecraft.util.Util;
import org.apache.logging.log4j.Level;
import org.jspecify.annotations.Nullable;

public class MathParser {
   private static final Pattern EXPRESSION_FORMAT = Pattern.compile("^[\\w\\s_+-/*%^&|<>=!?:;.,(){}]+$");
   private static final Pattern WHITESPACE = Pattern.compile("\\s");
   private static final Pattern NUMERIC_FORMAT = Pattern.compile("^-?(\\d+(\\.\\d+)?|\\.\\d+)$");
   private static final Pattern VARIABLE_FORMAT = Pattern.compile("^[a-z_]+(\\.\\w+)+$");
   private static final String MOLANG_RETURN = "return";
   private static final String STATEMENT_DELIMITER = ";";
   private static final Map<String, MathFunction.Factory<?>> FUNCTION_FACTORIES = (Map<String, MathFunction.Factory<?>>)Util.make(
      new ConcurrentHashMap(18), map -> {
         map.put("math.abs", AbsFunction::new);
         map.put("math.acos", ACosFunction::new);
         map.put("math.asin", ASinFunction::new);
         map.put("math.atan", ATanFunction::new);
         map.put("math.atan2", ATan2Function::new);
         map.put("math.ceil", CeilFunction::new);
         map.put("math.clamp", ClampFunction::new);
         map.put("math.cos", CosFunction::new);
         map.put("math.die_roll", DieRollFunction::new);
         map.put("math.die_roll_integer", DieRollIntegerFunction::new);
         map.put("math.exp", ExpFunction::new);
         map.put("math.floor", FloorFunction::new);
         map.put("math.hermite_blend", HermiteBlendFunction::new);
         map.put("math.lerp", LerpFunction::new);
         map.put("math.lerprotate", LerpRotFunction::new);
         map.put("math.ln", LogFunction::new);
         map.put("math.max", MaxFunction::new);
         map.put("math.min", MinFunction::new);
         map.put("math.min_angle", MinAngleFunction::new);
         map.put("math.mod", ModFunction::new);
         map.put("math.pi", PiFunction::new);
         map.put("math.pow", PowFunction::new);
         map.put("math.random", RandomFunction::new);
         map.put("math.random_integer", RandomIntegerFunction::new);
         map.put("math.round", RoundFunction::new);
         map.put("math.sin", SinFunction::new);
         map.put("math.sqrt", SqrtFunction::new);
         map.put("math.to_deg", ToDegFunction::new);
         map.put("math.to_rad", ToRadFunction::new);
         map.put("math.trunc", TruncateFunction::new);
      }
   );
   protected final MathParser.Deduplicator deduplicator;

   protected MathParser() {
      this(MathParser.Deduplicator.NONE);
   }

   protected MathParser(MathParser.Deduplicator deduplicator) {
      this.deduplicator = deduplicator;
   }

   public static MathParser create() {
      return new MathParser();
   }

   public static MathParser createWithDeduplication() {
      return new MathParser(MathParser.Deduplicator.defaultImpl());
   }

   public static void registerFunction(String name, MathFunction.Factory<?> factory) {
      if (FUNCTION_FACTORIES.put(name, factory) != null) {
         GeckoLibConstants.LOGGER.log(Level.WARN, "Duplicate registration of MathFunction: '{}'. Ignore if intentional override", name);
      }

      GeckoLibConstants.LOGGER.log(Level.DEBUG, "Registered MathFunction '{}'", name);
   }

   public static void registerVariable(Variable variable) {
      MolangQueries.registerVariable(variable);
   }

   public static void setVariable(String name, ToDoubleFunction<ControllerState> value) {
      getVariableFor(name).set(value);
   }

   public static Variable getVariableFor(String name) {
      return MolangQueries.getVariableFor(name);
   }

   public static boolean isFunctionRegistered(String name) {
      return FUNCTION_FACTORIES.containsKey(name);
   }

   public MathValue compileDoubleOrString(DoubleOrString value) {
      return value.isDouble() ? this.compileConstant(value.doubleValue()) : this.compileMolang(value.stringValue());
   }

   public MathValue compileConstant(double value) {
      return this.deduplicator.apply(value);
   }

   public MathValue compileMolang(String expression) {
      if (expression.isBlank()) {
         return this.compileConstant(0.0);
      }

      if (!EXPRESSION_FORMAT.matcher(expression).matches()) {
         throw new CompoundException("Invalid characters found in expression: '" + expression + "'");
      }

      expression = WHITESPACE.matcher(expression).replaceAll("").toLowerCase(Locale.ROOT);
      return this.deduplicator.apply(expression, str -> {
         if (str.startsWith("return")) {
            str = str.substring("return".length());
            if (str.contains(";")) {
               str = str.substring(0, str.indexOf(";"));
            }
         } else if (str.contains(";")) {
            String[] subExpressions = str.split(";");
            List<MathValue> subValues = new ObjectArrayList(subExpressions.length);

            for (String subExpression : subExpressions) {
               if (!subExpression.isBlank()) {
                  boolean isReturn = subExpression.startsWith("return");
                  if (isReturn) {
                     subExpression = subExpression.substring("return".length());
                  }

                  subValues.add(this.compileExpression(subExpression));
                  if (isReturn) {
                     break;
                  }
               }
            }

            if (subValues.isEmpty()) {
               return this.compileConstant(0.0);
            }

            return this.deduplicate(new CompoundValue(subValues.toArray(new MathValue[0])));
         }

         return this.compileExpression(str);
      });
   }

   protected Optional<MathValue> buildFunction(String name, MathValue... values) {
      if (!FUNCTION_FACTORIES.containsKey(name)) {
         return Optional.empty();
      }

      try {
         return Optional.of(this.deduplicate(FUNCTION_FACTORIES.get(name).createAndValidate(values)));
      } catch (IllegalArgumentException ex) {
         throw new CompoundException("Invalid math function arguments provided in Molang expression '" + name + "'", ex);
      }
   }

   protected MathValue compileExpression(String expression) {
      try {
         return this.parseSymbols(this.compileSymbols(this.decomposeExpression(expression)));
      } catch (CompoundException ex) {
         throw ex.withMessage("Failed to parse expression '" + expression + "'");
      }
   }

   protected char[] decomposeExpression(String expression) throws CompoundException {
      char[] chars = expression.toCharArray();
      int groupState = 0;
      int curlyBraceState = 0;

      for (char character : chars) {
         switch (character) {
            case '(':
               groupState++;
               break;
            case ')':
               groupState--;
               break;
            case '{':
               curlyBraceState++;
               break;
            case '}':
               curlyBraceState--;
         }

         if (groupState < 0) {
            throw new CompoundException("Closing parenthesis before opening parenthesis in expression '" + expression + "'");
         }

         if (curlyBraceState < 0) {
            throw new CompoundException("Closing curly brace before opening curly brace in expression '" + expression + "'");
         }
      }

      if (groupState != 0) {
         throw new CompoundException("Uneven parenthesis in expression, each opening brace must have a pairing close brace '" + expression + "'");
      } else if (curlyBraceState != 0) {
         throw new CompoundException("Uneven curly braces in expression, each opening brace must have a pairing close brace '" + expression + "'");
      } else {
         return chars;
      }
   }

   protected @Nullable String tryMergeOperativeSymbols(char[] chars, int index) {
      char ch = chars[index];
      if (!Operator.isOperativeSymbol(ch)) {
         return null;
      }

      int maxLength = Math.min(chars.length - index, Operator.maxOperatorLength());

      for (int length = maxLength; length > 0; length--) {
         String testOperator = String.copyValueOf(chars, index, length);
         if (Operator.isOperator(testOperator)) {
            return testOperator;
         }
      }

      return ch != '?' && ch != ':' && ch != ',' ? null : String.valueOf(ch);
   }

   protected List<Either<String, List<MathValue>>> compileSymbols(char[] chars) {
      List<Either<String, List<MathValue>>> symbols = new ObjectArrayList();
      StringBuilder buffer = new StringBuilder();
      int lastSymbolIndex = -1;

      for (int i = 0; i < chars.length; i++) {
         char ch = chars[i];
         if (ch != '-' || !buffer.isEmpty() || !symbols.isEmpty() && lastSymbolIndex != symbols.size() - 1) {
            String operator = this.tryMergeOperativeSymbols(chars, i);
            if (operator != null) {
               i += operator.length() - 1;
               if (!buffer.isEmpty()) {
                  symbols.add(Either.left(buffer.toString()));
               }

               lastSymbolIndex = symbols.size();
               symbols.add(Either.left(operator));
               buffer.setLength(0);
            } else if (ch != '(') {
               buffer.append(ch);
            } else {
               if (!buffer.isEmpty()) {
                  symbols.add(Either.left(buffer.toString()));
                  buffer.setLength(0);
               }

               List<MathValue> subValues = new ObjectArrayList();
               int groupState = 1;

               for (int j = i + 1; j < chars.length; j++) {
                  char groupChar = chars[j];
                  if (groupChar == '(') {
                     groupState++;
                  } else if (groupChar == ')') {
                     groupState--;
                  } else if (groupChar == ',' && groupState == 1) {
                     subValues.add(this.parseSymbols(this.compileSymbols(buffer.toString().toCharArray())));
                     buffer.setLength(0);
                     continue;
                  }

                  if (groupState == 0) {
                     if (!buffer.isEmpty()) {
                        if (symbols.isEmpty()
                           || !symbols.getLast().left().filter("-"::equals).isPresent()
                           || symbols.size() != 1 && !symbols.get(symbols.size() - 2).left().filter(Operator::isOperator).isPresent()) {
                           subValues.add(this.parseSymbols(this.compileSymbols(buffer.toString().toCharArray())));
                        } else {
                           symbols.removeLast();
                           subValues.add(this.deduplicate(this.parseSymbols(this.compileSymbols(buffer.toString().toCharArray())), Negative::new));
                        }
                     }

                     i = j;
                     symbols.add(Either.right(subValues));
                     buffer.setLength(0);
                     break;
                  }

                  buffer.append(groupChar);
               }
            }
         } else {
            buffer.append(ch);
         }
      }

      if (!buffer.isEmpty()) {
         symbols.add(Either.left(buffer.toString()));
      }

      return symbols;
   }

   protected MathValue parseSymbols(List<Either<String, List<MathValue>>> symbols) throws CompoundException {
      if (symbols.size() == 2) {
         Optional<String> prefix = symbols.getFirst().left().filter(left -> left.startsWith("-") || left.startsWith("!") || isFunctionRegistered(left));
         Optional<List<MathValue>> group = symbols.get(1).right();
         if (prefix.isPresent() && group.isPresent()) {
            Optional<? extends MathValue> value = this.compileFunction(prefix.get(), group.get());
            return value.orElseThrow(() -> new CompoundException("Unable to parse function '" + prefix.get() + "' with arguments: " + group.get()));
         }
      }

      return this.compileValue(symbols).orElseThrow(() -> new CompoundException("Unable to parse compiled symbols from expression: " + symbols));
   }

   protected Optional<? extends MathValue> compileValue(List<Either<String, List<MathValue>>> symbols) throws CompoundException {
      if (symbols.size() == 1) {
         return this.compileSingleValue(symbols.getFirst());
      }

      Optional<MathValue> assignment = this.compileAssignment(symbols);
      if (assignment.isPresent()) {
         return assignment;
      }

      Optional<MathValue> ternary = this.compileTernary(symbols);
      return ternary.isPresent() ? ternary : this.compileCalculation(symbols);
   }

   protected Optional<MathValue> compileSingleValue(Either<String, List<MathValue>> symbol) throws CompoundException {
      if (symbol.right().isPresent()) {
         if (((List)symbol.right().get()).isEmpty()) {
            throw new CompoundException("Found empty expression group");
         } else if (((List)symbol.right().get()).size() > 1) {
            throw new CompoundException("Found expression group with more than one variable? '" + symbol.right().get() + "'");
         } else {
            return this.deduplicateOptional(new Group((MathValue)((List)symbol.right().get()).getFirst()));
         }
      } else {
         return symbol.left().map(string -> {
            if (string.startsWith("!")) {
               return this.deduplicate(this.compileSingleValue(Either.left(string.substring(1))), BooleanNegate::new).orElse(null);
            }

            if (this.isNumeric(string)) {
               return this.compileConstant(Double.parseDouble(string));
            }

            boolean isNegative = string.startsWith("-");
            if (isNegative) {
               string = string.substring(1);
            }

            if (this.isLikelyVariable(string)) {
               MathValue variable = getVariableFor(string);
               if (isNegative) {
                  variable = new Negative(variable);
               }

               return variable;
            } else if (isFunctionRegistered(string)) {
               MathValue function = this.compileFunction(string, List.of()).orElse(null);
               if (isNegative && function != null) {
                  function = new Negative(function);
               }

               return function;
            } else {
               return null;
            }
         });
      }
   }

   protected Optional<MathValue> compileAssignment(List<Either<String, List<MathValue>>> symbols) throws CompoundException {
      if (symbols.size() >= 3 && !symbols.get(1).left().filter(Operator.ASSIGN_VARIABLE.symbol()::equals).isEmpty()) {
         if (this.parseSymbols(symbols.subList(0, 1)) instanceof Variable variable) {
            return Optional.of(new VariableAssignment(variable, this.parseSymbols(symbols.subList(2, symbols.size()))));
         } else {
            throw new CompoundException("Attempted to assign a value to a non-variable");
         }
      } else {
         return Optional.empty();
      }
   }

   protected Optional<MathValue> compileCalculation(List<Either<String, List<MathValue>>> symbols) throws CompoundException {
      if (symbols.size() < 3) {
         return Optional.empty();
      }

      int symbolCount = symbols.size();
      List<Operator> operators = new ObjectArrayList(symbolCount / 2);
      List<MathValue> components = new ObjectArrayList(symbolCount / 2 + 1);
      int lastOperatorIndex = -1;

      for (int i = 0; i < symbolCount; i++) {
         Operator operator = symbols.get(i).left().filter(Operator::isOperator).map(this::getOperatorFor).orElse(null);
         if (operator != null) {
            if (operator == Operator.ASSIGN_VARIABLE) {
               return Optional.of(this.compileAssignment(symbols).orElseThrow(() -> new CompoundException("Attempted to assign a value to a non-variable")));
            }

            components.add(this.parseSymbols(symbols.subList(lastOperatorIndex + 1, i)));
            operators.add(operator);
            lastOperatorIndex = i;
         }
      }

      if (components.isEmpty()) {
         return Optional.empty();
      }

      components.add(this.parseSymbols(symbols.subList(lastOperatorIndex + 1, symbolCount)));

      while (true) {
         Operator lastOperator = null;
         int highestOperatorIndex = -1;

         for (int i = 0; i < operators.size(); i++) {
            Operator operator = operators.get(i);
            if (lastOperator == null || operator.takesPrecedenceOver(lastOperator)) {
               lastOperator = operator;
               highestOperatorIndex = i;
            }
         }

         if (highestOperatorIndex == -1) {
            if (components.size() != 1) {
               throw new CompoundException("Invalidly formatted expression: " + symbols);
            }

            return Optional.of(components.getFirst());
         }

         components.add(highestOperatorIndex, new Calculation(lastOperator, components.get(highestOperatorIndex), components.get(highestOperatorIndex + 1)));
         operators.remove(highestOperatorIndex);
         components.remove(highestOperatorIndex + 1);
         components.remove(highestOperatorIndex + 1);
      }
   }

   protected Optional<MathValue> compileTernary(List<Either<String, List<MathValue>>> symbols) throws CompoundException {
      int symbolCount = symbols.size();
      if (symbolCount < 3) {
         return Optional.empty();
      }

      Supplier<MathValue> condition = null;
      Supplier<MathValue> ifTrue = null;
      int ternaryState = 0;
      int matchingColon = -1;
      int queryIndex = -1;

      for (int i = 0; i < symbolCount; i++) {
         int i2 = i;
         String string = (String)symbols.get(i).left().orElse(null);
         if ("?".equals(string)) {
            if (condition == null) {
               condition = () -> this.parseSymbols(symbols.subList(0, i2));
               queryIndex = i2 + 1;
            }

            ternaryState++;
         } else if (":".equals(string)) {
            if (ternaryState == 1 && ifTrue == null && queryIndex > 0) {
               int queryIndex2 = queryIndex;
               ifTrue = () -> this.parseSymbols(symbols.subList(queryIndex2, i2));
               matchingColon = i;
            }

            ternaryState--;
         }
      }

      if (condition != null) {
         if (ifTrue != null && matchingColon < symbolCount - 1) {
            return this.deduplicateOptional(new Ternary(condition.get(), ifTrue.get(), this.parseSymbols(symbols.subList(matchingColon + 1, symbolCount))));
         }

         if (ifTrue == null && queryIndex < symbolCount) {
            return this.deduplicateOptional(
               new Ternary(condition.get(), this.parseSymbols(symbols.subList(queryIndex, symbolCount)), this.compileConstant(0.0))
            );
         }
      }

      return Optional.empty();
   }

   protected Optional<? extends MathValue> compileFunction(String name, List<MathValue> args) throws CompoundException {
      if (name.startsWith("!")) {
         if (name.length() == 1) {
            if (args.isEmpty()) {
               throw new CompoundException("Found empty expression group '!()'");
            } else {
               return this.deduplicateOptional(new BooleanNegate(args.getFirst()));
            }
         } else {
            return this.deduplicate(this.compileFunction(name.substring(1), args), BooleanNegate::new);
         }
      } else if (name.startsWith("-")) {
         if (name.length() == 1) {
            if (args.isEmpty()) {
               throw new CompoundException("Found empty expression group '-()'");
            } else {
               return Optional.of(new Negative(args.getFirst()));
            }
         } else {
            return this.deduplicate(this.compileFunction(name.substring(1), args), Negative::new);
         }
      } else {
         return !isFunctionRegistered(name) ? Optional.empty() : this.buildFunction(name, args.toArray(new MathValue[0]));
      }
   }

   @SafeVarargs
   public final MathValue wrap(MathValue mathValue, UnaryOperator<MathValue> transform, UnaryOperator<MathValue>... additionalTransforms) {
      return this.deduplicate(this.deduplicate(mathValue, transform), additionalTransforms);
   }

   @SafeVarargs
   protected final MathValue deduplicate(MathValue value, UnaryOperator<MathValue>... transforms) {
      for (UnaryOperator<MathValue> transform : transforms) {
         value = this.deduplicator.apply(transform.apply(value));
      }

      if (transforms.length == 0) {
         value = this.deduplicator.apply(value);
      }

      return value;
   }

   @SafeVarargs
   protected final Optional<MathValue> deduplicateOptional(@Nullable MathValue value, UnaryOperator<MathValue>... transforms) {
      if (value == null) {
         return Optional.empty();
      }

      for (UnaryOperator<MathValue> transform : transforms) {
         value = this.deduplicator.apply(transform.apply(value));
      }

      if (transforms.length == 0) {
         value = this.deduplicator.apply(value);
      }

      return Optional.of(value);
   }

   @SafeVarargs
   protected final Optional<MathValue> deduplicate(Optional<? extends MathValue> optional, UnaryOperator<MathValue>... transforms) {
      return optional.map(value -> this.deduplicate(value, transforms));
   }

   protected boolean isNumeric(String string) {
      return NUMERIC_FORMAT.matcher(string).matches();
   }

   protected Operator getOperatorFor(String op) throws CompoundException {
      return Operator.getOperatorFor(op).orElseThrow(() -> new CompoundException("Unknown operator symbol '" + op + "'"));
   }

   protected boolean isLikelyVariable(String string) {
      return MolangQueries.isExistingVariable(string)
         ? true
         : VARIABLE_FORMAT.matcher(string).matches() && !isFunctionRegistered(string) && !Operator.isOperator(string);
   }

   public interface Deduplicator {
      MathParser.Deduplicator NONE = new MathParser.Deduplicator() {
         @Override
         public MathValue apply(MathValue value) {
            return value;
         }

         @Override
         public MathValue apply(double constant) {
            return new Constant(constant);
         }

         @Override
         public MathValue apply(String expression, Function<String, MathValue> parser) {
            return parser.apply(expression);
         }
      };

      MathValue apply(MathValue var1);

      MathValue apply(double var1);

      MathValue apply(String var1, Function<String, MathValue> var2);

      static MathParser.Deduplicator defaultImpl() {
         return new MathParser.Deduplicator() {
            final ConcurrentHashMap<Double, MathValue> valueCache = new ConcurrentHashMap<>();
            final ConcurrentHashMap<String, MathValue> expressionCache = new ConcurrentHashMap<>();

            @Override
            public MathValue apply(MathValue value) {
               return value.isMutable() ? value : this.apply(value.get(null));
            }

            @Override
            public MathValue apply(double constant) {
               return this.valueCache.computeIfAbsent(constant, Constant::new);
            }

            @Override
            public MathValue apply(String expression, Function<String, MathValue> parser) {
               return this.expressionCache.computeIfAbsent(expression, parser);
            }
         };
      }
   }
}
