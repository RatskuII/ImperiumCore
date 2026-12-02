package dev.RatFjc.ImperiumCore.modules.hexsigns;

import dev.RatFjc.ImperiumCore.extras.pairing.Pair;
import dev.RatFjc.ImperiumCore.init.HexSigns;
import dev.RatFjc.ImperiumCore.utility.LogUtil;
import dev.RatFjc.ImperiumCore.utility.TextUtil;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.*;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;

import java.util.*;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.awt.Color;

public class SignAlter extends AbstractTagHolder implements Listener {

    private final Pattern pattern = Pattern.compile("&([g-i])");
    private final Pattern compPattern = Pattern.compile("(?i)&([0-9a-ik-or])|(#[0-9a-f]{6})");

    @EventHandler
    public void onSignAlter(SignChangeEvent event) {
        List<Component> lines = event.lines();

        int set = lines.size();
        /*
        for (int i = 0; i < set; i++) {
            Component original = event.line(i);
            if (original == null) continue;

            Component result = TextUtil.toMiniMessage(original, resolvers);
            event.line(i, result);

        }

         */
        for (int i = 0; i < set; i++) {
            Component original = event.line(i);
            if (original == null) continue;

            String in = TextUtil.fromComponent(original);
            Component out;
            try {
                out = TextUtil.legacySection(buildLegacyColorString(in));
            } catch (Exception e) {
                LogUtil.log("Error while piping string through legacy component section: " + e.getMessage(), new HexSigns(), Level.WARNING, false);
                LogUtil.log("Using plaintext instead...", new HexSigns(), Level.WARNING, false);
                out = TextUtil.plainComponent(buildLegacyColorString(in));
            }
            Component result = TextUtil.legacyAmpersand(out);
            event.line(i, result);
        }
    }

    @EventHandler
    public void onMessage(AsyncChatEvent event) {

        Component message = event.message();
        Component result = TextUtil.legacyAmpersand(message);
        event.message(result);

    }

    private Component build(Component input) {
        Set<TextDecoration> initialDecor = input.decorations().entrySet().stream()
                .filter(obj -> obj.getValue() == TextDecoration.State.TRUE)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        Pair<TextColor, Set<TextDecoration>> style = new Pair<>(input.color(), initialDecor);
        String parser = TextUtil.fromComponent(input);
        Matcher matcher = compPattern.matcher(parser);

        TextComponent.Builder out = Component.text();
        int end = 0;

        while (matcher.find()) {
            if (matcher.start() > end) {
                String string = parser.substring(end, matcher.start());
                Component partial = Component.text(string);
                if (style.key() != null) partial = partial.color(style.key());
                if (!style.value().isEmpty()) partial = partial.decorate(style.value().toArray(new TextDecoration[0]));
                out.append(partial);
            }

            if (matcher.group(1) != null) {
                char obj = matcher.group(1).charAt(0);
                TextColor textColor = fromLegacy(obj);
                TextDecoration decoration = legacyFormat(obj);

                if (textColor != null) style = new Pair<>(textColor, style.value());
                if (decoration != null) {
                    Set<TextDecoration> decorations = new HashSet<>(style.value());
                    decorations.add(decoration);
                    style = new Pair<>(style.key(), decorations);
                }
                if (obj == 'r') style = new Pair<>(null, Set.of()); // reset
            } else if (matcher.group(2) != null) {
                style = new Pair<>(TextColor.fromHexString(matcher.group(2)), style.value());
            }

            end = matcher.end();
        }

        if (end < parser.length()) {
            String string = parser.substring(end);
            Component partial = Component.text(string);
            if (style.key() != null) partial = partial.color(style.key());
            if (!style.value().isEmpty()) partial = partial.decorate(style.value().toArray(new TextDecoration[0]));
            out.append(partial);
        }
        return out.build();
    }

    private TextColor fromLegacy(char key) {
        return switch (key) {
            // Default legacy colors
            case '0' -> NamedTextColor.BLACK;
            case '1' -> NamedTextColor.DARK_BLUE;
            case '2' -> NamedTextColor.DARK_GREEN;
            case '3' -> NamedTextColor.DARK_AQUA;
            case '4' -> NamedTextColor.DARK_RED;
            case '5' -> NamedTextColor.DARK_PURPLE;
            case '6' -> NamedTextColor.GOLD;
            case '7' -> NamedTextColor.GRAY;
            case '8' -> NamedTextColor.DARK_GRAY;
            case '9' -> NamedTextColor.BLUE;
            case 'a' -> NamedTextColor.GREEN;
            case 'b' -> NamedTextColor.AQUA;
            case 'c' -> NamedTextColor.RED;
            case 'd' -> NamedTextColor.LIGHT_PURPLE;
            case 'e' -> NamedTextColor.YELLOW;
            case 'f' -> NamedTextColor.WHITE;

            // Additional colors
            case 'g' -> TextColor.color(0x6A4439);
            case 'h' -> TextColor.color(0x7582AE);
            case 'i' -> TextColor.color(0xD6D39A);
            default -> null;
        };
    }

    private TextDecoration legacyFormat(char key) {
        return switch (key) {
            case 'k' -> TextDecoration.OBFUSCATED;
            case 'l' -> TextDecoration.BOLD;
            case 'm' -> TextDecoration.STRIKETHROUGH;
            case 'n' -> TextDecoration.UNDERLINED;
            case 'o' -> TextDecoration.ITALIC;
            default -> null;
        };
    }

    /**
     * Registers an additional color to the index.
     * @param text The text being modified
     * @param color The color, which should be a valid rgb color.
     * @param data The set of characters that will transcribe this color to the text.
     * @return The new text
     */
    private String register(String text, String color, CharSequence data) {
        // replace the translation code with the hex color
        // then use pattern to process hex color
        // ???
        // profit
        if (color.startsWith("#") && color.length() == 7) if (text.contains(data)) {
            text = text.replace(data, color);
            return text;
        }
        return text;
    }

    // LEGACY METHODS

    // im gonna try to use java.awt.Color to parse the ChatColor thing instead of the string itself
    // hopefully that works
    @SuppressWarnings("deprecation")
    private String buildLegacyColorString(String text) {
        Map<String, Color> colorMap = Map.of(
                "&g", new Color(0x6A4439),
                "&h", new Color(0x7582AE),
                "&i", new Color(0xD6D39A)
        );

        Matcher matcher = pattern.matcher(text);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            // NEW

            String parsed = matcher.group();
            try {

                // Check if the specific pattern is stored in the map
                Color color = colorMap.get(parsed);

                if (color != null) {
                    // Put the color in front if it's available
                    matcher.appendReplacement(out, Matcher.quoteReplacement(ChatColor.of(color).toString()));
                } else {
                    // If it's not available, then some other pattern was used, likely a default mojang legacy color
                    // let bukkit figure it out
                    LogUtil.debug("Color null/not found, switching to default colors", new HexSigns());
                    matcher.appendReplacement(out, Matcher.quoteReplacement(ChatColor.of(parsed).toString()));
                }
            } catch (Exception exception) {
                LogUtil.log("Could not match this color (error below): " + exception.getMessage(), new HexSigns(), Level.WARNING, false);
                matcher.appendReplacement(out, Matcher.quoteReplacement(parsed));
            }
        }
        matcher.appendTail(out);
        return out.toString();
    }

    @Deprecated
    private Component build(String input) {
        Matcher matcher = compPattern.matcher(input);
        Pair<TextColor, TextDecoration> style = Pair.empty();

        TextComponent.Builder out = Component.text();
        int end = 0;

        while (matcher.find()) {
            if (matcher.start() > end) {
                String string = input.substring(end, matcher.start());
                Component partial = Component.text(string);
                if (style.key() != null) partial = partial.color(style.key());
                if (style.value() != null) partial = partial.decorate(style.value());
                out.append(partial);
            }

            if (matcher.group(1) != null) {
                char obj = matcher.group(1).charAt(0);
                style = new Pair<>(fromLegacy(obj), legacyFormat(obj));
            }
            else if (matcher.group(2) != null) style = new Pair<>(TextColor.fromHexString(matcher.group(2)), style.value());

            end = matcher.end();
        }
        if (end < input.length()) {
            String string = input.substring(end);
            Component partial = Component.text(string);
            if (style.key() != null) partial = partial.color(style.key());
            if (style.value() != null) partial = partial.decorate(style.value());
            out.append(partial);
        }

        return out.build();
    }
}
