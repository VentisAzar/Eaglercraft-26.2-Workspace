package net.stardustlabs.terralith;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Terralith {
   public static final String MOD_ID = "terralith";
   public static final Logger LOGGER = LoggerFactory.getLogger("terralith");
   public static final int CONFIG_VERSION = 1;

   public static Identifier id(String name) {
      return Identifier.fromNamespaceAndPath("terralith", name);
   }
}
