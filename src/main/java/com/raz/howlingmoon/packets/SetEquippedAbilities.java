package com.raz.howlingmoon.packets;

import com.raz.howlingmoon.IWerewolfCapability;
import com.raz.howlingmoon.WereEventHandler;
import com.raz.howlingmoon.WereList;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;

public class SetEquippedAbilities extends AbstractMessage.AbstractServerMessage<SetEquippedAbilities> {
   private String a1;
   private String a2;

   public SetEquippedAbilities() {
   }

   public SetEquippedAbilities(EntityPlayer player) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      if (wolf.getAbilitySlot1() != null) {
         this.a1 = wolf.getAbilitySlot1().getKey();
      } else {
         this.a1 = "null";
      }

      if (wolf.getAbilitySlot2() != null) {
         this.a2 = wolf.getAbilitySlot2().getKey();
      } else {
         this.a2 = "null";
      }

   }

   protected void read(PacketBuffer buffer) throws IOException {
      this.a1 = buffer.readString(40);
      this.a2 = buffer.readString(40);
   }

   protected void write(PacketBuffer buffer) throws IOException {
      buffer.writeString(this.a1);
      buffer.writeString(this.a2);
   }

   public void process(EntityPlayer player, Side side) {
      IWerewolfCapability wolf = (IWerewolfCapability)player.getCapability(WereEventHandler.WERE_CAP, (EnumFacing)null);
      wolf.setAbilitySlot1(WereList.getAbilityFromKey(this.a1));
      wolf.setAbilitySlot2(WereList.getAbilityFromKey(this.a2));
   }
}
