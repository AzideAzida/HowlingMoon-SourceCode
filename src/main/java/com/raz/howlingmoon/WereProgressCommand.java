package com.raz.howlingmoon;

import com.raz.howlingmoon.packets.PacketDispatcher;
import com.raz.howlingmoon.packets.SyncWereCapsMessage;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;

public class WereProgressCommand implements ICommand {
   private List aliases = new ArrayList();

   public WereProgressCommand() {
      this.aliases.add("wereprogress");
      this.aliases.add("werequests");
   }

   public int compareTo(ICommand o) {
      return 0;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      if (args.length <= 0) {
         sender.sendMessage(new TextComponentTranslation("commands.wereprogress.usage", new Object[0]));
      } else if (sender instanceof EntityPlayer) {
         String s = args[0];
         String s2 = args[1];
         int i = CommandBase.parseInt(s);
         int t = CommandBase.parseInt(s2);
         if (i >= 0) {
            EntityPlayer entityplayer = (EntityPlayer)sender;
            IWerewolfCapability wolf = (IWerewolfCapability)entityplayer.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
            if (wolf.isWerewolf()) {
               int currentLevel = wolf.getLevel();
               i = Math.min(i, currentLevel / 5 * 2);
               wolf.setQuestsDone(i);
               wolf.setInclinationType(t);
               PacketDispatcher.sendTo(new SyncWereCapsMessage(entityplayer), (EntityPlayerMP)entityplayer);
               sender.sendMessage(new TextComponentTranslation("commands.wereprogress.success", new Object[]{wolf.getQuestsDone(), wolf.getInclinationType(), entityplayer.getName()}));
            } else {
               sender.sendMessage(new TextComponentTranslation("commands.wereprogress.failure.non", new Object[0]));
            }
         } else {
            sender.sendMessage(new TextComponentTranslation("commands.wereprogress.failure", new Object[0]));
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
      return "wereprogress";
   }

   public String getUsage(ICommandSender sender) {
      return "commands.wereprogress.usage";
   }

   public List<String> getAliases() {
      return this.aliases;
   }

   public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
      return null;
   }
}
