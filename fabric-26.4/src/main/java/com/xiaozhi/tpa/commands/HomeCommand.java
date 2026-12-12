package com.xiaozhi.tpa.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.xiaozhi.tpa.data.PlayerData;
import com.xiaozhi.tpa.util.HomePos;
import com.xiaozhi.tpa.util.SaveBackPosition;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.Collection;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class HomeCommand {

    public static final String DEFAULT_NAME = "home";

    private static final SuggestionProvider<CommandSourceStack> HOME_SUGGESTIONS = (context, builder) -> {
        ServerPlayer self = context.getSource().getPlayerOrException();
        ServerLevel level = self.level();
        Collection<String> names = PlayerData.get(level).getAllHomeNames(self.getUUID());
        return SuggestionContext.suggest(names.stream().map(StringArgumentType::escapeIfRequired), builder);
    };

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("home")
                .executes(ctx -> teleport(ctx.getSource(), DEFAULT_NAME))
                .then(argument("name", StringArgumentType.string())
                        .suggests(HOME_SUGGESTIONS)
                        .executes(ctx -> teleport(ctx.getSource(), ctx.getArgument("name", String.class)))));
    }

    private static int teleport(CommandSourceStack source, String name) throws CommandSyntaxException {
        ServerPlayer self = source.getPlayerOrException();
        ServerLevel level = self.level();

        HomePos home = PlayerData.get(level).getHomeAnywhere(self.getUUID(), name);
        if (home == null) {
            source.sendFailure(Component.literal(DEFAULT_NAME.equals(name) ? "§c你还没有设置默认家。请先使用 /sethome。" : "§c未找到家点 " + name + "。"));
            return 0;
        }

        ServerLevel targetLevel = self.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, home.identifier()));
        if (targetLevel == null) {
            source.sendFailure(Component.literal("§c家所在的维度不可用！"));
            return 0;
        }

        SaveBackPosition.save(self);
        if (!self.teleportTo(targetLevel, home.x, home.y, home.z, java.util.Set.of(), home.yaw, home.pitch, true)) {
            source.sendFailure(Component.literal("§c传送失败，请稍后重试。"));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("§a已返回家【" + name + "】。"), false);
        return 1;
    }
}
