package com.narutotoaddon.hiraishin.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.narutotoaddon.hiraishin.logic.HiraishinAbilities;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

/** /hiraishin give|unlock|reset  -  somente operadores (permissao nivel 2). */
public final class HiraishinCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("hiraishin")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("give")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.literal("all").executes(HiraishinCommand::give))))
                .then(Commands.literal("unlock")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.literal("all").executes(ctx -> unlock(ctx, "all")))
                                .then(Commands.literal("level1").executes(ctx -> unlock(ctx, "level1")))
                                .then(Commands.literal("level2").executes(ctx -> unlock(ctx, "level2")))
                                .then(Commands.literal("dorai").executes(ctx -> unlock(ctx, "dorai")))))
                .then(Commands.literal("reset")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(HiraishinCommand::reset))));
    }

    private static int give(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
        for (ServerPlayer p : targets) {
            HiraishinAbilities.unlockAll(p);
            boolean ok = HiraishinAbilities.giveKit(p);
            if (!ok) {
                p.displayClientMessage(Component.translatable("msg.narutoto_hiraishin.kit_partial"), false);
            }
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.narutoto_hiraishin.give", targets.size()), true);
        return targets.size();
    }

    private static int unlock(CommandContext<CommandSourceStack> ctx, String part) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
        for (ServerPlayer p : targets) {
            if (part.equals("all")) {
                HiraishinAbilities.unlockAll(p);
            } else {
                HiraishinAbilities.unlockPart(p, part);
            }
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.narutoto_hiraishin.unlock", targets.size()), true);
        return targets.size();
    }

    private static int reset(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
        for (ServerPlayer p : targets) {
            HiraishinAbilities.reset(p);
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.narutoto_hiraishin.reset", targets.size()), true);
        return targets.size();
    }

    private HiraishinCommand() {
    }
}
