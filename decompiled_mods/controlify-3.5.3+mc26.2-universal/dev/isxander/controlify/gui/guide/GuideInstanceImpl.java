package dev.isxander.controlify.gui.guide;

import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.api.contextual.Context;
import dev.isxander.controlify.api.contextual.GuideInstance;
import dev.isxander.controlify.api.contextual.GuideLocation;
import dev.isxander.controlify.contextual.ContextualDomainImpl;
import dev.isxander.controlify.contextual.ContextualState;
import dev.isxander.controlify.contextual.GuideRule;
import dev.isxander.controlify.contextual.RuleEngine;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.font.BindingFontHelper;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.network.chat.Component;

public class GuideInstanceImpl<C extends Context> implements GuideInstance<C> {
   private final ContextualDomainImpl<C> domain;
   private final Supplier<RuleEngine<GuideRule.Key, GuideRule>> ruleEngineSupplier;
   private final Font font;
   private PrecomputedLines leftGuides = PrecomputedLines.EMPTY;
   private PrecomputedLines rightGuides = PrecomputedLines.EMPTY;

   public GuideInstanceImpl(ContextualDomainImpl<C> domain, Supplier<RuleEngine<GuideRule.Key, GuideRule>> ruleEngineSupplier, Font font) {
      this.domain = domain;
      this.ruleEngineSupplier = ruleEngineSupplier;
      this.font = font;
   }

   @Override
   public void update(C context) {
      RuleEngine<GuideRule.Key, GuideRule> ruleEngine = this.ruleEngineSupplier.get();
      ContextualState state = this.domain.calculateState(context, ruleEngine.factDependencies());
      List<GuideRule> guides = ruleEngine.evaluate(state, var0 -> true, "guide/" + this.domain.id());
      PrecomputedLines.Builder leftBuilder = new PrecomputedLines.Builder();
      PrecomputedLines.Builder rightBuilder = new PrecomputedLines.Builder();
      ControllerEntity controller = context.controller();

      for (GuideRule guide : guides) {
         InputBinding binding = guide.binding().onOrNull(controller);
         if (binding != null && !binding.isUnbound()) {
            PrecomputedLines.Builder builder = switch (guide.location()) {
               case LEFT -> leftBuilder;
               case RIGHT -> rightBuilder;
            };
            boolean glyphAfter = this.font.isBidirectional() ^ guide.location() == GuideLocation.RIGHT;
            Component text = Component.empty()
               .append(glyphAfter ? guide.text() : binding.inputGlyph())
               .append(" ")
               .append(glyphAfter ? binding.inputGlyph() : guide.text());
            int ruleNameWidth = this.font.width(guide.text());
            int width = this.font.width(text);
            int glyphWidth = width - ruleNameWidth;
            int backgroundLeft = glyphAfter ? 0 : glyphWidth;
            int backgroundRight = backgroundLeft + ruleNameWidth;
            int height = BindingFontHelper.getComponentHeight(this.font, binding.inputGlyph());
            builder.addLine(text, width, height, backgroundLeft, backgroundRight);
         }
      }

      this.leftGuides = leftBuilder.build();
      this.rightGuides = rightBuilder.build();
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor graphics, boolean bottomAligned, boolean textContrast, int guiScale) {
      GuideRenderer.extractRenderState(graphics, this, Minecraft.getInstance(), bottomAligned, textContrast, guiScale);
   }

   @Override
   public Renderable renderable(boolean bottomAligned, boolean textContrast, int guiScale) {
      return new GuideRenderer.Renderable(this, Minecraft.getInstance(), bottomAligned, textContrast, guiScale);
   }

   public PrecomputedLines leftGuides() {
      return this.leftGuides;
   }

   public PrecomputedLines rightGuides() {
      return this.rightGuides;
   }
}
