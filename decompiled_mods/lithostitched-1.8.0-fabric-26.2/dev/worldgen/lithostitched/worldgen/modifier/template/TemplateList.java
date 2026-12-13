package dev.worldgen.lithostitched.worldgen.modifier.template;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;

public record TemplateList(List<Identifier> templates) {
   public static final Codec<TemplateList> CODEC = ExtraCodecs.nonEmptyList(Identifier.CODEC.listOf()).xmap(TemplateList::new, TemplateList::templates);

   public TemplateList(List<Identifier> templates) {
      this.templates = new ArrayList<>(templates);
   }

   public Identifier getRandom(RandomSource randomSource) {
      return this.templates.get(randomSource.nextInt(this.templates.size()));
   }

   public void addAll(List<Identifier> templates) {
      this.templates.addAll(templates);
   }
}
