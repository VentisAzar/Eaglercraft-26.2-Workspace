package de.cristelknight.cristellib.platform.services;

import java.util.List;
import java.util.Optional;

public interface IModLoadingUtil {
   List<String> getModIds();

   boolean isModLoaded(String var1);

   Optional<Integer> compare(String var1, String var2);
}
