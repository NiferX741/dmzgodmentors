package com.niferx.dmzgodmentors.network;

import com.niferx.dmzgodmentors.mentor.MentorInviteAction;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public record InviteMentorC2S(String masterName) {
    public static void encode(InviteMentorC2S message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.masterName);
    }

    public static InviteMentorC2S decode(FriendlyByteBuf buffer) {
        return new InviteMentorC2S(buffer.readUtf(32));
    }

    public static void handle(InviteMentorC2S message, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> MentorInviteAction.toggle(ctx.getSender(), message.masterName));
        ctx.setPacketHandled(true);
    }
}
