package net.fabricmc.fabric.impl.command.client;

import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.exceptions.BuiltInExceptionProvider;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.mixin.command.HelpCommandAccessor;
import net.fabricmc.fabric.mixin.command.client.ClientPacketListenerAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.util.profiling.Profiler;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientCommandInternals {
   private static final Logger LOGGER = LoggerFactory.getLogger(ClientCommandInternals.class);
   private static final String API_COMMAND_NAME = "fabric-command-api-v2:client";
   private static final String SHORT_API_COMMAND_NAME = "fcc";
   private static @Nullable CommandDispatcher<FabricClientCommandSource> activeDispatcher;

   public static void setActiveDispatcher(@Nullable CommandDispatcher<FabricClientCommandSource> dispatcher) {
      activeDispatcher = dispatcher;
   }

   public static @Nullable CommandDispatcher<FabricClientCommandSource> getActiveDispatcher() {
      return activeDispatcher;
   }

   public static boolean executeCommand(String command, FabricClientCommandSource source, @Nullable FabricClientCommandSource restrictedSource) {
      Profiler.get().push(command);

      try {
         if (restrictedSource != null && requiresConfirmation(command, source, restrictedSource)) {
            openSendConfirmationWindow(command, "multiplayer.confirm_command.permissions_required", () -> executeCommand(command, source, null));
            return true;
         } else {
            activeDispatcher.execute(command, source);
            return true;
         }
      } catch (CommandSyntaxException e) {
         boolean ignored = isIgnoredException(e.getType());
         if (ignored) {
            LOGGER.debug("Syntax exception for client-sided command '{}'", command, e);
            return false;
         } else {
            LOGGER.warn("Syntax exception for client-sided command '{}'", command, e);
            source.sendError(getErrorMessage(e));
            return true;
         }
      } catch (Exception e) {
         LOGGER.warn("Error while executing client-sided command '{}'", command, e);
         source.sendError(Component.nullToEmpty(e.getMessage()));
         return true;
      } finally {
         Profiler.get().pop();
      }
   }

   private static boolean requiresConfirmation(String command, FabricClientCommandSource source, FabricClientCommandSource restrictedSource) {
      ParseResults<FabricClientCommandSource> parseResults = activeDispatcher.parse(command, source);
      if (!ClientPacketListenerAccessor.invokeIsValidCommand(parseResults)) {
         return false;
      }

      parseResults = activeDispatcher.parse(command, restrictedSource);
      return !ClientPacketListenerAccessor.invokeIsValidCommand(parseResults);
   }

   private static void openSendConfirmationWindow(String command, String messageKey, Runnable onAccept) {
      Minecraft minecraft = Minecraft.getInstance();
      Screen currentScreen = minecraft.gui.screen();
      ConfirmScreen confirmScreen = new ConfirmScreen(
         result -> {
            if (result) {
               onAccept.run();
            }

            minecraft.gui.setScreen(currentScreen);
         },
         Component.translatable("multiplayer.confirm_command.title"),
         Component.translatable("multiplayer.confirm_command.permissions_required", new Object[]{Component.literal(command).withStyle(ChatFormatting.YELLOW)}),
         Component.translatable("multiplayer.confirm_command.run_command"),
         currentScreen != null ? CommonComponents.GUI_BACK : CommonComponents.GUI_CANCEL
      );
      minecraft.gui.setScreen(confirmScreen);
   }

   private static boolean isIgnoredException(CommandExceptionType type) {
      BuiltInExceptionProvider builtins = CommandSyntaxException.BUILT_IN_EXCEPTIONS;
      return type == builtins.dispatcherUnknownCommand() || type == builtins.dispatcherParseException();
   }

   private static Component getErrorMessage(CommandSyntaxException e) {
      Component message = ComponentUtils.fromMessage(e.getRawMessage());
      String context = e.getContext();
      return (Component)(context != null ? Component.translatable("command.context.parse_error", new Object[]{message, e.getCursor(), context}) : message);
   }

   public static void finalizeInit() {
      if (!activeDispatcher.getRoot().getChildren().isEmpty()) {
         LiteralArgumentBuilder<FabricClientCommandSource> help = ClientCommands.literal("help");
         help.executes(ClientCommandInternals::executeRootHelp);
         help.then(ClientCommands.argument("command", StringArgumentType.greedyString()).executes(ClientCommandInternals::executeArgumentHelp));
         CommandNode<FabricClientCommandSource> mainNode = activeDispatcher.register(
            (LiteralArgumentBuilder)ClientCommands.literal("fabric-command-api-v2:client").then(help)
         );
         activeDispatcher.register((LiteralArgumentBuilder)ClientCommands.literal("fcc").redirect(mainNode));
      }

      activeDispatcher.findAmbiguities(
         (parent, child, sibling, inputs) -> LOGGER.warn(
            "Ambiguity between arguments {} and {} with inputs: {}", new Object[]{activeDispatcher.getPath(child), activeDispatcher.getPath(sibling), inputs}
         )
      );
   }

   private static int executeRootHelp(CommandContext<FabricClientCommandSource> context) {
      return executeHelp(activeDispatcher.getRoot(), context);
   }

   private static int executeArgumentHelp(CommandContext<FabricClientCommandSource> context) throws CommandSyntaxException {
      ParseResults<FabricClientCommandSource> parseResults = activeDispatcher.parse(
         StringArgumentType.getString(context, "command"), (FabricClientCommandSource)context.getSource()
      );
      List<ParsedCommandNode<FabricClientCommandSource>> nodes = parseResults.getContext().getNodes();
      if (nodes.isEmpty()) {
         throw HelpCommandAccessor.getFailedException().create();
      } else {
         return executeHelp(((ParsedCommandNode)Iterables.getLast(nodes)).getNode(), context);
      }
   }

   private static int executeHelp(CommandNode<FabricClientCommandSource> startNode, CommandContext<FabricClientCommandSource> context) {
      Map<CommandNode<FabricClientCommandSource>, String> commands = activeDispatcher.getSmartUsage(startNode, (FabricClientCommandSource)context.getSource());

      for (String command : commands.values()) {
         ((FabricClientCommandSource)context.getSource()).sendFeedback(Component.literal("/" + command));
      }

      return commands.size();
   }

   public static void addCommands(CommandDispatcher<FabricClientCommandSource> target, FabricClientCommandSource source) {
      Map<CommandNode<FabricClientCommandSource>, CommandNode<FabricClientCommandSource>> nodes = new HashMap<>();
      nodes.put(activeDispatcher.getRoot(), target.getRoot());
      copyChildren(activeDispatcher.getRoot(), target.getRoot(), source, nodes);
   }

   private static void copyChildren(
      CommandNode<FabricClientCommandSource> root,
      CommandNode<FabricClientCommandSource> newRoot,
      FabricClientCommandSource source,
      Map<CommandNode<FabricClientCommandSource>, CommandNode<FabricClientCommandSource>> nodes
   ) {
      for (CommandNode<FabricClientCommandSource> child : root.getChildren()) {
         if (child.canUse(source)) {
            ArgumentBuilder<FabricClientCommandSource, ?> builder = child.createBuilder();
            builder.requires(s -> true);
            if (builder.getCommand() != null) {
               builder.executes(context -> 0);
            }

            if (builder.getRedirect() != null) {
               builder.redirect(nodes.get(builder.getRedirect()));
            }

            CommandNode<FabricClientCommandSource> result = builder.build();
            nodes.put(child, result);
            newRoot.addChild(result);
            if (!child.getChildren().isEmpty()) {
               copyChildren(child, result, source, nodes);
            }
         }
      }
   }

   public interface LastReceivedCommandsPacketAccessor {
      @Nullable ClientboundCommandsPacket fabric_api$getLastReceivedCommandsPacket();
   }
}
