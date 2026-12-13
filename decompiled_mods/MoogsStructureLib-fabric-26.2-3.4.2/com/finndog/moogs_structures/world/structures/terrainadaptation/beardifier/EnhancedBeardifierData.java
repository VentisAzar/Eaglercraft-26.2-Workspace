package com.finndog.moogs_structures.world.structures.terrainadaptation.beardifier;

import it.unimi.dsi.fastutil.objects.ObjectList;

public interface EnhancedBeardifierData {
   ObjectList<EnhancedBeardifierRigid> moogs_structures_getEnhancedPieces();

   void moogs_structures_setEnhancedPieces(ObjectList<EnhancedBeardifierRigid> var1);

   ObjectList<EnhancedJigsawJunction> moogs_structures_getEnhancedJunctions();

   void moogs_structures_setEnhancedJunctions(ObjectList<EnhancedJigsawJunction> var1);
}
