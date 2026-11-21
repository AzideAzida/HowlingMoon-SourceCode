A decompiled and deobfuscated version of the HowlingMoon Minecraft mod. Mod version 0.9, for 1.12.2 Minecraft. I do not own this mod.

You can find the official mod download here: https://www.curseforge.com/minecraft/mc-mods/howling-moon

And the MinecraftForum post here: https://www.minecraftforum.net/forums/mapping-and-modding-java-edition/minecraft-mods/2526391-howling-moon-a-werewolf-mod-v1-1-1-1-12-2-v0-9

I am putting this here so that if someone wants to understand the inner workings of the mod, or wants to continue it, so that they can have a point of reference.

This was decompiled on the web using https://www.decompiler.com/

And it was then deobfuscated using a custom program in C# (Which is currently non-public) that I hastily put together in like 30 minutes. It used mapping files that I took from https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000

It is important to note that I had to refactor some code in order to get it fully working after that. Mainly, I made a utilities class on com.azide.howlingmoon.Utilities that has a single method that I needed. Moreover, I could not figure out how to get the weird custom textures directory that the mod creates on the configs folder, so I just removed that feature. (Seriously, just use a resource pack at that point.)

If you're gonna try to run this yourself, you should know that there's some werid shit going on with the resources when running the client with ./gradlew runClient as the textures just do not work. I do not know wether this is a fundamental misunderstanding on my part of how Forge works, but I actually had to build the jar and then place it into a MultiMC instance in order to get the textures to work.
