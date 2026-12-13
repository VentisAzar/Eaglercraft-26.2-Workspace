package net.fabricmc.fabric.impl.resource;

import net.fabricmc.fabric.impl.base.toposort.SortableNode;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import org.jspecify.annotations.Nullable;

class ResourceReloaderPhaseData extends SortableNode<ResourceReloaderPhaseData> {
   final Identifier id;
   PreparableReloadListener resourceReloader;
   ResourceReloaderPhaseData.VanillaStatus vanillaStatus = ResourceReloaderPhaseData.VanillaStatus.NONE;

   ResourceReloaderPhaseData(Identifier id, @Nullable PreparableReloadListener resourceReloader) {
      this.id = id;
      this.resourceReloader = resourceReloader;
   }

   void markBefore() {
      boolean isAfter = this.vanillaStatus == ResourceReloaderPhaseData.VanillaStatus.AFTER;
      if (this.vanillaStatus == ResourceReloaderPhaseData.VanillaStatus.NONE || isAfter) {
         this.vanillaStatus = ResourceReloaderPhaseData.VanillaStatus.BEFORE;

         for (ResourceReloaderPhaseData prev : this.previousNodes) {
            prev.markBefore();
         }
      }
   }

   void markAfter() {
      if (this.vanillaStatus == ResourceReloaderPhaseData.VanillaStatus.NONE) {
         this.vanillaStatus = ResourceReloaderPhaseData.VanillaStatus.AFTER;

         for (ResourceReloaderPhaseData next : this.subsequentNodes) {
            next.markAfter();
         }
      }
   }

   void setVanillaStatus(ResourceReloaderPhaseData.VanillaStatus status) {
      if (this.vanillaStatus == ResourceReloaderPhaseData.VanillaStatus.NONE) {
         this.vanillaStatus = status;
      }
   }

   protected String getDescription() {
      return this.id.toString();
   }

   protected void addSubsequentNode(ResourceReloaderPhaseData phase) {
      super.addSubsequentNode(phase);
      if (this.vanillaStatus == ResourceReloaderPhaseData.VanillaStatus.VANILLA || this.vanillaStatus == ResourceReloaderPhaseData.VanillaStatus.AFTER) {
         phase.markAfter();
      }
   }

   protected void addPreviousNode(ResourceReloaderPhaseData phase) {
      super.addPreviousNode(phase);
      if (this.vanillaStatus == ResourceReloaderPhaseData.VanillaStatus.VANILLA || this.vanillaStatus == ResourceReloaderPhaseData.VanillaStatus.BEFORE) {
         phase.markBefore();
      }
   }

   static class AfterVanilla extends ResourceReloaderPhaseData {
      AfterVanilla(Identifier id) {
         super(id, null);
         this.setVanillaStatus(ResourceReloaderPhaseData.VanillaStatus.VANILLA);
      }

      @Override
      public void markBefore() {
      }

      @Override
      public void markAfter() {
      }
   }

   enum VanillaStatus {
      NONE,
      AFTER,
      BEFORE,
      VANILLA;
   }
}
