package me.fzzyhmstrs.fzzy_config.screen.decoration

import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import net.minecraft.resources.Identifier

public class SmallSpriteDecoration : SpriteDecoration {
   public constructor(tex: TextureProvider) : super(tex, 10, 10)
   public constructor(id: Identifier) : super(id, 10, 10)}
