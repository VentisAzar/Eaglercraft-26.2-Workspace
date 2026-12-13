package me.fzzyhmstrs.fzzy_config.networking

import io.netty.buffer.ByteBuf
import java.util.HashMap
import kotlin.jvm.functions.Function1
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type

public class ConfigPermissionsS2CCustomPayload(id: String, permissions: MutableMap<String, Boolean>) : CustomPacketPayload {
   public final val id: String
   public final val permissions: MutableMap<String, Boolean>

   init {
      this.id = id
      this.permissions = permissions
   }

   public open fun type(): Type<out CustomPacketPayload> {
      return type
   }

   @JvmStatic
   fun {
      val var10000: StreamCodec = StreamCodec.composite(PortingUtils.Codecs.INSTANCE.STRING, { p0: ConfigPermissionsS2CCustomPayload ->
         (`$tmp0` as Function1)(p0) as java.lang.String
      }, ByteBufCodecs.map({ it: Int ->
         HashMap() as java.util.Map
      }, PortingUtils.Codecs.INSTANCE.STRING, PortingUtils.Codecs.INSTANCE.BOOL), { p0: ConfigPermissionsS2CCustomPayload ->
         (`$tmp0` as Function1)(p0) as java.util.Map
      }, me/fzzyhmstrs/fzzy_config/networking/ConfigPermissionsS2CCustomPayload##Lambda_3_168())
      codec = var10000
   }

   public companion object {
      public final val type: Type<ConfigPermissionsS2CCustomPayload>
      public final val codec: StreamCodec<ByteBuf, ConfigPermissionsS2CCustomPayload>
   }
}
