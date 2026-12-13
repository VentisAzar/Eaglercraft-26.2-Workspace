package com.ishland.c2me.rewrites.chunk_serializer;

import com.ibm.asyncutil.util.Either;
import com.ishland.c2me.base.common.registry.SerializerAccess;
import com.ishland.c2me.rewrites.chunk_serializer.common.ChunkDataSerializer;
import com.ishland.c2me.rewrites.chunk_serializer.common.NbtWriter;
import com.ishland.c2me.rewrites.chunk_serializer.common.utils.ValidationUtils;
import net.fabricmc.api.ModInitializer;

public class TheMod implements ModInitializer {
   public void onInitialize() {
      if (ModuleEntryPoint.enabled) {
         SerializerAccess.registerSerializer(serializable -> {
            NbtWriter nbtWriter = new NbtWriter();
            nbtWriter.start((byte)10);
            ChunkDataSerializer.write(serializable, nbtWriter);
            nbtWriter.finishCompound();
            byte[] data = nbtWriter.toByteArray();
            nbtWriter.release();
            ValidationUtils.validateNbt(data);
            return Either.right(data);
         });
      }
   }
}
