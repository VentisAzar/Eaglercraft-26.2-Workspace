package mezz.jei.common.platform;

import java.util.List;

public interface IPlatformModHelper {
   String getModNameForModId(String var1);

   List<byte[]> getModIconByteCandidates(String var1);

   boolean isInDev();
}
