package net.caffeinemc.mods.sodium.client.platform.windows.api.msgbox;

import java.lang.invoke.MethodHandles;
import org.lwjgl.system.APIUtil;
import org.lwjgl.system.CallbackI;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.NativeType;
import org.lwjgl.system.Callback.Descriptor;
import org.lwjgl.system.libffi.FFIType;
import org.lwjgl.system.libffi.LibFFI;

@FunctionalInterface
@NativeType("MSGBOXCALLBACK")
public interface MsgBoxCallbackI extends CallbackI {
   Descriptor CIF = new Descriptor(
      MethodHandles.lookup(), APIUtil.apiCreateCIF(LibFFI.FFI_DEFAULT_ABI, LibFFI.ffi_type_void, new FFIType[]{LibFFI.ffi_type_pointer})
   );

   default Descriptor getDescriptor() {
      return CIF;
   }

   default void callback(long ret, long args) {
      this.invoke(MemoryUtil.memGetAddress(MemoryUtil.memGetAddress(args)));
   }

   void invoke(@NativeType("LPHELPINFO *") long var1);
}
