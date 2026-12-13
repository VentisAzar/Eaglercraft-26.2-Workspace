package net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation;

public record UploadDuration(long uploadDuration, long size) implements Abstract2DLinearEstimator.DataPair<Void> {
   @Override
   public long x() {
      return this.size;
   }

   @Override
   public long y() {
      return this.uploadDuration;
   }

   public Void category() {
      return null;
   }
}
