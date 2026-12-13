package com.noxcrew.noxesium.core.fabric;

import com.noxcrew.noxesium.NoxesiumCapabilities;
import com.noxcrew.noxesium.api.ClientNoxesiumEntrypoint;
import com.noxcrew.noxesium.api.feature.NoxesiumFeature;
import com.noxcrew.noxesium.api.network.PacketCollection;
import com.noxcrew.noxesium.api.nms.serialization.HandshakePacketSerializers;
import com.noxcrew.noxesium.api.registry.RegistryCollection;
import com.noxcrew.noxesium.core.fabric.feature.SyncGuiScale;
import com.noxcrew.noxesium.core.fabric.feature.ZoomModule;
import com.noxcrew.noxesium.core.fabric.feature.qib.QibBehaviorModule;
import com.noxcrew.noxesium.core.fabric.feature.sound.NoxesiumSoundModule;
import com.noxcrew.noxesium.core.fabric.network.CommonComponentChangeListeners;
import com.noxcrew.noxesium.core.fabric.network.CommonPacketHandling;
import com.noxcrew.noxesium.core.network.CommonPackets;
import com.noxcrew.noxesium.core.nms.registry.NmsGameComponentTypes;
import com.noxcrew.noxesium.core.nms.serialization.CommonBlockEntityComponentSerializers;
import com.noxcrew.noxesium.core.nms.serialization.CommonEntityComponentSerializers;
import com.noxcrew.noxesium.core.nms.serialization.CommonGameComponentSerializers;
import com.noxcrew.noxesium.core.nms.serialization.CommonItemComponentSerializers;
import com.noxcrew.noxesium.core.nms.serialization.CommonPacketSerializers;
import com.noxcrew.noxesium.core.registry.CommonBlockEntityComponentTypes;
import com.noxcrew.noxesium.core.registry.CommonEntityComponentTypes;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import com.noxcrew.noxesium.core.registry.CommonItemComponentTypes;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

public class CommonFabricNoxesiumEntrypoint implements ClientNoxesiumEntrypoint {
   private QibBehaviorModule qibBehaviorModule;
   private CommonPacketHandling commonPacketHandling;
   private CommonComponentChangeListeners commonComponentChangeListeners;

   public void preInitialize() {
      CommonBlockEntityComponentSerializers.register();
      CommonEntityComponentSerializers.register();
      CommonGameComponentSerializers.register();
      CommonItemComponentSerializers.register();
      HandshakePacketSerializers.register();
      CommonPacketSerializers.register();
   }

   public void initialize() {
      this.qibBehaviorModule = new QibBehaviorModule();
      this.commonPacketHandling = new CommonPacketHandling();
      this.commonComponentChangeListeners = new CommonComponentChangeListeners();
   }

   public String getId() {
      return "noxesium-common";
   }

   public Collection<Key> getCapabilities() {
      return List.of(NoxesiumCapabilities.FULL_V3_SUPPORT);
   }

   public String getVersion() {
      return FabricLoader.getInstance().getModContainer("noxesium").map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("unknown");
   }

   public Collection<NoxesiumFeature> getAllFeatures() {
      ArrayList<NoxesiumFeature> features = new ArrayList<>();
      features.add(new SyncGuiScale());
      features.add(new NoxesiumSoundModule());
      features.add(new ZoomModule());
      features.add(this.commonComponentChangeListeners);
      features.add(this.commonPacketHandling);
      features.add(this.qibBehaviorModule);
      return features;
   }

   public Collection<PacketCollection> getPacketCollections() {
      return List.of(CommonPackets.INSTANCE);
   }

   public Collection<RegistryCollection<?>> getRegistryCollections() {
      return List.of(
         CommonBlockEntityComponentTypes.INSTANCE,
         CommonEntityComponentTypes.INSTANCE,
         CommonGameComponentTypes.INSTANCE,
         CommonItemComponentTypes.INSTANCE,
         NmsGameComponentTypes.INSTANCE
      );
   }

   @Nullable
   public URL getEncryptionKey() {
      return CommonFabricNoxesiumEntrypoint.class.getClassLoader().getResource("common-encryption-key.aes");
   }
}
