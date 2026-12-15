package fuzs.forgeconfigapiport.fabric.impl.client.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import fuzs.forgeconfigapiport.fabric.impl.client.commands.arguments.EnumArgument;
import fuzs.forgeconfigapiport.fabric.impl.client.commands.arguments.ModIdArgument;
import java.io.File;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent.OpenFile;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfigs;

public class ClientConfigCommand {
   private static final Dynamic2CommandExceptionType ERROR_NO_CONFIG = new Dynamic2CommandExceptionType(
      (modId, type) -> Component.translatable("commands.config.noconfig", new Object[]{modId, type})
   );

   public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
      dispatcher.register(
         LiteralArgumentBuilder.<FabricClientCommandSource>literal("config")
            .then(
               LiteralArgumentBuilder.<FabricClientCommandSource>literal("showfile")
                  .then(
                     RequiredArgumentBuilder.<FabricClientCommandSource, String>argument("mod", ModIdArgument.modIdArgument(ClientConfigCommand::hasAnyModConfig))
                        .then(
                           RequiredArgumentBuilder.<FabricClientCommandSource, ModConfig.Type>argument("type", EnumArgument.<ModConfig.Type>enumArgument(ModConfig.Type.class))
                              .executes(context -> showFile(context))
                        )
                  )
            )
      );
   }

   static boolean hasAnyModConfig(String modId) {
      return Stream.of(ModConfig.Type.values()).flatMap(type -> ModConfigs.getConfigFileNames(modId, type).stream()).findAny().isPresent();
   }

   private static int showFile(CommandContext<FabricClientCommandSource> context) throws CommandSyntaxException {
      String modId = (String)context.getArgument("mod", String.class);
      ModConfig.Type type = (ModConfig.Type)context.getArgument("type", ModConfig.Type.class);
      List<String> configFileNames = ModConfigs.getConfigFileNames(modId, type);
      if (configFileNames.isEmpty()) {
         throw ERROR_NO_CONFIG.create(modId, type.getSerializedName());
      }

      for (String configFileName : configFileNames) {
         File f = new File(configFileName);
         MutableComponent fileComponent = Component.literal(f.getName()).withStyle(ChatFormatting.UNDERLINE);
         fileComponent.withStyle(style -> style.withClickEvent(new OpenFile(f)));
         ((FabricClientCommandSource)context.getSource())
            .sendFeedback(Component.translatable("commands.config.getwithtype", new Object[]{modId, type.getSerializedName(), fileComponent}));
      }

      return configFileNames.size();
   }
}
