package com.seibel.distanthorizons.common.render.openGl.glObject.shader;

import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.lwjgl.LWJGLServiceProvider;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class GlShader {
   private static final DhLogger LOGGER = new DhLoggerBuilder()
      .fileLevelConfig(Config.Common.Logging.logRendererGLEventToFile)
      .chatLevelConfig(Config.Common.Logging.logRendererGLEventToChat)
      .build();
   public final int id;

   public GlShader(int type, String sourceString) {
      LOGGER.info("Loading shader with type: [" + type + "]");
      LOGGER.debug("Source: \n[" + sourceString + "]");
      if (sourceString != null && !sourceString.isEmpty()) {
         this.id = LWJGLServiceProvider.LWJGL.glCreateShader(type);
         if (this.id == 0) {
            throw new IllegalArgumentException("Failed to create shader with type [" + type + "] and Source: \n[" + sourceString + "].");
         }

         LWJGLServiceProvider.LWJGL.glShaderSourceSafe(this.id, sourceString);
         LWJGLServiceProvider.LWJGL.glCompileShader(this.id);
         int status = LWJGLServiceProvider.LWJGL.glGetShaderi(this.id, 35713);
         if (status != 1) {
            String message = "Shader compiler error. Details: [" + LWJGLServiceProvider.LWJGL.glGetShaderInfoLog(this.id, 1024) + "]\n";
            message = message + "Source: \n[" + sourceString + "]";
            this.free();
            throw new RuntimeException(message);
         }

         LOGGER.info("Shader loaded sucessfully.");
      } else {
         throw new IllegalArgumentException("No shader source given.");
      }
   }

   public void free() {
      LWJGLServiceProvider.LWJGL.glDeleteShader(this.id);
   }

   public static String loadFile(String path, boolean absoluteFilePath) {
      StringBuilder stringBuilder = new StringBuilder();

      try {
         InputStream in;
         if (absoluteFilePath) {
            in = new FileInputStream(path);
         } else {
            in = GlShader.class.getClassLoader().getResourceAsStream(path);
            if (in == null) {
               throw new FileNotFoundException("Shader file not found in resource: " + path);
            }
         }

         BufferedReader reader = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = reader.readLine()) != null) {
            stringBuilder.append(line).append("\n");
         }
      } catch (IOException e) {
         throw new RuntimeException("Unable to load shader from file [" + path + "]. Error: " + e.getMessage());
      }

      return stringBuilder.toString();
   }
}
