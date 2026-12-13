package com.seibel.distanthorizons.common.render.blaze.wrappers;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.platform.PolygonMode;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.resources.Identifier;

public class RenderPipelineBuilderWrapper {
   public static final String NAME_PREFIX = "distanthorizons:";
   private static final String SHADER_RESOURCE_FOLDER = "assets/distanthorizons/shaders/";
   private static final ClassLoader CLASS_LOADER = RenderPipelineBuilderWrapper.class.getClassLoader();
   private final Builder blazePipelineBuilder;
   private boolean writeDepth = false;
   private boolean writeColor = false;
   private BlendFunction blendFunction = null;
   private RenderPipelineBuilderWrapper.EDhDepthTest depthTest;
   private final ArrayList<String> samplerNames = new ArrayList<>();
   private final ArrayList<String> uniformBufferNames = new ArrayList<>();
   private VertexFormat vertexFormat = null;
   private RenderPipelineBuilderWrapper.EDhVertexMode vertexMode = null;

   public RenderPipelineBuilderWrapper() {
      this.blazePipelineBuilder = RenderPipeline.builder(new Snippet[0]);
   }

   public RenderPipelineBuilderWrapper withDepthWrite(boolean write) {
      this.writeDepth = write;
      return this;
   }

   public RenderPipelineBuilderWrapper withColorWrite(boolean write) {
      this.writeColor = write;
      return this;
   }

   public RenderPipelineBuilderWrapper withBlend(BlendFunction blendFunction) {
      this.blendFunction = blendFunction;
      return this;
   }

   public RenderPipelineBuilderWrapper withoutBlend() {
      this.blendFunction = null;
      return this;
   }

   public RenderPipelineBuilderWrapper withDepthTest(RenderPipelineBuilderWrapper.EDhDepthTest depthTest) {
      this.depthTest = depthTest;
      return this;
   }

   public RenderPipelineBuilderWrapper withFaceCulling(boolean culling) {
      this.blazePipelineBuilder.withCull(culling);
      return this;
   }

   public RenderPipelineBuilderWrapper withPolygonMode(RenderPipelineBuilderWrapper.EDhPolygonMode dhMode) {
      this.blazePipelineBuilder.withPolygonMode(switch (dhMode) {
         case FILL -> PolygonMode.FILL;
         case WIREFRAME -> PolygonMode.WIREFRAME;
         default -> throw new UnsupportedOperationException("No polygonMode defined for type [" + dhMode + "].");
      });
      return this;
   }

   public RenderPipelineBuilderWrapper withName(String name) throws IllegalArgumentException {
      if (!isValidIdentifier(name)) {
         throw new IllegalArgumentException("Non [a-z0-9/._-] character in name: [" + name + "].");
      }

      this.blazePipelineBuilder.withLocation(Identifier.parse("distanthorizons:" + name));
      return this;
   }

   public RenderPipelineBuilderWrapper withSampler(String name) throws IllegalArgumentException {
      this.samplerNames.add(name);
      return this;
   }

   public RenderPipelineBuilderWrapper withUniformBuffer(String name) throws IllegalArgumentException {
      this.uniformBufferNames.add(name);
      return this;
   }

   public RenderPipelineBuilderWrapper withVertexFormat(VertexFormat vertexFormat) {
      this.vertexFormat = vertexFormat;
      return this;
   }

   public RenderPipelineBuilderWrapper withVertexMode(RenderPipelineBuilderWrapper.EDhVertexMode vertexMode) {
      this.vertexMode = vertexMode;
      return this;
   }

   public RenderPipelineBuilderWrapper withVertexShader(String scriptResourcePath) {
      return this.withShader(RenderPipelineBuilderWrapper.EDhShaderType.VERTEX, scriptResourcePath);
   }

   public RenderPipelineBuilderWrapper withFragmentShader(String scriptResourcePath) {
      return this.withShader(RenderPipelineBuilderWrapper.EDhShaderType.FRAGMENT, scriptResourcePath);
   }

   private RenderPipelineBuilderWrapper withShader(RenderPipelineBuilderWrapper.EDhShaderType shaderType, String scriptResourcePath) {
      String fullShaderResourcePath = "assets/distanthorizons/shaders/" + scriptResourcePath + shaderType.fileExtension;

      try (InputStream scriptListInputStream = CLASS_LOADER.getResourceAsStream(fullShaderResourcePath)) {
         if (scriptListInputStream == null) {
            throw new NullPointerException("Failed to find the SQL Script list file [" + fullShaderResourcePath + "], no auto update scripts can be run.");
         }
      } catch (IOException e) {
         throw new RuntimeException(
            "Unexpected issue closing resource stream for shader type: ["
               + shaderType
               + "] at: ["
               + fullShaderResourcePath
               + "], error: ["
               + e.getMessage()
               + "].",
            e
         );
      }

      if (shaderType == RenderPipelineBuilderWrapper.EDhShaderType.VERTEX) {
         this.blazePipelineBuilder.withVertexShader(Identifier.parse("distanthorizons:" + scriptResourcePath));
      } else {
         this.blazePipelineBuilder.withFragmentShader(Identifier.parse("distanthorizons:" + scriptResourcePath));
      }

      return this;
   }

   public RenderPipeline build() throws UnsupportedOperationException {
      this.blazePipelineBuilder.withDepthStencilState(new DepthStencilState(switch (this.depthTest) {
         case NONE -> CompareOp.ALWAYS_PASS;
         case GREATER -> CompareOp.GREATER_THAN;
         case GREATER_OR_EQUAL -> CompareOp.GREATER_THAN_OR_EQUAL;
         case LESS -> CompareOp.LESS_THAN;
         case LESS_OR_EQUAL -> CompareOp.LESS_THAN_OR_EQUAL;
         default -> throw new UnsupportedOperationException("No depth test defined for type [" + this.depthTest + "].");
      }, this.writeDepth));
      this.blazePipelineBuilder
         .withColorTargetState(new ColorTargetState(Optional.ofNullable(this.blendFunction), GpuFormat.RGBA8_UNORM, this.writeColor ? 15 : 0));

      PrimitiveTopology var4 = switch (this.vertexMode) {
         case TRIANGLES -> PrimitiveTopology.TRIANGLES;
         case TRIANGLE_FAN -> PrimitiveTopology.TRIANGLE_FAN;
         case LINES -> PrimitiveTopology.DEBUG_LINES;
         default -> throw new UnsupportedOperationException("No PrimitiveTopology defined for type [" + this.vertexMode + "].");
      };
      this.blazePipelineBuilder.withVertexBinding(0, this.vertexFormat);
      this.blazePipelineBuilder.withPrimitiveTopology(var4);
      com.mojang.blaze3d.pipeline.BindGroupLayout.Builder bindGroupBuilder = BindGroupLayout.builder();

      for (String name : this.samplerNames) {
         bindGroupBuilder.withSampler(name);
      }

      for (String name : this.uniformBufferNames) {
         bindGroupBuilder.withUniform(name, UniformType.UNIFORM_BUFFER);
      }

      BindGroupLayout bindGroup = bindGroupBuilder.build();
      this.blazePipelineBuilder.withBindGroupLayout(bindGroup);
      return this.blazePipelineBuilder.build();
   }

   private static boolean isValidIdentifier(String identifier) {
      for (int i = 0; i < identifier.length(); i++) {
         char ch = identifier.charAt(i);
         if (!isValidNamespaceChar(ch)) {
            return false;
         }
      }

      return true;
   }

   private static boolean isValidNamespaceChar(char ch) {
      return ch == '_' || ch == '-' || ch >= 'a' && ch <= 'z' || ch >= '0' && ch <= '9' || ch == '.';
   }

   public enum EDhDepthTest {
      NONE,
      GREATER,
      GREATER_OR_EQUAL,
      LESS,
      LESS_OR_EQUAL;
   }

   public enum EDhPolygonMode {
      FILL,
      WIREFRAME;
   }

   private enum EDhShaderType {
      FRAGMENT(".fsh"),
      VERTEX(".vsh");

      public final String fileExtension;

      EDhShaderType(String fileExtension) {
         this.fileExtension = fileExtension;
      }
   }

   public enum EDhVertexMode {
      TRIANGLES,
      TRIANGLE_FAN,
      LINES;
   }
}
