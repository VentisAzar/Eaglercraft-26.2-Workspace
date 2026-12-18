package glitchcore.event.server;

import com.mojang.brigadier.CommandDispatcher;
import glitchcore.event.Event;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands.CommandSelection;

public class RegisterCommandsEvent extends Event {
   private final CommandDispatcher<CommandSourceStack> dispatcher;
   private final CommandSelection selection;
   private final CommandBuildContext context;

   public RegisterCommandsEvent(CommandDispatcher<CommandSourceStack> dispatcher, CommandSelection selection, CommandBuildContext context) {
      this.dispatcher = dispatcher;
      this.selection = selection;
      this.context = context;
   }

   public CommandDispatcher<CommandSourceStack> getDispatcher() {
      return this.dispatcher;
   }

   public CommandSelection getCommandSelection() {
      return this.selection;
   }

   public CommandBuildContext getBuildContext() {
      return this.context;
   }
}
