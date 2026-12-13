package dev.isxander.controlify.hid;

public record HIDDevice(HIDID hidid, String path) {
   public int vendorId() {
      return this.hidid().vendorId();
   }

   public int productId() {
      return this.hidid().productId();
   }
}
