package biomesoplenty.init;

import biomesoplenty.api.sound.BOPSounds;
import java.util.function.BiConsumer;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;

public class ModSounds {
   public static void registerSounds(BiConsumer<Identifier, SoundEvent> func) {
      BOPSounds.MUSIC_BIOME_ORIGIN_VALLEY = registerForHolder(func, "music.overworld.origin_valley");
      BOPSounds.MUSIC_BIOME_NOSTALGIC = registerForHolder(func, "music.overworld.nostalgic");
      BOPSounds.MUSIC_BIOME_CRYSTALLINE_CHASM = registerForHolder(func, "music.nether.crystalline_chasm");
      BOPSounds.MUSIC_BIOME_ERUPTING_INFERNO = registerForHolder(func, "music.nether.erupting_inferno");
      BOPSounds.MUSIC_BIOME_UNDERGROWTH = registerForHolder(func, "music.nether.undergrowth");
      BOPSounds.MUSIC_BIOME_VISCERAL_HEAP = registerForHolder(func, "music.nether.visceral_heap");
      BOPSounds.MUSIC_BIOME_WITHERED_ABYSS = registerForHolder(func, "music.nether.withered_abyss");
      BOPSounds.MUSIC_DISC_WANDERER = registerForHolder(func, "music_disc.wanderer");
      BOPSounds.BLOOD_AMBIENT = register(func, "block.blood.ambient");
      BOPSounds.FLESH_TENDON_DRIP = register(func, "block.flesh_tendon.drip");
      BOPSounds.PUS_BUBBLE_POP = register(func, "block.pus_bubble.pop");
      BOPSounds.SPIDER_EGG_BREAK = register(func, "block.spider_egg.break");
   }

   private static Reference<SoundEvent> registerForHolder(BiConsumer<Identifier, SoundEvent> func, String name) {
      Identifier location = Identifier.fromNamespaceAndPath("biomesoplenty", name);
      ResourceKey<SoundEvent> key = ResourceKey.create(Registries.SOUND_EVENT, location);
      SoundEvent event = SoundEvent.createVariableRangeEvent(location);
      func.accept(location, event);
      return (Reference<SoundEvent>)BuiltInRegistries.SOUND_EVENT.get(key).orElseThrow();
   }

   private static SoundEvent register(BiConsumer<Identifier, SoundEvent> func, String name) {
      Identifier location = Identifier.fromNamespaceAndPath("biomesoplenty", name);
      SoundEvent event = SoundEvent.createVariableRangeEvent(location);
      func.accept(location, event);
      return event;
   }
}
