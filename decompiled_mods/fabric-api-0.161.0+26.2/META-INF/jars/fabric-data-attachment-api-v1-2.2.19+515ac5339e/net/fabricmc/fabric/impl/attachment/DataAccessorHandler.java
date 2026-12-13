package net.fabricmc.fabric.impl.attachment;

import java.util.IdentityHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.level.storage.ValueInput;

public class DataAccessorHandler {
   public static final ScopedValue<Void> APPLYING_DATA_CHANGE = ScopedValue.newInstance();

   public static void applyDataChanges(AttachmentTarget target, ValueInput data, Runnable applyData) {
      AttachmentTargetImpl targetImpl = (AttachmentTargetImpl)target;
      Map<AttachmentType<?>, ?> oldAttachments = targetImpl.fabric_getAttachments();
      ScopedValue.where(APPLYING_DATA_CHANGE, null).run(applyData);
      if (oldAttachments != targetImpl.fabric_getAttachments()) {
         throw new AssertionError("Attachment data changed during data change application.");
      }

      IdentityHashMap<AttachmentType<?>, Object> newAttachments = AttachmentSerializingImpl.deserializeAttachmentData(data);
      if (oldAttachments != null || newAttachments != null) {
         if (oldAttachments == null || newAttachments != null && !newAttachments.isEmpty()) {
            newAttachments.forEach((attachmentType, o) -> target.setAttached((AttachmentType<?>)attachmentType, o));
            if (oldAttachments != null) {
               oldAttachments.keySet()
                  .stream()
                  .filter(AttachmentType::isPersistent)
                  .filter(attachmentType -> !newAttachments.containsKey(attachmentType))
                  .toList()
                  .forEach(target::removeAttached);
            }
         } else {
            oldAttachments.keySet().stream().filter(AttachmentType::isPersistent).toList().forEach(target::removeAttached);
         }
      }
   }
}
