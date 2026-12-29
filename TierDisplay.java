package id.tierdisplay;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public class TierDisplay implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        TierConfig.load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher.register(
                literal("tier")
                        // /tier set <player> <mode> <tier>
                        .then(literal("set").then(player().then(mode().then(tier().executes(c -> {
                            String name = arg(c, "player");
                            return put(c, TierConfig.get().players.computeIfAbsent(key(name), k -> new LinkedHashMap<>()), name);
                        })))))
                        // /tier self <mode> <tier>
                        .then(literal("self").then(mode().then(tier().executes(c ->
                                put(c, TierConfig.get().self, "kamu")))))
                        // /tier all <mode> <tier>
                        .then(literal("all").then(mode().then(tier().executes(c ->
                                put(c, TierConfig.get().all, "semua player lain")))))
                        .then(literal("remove")
                                .then(literal("self").executes(c -> {
                                    TierConfig.get().self.clear();
                                    return done(c, "Tier kamu dihapus");
                                }))
                                .then(literal("all").executes(c -> {
                                    TierConfig.get().all.clear();
                                    return done(c, "Tier default semua player dihapus");
                                }))
                                .then(literal("player").then(player().executes(c -> {
                                    TierConfig.get().players.remove(key(arg(c, "player")));
                                    return done(c, "Tier " + arg(c, "player") + " dihapus");
                                }))))
                        // /tier show <auto|mode>
                        .then(literal("show").then(argument("mode", StringArgumentType.word())
                                .suggests((c, b) -> {
                                    List<String> options = new ArrayList<>(TierFormat.MODES.keySet());
                                    options.add("auto");
                                    return SharedSuggestionProvider.suggest(options, b);
                                })
                                .executes(c -> {
                                    String m = key(arg(c, "mode"));
                                    if (!m.equals("auto") && !TierFormat.MODES.containsKey(m)) return fail(c, "Mode tidak dikenal: " + m);
                                    TierConfig.get().shownMode = m;
                                    return done(c, "Mode ditampilkan: " + m);
                                })))
                        .then(literal("toggle").executes(c -> {
                            TierConfig cfg = TierConfig.get();
                            cfg.enabled = !cfg.enabled;
                            return done(c, "Tier Display " + (cfg.enabled ? "ON" : "OFF"));
                        }))
                        .then(literal("list").executes(c -> {
                            TierConfig cfg = TierConfig.get();
                            say(c, "Kamu: " + cfg.self);
                            say(c, "Semua player lain: " + cfg.all);
                            cfg.players.forEach((n, t) -> say(c, n + ": " + t));
                            return 1;
                        }))
                        .then(literal("reload").executes(c -> {
                            if (!TierConfig.load()) return fail(c, "Config rusak, cek tierdisplay.json");
                            say(c, "Config dimuat ulang");
                            return 1;
                        }))
        ));
    }

    private static RequiredArgumentBuilder<FabricClientCommandSource, String> player() {
        SuggestionProvider<FabricClientCommandSource> names =
                (c, b) -> SharedSuggestionProvider.suggest(c.getSource().getOnlinePlayerNames(), b);
        return argument("player", StringArgumentType.word()).suggests(names);
    }

    private static RequiredArgumentBuilder<FabricClientCommandSource, String> mode() {
        return argument("mode", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(TierFormat.MODES.keySet(), b));
    }

    private static RequiredArgumentBuilder<FabricClientCommandSource, String> tier() {
        return argument("tier", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(TierFormat.TIERS, b));
    }

    private static int put(CommandContext<FabricClientCommandSource> c, Map<String, String> target, String who) {
        String mode = key(arg(c, "mode"));
        String tier = arg(c, "tier").toUpperCase(Locale.ROOT);
        if (!TierFormat.MODES.containsKey(mode) || !TierFormat.TIERS.contains(tier)) {
            TierConfig.get().players.values().removeIf(Map::isEmpty);
            return fail(c, "Mode/tier salah. Tekan TAB untuk melihat pilihan.");
        }
        target.put(mode, tier);
        return done(c, who + " -> " + mode + " " + tier);
    }

    private static String arg(CommandContext<FabricClientCommandSource> c, String name) {
        return StringArgumentType.getString(c, name);
    }

    private static String key(String s) {
        return s.toLowerCase(Locale.ROOT);
    }

    private static void say(CommandContext<FabricClientCommandSource> c, String text) {
        c.getSource().sendFeedback(Component.literal("[Tier] " + text).withStyle(ChatFormatting.AQUA));
    }

    private static int done(CommandContext<FabricClientCommandSource> c, String text) {
        TierConfig.save();
        say(c, text);
        return 1;
    }

    private static int fail(CommandContext<FabricClientCommandSource> c, String text) {
        c.getSource().sendError(Component.literal("[Tier] " + text));
        return 0;
    }
}
