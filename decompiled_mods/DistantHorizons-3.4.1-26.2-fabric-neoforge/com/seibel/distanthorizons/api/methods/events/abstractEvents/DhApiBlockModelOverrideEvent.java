package com.seibel.distanthorizons.api.methods.events.abstractEvents;

import com.seibel.distanthorizons.api.interfaces.block.IDhApiBlockStateWrapper;
import com.seibel.distanthorizons.api.methods.events.interfaces.IDhApiEvent;
import com.seibel.distanthorizons.api.methods.events.interfaces.IDhApiEventParam;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiEventParam;
import com.seibel.distanthorizons.api.objects.render.DhApiModelQuad;
import java.util.ArrayList;
import java.util.List;

public abstract class DhApiBlockModelOverrideEvent implements IDhApiEvent<DhApiBlockModelOverrideEvent.EventParam> {
   public abstract void onBlockModelOverridden(DhApiEventParam<DhApiBlockModelOverrideEvent.EventParam> var1);

   @Override
   public final void fireEvent(DhApiEventParam<DhApiBlockModelOverrideEvent.EventParam> event) {
      this.onBlockModelOverridden(event);
   }

   public static class EventParam implements IDhApiEventParam {
      private final IDhApiBlockStateWrapper blockStateWrapper;
      private boolean keepBlockModel = true;
      private final ArrayList<IDhApiBlockStateWrapper> copiedBlocks = new ArrayList<>();
      private final ArrayList<DhApiModelQuad> addedQuads = new ArrayList<>();

      public EventParam(IDhApiBlockStateWrapper blockStateWrapper) {
         this.blockStateWrapper = blockStateWrapper;
      }

      public IDhApiBlockStateWrapper getBlockStateWrapper() {
         return this.blockStateWrapper;
      }

      public void clearQuads() {
         this.keepBlockModel = false;
         this.copiedBlocks.clear();
         this.addedQuads.clear();
      }

      public void addQuad(DhApiModelQuad quad) {
         this.addedQuads.add(quad);
      }

      public void addModelFromBlock(IDhApiBlockStateWrapper blockStateWrapper) {
         this.copiedBlocks.add(blockStateWrapper);
      }

      public boolean getKeepBlockModel() {
         return this.keepBlockModel;
      }

      public List<IDhApiBlockStateWrapper> getCopiedBlocks() {
         return this.copiedBlocks;
      }

      public List<DhApiModelQuad> getAddedQuads() {
         return this.addedQuads;
      }

      public DhApiBlockModelOverrideEvent.EventParam copy() {
         return this;
      }

      @Override
      public boolean getCopyBeforeFire() {
         return false;
      }
   }
}
