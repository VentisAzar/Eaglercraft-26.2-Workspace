package com.lion.nyctophobia.config;

public interface Config {
   default void save() {
      OmegaConfig.writeConfig(this.getClass(), this);
   }

   String getName();

   default String getModid() {
      return null;
   }

   default String getExtension() {
      return "json";
   }

   default String getDirectory() {
      return "";
   }
}
