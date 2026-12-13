package net.raphimc.immediatelyfast.feature.map_atlas_generation;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import net.raphimc.immediatelyfast.util.GpuOnlyTexture;

public class MapAtlas implements AutoCloseable {
   public static final int ATLAS_SIZE = ImmediatelyFast.config.map_atlas_size;
   public static final int MAP_SIZE = 128;
   public static final int MAPS_PER_ATLAS = ATLAS_SIZE / 128 * (ATLAS_SIZE / 128);
   private final int id;
   private final Identifier textureId;
   private final AbstractTexture texture;
   private int mapCount;

   public static int getAtlasIdFromLocation(int location) {
      return location >> 16 & 65535;
   }

   public static int getAtlasXFromLocation(int location) {
      return location >> 8 & 0xFF;
   }

   public static int getAtlasYFromLocation(int location) {
      return location & 0xFF;
   }

   public MapAtlas(int id) {
      this.id = id;
      this.textureId = Identifier.fromNamespaceAndPath("immediatelyfast", "map_atlas/" + id);
      this.texture = new GpuOnlyTexture("ImmediatelyFast Map Atlas " + id, ATLAS_SIZE, ATLAS_SIZE);
      Minecraft.getInstance().getTextureManager().register(this.textureId, this.texture);
   }

   public int getNextLocation() {
      if (this.mapCount >= MAPS_PER_ATLAS) {
         return -1;
      } else {
         int atlasX = this.mapCount % (ATLAS_SIZE / 128);
         int atlasY = this.mapCount / (ATLAS_SIZE / 128);
         if (this.id >= 0 && this.id < 65536 && atlasX >= 0 && atlasX < 256 && atlasY >= 0 && atlasY < 256) {
            this.mapCount++;
            return this.id << 16 | atlasX << 8 | atlasY;
         } else {
            throw new IllegalStateException("Invalid map atlas location: id=" + this.id + ", atlasX=" + atlasX + ", atlasY=" + atlasY);
         }
      }
   }

   public int getId() {
      return this.id;
   }

   public Identifier getTextureId() {
      return this.textureId;
   }

   public AbstractTexture getTexture() {
      return this.texture;
   }

   public int getMapCount() {
      return this.mapCount;
   }

   @Override
   public void close() {
      Minecraft.getInstance().getTextureManager().release(this.textureId);
   }
}
