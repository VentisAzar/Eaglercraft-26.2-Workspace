package net.fabricmc.fabric.mixin.gamerule;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.function.Function;
import net.fabricmc.fabric.impl.gamerule.RuleTypeExtensions;
import net.fabricmc.fabric.impl.gamerule.rpc.FabricGameRuleType;
import net.fabricmc.fabric.impl.gamerule.rpc.FabricTypedRule;
import net.minecraft.server.jsonrpc.methods.InvalidParameterJsonRpcException;
import net.minecraft.server.jsonrpc.methods.GameRulesService.GameRuleUpdate;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.gamerules.GameRule;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRuleUpdate.class)
public abstract class GameRulesServiceGameRuleUpdateMixin implements FabricTypedRule {
   @Unique
   private @Nullable FabricGameRuleType fabricGameRuleType = null;

   @Override
   public @Nullable FabricGameRuleType getFabricType() {
      return this.fabricGameRuleType;
   }

   @Override
   public void setFabricType(FabricGameRuleType type) {
      this.fabricGameRuleType = Objects.requireNonNull(type);
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   private <T> void updateFabricType(GameRule<T> rule, Object value, CallbackInfo ci) {
      FabricGameRuleType type = ((RuleTypeExtensions)rule).fabric_getType();
      if (type != null) {
         this.setFabricType(type);
      }
   }

   @ModifyReturnValue(method = "getValueAndTypeCodec", at = @At("RETURN"))
   private static <T, R extends GameRuleUpdate<T>> MapCodec<R> getValueAndFabricTypeCodec(MapCodec<? extends GameRuleUpdate<T>> original, GameRule<T> gameRule) {
      MapCodec<? extends GameRuleUpdate<?>> fabricTypedCodec = fabric_createTypedCodec(gameRule);
      return Codec.mapEither(fabricTypedCodec, original)
         .xmap(
            either -> (GameRuleUpdate)either.map(Function.identity(), Function.identity()),
            typedRule -> ((FabricTypedRule)typedRule).getFabricType() == null ? Either.right(typedRule) : Either.left(typedRule)
         );
   }

   @Unique
   private static <T> GameRuleUpdate<T> fabric_checkType(GameRule<T> gameRule, FabricGameRuleType type, T object) {
      FabricGameRuleType gameRuleType = ((RuleTypeExtensions)gameRule).fabric_getType();
      if (gameRuleType != type) {
         throw new InvalidParameterJsonRpcException(
            "Stated type \"" + type + "\" mismatches with actual type \"" + gameRuleType + "\" of gamerule \"" + gameRule.id() + "\""
         );
      } else {
         return new GameRuleUpdate(gameRule, object);
      }
   }

   @Unique
   private static <T> MapCodec<? extends GameRuleUpdate<T>> fabric_createTypedCodec(GameRule<T> rule) {
      return RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               StringRepresentable.fromEnum(FabricGameRuleType::values).fieldOf("type").forGetter(arg -> ((RuleTypeExtensions)arg.gameRule()).fabric_getType()),
               rule.valueCodec().fieldOf("value").forGetter(GameRuleUpdate::value)
            )
            .apply(instance, (type, object) -> fabric_checkType(rule, type, object))
      );
   }
}
