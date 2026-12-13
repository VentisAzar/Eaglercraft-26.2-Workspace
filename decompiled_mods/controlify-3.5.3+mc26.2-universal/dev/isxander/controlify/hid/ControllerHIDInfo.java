package dev.isxander.controlify.hid;

import com.google.common.primitives.Ints;
import dev.isxander.controlify.controller.id.ControllerType;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;
import java.util.UUID;

public record ControllerHIDInfo(ControllerType type, Optional<HIDDevice> hidDevice) {
   public Optional<String> createControllerUID(int controllerIndex) {
      MessageDigest md;
      try {
         md = MessageDigest.getInstance("SHA-1");
      } catch (NoSuchAlgorithmException e) {
         throw new RuntimeException(e);
      }

      md.update(Ints.toByteArray(controllerIndex));
      this.hidDevice.ifPresent(hid -> {
         md.update(Ints.toByteArray(hid.vendorId()));
         md.update(Ints.toByteArray(hid.productId()));
      });
      String namespace = this.type().namespace().toString();
      if ("controlify".equals(this.type().namespace().getNamespace())) {
         namespace = this.type().namespace().getPath();
      }

      md.update(namespace.getBytes());
      return Optional.of(UUID.nameUUIDFromBytes(md.digest()).toString());
   }
}
