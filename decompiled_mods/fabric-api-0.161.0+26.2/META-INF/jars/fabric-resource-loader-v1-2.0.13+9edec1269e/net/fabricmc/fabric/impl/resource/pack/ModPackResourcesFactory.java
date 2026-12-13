package net.fabricmc.fabric.impl.resource.pack;

import java.util.ArrayList;
import net.fabricmc.fabric.api.resource.v1.pack.ModPackResources;
import net.minecraft.server.packs.CompositePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack.Metadata;
import net.minecraft.server.packs.repository.Pack.ResourcesSupplier;

public record ModPackResourcesFactory(ModPackResources pack) implements ResourcesSupplier {
   public PackResources openPrimary(PackLocationInfo location) {
      return this.pack;
   }

   public PackResources openFull(PackLocationInfo location, Metadata metadata) {
      if (metadata.overlays().isEmpty()) {
         return this.pack;
      }

      ArrayList<PackResources> overlays = new ArrayList<>(metadata.overlays().size());

      for (String overlay : metadata.overlays()) {
         overlays.add(this.pack.createOverlay(overlay));
      }

      return new CompositePackResources(this.pack, overlays);
   }
}
