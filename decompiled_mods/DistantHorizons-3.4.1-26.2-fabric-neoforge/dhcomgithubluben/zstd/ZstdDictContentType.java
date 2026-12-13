package dhcomgithubluben.zstd;

public enum ZstdDictContentType {
   AUTO(0),
   RAW_CONTENT(1),
   FULL_DICT(2);

   private final int value;

   ZstdDictContentType(int nullxx) {
      this.value = nullxx;
   }

   int value() {
      return this.value;
   }
}
