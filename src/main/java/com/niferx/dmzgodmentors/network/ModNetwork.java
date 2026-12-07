package com.niferx.dmzgodmentors.network;

import com.niferx.dmzgodmentors.DmzGodMentorsMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DmzGodMentorsMod.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals);
    private static int nextId;

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(nextId++, InviteMentorC2S.class,
                InviteMentorC2S::encode, InviteMentorC2S::decode, InviteMentorC2S::handle);
    }
}
