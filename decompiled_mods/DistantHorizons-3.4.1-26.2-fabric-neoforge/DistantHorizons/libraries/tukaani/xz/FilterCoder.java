package DistantHorizons.libraries.tukaani.xz;

interface FilterCoder {
   boolean changesSize();

   boolean nonLastOK();

   boolean lastOK();
}
