package net.fabricmc.fabric.impl.client.rendering.hud;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.SequencedCollection;
import java.util.SequencedSet;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntBinaryOperator;
import java.util.function.ToIntFunction;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStarted;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.StatusBarHeightProvider;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.mixin.client.rendering.HudAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HudStatusBarHeightRegistryImpl implements ClientModInitializer {
   public static final Logger LOGGER = LoggerFactory.getLogger("fabric-rendering-v1");
   static final int DEFAULT_HEIGHT = 39;
   static final int HELD_ITEM_TOOLTIP_HEIGHT = 20;
   static final int OVERLAY_MESSAGE_HEIGHT = 29;
   static final int TEXT_HEIGHT_DELTA = 9;
   static final StatusBarHeightProvider HEALTH_BAR = player -> {
      Gui hud = Minecraft.getInstance().gui;
      int playerHealth = Mth.ceil(player.getHealth());
      int displayHealth = ((HudAccessor)hud.hud).fabric$getRenderHealthValue();
      float maxHealth = Math.max((float)player.getAttributeValue(Attributes.MAX_HEALTH), Math.max(displayHealth, playerHealth));
      int absorptionAmount = Mth.ceil(player.getAbsorptionAmount());
      int healthRows = Mth.ceil((maxHealth + absorptionAmount) / 2.0F / 10.0F);
      int rowShift = Math.max(10 - (healthRows - 2), 3);
      return 10 + (healthRows - 1) * rowShift;
   };
   static final StatusBarHeightProvider ARMOR_BAR = player -> player.getArmorValue() > 0 ? 10 : 0;
   static final StatusBarHeightProvider MOUNT_HEALTH = player -> {
      Hud hud = Minecraft.getInstance().gui.hud;
      LivingEntity livingEntity = ((HudAccessor)hud).fabric$callGetRiddenEntity();
      int vehicleMaxHearts = ((HudAccessor)hud).fabric$callGetHeartCount(livingEntity);
      return ((HudAccessor)hud).fabric$callGetHeartRows(vehicleMaxHearts) * 10;
   };
   static final StatusBarHeightProvider FOOD_BAR = player -> {
      Hud hud = Minecraft.getInstance().gui.hud;
      LivingEntity livingEntity = ((HudAccessor)hud).fabric$callGetRiddenEntity();
      return ((HudAccessor)hud).fabric$callGetHeartCount(livingEntity) == 0 ? 10 : 0;
   };
   static final StatusBarHeightProvider AIR_BAR = player -> {
      int maxAirSupply = player.getMaxAirSupply();
      int airSupply = Math.clamp(player.getAirSupply(), 0, maxAirSupply);
      boolean isInWater = player.isEyeInFluid(FluidTags.WATER);
      return !isInWater && airSupply >= maxAirSupply ? 0 : 10;
   };
   static final Map<Identifier, HudStatusBarHeightRegistryImpl.ResolvedHeightProvider> RESOLVED_VANILLA_HEIGHT_PROVIDERS = ImmutableMap.of(
      VanillaHudElements.HEALTH_BAR,
      HudStatusBarHeightRegistryImpl.ResolvedHeightProvider.ZERO,
      VanillaHudElements.ARMOR_BAR,
      HEALTH_BAR::getStatusBarHeight,
      VanillaHudElements.MOUNT_HEALTH,
      HudStatusBarHeightRegistryImpl.ResolvedHeightProvider.ZERO,
      VanillaHudElements.FOOD_BAR,
      HudStatusBarHeightRegistryImpl.ResolvedHeightProvider.ZERO,
      VanillaHudElements.AIR_BAR,
      reduceToIntFunctions(MOUNT_HEALTH, FOOD_BAR, Integer::sum)
   );
   static final Map<Identifier, StatusBarHeightProvider> LEFT_VANILLA_HEIGHT_PROVIDERS = ImmutableMap.of(
      VanillaHudElements.HEALTH_BAR, HEALTH_BAR, VanillaHudElements.ARMOR_BAR, ARMOR_BAR
   );
   static final Map<Identifier, StatusBarHeightProvider> RIGHT_VANILLA_HEIGHT_PROVIDERS = ImmutableMap.of(
      VanillaHudElements.MOUNT_HEALTH, MOUNT_HEALTH, VanillaHudElements.FOOD_BAR, FOOD_BAR, VanillaHudElements.AIR_BAR, AIR_BAR
   );
   static final Map<Identifier, StatusBarHeightProvider> LEFT_HEIGHT_PROVIDERS = new HashMap<>(LEFT_VANILLA_HEIGHT_PROVIDERS);
   static final Map<Identifier, StatusBarHeightProvider> RIGHT_HEIGHT_PROVIDERS = new HashMap<>(RIGHT_VANILLA_HEIGHT_PROVIDERS);
   static @Nullable Map<Identifier, HudStatusBarHeightRegistryImpl.ResolvedHeightProvider> resolvedHeightProviders;

   public void onInitializeClient() {
      ClientLifecycleEvents.CLIENT_STARTED.register((ClientStarted)minecraft -> init());
   }

   public static void addLeft(Identifier id, StatusBarHeightProvider heightProvider) {
      if (resolvedHeightProviders == null) {
         LEFT_HEIGHT_PROVIDERS.put(id, heightProvider);
      } else {
         throw new IllegalStateException("Height provider registry already frozen!");
      }
   }

   public static void addRight(Identifier id, StatusBarHeightProvider heightProvider) {
      if (resolvedHeightProviders == null) {
         RIGHT_HEIGHT_PROVIDERS.put(id, heightProvider);
      } else {
         throw new IllegalStateException("Height provider registry already frozen!");
      }
   }

   public static int getHeight(Identifier id) {
      if (resolvedHeightProviders == null) {
         throw new IllegalStateException("Trying to get status bar height for " + id + " too early");
      } else if (!resolvedHeightProviders.containsKey(id)) {
         throw new IllegalArgumentException("Unknown status bar: " + id);
      } else {
         Player player = ((HudAccessor)Minecraft.getInstance().gui.hud).fabric$callGetCameraPlayer();
         if (player == null) {
            throw new IllegalStateException("Trying to get status bar height for " + id + " without a camera player");
         } else {
            return 39 + resolvedHeightProviders.get(id).getResolvedHeight(player);
         }
      }
   }

   static void init() {
      if (LEFT_VANILLA_HEIGHT_PROVIDERS.equals(LEFT_HEIGHT_PROVIDERS) && RIGHT_VANILLA_HEIGHT_PROVIDERS.equals(RIGHT_HEIGHT_PROVIDERS)) {
         HudStatusBarHeightRegistryImpl.resolvedHeightProviders = RESOLVED_VANILLA_HEIGHT_PROVIDERS;
      } else {
         Map<Identifier, HudStatusBarHeightRegistryImpl.ResolvedHeightProvider> resolvedHeightProviders = new LinkedHashMap<>();
         HudStatusBarHeightRegistryImpl.ResolvedHeightProvider maxLeftHeightProvider = resolveHeightProviders(
            LEFT_HEIGHT_PROVIDERS, resolvedHeightProviders::put
         );
         HudStatusBarHeightRegistryImpl.ResolvedHeightProvider maxRightHeightProvider = resolveHeightProviders(
            RIGHT_HEIGHT_PROVIDERS, resolvedHeightProviders::put
         );
         applyVanillaHeightProviders(resolvedHeightProviders, reduceToIntFunctions(maxLeftHeightProvider, maxRightHeightProvider, Math::max));
         HudStatusBarHeightRegistryImpl.resolvedHeightProviders = ImmutableMap.copyOf(resolvedHeightProviders);
      }
   }

   private static HudStatusBarHeightRegistryImpl.ResolvedHeightProvider resolveHeightProviders(
      Map<Identifier, StatusBarHeightProvider> heightProviderLookup,
      BiConsumer<Identifier, HudStatusBarHeightRegistryImpl.ResolvedHeightProvider> heightProviderConsumer
   ) {
      SequencedSet<Identifier> orderedHeightProviders = getOrderedHeightProviders(heightProviderLookup);
      Set<Identifier> unregisteredHudElements = Sets.difference(heightProviderLookup.keySet(), orderedHeightProviders);
      if (!unregisteredHudElements.isEmpty()) {
         throw new IllegalStateException("Unregistered hud elements: " + unregisteredHudElements);
      }

      for (Identifier id : heightProviderLookup.keySet()) {
         HudStatusBarHeightRegistryImpl.ResolvedHeightProvider heightProvider = resolveHeightProvider(id, heightProviderLookup, orderedHeightProviders);
         heightProviderConsumer.accept(id, heightProvider);
      }

      return resolveMaximumHeightProvider(orderedHeightProviders.getLast(), heightProviderLookup, orderedHeightProviders);
   }

   private static SequencedSet<Identifier> getOrderedHeightProviders(Map<Identifier, StatusBarHeightProvider> heightProviderLookup) {
      SequencedSet<Identifier> orderedHeightProviders = new LinkedHashSet<>();

      for (Identifier id : RESOLVED_VANILLA_HEIGHT_PROVIDERS.keySet()) {
         for (HudLayer hudLayer : HudElementRegistryImpl.ROOT_ELEMENTS.get(id).layers()) {
            addOrderedHeightProvider(hudLayer, heightProviderLookup, orderedHeightProviders::add);
         }
      }

      for (Entry<Identifier, HudElementRegistryImpl.RootLayer> entry : HudElementRegistryImpl.ROOT_ELEMENTS.entrySet()) {
         if (!RESOLVED_VANILLA_HEIGHT_PROVIDERS.containsKey(entry.getKey())) {
            for (HudLayer hudLayer : entry.getValue().layers()) {
               addOrderedHeightProvider(hudLayer, heightProviderLookup, orderedHeightProviders::add);
            }
         }
      }

      return orderedHeightProviders;
   }

   private static void addOrderedHeightProvider(
      HudLayer hudLayer, Map<Identifier, StatusBarHeightProvider> heightProviderLookup, Consumer<Identifier> heightProviderConsumer
   ) {
      if (!hudLayer.isRemoved() && heightProviderLookup.containsKey(hudLayer.id())) {
         heightProviderConsumer.accept(hudLayer.id());
      }
   }

   private static HudStatusBarHeightRegistryImpl.ResolvedHeightProvider resolveHeightProvider(
      Identifier id, Map<Identifier, StatusBarHeightProvider> heightProviderLookup, SequencedCollection<Identifier> orderedHeightProviders
   ) {
      HudStatusBarHeightRegistryImpl.ResolvedHeightProvider heightProvider = HudStatusBarHeightRegistryImpl.ResolvedHeightProvider.ZERO;

      for (Identifier heightProviderLocation : orderedHeightProviders) {
         if (heightProviderLocation.equals(id)) {
            return heightProvider;
         }

         if (heightProviderLookup.containsKey(heightProviderLocation)) {
            heightProvider = reduceToIntFunctions(heightProvider, heightProviderLookup.get(heightProviderLocation), Integer::sum);
         }
      }

      throw new IllegalStateException("Unknown height provider: " + id);
   }

   private static HudStatusBarHeightRegistryImpl.ResolvedHeightProvider resolveMaximumHeightProvider(
      Identifier id, Map<Identifier, StatusBarHeightProvider> heightProviderLookup, SequencedCollection<Identifier> orderedHeightProviders
   ) {
      HudStatusBarHeightRegistryImpl.ResolvedHeightProvider heightProvider = resolveHeightProvider(id, heightProviderLookup, orderedHeightProviders);
      return reduceToIntFunctions(heightProviderLookup.get(id), heightProvider, Integer::sum);
   }

   private static HudStatusBarHeightRegistryImpl.ResolvedHeightProvider reduceToIntFunctions(
      ToIntFunction<Player> first, ToIntFunction<Player> second, IntBinaryOperator operator
   ) {
      return player -> operator.applyAsInt(first.applyAsInt(player), second.applyAsInt(player));
   }

   private static void applyVanillaHeightProviders(
      Map<Identifier, HudStatusBarHeightRegistryImpl.ResolvedHeightProvider> resolvedHeightProviders,
      HudStatusBarHeightRegistryImpl.ResolvedHeightProvider maxHeightProvider
   ) {
      for (Entry<Identifier, HudStatusBarHeightRegistryImpl.ResolvedHeightProvider> entry : RESOLVED_VANILLA_HEIGHT_PROVIDERS.entrySet()) {
         if (isVanillaHeightProvider(entry.getKey())) {
            HudStatusBarHeightRegistryImpl.ResolvedHeightProvider expectedHeightProvider = entry.getValue();
            HudStatusBarHeightRegistryImpl.ResolvedHeightProvider actualHeightProvider = resolvedHeightProviders.put(entry.getKey(), expectedHeightProvider);
            Objects.requireNonNull(actualHeightProvider, () -> "resolved height provider " + entry.getKey() + " is null");
            replaceVanillaElement(entry.getKey(), reduceToIntFunctions(expectedHeightProvider, actualHeightProvider, (i1, i2) -> i1 - i2));
         } else {
            LOGGER.debug("Skipped wrapping hud element {} for applying height provider offsets", entry.getKey());
         }
      }

      replaceVanillaElement(VanillaHudElements.HELD_ITEM_TOOLTIP, player -> 20 - Math.max(20, maxHeightProvider.getResolvedHeight(player)));
      replaceVanillaElement(VanillaHudElements.OVERLAY_MESSAGE, player -> 29 - Math.max(29, maxHeightProvider.getResolvedHeight(player) + 9));
   }

   private static boolean isVanillaHeightProvider(Identifier id) {
      return LEFT_HEIGHT_PROVIDERS.containsKey(id) && LEFT_HEIGHT_PROVIDERS.get(id) == LEFT_VANILLA_HEIGHT_PROVIDERS.get(id)
         ? true
         : RIGHT_HEIGHT_PROVIDERS.containsKey(id) && RIGHT_HEIGHT_PROVIDERS.get(id) == RIGHT_VANILLA_HEIGHT_PROVIDERS.get(id);
   }

   private static void replaceVanillaElement(Identifier id, HudStatusBarHeightRegistryImpl.ResolvedHeightProvider heightProvider) {
      HudElementRegistry.replaceElement(id, layer -> (graphics, deltaTracker) -> {
         Player player = ((HudAccessor)Minecraft.getInstance().gui.hud).fabric$callGetCameraPlayer();
         int height = player != null ? heightProvider.getResolvedHeight(player) : 0;
         if (height != 0) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(0.0F, height);
         }

         layer.extractRenderState(graphics, deltaTracker);
         if (height != 0) {
            graphics.pose().popMatrix();
         }
      });
   }

   @FunctionalInterface
   public interface ResolvedHeightProvider extends ToIntFunction<Player> {
      HudStatusBarHeightRegistryImpl.ResolvedHeightProvider ZERO = player -> 0;

      int getResolvedHeight(Player var1);

      @NonExtendable
      default int applyAsInt(Player player) {
         return this.getResolvedHeight(player);
      }
   }
}
