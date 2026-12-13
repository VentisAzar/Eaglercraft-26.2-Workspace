package net.fabricmc.fabric.mixin.gamerule.client;

import net.minecraft.client.gui.screens.worldselection.AbstractGameRulesScreen;
import net.minecraft.client.gui.screens.worldselection.AbstractGameRulesScreen.RuleList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RuleList.class)
public interface AbstractGameRulesScreenRuleListAccessor {
   @Accessor("this$0")
   AbstractGameRulesScreen getThis();
}
