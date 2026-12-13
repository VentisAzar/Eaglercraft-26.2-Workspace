package net.fabricmc.fabric.impl.client.rendering.hud;

import java.util.function.Function;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.resources.Identifier;

public interface HudLayer {
   Identifier id();

   HudElement element(HudElement var1);

   boolean isRemoved();

   static HudLayer ofVanilla(Identifier id) {
      return of(id, Function.identity(), false);
   }

   static HudLayer ofElement(Identifier id, HudElement element) {
      return of(id, $ -> element, false);
   }

   static HudLayer of(final Identifier id, final Function<HudElement, HudElement> operator, final boolean isRemoved) {
      return new HudLayer() {
         @Override
         public Identifier id() {
            return id;
         }

         @Override
         public HudElement element(HudElement vanillaElement) {
            return operator.apply(vanillaElement);
         }

         @Override
         public boolean isRemoved() {
            return isRemoved;
         }
      };
   }
}
