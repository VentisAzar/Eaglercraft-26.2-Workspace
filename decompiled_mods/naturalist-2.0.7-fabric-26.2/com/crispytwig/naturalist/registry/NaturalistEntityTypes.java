package com.crispytwig.naturalist.registry;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.platform.registry.DeferredHolder;
import com.crispytwig.naturalist.platform.registry.DeferredRegister;
import com.crispytwig.naturalist.world.entity.animal.alligator.Alligator;
import com.crispytwig.naturalist.world.entity.animal.ant.Ant;
import com.crispytwig.naturalist.world.entity.animal.ant.CarriedFoodEntity;
import com.crispytwig.naturalist.world.entity.animal.bear.Bear;
import com.crispytwig.naturalist.world.entity.animal.bear.BlackBear;
import com.crispytwig.naturalist.world.entity.animal.bird.Bird;
import com.crispytwig.naturalist.world.entity.animal.boar.Boar;
import com.crispytwig.naturalist.world.entity.animal.butterfly.Butterfly;
import com.crispytwig.naturalist.world.entity.animal.butterfly.Caterpillar;
import com.crispytwig.naturalist.world.entity.animal.capybara.Capybara;
import com.crispytwig.naturalist.world.entity.animal.clam.Clam;
import com.crispytwig.naturalist.world.entity.animal.crab.Crab;
import com.crispytwig.naturalist.world.entity.animal.deer.Deer;
import com.crispytwig.naturalist.world.entity.animal.dragonfly.Dragonfly;
import com.crispytwig.naturalist.world.entity.animal.duck.Duck;
import com.crispytwig.naturalist.world.entity.animal.elephant.Elephant;
import com.crispytwig.naturalist.world.entity.animal.elephant.Mammoth;
import com.crispytwig.naturalist.world.entity.animal.equine.Zebra;
import com.crispytwig.naturalist.world.entity.animal.firefly.Firefly;
import com.crispytwig.naturalist.world.entity.animal.fish.Anglerfish;
import com.crispytwig.naturalist.world.entity.animal.fish.Bass;
import com.crispytwig.naturalist.world.entity.animal.fish.Blobfish;
import com.crispytwig.naturalist.world.entity.animal.fish.Catfish;
import com.crispytwig.naturalist.world.entity.animal.fish.Piranha;
import com.crispytwig.naturalist.world.entity.animal.fish.Ray;
import com.crispytwig.naturalist.world.entity.animal.giantisopod.GiantIsopod;
import com.crispytwig.naturalist.world.entity.animal.giraffe.Giraffe;
import com.crispytwig.naturalist.world.entity.animal.greatwhiteshark.GreatWhiteShark;
import com.crispytwig.naturalist.world.entity.animal.hedgehog.Hedgehog;
import com.crispytwig.naturalist.world.entity.animal.hippo.Hippo;
import com.crispytwig.naturalist.world.entity.animal.jellyfish.Jellyfish;
import com.crispytwig.naturalist.world.entity.animal.komododragon.KomodoDragon;
import com.crispytwig.naturalist.world.entity.animal.lion.Lion;
import com.crispytwig.naturalist.world.entity.animal.lizard.Lizard;
import com.crispytwig.naturalist.world.entity.animal.lizard.LizardTail;
import com.crispytwig.naturalist.world.entity.animal.mole.DirtTrail;
import com.crispytwig.naturalist.world.entity.animal.mole.Mole;
import com.crispytwig.naturalist.world.entity.animal.ostrich.Ostrich;
import com.crispytwig.naturalist.world.entity.animal.rat.Rat;
import com.crispytwig.naturalist.world.entity.animal.rhino.Rhino;
import com.crispytwig.naturalist.world.entity.animal.scorpion.DesertScorpion;
import com.crispytwig.naturalist.world.entity.animal.scorpion.JungleScorpion;
import com.crispytwig.naturalist.world.entity.animal.snail.Snail;
import com.crispytwig.naturalist.world.entity.animal.snake.Snake;
import com.crispytwig.naturalist.world.entity.animal.starfish.Starfish;
import com.crispytwig.naturalist.world.entity.animal.tiger.Tiger;
import com.crispytwig.naturalist.world.entity.animal.tortoise.Tortoise;
import com.crispytwig.naturalist.world.entity.animal.turkey.Turkey;
import com.crispytwig.naturalist.world.entity.animal.vulture.Vulture;
import com.crispytwig.naturalist.world.entity.animal.whale.Whale;
import com.crispytwig.naturalist.world.entity.projectile.throwableitemprojectile.ThrownDuckEgg;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;

public class NaturalistEntityTypes {
   public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, "naturalist");
   public static final DeferredHolder<EntityType<?>, EntityType<Alligator>> ALLIGATOR = register(
      "alligator", Builder.of(Alligator::new, MobCategory.CREATURE).sized(1.8F, 0.8F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Ant>> ANT = register(
      "ant", Builder.of(Ant::new, MobCategory.CREATURE).sized(0.6F, 0.5F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Anglerfish>> ANGLERFISH = register(
      "anglerfish", Builder.of(Anglerfish::new, MobCategory.WATER_AMBIENT).sized(0.9F, 0.8F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Ray>> RAY = register(
      "ray", Builder.of(Ray::new, MobCategory.WATER_AMBIENT).sized(1.0F, 0.4F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Blobfish>> BLOBFISH = register(
      "blobfish", Builder.of(Blobfish::new, MobCategory.WATER_AMBIENT).sized(0.8F, 0.4F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Piranha>> PIRANHA = register(
      "piranha", Builder.of(Piranha::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.6F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Bass>> BASS = register(
      "bass", Builder.of(Bass::new, MobCategory.WATER_AMBIENT).sized(0.3F, 0.4F).clientTrackingRange(4)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Bear>> BEAR = register(
      "bear", Builder.of(Bear::new, MobCategory.CREATURE).sized(1.4F, 1.7F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BlackBear>> BLACK_BEAR = register(
      "black_bear", Builder.of(BlackBear::new, MobCategory.CREATURE).sized(1.3F, 1.3F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Bird>> BIRD = register(
      "bird", Builder.of(Bird::new, MobCategory.CREATURE).sized(0.5F, 0.6F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Boar>> BOAR = register(
      "boar", Builder.of(Boar::new, MobCategory.CREATURE).sized(0.9F, 0.9F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Butterfly>> BUTTERFLY = register(
      "butterfly", Builder.of(Butterfly::new, MobCategory.AMBIENT).sized(0.7F, 0.6F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Capybara>> CAPYBARA = register(
      "capybara", Builder.of(Capybara::new, MobCategory.CREATURE).sized(0.9F, 0.9F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Caterpillar>> CATERPILLAR = register(
      "caterpillar", Builder.of(Caterpillar::new, MobCategory.CREATURE).sized(0.4F, 0.4F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Catfish>> CATFISH = register(
      "catfish", Builder.of(Catfish::new, MobCategory.WATER_AMBIENT).sized(0.7F, 0.4F).clientTrackingRange(4)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Clam>> CLAM = register(
      "clam", Builder.of(Clam::new, MobCategory.WATER_AMBIENT).sized(1.0F, 0.6F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Crab>> CRAB = register(
      "crab", Builder.of(Crab::new, MobCategory.CREATURE).sized(0.5F, 0.6F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Deer>> DEER = register(
      "deer", Builder.of(Deer::new, MobCategory.CREATURE).sized(1.3F, 1.6F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Dragonfly>> DRAGONFLY = register(
      "dragonfly", Builder.of(Dragonfly::new, MobCategory.AMBIENT).sized(0.9F, 0.7F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Duck>> DUCK = register(
      "duck", Builder.of(Duck::new, MobCategory.CREATURE).sized(0.6F, 1.0F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ThrownDuckEgg>> DUCK_EGG = register(
      "duck_egg", Builder.of(ThrownDuckEgg::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(16)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DirtTrail>> DIRT_TRAIL = register(
      "dirt_trail", Builder.of(DirtTrail::new, MobCategory.MISC).sized(0.7F, 0.3F).fireImmune().clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CarriedFoodEntity>> CARRIED_FOOD = register(
      "carried_food", Builder.of(CarriedFoodEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Elephant>> ELEPHANT = register(
      "elephant", Builder.of(Elephant::new, MobCategory.CREATURE).sized(2.5F, 3.5F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Firefly>> FIREFLY = register(
      "firefly", Builder.of(Firefly::new, MobCategory.AMBIENT).sized(0.7F, 0.6F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GiantIsopod>> GIANT_ISOPOD = register(
      "giant_isopod", Builder.of(GiantIsopod::new, MobCategory.WATER_AMBIENT).sized(0.6F, 0.4F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Giraffe>> GIRAFFE = register(
      "giraffe", Builder.of(Giraffe::new, MobCategory.CREATURE).sized(1.9F, 5.4F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GreatWhiteShark>> GREAT_WHITE_SHARK = register(
      "great_white_shark", Builder.of(GreatWhiteShark::new, MobCategory.WATER_CREATURE).sized(1.4F, 1.6F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Hedgehog>> HEDGEHOG = register(
      "hedgehog", Builder.of(Hedgehog::new, MobCategory.CREATURE).sized(0.6F, 0.5F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Hippo>> HIPPO = register(
      "hippo", Builder.of(Hippo::new, MobCategory.CREATURE).sized(1.8F, 1.8F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Jellyfish>> JELLYFISH = register(
      "jellyfish", Builder.of(Jellyfish::new, MobCategory.WATER_AMBIENT).sized(1.0F, 1.0F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<KomodoDragon>> KOMODO_DRAGON = register(
      "komodo_dragon", Builder.of(KomodoDragon::new, MobCategory.CREATURE).sized(1.3F, 0.7F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Lion>> LION = register(
      "lion", Builder.of(Lion::new, MobCategory.CREATURE).sized(1.5F, 1.8F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Lizard>> LIZARD = register(
      "lizard", Builder.of(Lizard::new, MobCategory.CREATURE).sized(0.8F, 0.5F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LizardTail>> LIZARD_TAIL = register(
      "lizard_tail", Builder.of(LizardTail::new, MobCategory.CREATURE).sized(0.7F, 0.5F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Mammoth>> MAMMOTH = register(
      "mammoth", Builder.of(Mammoth::new, MobCategory.CREATURE).sized(2.5F, 4.0F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Mole>> MOLE = register(
      "mole", Builder.of(Mole::new, MobCategory.CREATURE).sized(0.7F, 0.65F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Ostrich>> OSTRICH = register(
      "ostrich", Builder.of(Ostrich::new, MobCategory.CREATURE).sized(1.2F, 2.5F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DesertScorpion>> DESERT_SCORPION = register(
      "desert_scorpion", Builder.of(DesertScorpion::new, MobCategory.CREATURE).sized(0.7F, 0.3F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<JungleScorpion>> JUNGLE_SCORPION = register(
      "jungle_scorpion", Builder.of(JungleScorpion::new, MobCategory.CREATURE).sized(1.2F, 1.0F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Rat>> RAT = register(
      "rat", Builder.of(Rat::new, MobCategory.CREATURE).sized(0.9F, 0.6F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Rhino>> RHINO = register(
      "rhino", Builder.of(Rhino::new, MobCategory.CREATURE).sized(2.5F, 3.0F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Snail>> SNAIL = register(
      "snail", Builder.of(Snail::new, MobCategory.CREATURE).sized(0.7F, 0.7F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Snake>> SNAKE = register(
      "snake", Builder.of(Snake::new, MobCategory.CREATURE).sized(0.6F, 0.7F).clientTrackingRange(8)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Starfish>> STARFISH = register(
      "starfish", Builder.of(Starfish::new, MobCategory.WATER_AMBIENT).sized(0.6F, 0.3F).clientTrackingRange(4)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Tiger>> TIGER = register(
      "tiger", Builder.of(Tiger::new, MobCategory.CREATURE).sized(1.5F, 1.8F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Tortoise>> TORTOISE = register(
      "tortoise", Builder.of(Tortoise::new, MobCategory.CREATURE).sized(1.2F, 0.875F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Turkey>> TURKEY = register(
      "turkey", Builder.of(Turkey::new, MobCategory.CREATURE).sized(0.6F, 0.8F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Vulture>> VULTURE = register(
      "vulture", Builder.of(Vulture::new, MobCategory.CREATURE).sized(0.9F, 0.5F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Zebra>> ZEBRA = register(
      "zebra", Builder.of(Zebra::new, MobCategory.CREATURE).sized(1.3964844F, 1.5F).clientTrackingRange(10)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Whale>> WHALE = register(
      "whale", Builder.of(Whale::new, MobCategory.WATER_CREATURE).sized(3.0F, 2.5F).clientTrackingRange(10)
   );

   private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String id, Builder<T> builder) {
      ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Naturalist.location(id));
      return ENTITY_TYPES.register(id, () -> builder.build(key));
   }
}
