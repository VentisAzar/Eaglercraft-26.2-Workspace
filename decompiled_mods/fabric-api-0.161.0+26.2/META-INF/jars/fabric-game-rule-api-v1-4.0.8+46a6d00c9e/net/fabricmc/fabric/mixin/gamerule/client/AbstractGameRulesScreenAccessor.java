package net.fabricmc.fabric.mixin.gamerule.client;

import net.minecraft.client.gui.screens.worldselection.AbstractGameRulesScreen;
import net.minecraft.client.gui.screens.worldselection.AbstractGameRulesScreen.RuleEntry;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractGameRulesScreen.class)
public interface AbstractGameRulesScreenAccessor {
   @Invoker("clearInvalid")
   void callClearInvalid(RuleEntry var1);

   @Invoker("markInvalid")
   void callMarkInvalid(RuleEntry var1);

   @Accessor("gameRules")
   GameRules getGameRules();
}
