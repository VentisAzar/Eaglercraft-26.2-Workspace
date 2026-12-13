package me.fzzyhmstrs.fzzy_config.networking

import java.util.HashMap
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type

internal class ConfigUpdateS2CCustomPayload(updates: Map<String, String>) : CustomPacketPayload {
   public final val updates: Map<String, String>

   init {
      this.updates = updates
   }

   public constructor(buf: FriendlyByteBuf) : this(Companion.readMap(buf))
   public fun write(buf: FriendlyByteBuf) {
      this.writeMap(buf)
   }

   private fun writeMap(buf: FriendlyByteBuf) {
      buf.writeVarInt(this.updates.size())

      for (var3 in this.updates.entrySet()) {
         val serializedConfig: java.lang.String = var3.getValue() as java.lang.String
         buf.writeUtf(var3.getKey() as java.lang.String)
         buf.writeUtf(serializedConfig, Integer.MAX_VALUE)
      }
   }

   public open fun type(): Type<out CustomPacketPayload> {
      return type
   }

   @JvmStatic
   fun {
      val var10000: StreamCodec = CustomPacketPayload.codec({ c: ConfigUpdateS2CCustomPayload, b: FriendlyByteBuf ->
         c.write(b)
      }, { b: FriendlyByteBuf ->
         ConfigUpdateS2CCustomPayload(b)
      })
      codec = var10000
   }

   public companion object {
      public final val type: Type<ConfigUpdateS2CCustomPayload>
      public final val codec: StreamCodec<FriendlyByteBuf, ConfigUpdateS2CCustomPayload>

      private fun readMap(buf: FriendlyByteBuf): Map<String, String> {
         val size: Int = buf.readVarInt()
         val map: java.util.Map = HashMap()
         var i: Int = 1
         if (1 <= size) {
            while (true) {
               map.put(buf.readUtf(), buf.readUtf())
               if (i == size) {
                  break
               }

               i++
            }
         }

         return map
      }
   }
}
