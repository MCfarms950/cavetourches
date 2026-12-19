package com.example.cavetorches;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;

public final class ModCommands {
    private ModCommands() {}

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                register(dispatcher));
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cavetorches")
                .executes(context -> run(context.getSource(), TorchPlacer.DEFAULT_RADIUS))
                .then(Commands.argument("radius", IntegerArgument.integer(
                                TorchPlacer.MIN_RADIUS, TorchPlacer.MAX_RADIUS))
                        .executes(context -> run(
                                context.getSource(),
                                IntegerArgument.getInteger(context, "radius")
                        )))
        );
    }

    private static int run(CommandSourceStack source, int radius) {
        return TorchPlacer.placeTorches(source, radius) ? 1 : 0;
    }
}
