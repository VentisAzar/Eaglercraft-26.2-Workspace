package team.creative.ambientsounds.engine;

import java.lang.reflect.Field;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import team.creative.ambientsounds.AmbientSounds;
import team.creative.ambientsounds.dimension.AmbientDimension;
import team.creative.ambientsounds.environment.AmbientEnvironment;
import team.creative.ambientsounds.region.AmbientRegion;
import team.creative.ambientsounds.sound.AmbientSound;
import team.creative.ambientsounds.sound.AmbientSoundCategory;
import team.creative.ambientsounds.sound.AmbientSoundEngine;
import team.creative.creativecore.CreativeCore;
import team.creative.creativecore.Side;
import team.creative.creativecore.client.render.text.DebugTextRenderer;
import team.creative.creativecore.common.config.holder.ConfigHolderDynamic;
import team.creative.creativecore.common.config.holder.CreativeConfigRegistry;
import team.creative.creativecore.common.config.sync.ConfigSynchronization;
import team.creative.creativecore.reflection.ReflectionHelper;

public class AmbientTickHandler {
   private static Minecraft mc = Minecraft.getInstance();
   public AmbientSoundEngine soundEngine;
   public AmbientEnvironment environment = null;
   public AmbientEngine engine;
   public int timer = 0;
   public boolean showDebugInfo = false;
   private boolean shouldReload = false;
   private boolean waitForReload = false;

   public void scheduleReload() {
      this.shouldReload = true;
   }

   public void setEngine(AmbientEngine engine) {
      this.engine = engine;
      this.initConfiguration();
      this.waitForReload = false;
   }

   public void initConfiguration() {
      CreativeConfigRegistry.ROOT.removeField("ambientsounds");
      ConfigHolderDynamic holder = CreativeConfigRegistry.ROOT.registerFolder("ambientsounds", ConfigSynchronization.CLIENT);
      holder.registerValue("general", AmbientSounds.CONFIG);
      if (this.engine != null) {
         ConfigHolderDynamic dimensions = holder.registerFolder("dimensions");
         Field dimensionField = ReflectionHelper.findField(AmbientDimension.class, "volumeSetting");

         for (AmbientDimension dimension : this.engine.dimensions.values()) {
            dimensions.registerField(dimension.name, dimensionField, dimension);
         }

         ConfigHolderDynamic regions = holder.registerFolder("regions");
         Field regionField = ReflectionHelper.findField(AmbientRegion.class, "volumeSetting");
         Field soundField = ReflectionHelper.findField(AmbientSound.class, "volumeSetting");

         for (Entry<String, AmbientRegion> pair : this.engine.allRegions.entrySet()) {
            ConfigHolderDynamic region = regions.registerFolder(pair.getKey().replace(".", "_"));
            region.registerField("overall", regionField, pair.getValue());
            if (pair.getValue().loadedSounds != null) {
               for (AmbientSound sound : pair.getValue().loadedSounds.values()) {
                  region.registerField(sound.name, soundField, sound);
               }
            }
         }

         ConfigHolderDynamic categories = holder.registerFolder("categories");
         Field categoryField = ReflectionHelper.findField(AmbientSoundCategory.class, "volumeSetting");

         for (AmbientSoundCategory cat : this.engine.sortedSoundCategories) {
            this.createSoundCategoryConfiguration(categories, cat, categoryField);
         }

         holder.registerField("fade-volume", ReflectionHelper.findField(AmbientEngine.class, "fadeVolume"), this.engine);
         holder.registerField("fade-pitch", ReflectionHelper.findField(AmbientEngine.class, "fadePitch"), this.engine);
         holder.registerField("silent-dimensions", ReflectionHelper.findField(AmbientEngine.class, "silentDimensions"), this.engine);
         CreativeCore.CONFIG_HANDLER
            .load(Minecraft.getInstance().level != null ? Minecraft.getInstance().level.registryAccess() : null, "ambientsounds", Side.CLIENT);
      }
   }

   private void createSoundCategoryConfiguration(ConfigHolderDynamic parent, AmbientSoundCategory cat, Field categoryField) {
      if (!cat.children.isEmpty()) {
         parent = parent.registerFolder(cat.name);
      }

      parent.registerField(cat.name, categoryField, cat);

      for (AmbientSoundCategory child : cat.children) {
         this.createSoundCategoryConfiguration(parent, child, categoryField);
      }
   }

   public void onRender(Object object) {
      if (this.showDebugInfo && this.engine != null && !mc.isPaused() && this.environment != null && mc.level != null) {
         GuiGraphicsExtractor graphics = (GuiGraphicsExtractor)object;
         graphics.nextStratum();
         DebugTextRenderer text = new DebugTextRenderer();
         this.engine.collectDetails(text);
         text.detail("playing", this.engine.soundEngine.playingCount()).detail("dim-name", mc.level.dimension().identifier()).newLine();
         this.environment.collectLevelDetails(text);
         text.newLine();
         this.environment.collectPlayerDetails(text, mc.player);
         text.newLine();
         this.environment.collectTerrainDetails(text);
         text.newLine();
         this.environment.collectBiomeDetails(text);
         text.newLine();

         for (AmbientSoundCategory cat : this.engine.sortedSoundCategories) {
            cat.collectDetails(text);
         }

         text.newLine();

         for (AmbientRegion region : this.engine.activeRegions) {
            text.detail("region", ChatFormatting.DARK_GREEN + region.name + ChatFormatting.RESET);
            text.detail("playing", region.playing.size());
            text.newLine();

            for (AmbientSound sound : region.playing) {
               if (sound.isPlaying()) {
                  if (sound.stream1 != null) {
                     sound.stream1.collectDetails(text);
                  }

                  if (sound.stream2 != null) {
                     sound.stream2.collectDetails(text);
                  }

                  text.newLine();
               }
            }
         }

         text.render(mc.font, graphics);
      }
   }

   public void loadLevel(LevelAccessor level) {
      if (level.isClientSide() && this.engine != null) {
         this.engine.onClientLoad();
      }
   }

   public void onTick() {
      if (this.soundEngine == null) {
         this.soundEngine = new AmbientSoundEngine();
         if (this.engine == null) {
            this.setEngine(AmbientEngine.loadAmbientEngine(this.soundEngine));
         }

         if (this.engine != null) {
            this.engine.soundEngine = this.soundEngine;
         }
      }

      if (this.shouldReload) {
         this.waitForReload = true;
         AmbientSounds.reloadAsync();
         this.shouldReload = false;
      }

      if (this.engine != null && !this.waitForReload) {
         Level level = mc.level;
         Player player = mc.player;
         if (level != null && player != null && mc.options.getSoundSourceVolume(SoundSource.AMBIENT) > 0.0F) {
            if (mc.isPaused()) {
               return;
            }

            if (this.environment == null) {
               this.environment = new AmbientEnvironment();
            }

            AmbientDimension newDimension = this.engine.getDimension(level);
            if (this.environment.dimension != newDimension) {
               this.engine.changeDimension(this.environment, newDimension);
               this.environment.dimension = newDimension;
            }

            if (this.timer % this.engine.environmentTickTime == 0) {
               this.environment.analyzeSlow(newDimension, this.engine, player, level, this.timer);
            }

            if (this.timer % this.engine.soundTickTime == 0) {
               this.environment.analyzeFast(newDimension, player, level, mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
               this.environment.dimension.manipulateEnviroment(this.environment);
               this.engine.tick(this.environment);
            }

            this.engine.fastTick(this.environment);
            this.timer++;
         } else if (!this.engine.activeRegions.isEmpty()) {
            this.engine.stopEngine();
         }
      }
   }
}
