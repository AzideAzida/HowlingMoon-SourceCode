package com.raz.howlingmoon;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;

public class WerewolfCommand implements ICommand {
   private List aliases = new ArrayList();

   public WerewolfCommand() {
      this.aliases.add("werewolf");
      this.aliases.add("were");
   }

   public int compareTo(ICommand arg0) {
      return 0;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      if (args.length <= 0) {
         sender.sendMessage(new TextComponentTranslation("commands.werewolf.usage", new Object[0]));
      } else if (sender instanceof EntityPlayer) {
         String s = args[0];
         boolean i = CommandBase.parseBoolean(s);
         EntityPlayer entityplayer = (EntityPlayer)sender;
         IWerewolfCapability wolf = (IWerewolfCapability)entityplayer.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
         boolean temp = wolf.isWerewolf();
         wolf.setWerewolf(i, entityplayer);
         if (temp != wolf.isWerewolf()) {
            if (!temp) {
               sender.sendMessage(new TextComponentTranslation("commands.werewolf.success", new Object[]{entityplayer.getName()}));
            } else {
               sender.sendMessage(new TextComponentTranslation("commands.werewolf.success.false", new Object[]{entityplayer.getName()}));
            }
         }
      }

   }

   public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
      return true;
   }

   public boolean isUsernameIndex(String[] args, int index) {
      return false;
   }

   public String getName() {
      return "werewolf";
   }

   public String getUsage(ICommandSender sender) {
      return "commands.werewolf.usage";
   }

   public List<String> getAliases() {
      return this.aliases;
   }

   public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
      return null;
   }
}
