package net.fabricmc.fabric.mixin.entity.event.effect;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.fabricmc.fabric.impl.entity.event.effect.EffectEventContextImpl;
import net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.CommandQueueEntry;
import net.minecraft.commands.execution.EntryAction;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.execution.tasks.BuildContexts.TopLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(CommandQueueEntry.class)
public final class CommandQueueEntryMixin<T extends ExecutionCommandSource<T>, S> {
   @Shadow
   @Final
   private EntryAction<T> action;

   private CommandQueueEntryMixin() {
   }

   @WrapMethod(method = "execute")
   private void onExecute(ExecutionContext<T> executionContext, Operation<Void> original) {
      if (this.action instanceof TopLevel<T> topLevel) {
         if (((ParsedCommandNode)((BuildContextsAccessor)topLevel).getCommand().getTopContext().getNodes().getFirst()).getNode() instanceof LiteralCommandNode<S> commandNode
            )
          {
            try {
               MobEffectUtil.pushContext(new EffectEventContextImpl(true, commandNode.getName()));
               original.call(new Object[]{executionContext});
            } finally {
               MobEffectUtil.popContext();
            }
         } else {
            original.call(new Object[]{executionContext});
         }
      } else {
         original.call(new Object[]{executionContext});
      }
   }
}
