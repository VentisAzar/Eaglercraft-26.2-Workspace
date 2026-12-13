package net.fabricmc.fabric.mixin.entity.event.effect;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.brigadier.ResultConsumer;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.fabricmc.fabric.impl.entity.event.effect.EffectEventContextImpl;
import net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ContextChain.class, remap = false)
public final class ContextChainMixin {
   private ContextChainMixin() {
   }

   @WrapMethod(method = "runExecutable", remap = false)
   private static <S> int onRunExecutable(
      CommandContext<S> executable, S source, ResultConsumer<S> resultConsumer, boolean forkedMode, Operation<Integer> original
   ) {
      if (((ParsedCommandNode)executable.getNodes().getFirst()).getNode() instanceof LiteralCommandNode<S> commandNode) {
         int result;
         try {
            MobEffectUtil.pushContext(new EffectEventContextImpl(true, commandNode.getName()));
            result = (Integer)original.call(new Object[]{executable, source, resultConsumer, forkedMode});
         } finally {
            MobEffectUtil.popContext();
         }

         return result;
      } else {
         return (Integer)original.call(new Object[]{executable, source, resultConsumer, forkedMode});
      }
   }
}
