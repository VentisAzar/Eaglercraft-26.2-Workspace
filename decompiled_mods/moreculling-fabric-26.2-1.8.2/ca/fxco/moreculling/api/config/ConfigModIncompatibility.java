package ca.fxco.moreculling.api.config;

public interface ConfigModIncompatibility {
   String getIncompatibleModId();

   default String getMessage() {
      return "";
   }
}
