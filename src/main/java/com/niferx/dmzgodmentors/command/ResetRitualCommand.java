package com.niferx.dmzgodmentors.command;

import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.character.Cooldowns;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.niferx.dmzgodmentors.DmzGodMentorsMod;
import com.niferx.dmzgodmentors.mentor.StatsAccess;
import java.util.Collection;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DmzGodMentorsMod.MOD_ID)
public final class ResetRitualCommand {
    private ResetRitualCommand() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("dmzgodmentors")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("resetcooldown")
                        .executes(context -> reset(context.getSource(), java.util.List.of(context.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> reset(context.getSource(), EntityArgument.getPlayers(context, "targets"))))));
    }

    private static int reset(CommandSourceStack source, Collection<ServerPlayer> players) throws CommandSyntaxException {
        int count = 0;
        for (ServerPlayer player : players) {
            StatsData data = StatsAccess.get(player);
            if (data == null || data.getCooldowns() == null) {
                source.sendFailure(Component.translatable("command.dmzgodmentors.reset_cooldown.missing", player.getDisplayName()));
                continue;
            }
            data.getCooldowns().removeCooldown(Cooldowns.GOD_RITUAL);
            StatsAccess.sync(player);
            count++;
            source.sendSuccess(() -> Component.translatable("command.dmzgodmentors.reset_cooldown", player.getDisplayName()), true);
        }
        return count;
    }
}
