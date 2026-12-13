package net.fabricmc.fabric.impl.client.rendering.hud;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.jetbrains.annotations.VisibleForTesting;

public class HudElementRegistryImpl {
   @VisibleForTesting
   static final List<Identifier> VANILLA_ELEMENT_IDS = List.of(
      VanillaHudElements.MISC_OVERLAYS,
      VanillaHudElements.CROSSHAIR,
      VanillaHudElements.SPECTATOR_MENU,
      VanillaHudElements.HOTBAR,
      VanillaHudElements.ARMOR_BAR,
      VanillaHudElements.HEALTH_BAR,
      VanillaHudElements.FOOD_BAR,
      VanillaHudElements.AIR_BAR,
      VanillaHudElements.MOUNT_HEALTH,
      VanillaHudElements.INFO_BAR,
      VanillaHudElements.EXPERIENCE_LEVEL,
      VanillaHudElements.HELD_ITEM_TOOLTIP,
      VanillaHudElements.SPECTATOR_TOOLTIP,
      VanillaHudElements.MOB_EFFECTS,
      VanillaHudElements.BOSS_BAR,
      VanillaHudElements.SLEEP,
      VanillaHudElements.DEMO_TIMER,
      VanillaHudElements.SCOREBOARD,
      VanillaHudElements.OVERLAY_MESSAGE,
      VanillaHudElements.TITLE_AND_SUBTITLE,
      VanillaHudElements.CHAT,
      VanillaHudElements.PLAYER_LIST,
      VanillaHudElements.SUBTITLES
   );
   @VisibleForTesting
   public static final Map<Identifier, HudElementRegistryImpl.RootLayer> ROOT_ELEMENTS = VANILLA_ELEMENT_IDS.stream()
      .map(HudElementRegistryImpl.RootLayer::new)
      .collect(Collectors.toMap(HudElementRegistryImpl.RootLayer::id, Function.identity(), (a, b) -> a, IdentityHashMap::new));
   private static final HudElementRegistryImpl.RootLayer FIRST = ROOT_ELEMENTS.get(VanillaHudElements.MISC_OVERLAYS);
   private static final HudElementRegistryImpl.RootLayer LAST = ROOT_ELEMENTS.get(VanillaHudElements.SUBTITLES);

   public static HudElementRegistryImpl.RootLayer getRoot(Identifier id) {
      return ROOT_ELEMENTS.get(id);
   }

   public static void addFirst(Identifier id, HudElement element) {
      validateUnique(id);
      FIRST.layers().addFirst(HudLayer.ofElement(id, element));
   }

   public static void addLast(Identifier id, HudElement element) {
      validateUnique(id);
      LAST.layers().addLast(HudLayer.ofElement(id, element));
   }

   public static void attachElementBefore(Identifier beforeThis, Identifier id, HudElement element) {
      validateUnique(id);
      boolean didChange = findLayer(beforeThis, (l, iterator) -> {
         iterator.previous();
         iterator.add(HudLayer.ofElement(id, element));
         iterator.next();
         return true;
      });
      if (!didChange) {
         throw new IllegalArgumentException("Layer with identifier " + beforeThis + " not found");
      }
   }

   public static void attachElementAfter(Identifier afterThis, Identifier id, HudElement element) {
      validateUnique(id);
      boolean didChange = findLayer(afterThis, (l, iterator) -> {
         iterator.add(HudLayer.ofElement(id, element));
         return true;
      });
      if (!didChange) {
         throw new IllegalArgumentException("Layer with identifier " + afterThis + " not found");
      }
   }

   public static void removeElement(Identifier identifier) {
      boolean didChange = findLayer(identifier, (l, iterator) -> {
         iterator.set(HudLayer.of(l.id(), l::element, true));
         return true;
      });
      if (!didChange) {
         throw new IllegalArgumentException("Layer with identifier " + identifier + " not found");
      }
   }

   public static void replaceElement(Identifier identifier, Function<HudElement, HudElement> replacer) {
      boolean didChange = findLayer(identifier, (l, iterator) -> {
         iterator.set(HudLayer.of(l.id(), replacer.compose(l::element), l.isRemoved()));
         return true;
      });
      if (!didChange) {
         throw new IllegalArgumentException("Layer with identifier " + identifier + " not found");
      }
   }

   @VisibleForTesting
   static void validateUnique(Identifier id) {
      visitLayers((l, iterator) -> {
         if (l.id().equals(id)) {
            throw new IllegalArgumentException("Layer with identifier " + id + " already exists");
         } else {
            return false;
         }
      });
   }

   @VisibleForTesting
   static boolean findLayer(Identifier identifier, HudElementRegistryImpl.LayerVisitor visitor) {
      MutableBoolean found = new MutableBoolean(false);
      visitLayers((l, iterator) -> {
         if (l.id().equals(identifier)) {
            found.setTrue();
            return visitor.visit(l, iterator);
         } else {
            return false;
         }
      });
      return found.booleanValue();
   }

   @VisibleForTesting
   static boolean visitLayers(HudElementRegistryImpl.LayerVisitor visitor) {
      boolean modified = false;

      for (Identifier id : VANILLA_ELEMENT_IDS) {
         HudElementRegistryImpl.RootLayer rootLayer = ROOT_ELEMENTS.get(id);
         modified |= visitLayers(rootLayer.layers(), visitor);
      }

      return modified;
   }

   private static boolean visitLayers(List<HudLayer> layers, HudElementRegistryImpl.LayerVisitor visitor) {
      MutableBoolean modified = new MutableBoolean(false);
      ListIterator<HudLayer> iterator = layers.listIterator();

      while (iterator.hasNext()) {
         HudLayer layer = iterator.next();
         if (visitor.visit(layer, iterator)) {
            modified.setTrue();
         }
      }

      return modified.booleanValue();
   }

   @VisibleForTesting
   interface LayerVisitor {
      boolean visit(HudLayer var1, ListIterator<HudLayer> var2);
   }

   public record RootLayer(Identifier id, List<HudLayer> layers) {
      private RootLayer(Identifier id) {
         this(id, new ArrayList<>());
         this.layers().add(HudLayer.ofVanilla(id));
      }

      public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, HudElement vanillaElement) {
         for (HudLayer layer : this.layers) {
            if (!layer.isRemoved()) {
               layer.element(vanillaElement).extractRenderState(graphics, deltaTracker);
            }
         }
      }
   }
}
