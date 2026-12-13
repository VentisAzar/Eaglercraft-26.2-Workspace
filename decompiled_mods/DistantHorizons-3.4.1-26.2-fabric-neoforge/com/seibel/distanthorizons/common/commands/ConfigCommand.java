package com.seibel.distanthorizons.common.commands;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.seibel.distanthorizons.api.enums.config.DisallowSelectingViaConfigGui;
import com.seibel.distanthorizons.core.config.ConfigHandler;
import com.seibel.distanthorizons.core.config.types.AbstractConfigBase;
import com.seibel.distanthorizons.core.config.types.ConfigEntry;
import com.seibel.distanthorizons.core.util.AnnotationUtil;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntBiFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class ConfigCommand extends AbstractDhCommand {
   private static final List<ConfigCommand.CommandArgumentData<?>> commandArguments = Arrays.asList(
      new ConfigCommand.CommandArgumentData<>(
         Integer.class, configEntry -> IntegerArgumentType.integer(configEntry.getMin(), configEntry.getMax()), IntegerArgumentType::getInteger
      ),
      new ConfigCommand.CommandArgumentData<>(
         Double.class, configEntry -> DoubleArgumentType.doubleArg(configEntry.getMin(), configEntry.getMax()), DoubleArgumentType::getDouble
      ),
      new ConfigCommand.CommandArgumentData<>(Boolean.class, BoolArgumentType::bool, BoolArgumentType::getBool),
      new ConfigCommand.CommandArgumentData<>(String.class, StringArgumentType::string, StringArgumentType::getString)
   );

   private static boolean isSelectableEnumValue(ConfigEntry<?> configEntry, Enum<?> enumValue) {
      if (AnnotationUtil.doesEnumHaveAnnotation(enumValue, DisallowSelectingViaConfigGui.class)) {
         return false;
      }

      ConfigEntry.IShowEnumOptionFunc showEnumOptionFunc = configEntry.getShowEnumOptionFunc();
      return showEnumOptionFunc == null || showEnumOptionFunc.shouldShowEnum(enumValue);
   }

   @Override
   public LiteralArgumentBuilder<CommandSourceStack> buildCommand() {
      LiteralArgumentBuilder<CommandSourceStack> builder = Commands.literal("config");
      HashSet<String> addedCommands = new HashSet<>();

      for (AbstractConfigBase<?> type : ConfigHandler.INSTANCE.configBaseList) {
         if (type instanceof ConfigEntry configEntry && configEntry.getChatCommandName() != null) {
            if (!addedCommands.add(configEntry.getChatCommandName())) {
               throw new IllegalStateException("Duplicate command name: " + configEntry.getChatCommandName());
            }

            if (configEntry.getComment() == null) {
               throw new IllegalStateException("Chat command without a comment: " + configEntry.getChatCommandName());
            }

            LiteralArgumentBuilder<CommandSourceStack> subcommand = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal(
                  configEntry.getChatCommandName()
               )
               .executes(
                  commandContext -> this.sendSuccessResponse(
                     commandContext,
                     "\nDescription of §l"
                        + configEntry.getChatCommandName()
                        + "§r:\n§o"
                        + configEntry.getComment().trim()
                        + "§r\n§7Config file name: §f"
                        + configEntry.name
                        + "§7, category: §f"
                        + configEntry.category
                        + "\n\nCurrent value of "
                        + configEntry.getChatCommandName()
                        + " is §n"
                        + configEntry.get()
                        + "§r",
                     false
                  )
               );
            ToIntBiFunction<CommandContext<CommandSourceStack>, Object> updateConfigValue = (commandContext, value) -> {
               configEntry.set(value);
               return this.sendSuccessResponse(commandContext, "Changed the value of [" + configEntry.getChatCommandName() + "] to [" + value + "]", true);
            };
            if (Enum.class.isAssignableFrom(configEntry.getType())) {
               for (Object choice : configEntry.getType().getEnumConstants()) {
                  if (isSelectableEnumValue(configEntry, (Enum<?>)choice)) {
                     subcommand.then(Commands.literal(choice.toString()).executes(c -> updateConfigValue.applyAsInt(c, choice)));
                  }
               }
            } else {
               boolean setterAdded = false;

               for (ConfigCommand.CommandArgumentData<?> commandArgumentData : commandArguments) {
                  if (commandArgumentData.argumentClass.isAssignableFrom(configEntry.getType())) {
                     subcommand.then(
                        Commands.argument("value", commandArgumentData.getArgumentType(configEntry))
                           .executes(c -> updateConfigValue.applyAsInt(c, commandArgumentData.getValue(c, "value")))
                     );
                     setterAdded = true;
                     break;
                  }
               }

               if (!setterAdded) {
                  throw new RuntimeException("Config type of " + type.getName() + " is not supported: " + configEntry.getType().getSimpleName());
               }
            }

            builder.then(subcommand);
         }
      }

      return builder;
   }

   private static class CommandArgumentData<T> {
      public final Class<T> argumentClass;
      public final Function<ConfigEntry<T>, ArgumentType<T>> argumentTypeFunction;
      private final BiFunction<CommandContext<CommandSourceStack>, String, T> valueGetter;

      public CommandArgumentData(
         Class<T> argumentClass, Supplier<ArgumentType<T>> argumentTypeSupplier, BiFunction<CommandContext<CommandSourceStack>, String, T> valueGetter
      ) {
         this(argumentClass, configEntry -> argumentTypeSupplier.get(), valueGetter);
      }

      public CommandArgumentData(
         Class<T> argumentClass,
         Function<ConfigEntry<T>, ArgumentType<T>> argumentTypeFunction,
         BiFunction<CommandContext<CommandSourceStack>, String, T> valueGetter
      ) {
         this.argumentClass = argumentClass;
         this.argumentTypeFunction = argumentTypeFunction;
         this.valueGetter = valueGetter;
      }

      public ArgumentType<T> getArgumentType(ConfigEntry<T> configEntry) {
         return this.argumentTypeFunction.apply(configEntry);
      }

      public T getValue(CommandContext<CommandSourceStack> commandContext, String argumentName) {
         return this.valueGetter.apply(commandContext, argumentName);
      }
   }
}
