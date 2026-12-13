package net.fabricmc.fabric.impl.resource.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.minecraft.server.packs.metadata.MetadataSectionType;

public record OverlayConditionsMetadata(List<OverlayConditionsMetadata.Entry> overlays) {
   public static final Codec<OverlayConditionsMetadata> CODEC = OverlayConditionsMetadata.Entry.CODEC
      .listOf()
      .fieldOf("entries")
      .xmap(OverlayConditionsMetadata::new, OverlayConditionsMetadata::overlays)
      .codec();
   public static final MetadataSectionType<OverlayConditionsMetadata> SERIALIZER = new MetadataSectionType("fabric:overlays", CODEC);

   public List<String> appliedOverlays() {
      List<String> appliedOverlays = new ArrayList<>();

      for (OverlayConditionsMetadata.Entry entry : this.overlays()) {
         if (entry.condition().test(null)) {
            appliedOverlays.add(entry.directory());
         }
      }

      return appliedOverlays;
   }

   public record Entry(String directory, ResourceCondition condition) {
      public static final Codec<OverlayConditionsMetadata.Entry> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.STRING
                  .validate(OverlayConditionsMetadata.Entry::validateDirectory)
                  .fieldOf("directory")
                  .forGetter(OverlayConditionsMetadata.Entry::directory),
               ResourceCondition.CODEC.fieldOf("condition").forGetter(OverlayConditionsMetadata.Entry::condition)
            )
            .apply(instance, OverlayConditionsMetadata.Entry::new)
      );
      private static final Pattern DIRECTORY_NAME_PATTERN = Pattern.compile("[-_a-zA-Z0-9.]+");

      private static DataResult<String> validateDirectory(String directory) {
         boolean valid = DIRECTORY_NAME_PATTERN.matcher(directory).matches();
         return valid ? DataResult.success(directory) : DataResult.error(() -> "Directory name is invalid");
      }
   }
}
