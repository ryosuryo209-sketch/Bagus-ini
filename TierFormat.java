package id.tierdisplay;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class TierFormat {
    /** Urut dari terendah ke tertinggi. */
    public static final List<String> TIERS = List.of(
            "LT5", "HT5", "LT4", "HT4", "LT3", "HT3", "LT2", "HT2", "LT1", "HT1");

    /** mode -> item yang dipakai sebagai ikon. */
    public static final Map<String, String> MODES = new LinkedHashMap<>();
    static {
        MODES.put("mace", "mace");
        MODES.put("sword", "diamond_sword");
        MODES.put("axe", "diamond_axe");
        MODES.put("vanilla", "end_crystal");
        MODES.put("pot", "splash_potion");
        MODES.put("nethop", "netherite_helmet");
        MODES.put("smp", "ender_pearl");
        MODES.put("uhc", "golden_apple");
    }

    private static final Map<String, Component> ICONS = new HashMap<>();

    public static Component decorate(String name, Component original) {
        TierConfig cfg = TierConfig.get();
        if (!cfg.enabled || name == null || original == null) return original;

        Map<String, String> own;
        Map<String, String> fallback = Map.of();
        if (name.equalsIgnoreCase(Minecraft.getInstance().getUser().getName())) {
            own = cfg.self;
        } else {
            own = cfg.players.getOrDefault(name.toLowerCase(Locale.ROOT), Map.of());
            fallback = cfg.all;
        }

        String mode = cfg.shownMode;
        String tier;
        if (mode.equals("auto")) {
            Map<String, String> source = own.isEmpty() ? fallback : own;
            mode = null;
            tier = null;
            for (Map.Entry<String, String> e : source.entrySet()) {
                if (tier == null || TIERS.indexOf(e.getValue()) > TIERS.indexOf(tier)) {
                    mode = e.getKey();
                    tier = e.getValue();
                }
            }
        } else {
            tier = own.getOrDefault(mode, fallback.get(mode));
        }
        if (tier == null || !MODES.containsKey(mode)) return original;

        return Component.empty()
                .append(icon(mode))
                .append(Component.literal(" " + tier).withStyle(color(tier), ChatFormatting.BOLD))
                .append(Component.literal(" | ").withStyle(ChatFormatting.DARK_GRAY))
                .append(original);
    }

    public static ChatFormatting color(String tier) {
        return switch (tier.charAt(2)) {
            case '1' -> ChatFormatting.RED;
            case '2' -> ChatFormatting.GOLD;
            case '3' -> ChatFormatting.YELLOW;
            case '4' -> ChatFormatting.GREEN;
            default -> ChatFormatting.GRAY;
        };
    }

    /** Ikon item asli Minecraft (komponen "object"), tanpa resource pack. */
    private static Component icon(String mode) {
        return ICONS.computeIfAbsent(mode, m -> {
            JsonObject json = new JsonObject();
            json.addProperty("atlas", "minecraft:items");
            json.addProperty("sprite", "minecraft:item/" + MODES.get(m));
            MutableComponent fallback = Component.literal("[" + m + "]").withStyle(ChatFormatting.WHITE);
            return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, json)
                    .result()
                    .map(c -> (Component) c.copy().withStyle(ChatFormatting.WHITE))
                    .orElse(fallback);
        });
    }

    private TierFormat() {}
}
