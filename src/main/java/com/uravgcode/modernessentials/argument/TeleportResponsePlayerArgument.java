package com.uravgcode.modernessentials.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uravgcode.modernessentials.exception.BadSourceException;
import com.uravgcode.modernessentials.exception.RequiresPlayerException;
import com.uravgcode.modernessentials.module.TeleportRequestModule;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import java.util.concurrent.CompletableFuture;

@NullMarked
public final class TeleportResponsePlayerArgument extends OtherPlayerArgument {
    private static final SimpleCommandExceptionType INVALID_TARGET = new SimpleCommandExceptionType(() -> "You don't have a pending teleport request from that player");

    @Override
    public <S> Player parse(StringReader reader, S source) throws CommandSyntaxException {
        final var target = super.parse(reader, source);
        if (!(source instanceof CommandSourceStack stack)) throw new BadSourceException();
        if (!(stack.getExecutor() instanceof Player player)) throw new RequiresPlayerException();
        if (!TeleportRequestModule.getPendingSenders(player.getUniqueId()).contains(target.getUniqueId())) throw INVALID_TARGET.create();
        return target;
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        if (!(context.getSource() instanceof CommandSourceStack stack) || !(stack.getExecutor() instanceof Player player)) {
            return Suggestions.empty();
        }

        final var server = player.getServer();
        final var remaining = builder.getRemainingLowerCase();
        final var pending = TeleportRequestModule.getPendingSenders(player.getUniqueId());

        for (final var uuid : pending) {
            final var sender = server.getPlayer(uuid);
            if (sender == null) continue;

            final var name = sender.getName();
            if (name.toLowerCase().startsWith(remaining)) {
                builder.suggest(name);
            }
        }

        return builder.buildFuture();
    }
}
