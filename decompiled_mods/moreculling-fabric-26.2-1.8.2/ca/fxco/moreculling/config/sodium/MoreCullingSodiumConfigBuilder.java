package ca.fxco.moreculling.config.sodium;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.api.config.ConfigAdditions;
import ca.fxco.moreculling.api.config.OptionOverride;
import ca.fxco.moreculling.config.option.LeavesCullingMode;
import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.StorageEventHandler;
import net.caffeinemc.mods.sodium.api.config.option.OptionFlag;
import net.caffeinemc.mods.sodium.api.config.option.OptionImpact;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.caffeinemc.mods.sodium.client.gui.options.control.ControlValueFormatterImpls;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class MoreCullingSodiumConfigBuilder implements ConfigEntryPoint {
   private final MoreCullingSodiumOptionsStorage storage = new MoreCullingSodiumOptionsStorage();
   private final StorageEventHandler handler = this.storage::save;
   private static final Identifier LEAVES_CULLING = Identifier.parse("moreculling:leaves_culling");
   private static final Identifier BLOCK_STATE = Identifier.parse("moreculling:block_state_culling");
   private static final Identifier ITEM_RENDERER = Identifier.parse("moreculling:custom_item_frame_renderer");
   private static final Identifier ITEM_3F_CULLING = Identifier.parse("moreculling:item_frame_3_face_culling");
   private static final Identifier ITEM_LOD = Identifier.parse("moreculling:item_frame_lod");

   public void registerConfigLate(ConfigBuilder builder) {
      if (MoreCulling.CONFIG.enableSodiumMenu) {
         builder.registerOwnModOptions()
            .setIcon(Identifier.parse("moreculling:more_culling.png"))
            .addPage(
               builder.createOptionPage()
                  .setName(Component.translatable("moreculling.config.category.general"))
                  .addOptionGroup(
                     builder.createOptionGroup()
                        .addOption(
                           builder.createBooleanOption(Identifier.parse("moreculling:rain_culling"))
                              .setName(Component.translatable("moreculling.config.option.rainCulling"))
                              .setTooltip(Component.translatable("moreculling.config.option.rainCulling.tooltip"))
                              .setImpact(OptionImpact.MEDIUM)
                              .setStorageHandler(this.handler)
                              .setBinding(this.storage::setRainCulling, this.storage::getRainCulling)
                              .setDefaultValue(true)
                              .setEnabledProvider(var1x -> this.isEnabled("moreculling.config.option.rainCulling"), new Identifier[0])
                        )
                        .addOption(
                           builder.createBooleanOption(Identifier.parse("moreculling:sign_text_culling"))
                              .setName(Component.translatable("moreculling.config.option.signTextCulling"))
                              .setTooltip(Component.translatable("moreculling.config.option.signTextCulling.tooltip"))
                              .setImpact(OptionImpact.HIGH)
                              .setStorageHandler(this.handler)
                              .setBinding(this.storage::setSignTextCulling, this.storage::getSignTextCulling)
                              .setDefaultValue(true)
                              .setEnabledProvider(var1x -> this.isEnabled("moreculling.config.option.signTextCulling"), new Identifier[0])
                        )
                        .addOption(
                           builder.createBooleanOption(Identifier.parse("moreculling:block_state_culling"))
                              .setName(Component.translatable("moreculling.config.option.blockStateCulling"))
                              .setTooltip(Component.translatable("moreculling.config.option.blockStateCulling.tooltip"))
                              .setImpact(OptionImpact.HIGH)
                              .setStorageHandler(this.handler)
                              .setBinding(this.storage::setUseBlockStateCulling, this.storage::getUseBlockStateCulling)
                              .setFlags(new OptionFlag[]{OptionFlag.REQUIRES_RENDERER_RELOAD})
                              .setDefaultValue(true)
                              .setEnabledProvider(var1x -> this.isEnabled("moreculling.config.option.blockStateCulling"), new Identifier[0])
                        )
                        .addOption(
                           builder.createBooleanOption(Identifier.parse("moreculling:end_gateway_culling"))
                              .setName(Component.translatable("moreculling.config.option.endGatewayCulling"))
                              .setTooltip(Component.translatable("moreculling.config.option.endGatewayCulling.tooltip"))
                              .setImpact(OptionImpact.LOW)
                              .setStorageHandler(this.handler)
                              .setBinding(this.storage::setEndGatewayCulling, this.storage::getEndGatewayCulling)
                              .setFlags(new OptionFlag[]{OptionFlag.REQUIRES_RENDERER_RELOAD})
                              .setDefaultValue(false)
                              .setEnabledProvider(
                                 configState -> configState.readBooleanOption(BLOCK_STATE) && this.isEnabled("moreculling.config.option.endGatewayCulling"),
                                 new Identifier[]{BLOCK_STATE}
                              )
                        )
                  )
            )
            .addPage(
               builder.createOptionPage()
                  .setName(Component.translatable("moreculling.config.category.item_frame"))
                  .addOptionGroup(
                     builder.createOptionGroup()
                        .addOption(
                           builder.createBooleanOption(ITEM_RENDERER)
                              .setName(Component.translatable("moreculling.config.option.customItemFrameRenderer"))
                              .setTooltip(Component.translatable("moreculling.config.option.customItemFrameRenderer.tooltip"))
                              .setImpact(OptionImpact.HIGH)
                              .setStorageHandler(this.handler)
                              .setBinding(
                                 value -> this.storage.getData().useCustomItemFrameRenderer = value, () -> this.storage.getData().useCustomItemFrameRenderer
                              )
                              .setDefaultValue(true)
                              .setEnabledProvider(var1x -> this.isEnabled("moreculling.config.option.customItemFrameRenderer"), new Identifier[0])
                        )
                        .addOption(
                           builder.createBooleanOption(Identifier.parse("moreculling:item_frame_map_culling"))
                              .setName(Component.translatable("moreculling.config.option.itemFrameMapCulling"))
                              .setTooltip(Component.translatable("moreculling.config.option.itemFrameMapCulling.tooltip"))
                              .setImpact(OptionImpact.HIGH)
                              .setStorageHandler(this.handler)
                              .setBinding(value -> this.storage.getData().itemFrameMapCulling = value, () -> this.storage.getData().itemFrameMapCulling)
                              .setDefaultValue(true)
                              .setEnabledProvider(
                                 configState -> configState.readBooleanOption(ITEM_RENDERER) && this.isEnabled("moreculling.config.option.itemFrameMapCulling"),
                                 new Identifier[]{ITEM_RENDERER}
                              )
                        )
                        .addOption(
                           builder.createBooleanOption(ITEM_LOD)
                              .setName(Component.translatable("moreculling.config.option.itemFrameLOD"))
                              .setTooltip(Component.translatable("moreculling.config.option.itemFrameLOD.tooltip"))
                              .setImpact(OptionImpact.MEDIUM)
                              .setStorageHandler(this.handler)
                              .setBinding(value -> this.storage.getData().useItemFrameLOD = value, () -> this.storage.getData().useItemFrameLOD)
                              .setDefaultValue(true)
                              .setEnabledProvider(
                                 configState -> configState.readBooleanOption(ITEM_RENDERER) && this.isEnabled("moreculling.config.option.itemFrameLOD"),
                                 new Identifier[]{ITEM_RENDERER}
                              )
                        )
                        .addOption(
                           builder.createIntegerOption(Identifier.parse("moreculling:item_frame_lodrange"))
                              .setName(Component.translatable("moreculling.config.option.itemFrameLODRange"))
                              .setTooltip(Component.translatable("moreculling.config.option.itemFrameLODRange.tooltip"))
                              .setImpact(OptionImpact.MEDIUM)
                              .setRange(0, 256, 1)
                              .setValueFormatter(ControlValueFormatterImpls.number())
                              .setStorageHandler(this.handler)
                              .setBinding(value -> this.storage.getData().itemFrameLODRange = value, () -> this.storage.getData().itemFrameLODRange)
                              .setDefaultValue(128)
                              .setEnabledProvider(
                                 configState -> configState.readBooleanOption(ITEM_RENDERER)
                                    && configState.readBooleanOption(ITEM_LOD)
                                    && this.isEnabled("moreculling.config.option.itemFrameLODRange"),
                                 new Identifier[]{ITEM_RENDERER, ITEM_LOD}
                              )
                        )
                        .addOption(
                           builder.createBooleanOption(ITEM_3F_CULLING)
                              .setName(Component.translatable("moreculling.config.option.itemFrame3FaceCulling"))
                              .setTooltip(Component.translatable("moreculling.config.option.itemFrame3FaceCulling.tooltip"))
                              .setImpact(OptionImpact.MEDIUM)
                              .setStorageHandler(this.handler)
                              .setBinding(
                                 value -> this.storage.getData().useItemFrame3FaceCulling = value, () -> this.storage.getData().useItemFrame3FaceCulling
                              )
                              .setDefaultValue(true)
                              .setEnabledProvider(
                                 configState -> configState.readBooleanOption(ITEM_RENDERER)
                                    && this.isEnabled("moreculling.config.option.itemFrame3FaceCulling"),
                                 new Identifier[]{ITEM_RENDERER}
                              )
                        )
                        .addOption(
                           builder.createIntegerOption(Identifier.parse("moreculling:item_frame_3_face_culling_range"))
                              .setName(Component.translatable("moreculling.config.option.itemFrame3FaceCullingRange"))
                              .setTooltip(Component.translatable("moreculling.config.option.itemFrame3FaceCullingRange.tooltip"))
                              .setImpact(OptionImpact.MEDIUM)
                              .setRange(2, 16, 1)
                              .setValueFormatter(ControlValueFormatterImpls.number())
                              .setStorageHandler(this.handler)
                              .setBinding(
                                 value -> this.storage.getData().itemFrame3FaceCullingRange = value.intValue(),
                                 () -> (int)this.storage.getData().itemFrame3FaceCullingRange
                              )
                              .setDefaultValue(4)
                              .setEnabledProvider(
                                 state -> state.readBooleanOption(ITEM_RENDERER)
                                    && state.readBooleanOption(ITEM_3F_CULLING)
                                    && this.isEnabled("moreculling.config.option.itemFrame3FaceCullingRange"),
                                 new Identifier[]{ITEM_RENDERER, ITEM_3F_CULLING}
                              )
                        )
                  )
            )
            .addPage(
               builder.createOptionPage()
                  .setName(Component.translatable("moreculling.config.category.leaves"))
                  .addOptionGroup(
                     builder.createOptionGroup()
                        .addOption(
                           builder.createEnumOption(LEAVES_CULLING, LeavesCullingMode.class)
                              .setName(Component.translatable("moreculling.config.option.leavesCulling"))
                              .setTooltip(Component.translatable("moreculling.config.option.leavesCulling.tooltip"))
                              .setImpact(OptionImpact.MEDIUM)
                              .setStorageHandler(this.handler)
                              .setBinding(this.storage::setLeavesCullingMode, this.storage::getLeavesCullingMode)
                              .setFlags(new OptionFlag[]{OptionFlag.REQUIRES_RENDERER_RELOAD})
                              .setDefaultValue(LeavesCullingMode.DEFAULT)
                              .setElementNameProvider(LeavesCullingMode::getText)
                              .setEnabledProvider(
                                 configState -> configState.readBooleanOption(BLOCK_STATE) && this.isEnabled("moreculling.config.option.leavesCulling"),
                                 new Identifier[]{BLOCK_STATE}
                              )
                        )
                        .addOption(
                           builder.createIntegerOption(Identifier.parse("moreculling:leaves_culling_amount"))
                              .setName(Component.translatable("moreculling.config.option.leavesCullingAmount"))
                              .setTooltip(Component.translatable("moreculling.config.option.leavesCullingAmount.tooltip"))
                              .setImpact(OptionImpact.MEDIUM)
                              .setStorageHandler(this.handler)
                              .setBinding(this.storage::setLeavesCullingAmount, this.storage::getLeavesCullingAmount)
                              .setFlags(new OptionFlag[]{OptionFlag.REQUIRES_RENDERER_RELOAD})
                              .setRange(1, 4, 1)
                              .setValueFormatter(ControlValueFormatterImpls.number())
                              .setDefaultValue(2)
                              .setEnabledProvider(
                                 configState -> ((LeavesCullingMode)configState.readEnumOption(LEAVES_CULLING, LeavesCullingMode.class)).hasAmount()
                                    && configState.readBooleanOption(BLOCK_STATE)
                                    && this.isEnabled("moreculling.config.option.leavesCullingAmount"),
                                 new Identifier[]{LEAVES_CULLING, BLOCK_STATE}
                              )
                        )
                        .addOption(
                           builder.createBooleanOption(Identifier.parse("moreculling:include_mangrove_roots"))
                              .setName(Component.translatable("moreculling.config.option.includeMangroveRoots"))
                              .setTooltip(Component.translatable("moreculling.config.option.includeMangroveRoots.tooltip"))
                              .setImpact(OptionImpact.LOW)
                              .setStorageHandler(this.handler)
                              .setBinding(this.storage::setIncludeMangroveRoots, this.storage::getIncludeMangroveRoots)
                              .setFlags(new OptionFlag[]{OptionFlag.REQUIRES_RENDERER_RELOAD})
                              .setDefaultValue(false)
                              .setEnabledProvider(
                                 configState -> configState.readBooleanOption(BLOCK_STATE) && this.isEnabled("moreculling.config.option.includeMangroveRoots"),
                                 new Identifier[]{BLOCK_STATE}
                              )
                        )
                  )
            );
      }
   }

   public boolean isEnabled(String name) {
      OptionOverride override = ConfigAdditions.getDisabledOptions().get(name);
      return override != null ? override.canChange().getAsBoolean() : true;
   }
}
