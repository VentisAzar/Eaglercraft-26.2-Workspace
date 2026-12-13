package eu.pb4.placeholders.api.node;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DynamicOps;
import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.arguments.StringArgs;
import eu.pb4.placeholders.impl.StringArgOps;
import java.util.Optional;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.NbtContents;
import net.minecraft.network.chat.contents.data.BlockDataSource;
import net.minecraft.network.chat.contents.data.DataSource;
import net.minecraft.network.chat.contents.data.EntityDataSource;
import net.minecraft.network.chat.contents.data.StorageDataSource;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CompilableString;

public record NbtNode(String dataSource, String path, String sourcePath, boolean interpret, boolean plain, Optional<TextNode> separator) implements TextNode {
   @Override
   public Component toComponent(ParserContext context, boolean removeBackslashes) {
      Provider lookup = context.get(ParserContext.Key.HOLDER_LOOKUP);
      DynamicOps<Either<String, StringArgs>> ops = (DynamicOps<Either<String, StringArgs>>)(lookup != null
         ? lookup.createSerializationContext(StringArgOps.INSTANCE)
         : StringArgOps.INSTANCE);

      Record type = (Record)(switch (this.dataSource) {
         case "block" -> new BlockDataSource(
            (CompilableString)((Pair)BlockDataSource.BLOCK_POS_CODEC.decode(ops, Either.left(this.sourcePath)).getOrThrow()).getFirst()
         );
         case "entity" -> new EntityDataSource(
            (CompilableString)((Pair)EntitySelector.COMPILABLE_CODEC.decode(ops, Either.left(this.sourcePath)).getOrThrow()).getFirst()
         );
         case "storage" -> new StorageDataSource(Identifier.tryParse(this.sourcePath));
         default -> null;
      });
      return type == null
         ? Component.empty()
         : Component.nbt(
            (CompilableString)((Pair)NbtContents.NBT_PATH_CODEC.decode(ops, Either.left(this.path)).getOrThrow()).getFirst(),
            this.interpret,
            this.plain,
            this.separator.map(x -> x.toComponent(context, removeBackslashes)),
            (DataSource)type
         );
   }

   @Override
   public boolean isDynamic() {
      return this.separator.isPresent() && this.separator.get().isDynamic();
   }
}
