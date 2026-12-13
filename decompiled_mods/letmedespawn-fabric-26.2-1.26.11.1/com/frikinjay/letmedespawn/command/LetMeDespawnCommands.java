package com.frikinjay.letmedespawn.command;

import com.frikinjay.letmedespawn.Constants;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permissions;

public class LetMeDespawnCommands {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                 "letmedespawn"
                              )
                              .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_ADMIN)))
                           .then(
                              Commands.literal("add")
                                 .then(
                                    Commands.argument("mobName", StringArgumentType.greedyString())
                                       .suggests((context, builder) -> suggestIds(BuiltInRegistries.ENTITY_TYPE, builder))
                                       .executes(LetMeDespawnCommands::addMob)
                                 )
                           ))
                        .then(
                           Commands.literal("remove")
                              .then(
                                 Commands.argument("mobName", StringArgumentType.greedyString())
                                    .suggests((context, builder) -> suggest(Constants.config.getMobNames(), builder))
                                    .executes(LetMeDespawnCommands::removeMob)
                              )
                        ))
                     .then(
                        Commands.literal("addPersistenceEnabler")
                           .then(
                              Commands.argument("itemName", StringArgumentType.greedyString())
                                 .suggests((context, builder) -> suggestIds(BuiltInRegistries.ITEM, builder))
                                 .executes(LetMeDespawnCommands::addItem)
                           )
                     ))
                  .then(
                     Commands.literal("removePersistenceEnabler")
                        .then(
                           Commands.argument("itemName", StringArgumentType.greedyString())
                              .suggests((context, builder) -> suggest(Constants.config.getPersistenceEnablers(), builder))
                              .executes(LetMeDespawnCommands::removeItem)
                        )
                  ))
               .then(
                  Commands.literal("standardSpawnerDespawn")
                     .then(Commands.argument("value", BoolArgumentType.bool()).executes(LetMeDespawnCommands::setStandardSpawnerDespawn))
               ))
            .then(
               Commands.literal("trialSpawnerDespawn")
                  .then(Commands.argument("value", BoolArgumentType.bool()).executes(LetMeDespawnCommands::setTrialSpawnerDespawn))
            )
      );
   }

   private static CompletableFuture<Suggestions> suggestIds(Registry<?> registry, SuggestionsBuilder builder) {
      String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);

      for (Identifier id : registry.keySet()) {
         String key = id.toString();
         if (key.startsWith(remaining) || id.getPath().startsWith(remaining)) {
            builder.suggest(key);
         }
      }

      return builder.buildFuture();
   }

   private static CompletableFuture<Suggestions> suggest(Collection<String> values, SuggestionsBuilder builder) {
      String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
      values.stream().filter(value -> value.toLowerCase(Locale.ROOT).startsWith(remaining)).forEach(builder::suggest);
      return builder.buildFuture();
   }

   private static boolean isKnown(CommandContext<CommandSourceStack> context, Registry<?> registry, String id, String kind) {
      Identifier parsed = Identifier.tryParse(id);
      if (parsed != null && registry.containsKey(parsed)) {
         return true;
      }

      ((CommandSourceStack)context.getSource()).sendFailure(Component.literal("Unknown " + kind + " '" + id + "'."));
      return false;
   }

   private static int reply(CommandContext<CommandSourceStack> context, boolean changed, String done, String unchanged, ChatFormatting doneColor) {
      if (changed) {
         ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal(done).withStyle(doneColor), true);
         return 1;
      } else {
         ((CommandSourceStack)context.getSource()).sendFailure(Component.literal(unchanged));
         return 0;
      }
   }

   private static int addMob(CommandContext<CommandSourceStack> context) {
      String mobName = StringArgumentType.getString(context, "mobName").trim();
      return !isKnown(context, BuiltInRegistries.ENTITY_TYPE, mobName, "mob")
         ? 0
         : reply(
            context,
            Constants.config.addMobName(mobName),
            "Added '" + mobName + "' to LetMeDespawn configuration.",
            "Mob '" + mobName + "' is already in the configuration.",
            ChatFormatting.AQUA
         );
   }

   private static int removeMob(CommandContext<CommandSourceStack> context) {
      String mobName = StringArgumentType.getString(context, "mobName").trim();
      return reply(
         context,
         Constants.config.removeMobName(mobName),
         "Removed '" + mobName + "' from LetMeDespawn configuration.",
         "Mob '" + mobName + "' is not in the configuration.",
         ChatFormatting.GOLD
      );
   }

   private static int addItem(CommandContext<CommandSourceStack> context) {
      String itemName = StringArgumentType.getString(context, "itemName").trim();
      return !isKnown(context, BuiltInRegistries.ITEM, itemName, "item")
         ? 0
         : reply(
            context,
            Constants.config.addPersistenceEnabler(itemName),
            "Added '" + itemName + "' to persistence enablers.",
            "Item '" + itemName + "' is already a persistence enabler.",
            ChatFormatting.AQUA
         );
   }

   private static int removeItem(CommandContext<CommandSourceStack> context) {
      String itemName = StringArgumentType.getString(context, "itemName").trim();
      return reply(
         context,
         Constants.config.removePersistenceEnabler(itemName),
         "Removed '" + itemName + "' from persistence enablers.",
         "Item '" + itemName + "' is not a persistence enabler.",
         ChatFormatting.GOLD
      );
   }

   private static int setStandardSpawnerDespawn(CommandContext<CommandSourceStack> context) {
      boolean value = BoolArgumentType.getBool(context, "value");
      Constants.config.setStandardSpawnerDespawnEnabled(value);
      ((CommandSourceStack)context.getSource())
         .sendSuccess(() -> Component.literal("Standard spawner despawn set to: " + value).withStyle(ChatFormatting.AQUA), true);
      return 1;
   }

   private static int setTrialSpawnerDespawn(CommandContext<CommandSourceStack> context) {
      boolean value = BoolArgumentType.getBool(context, "value");
      Constants.config.setTrialSpawnerDespawnEnabled(value);
      ((CommandSourceStack)context.getSource())
         .sendSuccess(() -> Component.literal("Trial spawner despawn set to: " + value).withStyle(ChatFormatting.AQUA), true);
      return 1;
   }
}
