package com.raz.howlingmoon;

import com.raz.howlingmoon.packets.PacketDispatcher;
import com.raz.howlingmoon.packets.SyncExpLevelClient;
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

public class WereLevelCommand implements ICommand {
   private List aliases = new ArrayList();

   public WereLevelCommand() {
      this.aliases.add("werelevel");
      this.aliases.add("werelevels");
   }

   public int compareTo(ICommand o) {
      return 0;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      if (args.length <= 0) {
         sender.sendMessage(new TextComponentTranslation("commands.werelevel.usage", new Object[0]));
      } else if (sender instanceof EntityPlayer) {
         String s = args[0];
         int i = CommandBase.parseInt(s);
         if (i > 0) {
            EntityPlayer entityplayer = (EntityPlayer)sender;
            IWerewolfCapability wolf = (IWerewolfCapability)entityplayer.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
            if (wolf.isWerewolf()) {
               int currentLevel = wolf.getLevel();
               wolf.setLevel(i);
               wolf.setExp(0);
               if (currentLevel > wolf.getLevel()) {
                  wolf.setUsedAttributePoints(0);
                  wolf.setUsedAbilityPoints(0);
                  wolf.resetAttributeTree();
                  wolf.resetAbilityTree();
                  PacketDispatcher.sendTo(new SyncWereCapsMessage(entityplayer), (EntityPlayerMP)entityplayer);
               } else {
                  PacketDispatcher.sendTo(new SyncExpLevelClient(entityplayer), (EntityPlayerMP)entityplayer);
               }

               sender.sendMessage(new TextComponentTranslation("commands.werelevel.success", new Object[]{wolf.getLevel(), entityplayer.getName()}));
            } else {
               sender.sendMessage(new TextComponentTranslation("commands.werelevel.failure", new Object[0]));
            }
         } else {
            sender.sendMessage(new TextComponentTranslation("commands.werelevel.failure.levels", new Object[0]));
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
      return "werelevel";
   }

   public String getUsage(ICommandSender sender) {
      return "commands.werelevel.usage";
   }

   public List<String> getAliases() {
      return this.aliases;
   }

   public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
      return null;
   }
}
