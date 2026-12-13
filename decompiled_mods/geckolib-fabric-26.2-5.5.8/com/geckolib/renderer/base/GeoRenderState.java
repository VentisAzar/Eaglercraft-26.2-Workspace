package com.geckolib.renderer.base;

import com.geckolib.GeckoLibConstants;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.constant.dataticket.OverridingDataTicket;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public interface GeoRenderState {
   default <D> void addGeckolibData(DataTicket<D> dataTicket, D data) {
      this.getDataMap().put(dataTicket, data);
   }

   default boolean hasGeckolibData(DataTicket<?> dataTicket) {
      return this.getDataMap().containsKey(dataTicket);
   }

   default <D> @Nullable D getGeckolibData(DataTicket<D> dataTicket) {
      Object data = this.getDataMap().get(dataTicket);

      try {
         if (data != null) {
            return (D)data;
         } else {
            return (D)(dataTicket instanceof OverridingDataTicket overridingTicket && overridingTicket.canExtractFrom(this)
               ? overridingTicket.extractFrom(overridingTicket.getOverriddenClass().cast(this))
               : null);
         }
      } catch (ClassCastException ex) {
         GeckoLibConstants.LOGGER
            .error(
               "Attempted to retrieve incorrectly typed data from GeoRenderState. Possibly a mod or DataTicket conflict? Expected: {}, found data type {}",
               dataTicket.dataType().getTypeName(),
               data.getClass().getName(),
               ex
            );
         throw ex;
      }
   }

   @Contract("_,null->null;_,!null->!null")
   default <D> @Nullable D getOrDefaultGeckolibData(DataTicket<D> dataTicket, @Nullable D defaultValue) {
      D data = this.getGeckolibData(dataTicket);
      if (data != null) {
         return data;
      } else {
         return (D)(dataTicket instanceof OverridingDataTicket overridingTicket && overridingTicket.canExtractFrom(this)
            ? overridingTicket.extractFrom(overridingTicket.getOverriddenClass().cast(this))
            : defaultValue);
      }
   }

   default <D> @Nullable D getOrDefaultGeckolibData(DataTicket<D> dataTicket, Supplier<@Nullable D> defaultValue) {
      D data = this.getGeckolibData(dataTicket);
      if (data != null) {
         return data;
      } else {
         return (D)(dataTicket instanceof OverridingDataTicket overridingTicket && overridingTicket.canExtractFrom(this)
            ? overridingTicket.extractFrom(overridingTicket.getOverriddenClass().cast(this))
            : defaultValue.get());
      }
   }

   default int getPackedLight() {
      return this.getOrDefaultGeckolibData(DataTickets.PACKED_LIGHT, 15728880);
   }

   default float getPartialTick() {
      return this.getOrDefaultGeckolibData(DataTickets.PARTIAL_TICK, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
   }

   default double getAnimatableAge() {
      return this.getOrDefaultGeckolibData(DataTickets.TICK, 0.0);
   }

   @Internal
   default Map<DataTicket<?>, Object> getDataMap() {
      throw new IllegalStateException("New GeckoLib RenderState class " + this.getClass().getSimpleName() + " was implemented without handling #getDataMap!");
   }

   @Internal
   record Impl(Map<DataTicket<?>, Object> data) implements GeoRenderState {
      public Impl() {
         this(new Reference2ObjectOpenHashMap());
      }

      @Internal
      @Override
      public Map<DataTicket<?>, Object> getDataMap() {
         return this.data;
      }
   }
}
