package net.caffeinemc.mods.sodium.client.render.chunk.occlusion;

import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.storage.SectionStorage;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import net.caffeinemc.mods.sodium.client.util.collections.DoubleBufferedQueue;
import net.caffeinemc.mods.sodium.client.util.collections.ReadQueue;
import net.caffeinemc.mods.sodium.client.util.collections.WriteQueue;
import net.caffeinemc.mods.sodium.client.util.task.CancellationToken;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class OcclusionCuller {
   private final SectionStorage sections;
   private final Level level;
   private final DoubleBufferedQueue<RenderSection> queue = new DoubleBufferedQueue<>();
   private int outOfWorldRadius;
   private int outOfWorldHeight;
   private int outOfWorldDirection;
   private volatile int tokenSource = 0;
   private int token;
   private OcclusionCuller.GraphOcclusionVisitor visitorWide;
   private OcclusionCuller.GraphOcclusionVisitor visitorRegular;
   private OcclusionCuller.VisibilityTestingVisitor visitorLocal;
   private Viewport viewport;
   private SectionPos origin;
   private SectionPos inBoundsOrigin;
   private float searchDistanceRegular;
   private float searchDistanceLocal;
   private boolean useOcclusionCulling;
   private static final long UP_DOWN_OCCLUDED = 1L << VisibilityEncoding.bit(0, 1) | 1L << VisibilityEncoding.bit(1, 0);
   private static final long NORTH_SOUTH_OCCLUDED = 1L << VisibilityEncoding.bit(2, 3) | 1L << VisibilityEncoding.bit(3, 2);
   private static final long WEST_EAST_OCCLUDED = 1L << VisibilityEncoding.bit(4, 5) | 1L << VisibilityEncoding.bit(5, 4);

   private static boolean isWithinFrustum(Viewport viewport, RenderSection section) {
      return viewport.isBoxVisible(section.getCenterX(), section.getCenterY(), section.getCenterZ());
   }

   private static long getAngleVisibilityMaskLocal(Viewport viewport, RenderSection section) {
      CameraTransform transform = viewport.getTransform();
      double dx = Math.abs(transform.x - section.getCenterX());
      double dy = Math.abs(transform.y - section.getCenterY());
      double dz = Math.abs(transform.z - section.getCenterZ());
      long angleOcclusionMask = 0L;
      if (dx > dy || dz > dy) {
         angleOcclusionMask |= UP_DOWN_OCCLUDED;
      }

      if (dx > dz || dy > dz) {
         angleOcclusionMask |= NORTH_SOUTH_OCCLUDED;
      }

      if (dy > dx || dz > dx) {
         angleOcclusionMask |= WEST_EAST_OCCLUDED;
      }

      return ~angleOcclusionMask;
   }

   private static long getAngleVisibilityMaskWide(Viewport viewport, RenderSection section, int width) {
      SectionPos origin = viewport.getChunkCoord();
      int dx = Math.abs(origin.minBlockX() + 8 - section.getCenterX());
      int dy = Math.abs(origin.minBlockY() + 8 - section.getCenterY());
      int dz = Math.abs(origin.minBlockZ() + 8 - section.getCenterZ());
      int margin = 32 * width - 16;
      long angleOcclusionMask = 0L;
      if (dx > dy + margin || dz > dy + margin) {
         angleOcclusionMask |= UP_DOWN_OCCLUDED;
      }

      if (dx > dz + margin || dy > dz + margin) {
         angleOcclusionMask |= NORTH_SOUTH_OCCLUDED;
      }

      if (dy > dx + margin || dz > dx + margin) {
         angleOcclusionMask |= WEST_EAST_OCCLUDED;
      }

      return ~angleOcclusionMask;
   }

   private static int getDirectionSetsLocal(Viewport viewport, RenderSection section) {
      CameraTransform transform = viewport.getTransform();
      int directionSetsX = 0;
      if (transform.x >= section.getOriginX()) {
         directionSetsX = 15;
      }

      if (transform.x <= section.getOriginX() + 16) {
         directionSetsX |= 240;
      }

      int directionSetsZ = 0;
      if (transform.z >= section.getOriginZ()) {
         directionSetsZ = 51;
      }

      if (transform.z <= section.getOriginZ() + 16) {
         directionSetsZ |= 204;
      }

      int directionSetsY = 0;
      if (transform.y >= section.getOriginY()) {
         directionSetsY = 85;
      }

      if (transform.y <= section.getOriginY() + 16) {
         directionSetsY |= 170;
      }

      return directionSetsX & directionSetsY & directionSetsZ;
   }

   private static int getDirectionSetsWide(Viewport viewport, RenderSection section, int width) {
      SectionPos origin = viewport.getChunkCoord();
      int minX = origin.minBlockX();
      int minY = origin.minBlockY();
      int minZ = origin.minBlockZ();
      int posMargin = 16 * width;
      int negMargin = 16 * (width - 1);
      int directionSetsX = 0;
      if (minX + posMargin >= section.getOriginX()) {
         directionSetsX = 15;
      }

      if (minX - negMargin <= section.getOriginX() + 16) {
         directionSetsX |= 240;
      }

      int directionSetsZ = 0;
      if (minZ + posMargin >= section.getOriginZ()) {
         directionSetsZ = 51;
      }

      if (minZ - negMargin <= section.getOriginZ() + 16) {
         directionSetsZ |= 204;
      }

      int directionSetsY = 0;
      if (minY + posMargin >= section.getOriginY()) {
         directionSetsY = 85;
      }

      if (minY - negMargin <= section.getOriginY() + 16) {
         directionSetsY |= 170;
      }

      return directionSetsX & directionSetsY & directionSetsZ;
   }

   private static int getOutwardDirectionsRegular(SectionPos origin, RenderSection section) {
      int planes = 0;
      planes |= section.getChunkX() <= origin.getX() ? 16 : 0;
      planes |= section.getChunkX() >= origin.getX() ? 32 : 0;
      planes |= section.getChunkY() <= origin.getY() ? 1 : 0;
      planes |= section.getChunkY() >= origin.getY() ? 2 : 0;
      planes |= section.getChunkZ() <= origin.getZ() ? 4 : 0;
      return planes | (section.getChunkZ() >= origin.getZ() ? 8 : 0);
   }

   private static int getOutwardDirectionsWide(SectionPos origin, RenderSection section) {
      int planes = 0;
      planes |= section.getChunkX() <= origin.getX() + 1 ? 16 : 0;
      planes |= section.getChunkX() >= origin.getX() - 1 ? 32 : 0;
      planes |= section.getChunkY() <= origin.getY() + 1 ? 1 : 0;
      planes |= section.getChunkY() >= origin.getY() - 1 ? 2 : 0;
      planes |= section.getChunkZ() <= origin.getZ() + 1 ? 4 : 0;
      return planes | (section.getChunkZ() >= origin.getZ() - 1 ? 8 : 0);
   }

   public OcclusionCuller(SectionStorage sections, Level level) {
      this.sections = sections;
      this.level = level;
   }

   public void findVisible(
      OcclusionCuller.GraphOcclusionVisitor visitorWide,
      OcclusionCuller.GraphOcclusionVisitor visitorRegular,
      OcclusionCuller.VisibilityTestingVisitor visitorLocal,
      Viewport viewport,
      float searchDistanceRegular,
      float searchDistanceLocal,
      boolean useOcclusionCulling,
      CancellationToken cancellationToken
   ) {
      this.visitorWide = visitorWide;
      this.visitorRegular = visitorRegular;
      this.visitorLocal = visitorLocal;
      this.viewport = viewport;
      this.searchDistanceRegular = searchDistanceRegular;
      this.searchDistanceLocal = searchDistanceLocal;
      this.useOcclusionCulling = useOcclusionCulling;
      this.queue.reset();
      this.token = this.tokenSource++;
      this.origin = viewport.getChunkCoord();
      this.inBoundsOrigin = this.origin;
      WriteQueue<RenderSection> initWriteQueue = this.queue.write();
      this.init(initWriteQueue);
      if (this.outOfWorldRadius == 0) {
         while (initWriteQueue.isEmpty() && this.initOutsideWorldHeight(initWriteQueue)) {
            this.outOfWorldRadius++;
         }
      }

      if (this.sections.getCurrent(this.origin) == null) {
         this.inBoundsOrigin = null;
      }

      for (; this.queue.flip() && !cancellationToken.isCancelled(); this.processQueue(this.queue.read(), this.queue.write())) {
         if (this.outOfWorldRadius > 0) {
            this.initOutsideWorldHeight(this.queue.write());
            this.outOfWorldRadius++;
         }
      }

      this.addNearbySections(viewport);
      this.visitorWide = null;
      this.visitorRegular = null;
      this.visitorLocal = null;
      this.viewport = null;
   }

   private void processQueue(ReadQueue<RenderSection> readQueue, WriteQueue<RenderSection> writeQueue) {
      SectionPos origin = this.viewport.getChunkCoord();

      RenderSection section;
      while ((section = readQueue.dequeue()) != null) {
         int incomingDirectionsWide = section.getIncomingDirectionsWide();
         int incomingDirectionsRegular = section.getIncomingDirectionsRegular();
         int incomingDirectionsLocal = section.getIncomingDirectionsLocal();
         boolean wasInFrustum = false;
         if (incomingDirectionsRegular != 0) {
            if (incomingDirectionsLocal != 0) {
               wasInFrustum = this.visitorLocal.visitTestVisible(section);
            }

            this.visitorRegular.visit(section, wasInFrustum);
         }

         this.visitorWide.visit(section, wasInFrustum);
         int outgoingWide;
         int outgoingRegular;
         int outgoingLocal;
         if (this.useOcclusionCulling) {
            long[] visibilityDataSet = section.getVisibilityData();
            if (visibilityDataSet == null) {
               continue;
            }

            long visibilityDataWide = this.joinVisibilityData(visibilityDataSet, section, this.viewport, 2);
            long visibilityDataRegular = this.joinVisibilityData(visibilityDataSet, section, this.viewport, 1);
            long visibilityDataLocal = this.joinVisibilityData(visibilityDataSet, section, this.viewport, 0);
            visibilityDataWide &= getAngleVisibilityMaskWide(this.viewport, section, 2);
            visibilityDataRegular &= getAngleVisibilityMaskWide(this.viewport, section, 1);
            visibilityDataLocal &= getAngleVisibilityMaskLocal(this.viewport, section);
            outgoingWide = VisibilityEncoding.getConnections(visibilityDataWide, incomingDirectionsWide);
            outgoingRegular = VisibilityEncoding.getConnections(visibilityDataRegular, incomingDirectionsRegular);
            outgoingLocal = VisibilityEncoding.getConnections(visibilityDataLocal, incomingDirectionsLocal);
         } else {
            outgoingWide = 63;
            outgoingRegular = 63;
            outgoingLocal = 63;
         }

         outgoingWide &= getOutwardDirectionsWide(origin, section);
         outgoingRegular &= getOutwardDirectionsRegular(origin, section);
         outgoingLocal &= getOutwardDirectionsRegular(origin, section);
         this.visitNeighbors(writeQueue, section, outgoingWide, outgoingRegular, outgoingLocal, this.inBoundsOrigin);
      }
   }

   private long joinVisibilityData(long[] visibilityDataSet, RenderSection section, Viewport viewport, int width) {
      if (visibilityDataSet.length == 1) {
         return visibilityDataSet[0];
      }

      int directionSets;
      if (width == 0) {
         directionSets = getDirectionSetsLocal(viewport, section);
      } else {
         directionSets = getDirectionSetsWide(viewport, section, width);
      }

      long visibilityData = 0L;
      if ((directionSets & 129) != 0) {
         visibilityData |= visibilityDataSet[0];
      }

      if ((directionSets & 66) != 0) {
         visibilityData |= visibilityDataSet[1];
      }

      if ((directionSets & 36) != 0) {
         visibilityData |= visibilityDataSet[2];
      }

      if ((directionSets & 24) != 0) {
         visibilityData |= visibilityDataSet[3];
      }

      return visibilityData;
   }

   private void visitNeighbors(
      WriteQueue<RenderSection> queue, RenderSection section, int outgoingWide, int outgoingRegular, int outgoingLocal, SectionPos origin
   ) {
      int adjacentMask = section.getAdjacentMask();
      outgoingWide &= adjacentMask;
      if (outgoingWide != 0) {
         outgoingRegular &= adjacentMask;
         outgoingLocal &= adjacentMask;
         RenderSection originSection = origin == null ? null : section;
         this.tryVisitNode(queue, originSection, outgoingWide, outgoingRegular, outgoingLocal, section.adjacentDown, 0);
         this.tryVisitNode(queue, originSection, outgoingWide, outgoingRegular, outgoingLocal, section.adjacentUp, 1);
         this.tryVisitNode(queue, originSection, outgoingWide, outgoingRegular, outgoingLocal, section.adjacentNorth, 2);
         this.tryVisitNode(queue, originSection, outgoingWide, outgoingRegular, outgoingLocal, section.adjacentSouth, 3);
         this.tryVisitNode(queue, originSection, outgoingWide, outgoingRegular, outgoingLocal, section.adjacentWest, 4);
         this.tryVisitNode(queue, originSection, outgoingWide, outgoingRegular, outgoingLocal, section.adjacentEast, 5);
      }
   }

   private void tryVisitNode(
      WriteQueue<RenderSection> queue,
      RenderSection originSection,
      int outgoingWide,
      int outgoingRegular,
      int outgoingLocal,
      RenderSection section,
      int outgoingDirection
   ) {
      if (section != null) {
         boolean hasWidePath = GraphDirectionSet.contains(outgoingWide, outgoingDirection);
         boolean hasRegularPath = GraphDirectionSet.contains(outgoingRegular, outgoingDirection);
         boolean hasLocalPath = GraphDirectionSet.contains(outgoingLocal, outgoingDirection);
         if (originSection != null && hasRegularPath && !section.intersectSlopes(this.inBoundsOrigin, originSection, this.token)) {
            hasRegularPath = false;
            hasLocalPath = false;
         }

         if (hasWidePath || hasRegularPath || hasLocalPath) {
            this.visitNode(queue, section, outgoingDirection, hasLocalPath, hasRegularPath, hasWidePath);
         }
      }
   }

   private void visitNode(
      WriteQueue<RenderSection> queue, RenderSection section, int outgoingDirection, boolean hasLocalPath, boolean hasRegularPath, boolean hasWidePath
   ) {
      if (section.getSearchToken() != this.token) {
         section.resetOnFirstVisit(this.token);
         CameraTransform camera = this.viewport.getTransform();
         int ox = section.getOriginX() - camera.intX;
         int oy = section.getOriginY() - camera.intY;
         int oz = section.getOriginZ() - camera.intZ;
         float dx = nearestToZero(ox - 1, ox + 17) - camera.fracX;
         float dy = nearestToZero(oy - 1, oy + 17) - camera.fracY;
         float dz = nearestToZero(oz - 1, oz + 17) - camera.fracZ;
         float xzThreshold = dx * dx + dz * dz;
         float yThreshold = Math.abs(dy);
         if (testDistance(xzThreshold, yThreshold, this.searchDistanceRegular)) {
            queue.enqueue(section);
            if (!testDistance(xzThreshold, yThreshold, this.searchDistanceLocal) || !isWithinFrustum(this.viewport, section)) {
               section.blockLocalIncoming();
               hasLocalPath = false;
            }
         }
      }

      int incomingSet = GraphDirectionSet.of(GraphDirection.opposite(outgoingDirection));
      if (hasWidePath) {
         section.addIncomingDirectionsWide(incomingSet);
         if (hasRegularPath) {
            section.addIncomingDirectionsRegular(incomingSet);
            if (hasLocalPath) {
               section.addIncomingDirectionsLocal(incomingSet);
            }
         }
      }
   }

   private static boolean testDistance(float xzThreshold, float yThreshold, float maxDistance) {
      return xzThreshold < maxDistance * maxDistance && yThreshold < maxDistance;
   }

   private static int nearestToZero(int min, int max) {
      int clamped = 0;
      if (min > 0) {
         clamped = min;
      }

      if (max < 0) {
         clamped = max;
      }

      return clamped;
   }

   public static boolean isWithinNearbySectionFrustum(Viewport viewport, RenderSection section) {
      return viewport.isBoxVisibleLooser(section.getCenterX(), section.getCenterY(), section.getCenterZ());
   }

   private void visitAll(RenderSection section) {
      this.visitorWide.visit(section, true);
      this.visitorRegular.visit(section, true);
      this.visitorLocal.visit(section, true);
   }

   private void addNearbySections(Viewport viewport) {
      SectionPos origin = viewport.getChunkCoord();
      int originX = origin.getX();
      int originY = origin.getY();
      int originZ = origin.getZ();

      for (int dx = -1; dx <= 1; dx++) {
         for (int dy = -1; dy <= 1; dy++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (dx != 0 || dy != 0 || dz != 0) {
                  RenderSection section = this.sections.getCurrent(originX + dx, originY + dy, originZ + dz);
                  if (section != null && section.getSearchToken() != this.token && isWithinNearbySectionFrustum(viewport, section)) {
                     section.resetOnFirstVisit(this.token);
                     this.visitAll(section);
                  }
               }
            }
         }
      }
   }

   private void init(WriteQueue<RenderSection> queue) {
      if (this.origin.getY() < this.level.getMinSectionY()) {
         this.outOfWorldRadius = 0;
         this.outOfWorldHeight = this.level.getMinSectionY();
         this.outOfWorldDirection = 0;
      } else if (this.origin.getY() > this.level.getMaxSectionY()) {
         this.outOfWorldRadius = 0;
         this.outOfWorldHeight = this.level.getMaxSectionY();
         this.outOfWorldDirection = 1;
      } else {
         this.outOfWorldRadius = -1;
         this.initWithinWorld(queue);
      }
   }

   private void initWithinWorld(WriteQueue<RenderSection> queue) {
      RenderSection originSection = this.sections.getCurrent(this.origin);
      if (originSection != null) {
         originSection.setOriginAngles();
         originSection.resetOnFirstVisit(this.token);
         this.visitAll(originSection);
         int outgoingWide;
         int outgoingRegular;
         int outgoingLocal;
         if (this.useOcclusionCulling) {
            long[] visibilityDataSet = originSection.getVisibilityData();
            if (visibilityDataSet == null) {
               return;
            }

            long visibilityDataWide = this.joinVisibilityData(visibilityDataSet, originSection, this.viewport, 2);
            long visibilityDataRegular = this.joinVisibilityData(visibilityDataSet, originSection, this.viewport, 1);
            long visibilityDataLocal = this.joinVisibilityData(visibilityDataSet, originSection, this.viewport, 0);
            outgoingWide = VisibilityEncoding.getConnections(visibilityDataWide);
            outgoingRegular = VisibilityEncoding.getConnections(visibilityDataRegular);
            outgoingLocal = VisibilityEncoding.getConnections(visibilityDataLocal);
         } else {
            outgoingWide = 63;
            outgoingRegular = 63;
            outgoingLocal = 63;
         }

         this.visitNeighbors(queue, originSection, outgoingWide, outgoingRegular, outgoingLocal, this.origin);
      }
   }

   private boolean initOutsideWorldHeight(WriteQueue<RenderSection> queue) {
      int radius = Mth.floor(this.searchDistanceRegular / 16.0F);
      int height = this.outOfWorldHeight;
      int direction = this.outOfWorldDirection;
      int layer = this.outOfWorldRadius;
      int originX = this.origin.getX();
      int originZ = this.origin.getZ();
      if (layer == 0) {
         this.tryInitNode(queue, originX, height, originZ, direction);
      } else if (layer <= radius) {
         for (int z = -layer; z < layer; z++) {
            int x = Math.abs(z) - layer;
            this.tryInitNode(queue, originX + x, height, originZ + z, direction);
         }

         for (int z = layer; z > -layer; z--) {
            int x = layer - Math.abs(z);
            this.tryInitNode(queue, originX + x, height, originZ + z, direction);
         }
      } else {
         if (layer > 2 * radius) {
            return false;
         }

         int l = layer - radius;

         for (int z = -radius; z <= -l; z++) {
            int x = -z - layer;
            this.tryInitNode(queue, originX + x, height, originZ + z, direction);
         }

         for (int z = l; z <= radius; z++) {
            int x = z - layer;
            this.tryInitNode(queue, originX + x, height, originZ + z, direction);
         }

         for (int z = radius; z >= l; z--) {
            int x = layer - z;
            this.tryInitNode(queue, originX + x, height, originZ + z, direction);
         }

         for (int z = -l; z >= -radius; z--) {
            int x = layer + z;
            this.tryInitNode(queue, originX + x, height, originZ + z, direction);
         }
      }

      return true;
   }

   private void tryInitNode(WriteQueue<RenderSection> queue, int x, int y, int z, int direction) {
      RenderSection section = this.sections.getCurrent(x, y, z);
      if (section != null) {
         this.visitNode(queue, section, direction, true, true, true);
      }
   }

   public interface GraphOcclusionVisitor {
      void visit(RenderSection var1, boolean var2);
   }

   public interface VisibilityTestingVisitor extends OcclusionCuller.GraphOcclusionVisitor {
      boolean visitTestVisible(RenderSection var1);
   }
}
