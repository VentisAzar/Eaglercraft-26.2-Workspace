package team.creative.ambientsounds.sound;

import it.unimi.dsi.fastutil.doubles.Double2DoubleRBTreeMap;
import it.unimi.dsi.fastutil.doubles.Double2DoubleSortedMap;
import it.unimi.dsi.fastutil.doubles.DoubleComparators;
import it.unimi.dsi.fastutil.doubles.Double2DoubleMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
import team.creative.ambientsounds.environment.AmbientEnvironment;

public class AmbientSoundEngine {
   private static final Minecraft mc = Minecraft.getInstance();
   private List<AmbientSound.SoundStream> sounds = new ArrayList<>();

   public int playingCount() {
      synchronized (this.sounds) {
         return this.sounds.size();
      }
   }

   public SoundManager getManager() {
      return mc.getSoundManager();
   }

   public void tick(AmbientEnvironment env) {
      synchronized (this.sounds) {
         try {
            Double2DoubleSortedMap mutes = new Double2DoubleRBTreeMap(DoubleComparators.OPPOSITE_COMPARATOR);

            for (AmbientSound.SoundStream sound : this.sounds) {
               double soundMute = sound.mute();
               if (soundMute > 0.0) {
                  mutes.mergeDouble(sound.mutePriority(), soundMute, (x, y) -> Math.max(x, y));
               }
            }

            Iterator<AmbientSound.SoundStream> iterator = this.sounds.iterator();

            while (true) {
               AmbientSound.SoundStream sound;
               boolean playing;
               while (true) {
                  if (!iterator.hasNext()) {
                     return;
                  }

                  sound = iterator.next();
                  if (!this.getManager().isActive(sound)) {
                     if (!sound.hasPlayedOnce()) {
                        continue;
                     }

                     playing = false;
                     break;
                  }

                  playing = true;
                  break;
               }

               if (sound.hasPlayedOnce() && !playing) {
                  sound.onFinished();
                  this.getManager().stop(sound);
                  iterator.remove();
               } else {
                  if (!sound.hasPlayedOnce() && playing) {
                     sound.setPlayedOnce();
                  }

                  if (mutes.isEmpty()) {
                     sound.effectiveVolume = (float)sound.combinedVolume();
                  } else {
                     double mute = 0.0;
                     ObjectBidirectionalIterator var9 = mutes.double2DoubleEntrySet().iterator();

                     while (true) {
                        if (var9.hasNext()) {
                           Entry muteEntry = (Entry)var9.next();
                           if (sound.mutePriority() < muteEntry.getDoubleKey() || sound.mute() == 0.0) {
                              mute = Math.max(muteEntry.getDoubleValue(), mute);
                              continue;
                           }
                        }

                        sound.effectiveVolume = (float)(sound.combinedVolume() * (1.0 - mute));
                        break;
                     }
                  }
               }
            }
         } catch (ConcurrentModificationException e) {
            e.printStackTrace();
         }
      }
   }

   public void stop(AmbientSound.SoundStream sound) {
      this.getManager().stop(sound);
      synchronized (this.sounds) {
         this.sounds.remove(sound);
      }
   }

   public void play(AmbientSound.SoundStream stream) {
      this.getManager().play(stream);
      stream.onStart();
      synchronized (this.sounds) {
         this.sounds.add(stream);
      }
   }

   public void stopAll() {
      synchronized (this.sounds) {
         for (AmbientSound.SoundStream sound : this.sounds) {
            this.stop(sound);
            sound.onFinished();
         }
      }
   }
}
