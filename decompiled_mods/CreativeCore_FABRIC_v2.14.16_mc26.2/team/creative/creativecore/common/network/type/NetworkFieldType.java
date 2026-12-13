package team.creative.creativecore.common.network.type;

import java.lang.reflect.Type;
import net.minecraft.network.protocol.PacketFlow;
import org.jetbrains.annotations.Nullable;
import team.creative.creativecore.common.network.CreativeByteBuf;

public abstract class NetworkFieldType<T> {
   public abstract void write(T var1, Class var2, @Nullable Type var3, CreativeByteBuf var4, PacketFlow var5);

   public abstract T read(Class var1, @Nullable Type var2, CreativeByteBuf var3, PacketFlow var4);
}
