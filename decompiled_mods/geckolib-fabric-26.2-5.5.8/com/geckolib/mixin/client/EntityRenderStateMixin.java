package com.geckolib.mixin.client;

import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements GeoRenderState {
   @Shadow
   public int lightCoords;
   @Shadow
   public float ageInTicks;
   @Unique
   private final Map<DataTicket<?>, Object> geckolib$data = new Reference2ObjectOpenHashMap();

   @Unique
   @Override
   public <D> void addGeckolibData(DataTicket<D> dataTicket, D data) {
      this.geckolib$data.put(dataTicket, data);
   }

   @Unique
   @Override
   public boolean hasGeckolibData(DataTicket<?> dataTicket) {
      return this.geckolib$data.containsKey(dataTicket);
   }

   @Unique
   @Override
   public int getPackedLight() {
      return this.getOrDefaultGeckolibData(DataTickets.PACKED_LIGHT, this.lightCoords);
   }

   @Override
   public double getAnimatableAge() {
      return this.getOrDefaultGeckolibData(DataTickets.TICK, (double)this.ageInTicks);
   }

   @Internal
   @Override
   public Map<DataTicket<?>, Object> getDataMap() {
      return this.geckolib$data;
   }
}
