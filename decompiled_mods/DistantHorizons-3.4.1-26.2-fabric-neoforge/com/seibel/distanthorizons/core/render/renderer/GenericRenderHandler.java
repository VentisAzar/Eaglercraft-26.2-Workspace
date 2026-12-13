package com.seibel.distanthorizons.core.render.renderer;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiBlockMaterial;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiCustomRenderRegister;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiRenderableBoxGroup;
import com.seibel.distanthorizons.api.objects.math.DhApiVec3d;
import com.seibel.distanthorizons.api.objects.render.DhApiRenderableBox;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.logging.f3.F3Screen;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

public class GenericRenderHandler implements IDhApiCustomRenderRegister {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   public static final boolean RENDER_DEBUG_OBJECTS = false;
   private final ConcurrentHashMap<Long, RenderableBoxGroup> boxGroupById = new ConcurrentHashMap<>();
   private final Collection<RenderableBoxGroup> apiBoxCollection = Collections.unmodifiableCollection(this.boxGroupById.values());

   private void addGenericDebugObjects() {
      GenericRenderObjectFactory factory = GenericRenderObjectFactory.INSTANCE;
      IDhApiRenderableBoxGroup singleGiantBoxGroup = factory.createForSingleBox(
         "DistantHorizons:CyanChunkBox",
         new DhApiRenderableBox(
            new DhApiVec3d(0.0, 0.0, 0.0),
            new DhApiVec3d(16.0, 190.0, 16.0),
            new Color(Color.CYAN.getRed(), Color.CYAN.getGreen(), Color.CYAN.getBlue(), 125),
            EDhApiBlockMaterial.WATER
         )
      );
      singleGiantBoxGroup.setSkyLight(15);
      singleGiantBoxGroup.setBlockLight(15);
      this.add(singleGiantBoxGroup);
      IDhApiRenderableBoxGroup singleTallBoxGroup = factory.createForSingleBox(
         "DistantHorizons:GreenBeacon",
         new DhApiRenderableBox(
            new DhApiVec3d(16.0, 0.0, 31.0),
            new DhApiVec3d(17.0, 2000.0, 32.0),
            new Color(Color.GREEN.getRed(), Color.GREEN.getGreen(), Color.GREEN.getBlue(), 125),
            EDhApiBlockMaterial.ILLUMINATED
         )
      );
      singleTallBoxGroup.setSkyLight(15);
      singleTallBoxGroup.setBlockLight(15);
      this.add(singleTallBoxGroup);
      ArrayList<DhApiRenderableBox> absBoxList = new ArrayList<>();

      for (int i = 0; i < 18; i++) {
         absBoxList.add(
            new DhApiRenderableBox(
               new DhApiVec3d(i, 150 + i, 24.0),
               new DhApiVec3d(1 + i, 151 + i, 25.0),
               new Color(Color.ORANGE.getRed(), Color.ORANGE.getGreen(), Color.ORANGE.getBlue()),
               EDhApiBlockMaterial.LAVA
            )
         );
      }

      IDhApiRenderableBoxGroup absolutePosBoxGroup = factory.createAbsolutePositionedGroup("DistantHorizons:OrangeStairs", absBoxList);
      this.add(absolutePosBoxGroup);
      ArrayList<DhApiRenderableBox> relBoxList = new ArrayList<>();

      for (int i = 0; i < 8; i += 2) {
         relBoxList.add(
            new DhApiRenderableBox(
               new DhApiVec3d(0.0, i, 0.0),
               new DhApiVec3d(1.0, 1 + i, 1.0),
               new Color(Color.MAGENTA.getRed(), Color.MAGENTA.getGreen(), Color.MAGENTA.getBlue()),
               EDhApiBlockMaterial.METAL
            )
         );
      }

      IDhApiRenderableBoxGroup relativePosBoxGroup = factory.createRelativePositionedGroup(
         "DistantHorizons:MovingMagentaGroup", new DhApiVec3d(24.0, 140.0, 24.0), relBoxList
      );
      relativePosBoxGroup.setPreRenderFunc(event -> {
         DhApiVec3d pos = relativePosBoxGroup.getOriginBlockPos();
         pos.x = pos.x + event.partialTicks / 2.0F;
         pos.x %= 32.0;
         relativePosBoxGroup.setOriginBlockPos(pos);
      });
      this.add(relativePosBoxGroup);
      ArrayList<DhApiRenderableBox> massRelBoxList = new ArrayList<>();

      for (int x = 0; x < 100; x += 2) {
         for (int z = 0; z < 100; z += 2) {
            massRelBoxList.add(
               new DhApiRenderableBox(
                  new DhApiVec3d(-x, 0.0, -z),
                  new DhApiVec3d(1 - x, 1.0, 1 - z),
                  new Color(Color.RED.getRed(), Color.RED.getGreen(), Color.RED.getBlue()),
                  EDhApiBlockMaterial.TERRACOTTA
               )
            );
         }
      }

      IDhApiRenderableBoxGroup massRelativePosBoxGroup = factory.createRelativePositionedGroup(
         "DistantHorizons:MassRedGroup", new DhApiVec3d(-25.0, 140.0, 0.0), massRelBoxList
      );
      massRelativePosBoxGroup.setPreRenderFunc(event -> {
         DhApiVec3d blockPos = massRelativePosBoxGroup.getOriginBlockPos();
         blockPos.y = blockPos.y + event.partialTicks / 4.0F;
         if (blockPos.y > 150.0) {
            blockPos.y = 140.0;
            Color newColor = massRelativePosBoxGroup.get(0).color == Color.RED ? Color.RED.darker() : Color.RED;
            massRelativePosBoxGroup.forEach(box -> box.color = newColor);
            massRelativePosBoxGroup.triggerBoxChange();
         }

         massRelativePosBoxGroup.setOriginBlockPos(blockPos);
      });
      this.add(massRelativePosBoxGroup);
   }

   @Override
   public void add(IDhApiRenderableBoxGroup iBoxGroup) throws IllegalArgumentException {
      if (!(iBoxGroup instanceof RenderableBoxGroup)) {
         throw new IllegalArgumentException(
            "Box group must be of type ["
               + RenderableBoxGroup.class.getSimpleName()
               + "], type received: ["
               + (iBoxGroup != null ? iBoxGroup.getClass() : "NULL")
               + "]."
         );
      }

      RenderableBoxGroup boxGroup = (RenderableBoxGroup)iBoxGroup;
      if (boxGroup.size() != 0) {
         boxGroup.triggerBoxChange();
      }

      long id = boxGroup.getId();
      if (this.boxGroupById.containsKey(id)) {
         throw new IllegalArgumentException("A box group with the ID [" + id + "] is already present.");
      }

      this.boxGroupById.put(id, boxGroup);
   }

   @Override
   public IDhApiRenderableBoxGroup remove(long id) {
      return this.boxGroupById.remove(id);
   }

   @Override
   public Collection<? extends IDhApiRenderableBoxGroup> getRenderBoxList() {
      return this.apiBoxCollection;
   }

   public void clear() {
      this.boxGroupById.clear();
   }

   public String getVboRenderDebugMenuString() {
      int totalGroupCount = this.boxGroupById.size();
      int totalBoxCount = 0;
      int activeGroupCount = 0;
      int activeBoxCount = 0;

      for (long key : this.boxGroupById.keySet()) {
         RenderableBoxGroup renderGroup = this.boxGroupById.get(key);
         if (renderGroup.active) {
            activeGroupCount++;
            activeBoxCount += renderGroup.size();
         }

         totalBoxCount += renderGroup.size();
      }

      return "Generic Obj #: "
         + F3Screen.NUMBER_FORMAT.format(activeGroupCount)
         + "/"
         + F3Screen.NUMBER_FORMAT.format(totalGroupCount)
         + ", Cube #: "
         + F3Screen.NUMBER_FORMAT.format(activeBoxCount)
         + "/"
         + F3Screen.NUMBER_FORMAT.format(totalBoxCount);
   }
}
