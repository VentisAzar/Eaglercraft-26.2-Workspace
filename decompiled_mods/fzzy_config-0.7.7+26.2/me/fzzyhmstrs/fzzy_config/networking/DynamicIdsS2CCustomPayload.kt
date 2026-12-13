package me.fzzyhmstrs.fzzy_config.networking

import java.util.ArrayList
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type
import net.minecraft.resources.Identifier

internal class DynamicIdsS2CCustomPayload(key: Identifier, ids: List<Identifier>) : CustomPacketPayload {
   public final val key: Identifier
   public final val ids: List<Identifier>

   init {
      this.key = key
      this.ids = ids
   }

   public constructor(buf: FriendlyByteBuf)  {
      val var10001: Identifier = buf.readIdentifier()
      this(var10001, Companion.readList(buf))
   }

   public fun write(buf: FriendlyByteBuf) {
      buf.writeIdentifier(this.key)
      buf.writeVarInt(this.ids.size())

      for (id in this.ids) {
         buf.writeIdentifier(id)
      }
   }

   public open fun type(): Type<out CustomPacketPayload> {
      return type
   }

   @JvmStatic
   fun {
      val var10000: StreamCodec = CustomPacketPayload.codec({ c: DynamicIdsS2CCustomPayload, b: FriendlyByteBuf ->
         c.write(b)
      }, { b: FriendlyByteBuf ->
         DynamicIdsS2CCustomPayload(b)
      })
      codec = var10000
   }

   public companion object {
      public final val type: Type<DynamicIdsS2CCustomPayload>
      public final val codec: StreamCodec<FriendlyByteBuf, DynamicIdsS2CCustomPayload>

      private fun readList(buf: FriendlyByteBuf): List<Identifier> {
         val size: Int = buf.readVarInt()
         val list: java.util.List = ArrayList()
         var i: Int = 1
         if (1 <= size) {
            while (true) {
               val var10001: Identifier = buf.readIdentifier()
               list.add(var10001)
               if (i == size) {
                  break
               }

               i++
            }
         }

         return list
      }
   }
}
