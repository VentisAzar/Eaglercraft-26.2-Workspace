package team.creative.ambientsounds.engine;

import com.google.gson.JsonElement;

@FunctionalInterface
public interface AmbientLoader<T> {
   void setNameAndLoad(T var1, String var2, JsonElement var3) throws AmbientEngineLoadException;
}
