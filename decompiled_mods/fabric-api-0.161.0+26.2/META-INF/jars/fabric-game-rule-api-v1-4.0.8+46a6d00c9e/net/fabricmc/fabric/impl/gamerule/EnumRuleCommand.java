package net.fabricmc.fabric.impl.gamerule;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.fabricmc.fabric.mixin.gamerule.GameRuleCommandAccessor;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.gamerules.GameRule;

public final class EnumRuleCommand {
   public static <E extends Enum<E>> void register(LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder, GameRule<E> enumRule) {
      String name = enumRule.toString();
      literalArgumentBuilder.then(
         Commands.literal(name).executes(context -> GameRuleCommandAccessor.callQueryRule((CommandSourceStack)context.getSource(), enumRule))
      );
      LiteralCommandNode<CommandSourceStack> ruleNode = Commands.literal(name).build();

      for (Enum<?> supportedValue : ((RuleTypeExtensions)enumRule).fabric_getSupportedEnumValues()) {
         ruleNode.addChild(
            ((LiteralArgumentBuilder)Commands.literal(supportedValue.toString()).executes(context -> executeAndSetEnum(context, supportedValue, enumRule)))
               .build()
         );
      }

      literalArgumentBuilder.then(ruleNode);
   }

   public static <E extends Enum<E>> int executeAndSetEnum(CommandContext<CommandSourceStack> context, E value, GameRule<E> enumRule) throws CommandSyntaxException {
      CommandSourceStack commandSourceStack = (CommandSourceStack)context.getSource();

      try {
         commandSourceStack.getLevel().getGameRules().set(enumRule, value, commandSourceStack.getServer());
      } catch (IllegalArgumentException e) {
         throw new SimpleCommandExceptionType(Component.literal(e.getMessage())).create();
      }

      commandSourceStack.sendSuccess(() -> Component.translatable("commands.gamerule.set", new Object[]{enumRule.id(), enumRule.serialize(value)}), true);
      return enumRule.getCommandResult(value);
   }
}
