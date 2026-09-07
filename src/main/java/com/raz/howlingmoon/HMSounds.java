package com.raz.howlingmoon;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;

public class HMSounds {
   public static final List<SoundEvent> SOUNDS = new ArrayList();
   public static final SoundEvent howl = (SoundEvent)(new SoundEvent(new ResourceLocation("howlingmoon", "howl"))).setRegistryName("howl");
   public static final SoundEvent heartbeat_delay = (SoundEvent)(new SoundEvent(new ResourceLocation("howlingmoon", "heartbeat_delay"))).setRegistryName("heartbeat_delay");
}
