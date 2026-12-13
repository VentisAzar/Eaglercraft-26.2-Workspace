package dev.imb11.sounds.config;

import dev.imb11.mru.LoaderUtils;
import dev.imb11.sounds.api.config.ConfiguredSound;
import dev.imb11.sounds.config.utils.ConfigGroup;
import dev.imb11.sounds.sound.CustomSounds;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.YetAnotherConfigLib.Builder;
import dev.isxander.yacl3.api.YetAnotherConfigLib.ConfigBackedBuilder;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ChatSoundsConfig extends ConfigGroup<ChatSoundsConfig> implements ConfigBackedBuilder<ChatSoundsConfig> {
   @SerialEntry
   public final ConfiguredSound messageSoundEffect = new ConfiguredSound("message", CustomSounds.INVENTORY_SCROLL, true, 2.0F, 0.8F);
   @SerialEntry
   public final ConfiguredSound mentionSoundEffect = new ConfiguredSound("mention", CustomSounds.CHAT_PING, true, 1.8F, 0.9F);
   @SerialEntry
   public ArrayList<String> mentionKeywords = new ArrayList<>(List.of("@" + Minecraft.getInstance().getUser().getName()));
   @SerialEntry
   public boolean ignoreSystemChats = false;
   @SerialEntry
   public boolean enableChatSoundCooldown = false;
   @SerialEntry
   public float chatSoundCooldown = 0.5F;

   public ChatSoundsConfig() {
      super(ChatSoundsConfig.class);
   }

   @Override
   public YetAnotherConfigLib getYACL() {
      return YetAnotherConfigLib.create(this.getHandler(), this);
   }

   @Override
   public Identifier getIcon() {
      return Identifier.fromNamespaceAndPath("sounds", "textures/gui/chat_sounds.png");
   }

   @Override
   public Component getName() {
      return Component.translatable("sounds.config.chat");
   }

   @Override
   public String getID() {
      return "chat";
   }

   public Builder build(ChatSoundsConfig defaults, ChatSoundsConfig config, Builder builder) {
      Option<Float> chatSoundCooldownOption = SoundsConfig.HELPER
         .getField("chatSoundCooldown", defaults.chatSoundCooldown, () -> config.chatSoundCooldown, v -> config.chatSoundCooldown = v);
      ListOption<String> mentionKeywordsOption = ListOption.createBuilder()
         .name(Component.translatable("sounds.config.mentionKeywords.option"))
         .description(OptionDescription.of(new Component[]{Component.translatable("sounds.config.mentionKeywords.option.description")}))
         .binding(defaults.mentionKeywords, () -> config.mentionKeywords, value -> config.mentionKeywords = new ArrayList<>(value))
         .controller(StringControllerBuilder::create)
         .initial("@" + Minecraft.getInstance().getUser().getName())
         .insertEntriesAtEnd(true)
         .build();
      builder.title(Component.literal("Chat Sounds"));
      builder.category(
         ConfigCategory.createBuilder()
            .name(Component.translatable("sounds.config.chat.messaging"))
            .option(SoundsConfig.HELPER.get("ignoreSystemChats", defaults.ignoreSystemChats, () -> config.ignoreSystemChats, v -> config.ignoreSystemChats = v))
            .group(config.messageSoundEffect.getOptionGroup(defaults.messageSoundEffect))
            .group(config.mentionSoundEffect.getOptionGroup(defaults.mentionSoundEffect))
            .option(mentionKeywordsOption)
            .build()
      );
      builder.category(
         ConfigCategory.createBuilder()
            .name(Component.translatable("sounds.config.chat.cooldown"))
            .option(
               Option.createBuilder()
                  .name(Component.translatable("sounds.config.option.enableChatSoundCooldown"))
                  .description(OptionDescription.of(new Component[]{Component.translatable("sounds.config.option.description.enableChatSoundCooldown")}))
                  .binding(defaults.enableChatSoundCooldown, () -> config.enableChatSoundCooldown, v -> config.enableChatSoundCooldown = v)
                  .controller(opt -> BooleanControllerBuilder.create(opt).coloured(true).yesNoFormatter())
                  .available(!LoaderUtils.isModInstalled("chatpatches"))
                  .build()
            )
            .option(chatSoundCooldownOption)
            .build()
      );
      return builder;
   }
}
