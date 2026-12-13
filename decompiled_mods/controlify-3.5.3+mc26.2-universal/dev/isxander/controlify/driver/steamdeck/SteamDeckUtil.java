package dev.isxander.controlify.driver.steamdeck;

import dev.isxander.controlify.debug.DebugProperties;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.log.ControlifyLogger;
import dev.isxander.deckapi.api.SteamDeck;
import dev.isxander.deckapi.api.SteamDeckException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public final class SteamDeckUtil {
   private static final ControlifyLogger logger = CUtil.LOGGER.createSubLogger("SteamDeckUtil");
   @Nullable
   private static SteamDeck deckInstance;
   private static boolean triedToLoad = false;
   public static final boolean IS_STEAM_DECK = isHardwareSteamDeck();
   public static final SteamDeckMode DECK_MODE = getSteamDeckMode();
   public static final boolean IS_SANDBOXED = "1".equals(System.getenv("container"));
   public static final Identifier STEAM_DECK_NAMESPACE = CUtil.rl("steam_deck");

   public static Optional<SteamDeck> getDeckInstance() {
      if (triedToLoad) {
         return Optional.ofNullable(deckInstance);
      }

      triedToLoad = true;
      if (!DECK_MODE.isGamingMode() && DebugProperties.STEAM_DECK_CUSTOM_CEF_URL == null) {
         logger.warn("Device is not a Steam Deck or not in gaming mode, skipping Steam Deck driver initialization.");
         return Optional.empty();
      }

      try {
         String url = DebugProperties.STEAM_DECK_CUSTOM_CEF_URL;
         if (url == null) {
            url = "http://127.0.0.1:8080";
         }

         deckInstance = SteamDeck.create(url);
      } catch (SteamDeckException e) {
         logger.error("Failed to create SteamDeck instance", e);
         deckInstance = null;
      }

      return Optional.ofNullable(deckInstance);
   }

   private static boolean isHardwareSteamDeck() {
      logger.error("Skipping Steam Deck checks as steamOS has temporarily broken the enhanced driver.");
      return false;
   }

   private static SteamDeckMode getSteamDeckMode() {
      if (IS_STEAM_DECK) {
         String steamDeck = System.getenv("SteamDeck");
         return steamDeck != null && steamDeck.equals("1") ? SteamDeckMode.GAMING_MODE : SteamDeckMode.DESKTOP_MODE;
      } else {
         return SteamDeckMode.NOT_STEAM_DECK;
      }
   }

   private static String readFile(String path) {
      try {
         return Files.readString(Paths.get(path));
      } catch (IOException e) {
         return null;
      }
   }
}
