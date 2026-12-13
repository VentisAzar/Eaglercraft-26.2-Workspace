package com.seibel.distanthorizons.common.render.blaze.wrappers;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormat.Builder;

public class BlazeVertexFormatBuilder {
   private final Builder builder = VertexFormat.builder(0);

   public BlazeVertexFormatBuilder add(String name, VertexFormatElement element) {
      this.builder.addAttribute(name, element.format());
      return this;
   }

   public VertexFormat build() {
      return this.builder.build();
   }
}
