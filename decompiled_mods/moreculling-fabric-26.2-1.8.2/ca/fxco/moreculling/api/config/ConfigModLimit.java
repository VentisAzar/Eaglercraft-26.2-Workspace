package ca.fxco.moreculling.api.config;

public interface ConfigModLimit {
   String getLimitedModId();

   default String getTranslationKey() {
      return "";
   }
}
