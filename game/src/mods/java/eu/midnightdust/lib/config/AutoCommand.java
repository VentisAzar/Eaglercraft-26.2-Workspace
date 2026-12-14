package eu.midnightdust.lib.config;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import eu.midnightdust.lib.util.PlatformFunctions;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.Permission.HasCommandLevel;

public class AutoCommand implements DedicatedServerModInitializer {
   static final String VALUE = "value";
   Field field;
   Class<?> type;
   String modid;
   boolean isList;

   public AutoCommand() {
   }

   public AutoCommand(Field field, String modid) {
      this.field = field;
      this.modid = modid;
      this.type = MidnightConfig.getUnderlyingType(field);
      this.isList = field.getType() == List.class;
      LiteralArgumentBuilder<CommandSourceStack> command = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal(field.getName())
         .executes(this::getValue);
      if (this.type.isEnum()) {
         for (Object enumValue : field.getType().getEnumConstants()) {
            command = (LiteralArgumentBuilder<CommandSourceStack>)command.then(
               Commands.literal(enumValue.toString()).executes(ctx -> this.setValue((CommandSourceStack)ctx.getSource(), enumValue, ""))
            );
         }
      } else if (this.isList) {
         for (String action : new String[]{"add", "remove"}) {
            command = (LiteralArgumentBuilder<CommandSourceStack>)command.then(
               Commands.literal(action).then(Commands.argument("value", this.getArgType()).executes(ctx -> this.setValueFromArg(ctx, action)))
            );
         }
      } else {
         command = (LiteralArgumentBuilder<CommandSourceStack>)command.then(
            Commands.argument("value", this.getArgType()).executes(ctx -> this.setValueFromArg(ctx, ""))
         );
      }

      PlatformFunctions.registerCommand(
         (LiteralArgumentBuilder<CommandSourceStack>)((LiteralArgumentBuilder)Commands.literal("midnightconfig")
               .requires(source -> source.permissions().hasPermission(new HasCommandLevel(PermissionLevel.GAMEMASTERS))))
            .then(Commands.literal(modid).then(command))
      );
   }

   public ArgumentType<?> getArgType() {
      MidnightConfig.Entry entry = this.field.getAnnotation(MidnightConfig.Entry.class);
      if (this.type == int.class) {
         return IntegerArgumentType.integer((int)entry.min(), (int)entry.max());
      } else if (this.type == double.class) {
         return DoubleArgumentType.doubleArg(entry.min(), entry.max());
      } else if (this.type == float.class) {
         return FloatArgumentType.floatArg((float)entry.min(), (float)entry.max());
      } else {
         return (ArgumentType<?>)(this.type == boolean.class ? BoolArgumentType.bool() : StringArgumentType.string());
      }
   }

   public int setValueFromArg(CommandContext<CommandSourceStack> context, String action) {
      if (this.type == int.class) {
         return this.setValue((CommandSourceStack)context.getSource(), IntegerArgumentType.getInteger(context, "value"), action);
      } else if (this.type == double.class) {
         return this.setValue((CommandSourceStack)context.getSource(), DoubleArgumentType.getDouble(context, "value"), action);
      } else if (this.type == float.class) {
         return this.setValue((CommandSourceStack)context.getSource(), FloatArgumentType.getFloat(context, "value"), action);
      } else {
         return this.type == boolean.class
            ? this.setValue((CommandSourceStack)context.getSource(), BoolArgumentType.getBool(context, "value"), action)
            : this.setValue((CommandSourceStack)context.getSource(), StringArgumentType.getString(context, "value"), action);
      }
   }

   private int setValue(CommandSourceStack source, Object value, String action) {
      boolean add = Objects.equals(action, "add");

      try {
         if (!this.isList) {
            this.field.set(null, value);
         } else {
            List<Object> list = (List<Object>)this.field.get(null);
            if (add) {
               list.add(value);
            } else {
               if (!list.contains(value)) {
                  throw new IllegalArgumentException("List does not contain this string!");
               }

               list.remove(value);
            }
         }

         MidnightConfig.write(this.modid);
      } catch (Exception e) {
         source.sendFailure(
            Component.literal(
               this.isList
                  ? "Could not %s %s %s %s: %s".formatted(add ? "add" : "remove", value, add ? "to" : "from", this.field.getName(), e)
                  : "Could not set %s to value %s: %s".formatted(this.field.getName(), value, e)
            )
         );
         return 0;
      }

      source.sendSuccess(
         () -> Component.literal(
            this.isList
               ? "Successfully %s %s %s %s".formatted(add ? "added" : "removed", value, add ? "to" : "from", this.field.getName())
               : "Successfully set %s to %s".formatted(this.field.getName(), value)
         ),
         true
      );
      return 1;
   }

   private int getValue(CommandContext<CommandSourceStack> context) {
      ((CommandSourceStack)context.getSource()).sendSuccess(() -> {
         try {
            return Component.literal("The value of %s is %s".formatted(this.field.getName(), this.field.get(null)));
         } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
         }
      }, true);
      return 0;
   }

   public void onInitializeServer() {
      MidnightConfig.configInstances
         .forEach(
            (modid, config) -> {
               for (Field field : config.configClass.getFields()) {
                  if (field.isAnnotationPresent(MidnightConfig.Entry.class)
                     && !field.isAnnotationPresent(MidnightConfig.Client.class)
                     && !field.isAnnotationPresent(MidnightConfig.Hidden.class)) {
                     new AutoCommand(field, modid);
                  }
               }
            }
         );
   }
}
