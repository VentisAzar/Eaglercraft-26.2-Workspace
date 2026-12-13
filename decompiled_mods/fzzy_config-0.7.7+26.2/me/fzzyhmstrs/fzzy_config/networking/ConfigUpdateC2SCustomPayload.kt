package me.fzzyhmstrs.fzzy_config.networking

import java.util.ArrayList
import java.util.HashMap
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type

internal class ConfigUpdateC2SCustomPayload(updates: Map<String, String>, changeHistory: List<String>, playerPerm: Int) : CustomPacketPayload {
   public final val updates: Map<String, String>
   public final val changeHistory: List<String>
   public final val playerPerm: Int

   init {
      this.updates = updates
      this.changeHistory = changeHistory
      this.playerPerm = playerPerm
   }

   public constructor(buf: FriendlyByteBuf) : this(Companion.readMap(buf), Companion.readList(buf), buf.readByte())
   public fun write(buf: FriendlyByteBuf) {
      this.writeMap(buf)
      this.writeList(buf)
      buf.writeByte(this.playerPerm)
   }

   private fun writeMap(buf: FriendlyByteBuf) {
      buf.writeVarInt(this.updates.size())

      for (var3 in this.updates.entrySet()) {
         val serializedConfig: java.lang.String = var3.getValue() as java.lang.String
         buf.writeUtf(var3.getKey() as java.lang.String)
         buf.writeUtf(serializedConfig, Integer.MAX_VALUE)
      }
   }

   private fun writeList(buf: FriendlyByteBuf) {
      buf.writeVarInt(this.changeHistory.size())

      for (str in this.changeHistory) {
         buf.writeUtf(str, Integer.MAX_VALUE)
      }
   }

   public open fun type(): Type<out CustomPacketPayload> {
      return type
   }

   @JvmStatic
   fun {
      val var10000: StreamCodec = CustomPacketPayload.codec({ c: ConfigUpdateC2SCustomPayload, b: FriendlyByteBuf ->
         c.write(b)
      }, { b: FriendlyByteBuf ->
         ConfigUpdateC2SCustomPayload(b)
      })
      codec = var10000
   }

   public companion object {
      public final val type: Type<ConfigUpdateC2SCustomPayload>
      public final val codec: StreamCodec<FriendlyByteBuf, ConfigUpdateC2SCustomPayload>

      private fun readList(buf: FriendlyByteBuf): List<String> {
         val size: Int = buf.readVarInt()
         val list: java.util.List = ArrayList()
         var i: Int = 1
         if (1 <= size) {
            while (true) {
               val var10001: java.lang.String = buf.readUtf()
               list.add(var10001)
               if (i == size) {
                  break
               }

               i++
            }
         }

         return list
      }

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
