package com.azide.howlingmoon;

import net.minecraftforge.registries.*;

public class Utilities {
    public static void registerAll(IForgeRegistry registry, IForgeRegistryEntry[] entries){
        for(IForgeRegistryEntry i : entries){
            registry.register(i);
        }
    }
}
