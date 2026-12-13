package com.geckolib.animatable.instance;

import com.geckolib.GeckoLibServices;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.SingletonGeoAnimatable;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.constant.dataticket.DataTicket;
import com.google.common.base.Suppliers;
import java.util.function.Supplier;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jspecify.annotations.Nullable;

public abstract class AnimatableInstanceCache {
   protected final GeoAnimatable animatable;
   protected final Supplier<GeoRenderProvider> renderProvider;

   public AnimatableInstanceCache(GeoAnimatable animatable) {
      this.animatable = animatable;
      this.renderProvider = Suppliers.memoize(() -> {
         if (this.animatable instanceof SingletonGeoAnimatable singleton && GeckoLibServices.PLATFORM.isPhysicalClient()) {
            MutableObject<GeoRenderProvider> consumer = new MutableObject(GeoRenderProvider.DEFAULT);
            singleton.createGeoRenderer(consumer::setValue);
            return (GeoRenderProvider)consumer.get();
         } else {
            return null;
         }
      });
   }

   public abstract <T extends GeoAnimatable> AnimatableManager<T> getManagerForId(long var1);

   public <D> void addDataPoint(long uniqueId, DataTicket<D> dataTicket, D data) {
      this.getManagerForId(uniqueId).setAnimatableData(dataTicket, data);
   }

   public <D> @Nullable D getDataPoint(long uniqueId, DataTicket<D> dataTicket) {
      return this.getManagerForId(uniqueId).getAnimatableData(dataTicket);
   }

   public Object getRenderProvider() {
      return this.renderProvider.get();
   }
}
