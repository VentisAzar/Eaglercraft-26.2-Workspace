package net.fabricmc.fabric.impl.attachment;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter.PathElement;
import net.minecraft.util.ProblemReporter.ScopedCollector;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AttachmentSavedData extends SavedData {
   private static final Logger LOGGER = LoggerFactory.getLogger(AttachmentSavedData.class);
   public static final Identifier ID = Identifier.fromNamespaceAndPath("fabric", "attachments");
   private final AttachmentTargetImpl target;
   private final boolean wasSerialized;

   public AttachmentSavedData(AttachmentTarget target) {
      this.target = (AttachmentTargetImpl)target;
      this.wasSerialized = this.target.fabric_hasPersistentAttachments();
   }

   public static Codec<AttachmentSavedData> codec(MinecraftServer server) {
      return codec((AttachmentTargetImpl)server.globalAttachments(), () -> "AttachmentSavedData @ global server attachments");
   }

   public static Codec<AttachmentSavedData> codec(ServerLevel level) {
      return codec((AttachmentTargetImpl)level, () -> "AttachmentSavedData @ " + level.dimension().identifier());
   }

   private static Codec<AttachmentSavedData> codec(final AttachmentTargetImpl target, final PathElement reporterContext) {
      return Codec.of(new Encoder<AttachmentSavedData>() {
         public <T> DataResult<T> encode(AttachmentSavedData input, DynamicOps<T> ops, T prefix) {
            ScopedCollector reporter = new ScopedCollector(reporterContext, AttachmentSavedData.LOGGER);

            DataResult var6;
            try {
               TagValueOutput output = TagValueOutput.createWithoutContext(reporter);
               target.fabric_writeAttachmentsToNbt(output);
               var6 = DataResult.success(NbtOps.INSTANCE.convertTo(ops, output.buildResult()));
            } catch (Throwable var8) {
               try {
                  reporter.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }

               throw var8;
            }

            reporter.close();
            return var6;
         }
      }, new Decoder<AttachmentSavedData>() {
         public <T> DataResult<Pair<AttachmentSavedData, T>> decode(DynamicOps<T> ops, T input) {
            ScopedCollector reporter = new ScopedCollector(reporterContext, AttachmentSavedData.LOGGER);

            DataResult var5;
            try {
               ValueInput valueInput = TagValueInput.create(reporter, target.fabric_getRegistryAccess(), (CompoundTag)ops.convertTo(NbtOps.INSTANCE, input));
               target.fabric_readAttachmentsFromNbt(valueInput);
               var5 = DataResult.success(Pair.of(new AttachmentSavedData(target), ops.empty()));
            } catch (Throwable var7) {
               try {
                  reporter.close();
               } catch (Throwable var6) {
                  var7.addSuppressed(var6);
               }

               throw var7;
            }

            reporter.close();
            return var5;
         }
      });
   }

   public boolean isDirty() {
      return this.wasSerialized || this.target.fabric_hasPersistentAttachments();
   }
}
