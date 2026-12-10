package com.uravgcode.modernessentials.placeholder;

import com.uravgcode.modernessentials.module.NicknameModule;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.TagPattern;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.object.ObjectContents;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;
import java.util.function.Supplier;

public final class Placeholders {
    private Placeholders() {
    }

    private static final TagResolver internalGlobalPlaceholders = TagResolver.resolver(
        globalPlaceholder("online", () -> Bukkit.getOnlinePlayers().size()),
        globalPlaceholder("online_max", Bukkit::getMaxPlayers),
        globalPlaceholder("version", Bukkit::getMinecraftVersion),
        TagResolver.resolver("time", (arguments, context) -> {
            final var format = arguments.popOr("format expected").value();
            return Tag.selfClosingInserting(context.deserialize(DateTimeFormatter.ofPattern(format).format(LocalDateTime.now())));
        })
    );

    private static final TagResolver internalAudiencePlaceholders = TagResolver.resolver(
        audiencePlaceholder("player", player -> player.name().hoverEvent(player)),
        audiencePlaceholder("displayname", Player::displayName),
        audiencePlaceholder("nickname", NicknameModule::nickname),
        audiencePlaceholder("uuid", Player::getUniqueId),
        audiencePlaceholder("ping", Player::getPing),
        audiencePlaceholder("health", player -> Math.round(player.getHealth())),
        audiencePlaceholder("world", player -> player.getWorld().getName()),
        audiencePlaceholder("player_head", player -> Component.object(ObjectContents.playerHead(player)))
    );

    public static TagResolver globalPlaceholders() {
        try {
            return TagResolver.resolver(
                io.github.miniplaceholders.api.MiniPlaceholders.audiencePlaceholders(),
                internalGlobalPlaceholders
            );
        } catch (NoClassDefFoundError | NoSuchMethodError e) {
            return internalGlobalPlaceholders;
        }
    }

    public static TagResolver audiencePlaceholders() {
        try {
            return TagResolver.resolver(
                io.github.miniplaceholders.api.MiniPlaceholders.audiencePlaceholders(),
                internalAudiencePlaceholders
            );
        } catch (NoClassDefFoundError | NoSuchMethodError e) {
            return internalAudiencePlaceholders;
        }
    }

    private static TagResolver globalPlaceholder(@TagPattern @NotNull String name, @NotNull Supplier<?> supplier) {
        return TagResolver.resolver(name, (arguments, context) ->
            Tag.selfClosingInserting(toComponent(supplier.get(), arguments, context))
        );
    }

    private static TagResolver audiencePlaceholder(@TagPattern @NotNull String name, @NotNull Function<Player, ?> handler) {
        return TagResolver.resolver(name, (arguments, context) -> {
            final var player = context.targetAsType(Player.class);
            return Tag.selfClosingInserting(toComponent(handler.apply(player), arguments, context));
        });
    }

    private static Component toComponent(Object value, ArgumentQueue arguments, Context context) {
        return switch (value) {
            case Component component -> component;
            case Number number -> formatNumber(number, arguments, context);
            case null, default -> Component.text(String.valueOf(value));
        };
    }

    private static Component formatNumber(Number number, ArgumentQueue arguments, Context context) {
        final var value = number.toString();
        final var width = arguments.hasNext() ? arguments.pop().asInt().orElse(0) : 0;
        final var fill = arguments.hasNext() ? arguments.pop().value() : " ";

        return Component.text(fill.repeat(Math.max(0, width - value.length())) + value);
    }
}
