package ro.blazemc.multiplescoreboards.format;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

/**
 * TAB-compatible + MiniMessage formatting engine used by titles, lines, animations and commands.
 */
public final class TextFormatter {

    private static final TextFormatter INSTANCE = new TextFormatter();
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private final HexColorParser hex = new HexColorParser();
    private final GradientParser gradient = new GradientParser();
    private final CustomGradientParser customGradient = new CustomGradientParser();
    private final ShadowParser shadow = new ShadowParser();
    private final LegacyColorParser legacy = new LegacyColorParser();
    private final MiniMessageParser miniMessage = new MiniMessageParser();
    private final FormattingCache cache = new FormattingCache(2048);

    private TextFormatter() {
    }

    public static TextFormatter instance() {
        return INSTANCE;
    }

    public Component format(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        Component cached = cache.get(input);
        if (cached != null) {
            return cached;
        }
        String mini = toMiniMessage(input);
        Component component = miniMessage.deserialize(mini);
        cache.put(input, component);
        return component;
    }

    public String toMiniMessage(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String text = hex.apply(input);
        text = gradient.apply(text);
        text = customGradient.apply(text);
        text = shadow.apply(text);
        text = legacy.apply(text);
        return text;
    }

    public String strip(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        return PLAIN.serialize(format(input));
    }

    public boolean isVisuallyEmpty(String input) {
        return strip(input).isBlank();
    }

    public FormattingCache cache() {
        return cache;
    }

    public ShadowParser shadowParser() {
        return shadow;
    }

    public MiniMessageParser miniMessageParser() {
        return miniMessage;
    }

    public void clearCache() {
        cache.clear();
    }
}
