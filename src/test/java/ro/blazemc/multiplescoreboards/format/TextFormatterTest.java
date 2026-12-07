package ro.blazemc.multiplescoreboards.format;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.blazemc.multiplescoreboards.scoreboard.LineTemplate;
import ro.blazemc.multiplescoreboards.util.ColorUtil;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextFormatterTest {

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();
    private TextFormatter formatter;

    @BeforeEach
    void setUp() {
        formatter = TextFormatter.instance();
        formatter.clearCache();
    }

    @Test
    void legacyColors() {
        Component component = formatter.format("&aHello &cWorld");
        assertEquals("Hello World", PLAIN.serialize(component));
        assertFalse(PLAIN.serialize(component).contains("&"));
        assertTrue(usesColor(component, NamedTextColor.GREEN) || usesColor(component, TextColor.color(0x55FF55)));
    }

    @Test
    void hexColorsAllTabForms() {
        String expected = "Green";
        assertEquals(expected, PLAIN.serialize(formatter.format("<#00FF00>Green</#00FF00>")));
        assertEquals(expected, PLAIN.serialize(formatter.format("&#00FF00Green")));
        assertEquals(expected, PLAIN.serialize(formatter.format("{#00FF00}Green")));
        assertEquals(expected, PLAIN.serialize(formatter.format("#<00FF00>Green")));
        assertEquals(expected, PLAIN.serialize(formatter.format("#00FF00Green")));
        assertEquals(expected, PLAIN.serialize(formatter.format("&x&0&0&F&F&0&0Green")));
        assertTrue(usesApproximateGreen(formatter.format("<#00FF00>Green</#00FF00>")));
    }

    @Test
    void twoColorGradients() {
        assertGradient("BlazeMC", formatter.format("<#00FF00>BlazeMC</#FF0000>"));
        assertGradient("BlazeMC", formatter.format("{#00FF00>}BlazeMC{#FF0000<}"));
        assertGradient("BlazeMC", formatter.format("<$#00FF00>BlazeMC<$#FF0000>"));
        Set<Integer> colors = collectColors(formatter.format("<#00FF00>BlazeMC</#FF0000>"));
        assertTrue(colors.size() >= 2, "two-color gradient should interpolate more than one color");
    }

    @Test
    void multiColorGradients() {
        Component component = formatter.format("<gradient:#00FF00:#00FFFF:#0000FF>BlazeMC Network</gradient>");
        assertEquals("BlazeMC Network", PLAIN.serialize(component));
        assertFalse(PLAIN.serialize(component).contains("gradient"));
        Set<Integer> colors = collectColors(component);
        assertTrue(colors.size() >= 2, "custom gradient must interpolate across stops");

        Component welcome = formatter.format("<gradient:#FF0000:#FF8800:#FFFF00:#00FF00>Welcome to BlazeMC!</gradient>");
        assertEquals("Welcome to BlazeMC!", PLAIN.serialize(welcome));
        assertTrue(collectColors(welcome).size() >= 2);
    }

    @Test
    void nestedTags() {
        Component component = formatter.format("<white><bold>Blaze</bold><italic>MC</italic></white>");
        assertEquals("BlazeMC", PLAIN.serialize(component));
        assertTrue(hasDecoration(component, TextDecoration.BOLD));
        assertTrue(hasDecoration(component, TextDecoration.ITALIC));
    }

    @Test
    void shadowTagsUseComponentShadow() {
        assertTrue(formatter.miniMessageParser().shadowSupported());
        Component component = formatter.format("<shadow:black:1><white>&lBlazeMC</white></shadow>");
        assertEquals("BlazeMC", PLAIN.serialize(component));
        ShadowColor shadow = findShadow(component);
        assertNotNull(shadow, "shadow must be applied as a component property, not fake characters");
        assertEquals(0xFF000000, shadow.value());

        Component hex = formatter.format("<shadow:#000000:0.5>Hello</shadow>");
        assertNotNull(findShadow(hex));
        assertEquals("Hello", PLAIN.serialize(hex));
    }

    @Test
    void invalidTagsDoNotCrashOrLeak() {
        Component invalidHex = formatter.format("#GGGGGG leftover");
        assertEquals("#GGGGGG leftover", PLAIN.serialize(invalidHex));

        Component invalidShadow = formatter.format("<shadow:not-a-color:1>Keep</shadow>");
        assertEquals("Keep", PLAIN.serialize(invalidShadow));
        assertFalse(PLAIN.serialize(invalidShadow).contains("<shadow"));

        Component invalidGradient = formatter.format("<gradient:#ZZZZZZ>Nope</gradient>");
        assertEquals("Nope", PLAIN.serialize(invalidGradient));
        assertFalse(PLAIN.serialize(invalidGradient).contains("<gradient"));
    }

    @Test
    void placeholderInsideGradient() {
        String resolved = "<white>Welcome, <gradient:#00FF00:#00FFFF>Steve</gradient></white>";
        Component component = formatter.format(resolved);
        assertEquals("Welcome, Steve", PLAIN.serialize(component));
        assertFalse(PLAIN.serialize(component).contains("%player%"));
        assertFalse(PLAIN.serialize(component).contains("gradient"));
        assertTrue(collectColors(component).size() >= 2);
    }

    @Test
    void animationFramesWithGradients() {
        String frame1 = "<gradient:#00FF00:#00FFFF>Welcome!</gradient>";
        String frame2 = "<gradient:#00FFFF:#0000FF>Welcome!</gradient>";
        Component first = formatter.format(frame1);
        Component second = formatter.format(frame2);
        assertEquals("Welcome!", PLAIN.serialize(first));
        assertEquals("Welcome!", PLAIN.serialize(second));
        assertNotEquals(collectColors(first), collectColors(second));
        assertEquals(first, formatter.format(frame1), "unchanged animation frames must hit the formatting cache");
    }

    @Test
    void unicodeText() {
        Component component = formatter.format("<gradient:#FF0000:#0000FF>BlazeMC 网络 🔥</gradient>");
        assertEquals("BlazeMC 网络 🔥", PLAIN.serialize(component));
        assertFalse(PLAIN.serialize(component).contains("<"));
    }

    @Test
    void scoreboardUpdatesOnlyWhenTextChanges() {
        LineTemplate template = LineTemplate.parse("<white>Welcome, <gradient:#00FF00:#00FFFF>%player%</gradient></white>");
        String steve = template.left().replace("%player%", "Steve");
        String alex = template.left().replace("%player%", "Alex");
        Component first = ColorUtil.parse(steve);
        Component same = ColorUtil.parse(steve);
        Component changed = ColorUtil.parse(alex);
        assertEquals(first, same);
        assertEquals("Welcome, Steve", PLAIN.serialize(first));
        assertEquals("Welcome, Alex", PLAIN.serialize(changed));
        assertNotEquals(PLAIN.serialize(first), PLAIN.serialize(changed));
        assertFalse(PLAIN.serialize(first).contains("<white>"));
        assertTrue(formatter.cache().size() >= 1);
    }

    private static void assertGradient(String expected, Component component) {
        assertEquals(expected, PLAIN.serialize(component));
        assertFalse(PLAIN.serialize(component).contains("<#"));
        assertFalse(PLAIN.serialize(component).contains("gradient"));
    }

    private static boolean usesApproximateGreen(Component component) {
        for (int rgb : collectColors(component)) {
            int green = (rgb >> 8) & 0xFF;
            int red = (rgb >> 16) & 0xFF;
            if (green > red) {
                return true;
            }
        }
        return false;
    }

    private static boolean usesColor(Component component, TextColor expected) {
        return collectColors(component).contains(expected.value());
    }

    private static boolean hasDecoration(Component component, TextDecoration decoration) {
        if (component.decoration(decoration) == TextDecoration.State.TRUE) {
            return true;
        }
        for (Component child : component.children()) {
            if (hasDecoration(child, decoration)) {
                return true;
            }
        }
        return false;
    }

    private static ShadowColor findShadow(Component component) {
        if (component.style().shadowColor() != null) {
            return component.style().shadowColor();
        }
        for (Component child : component.children()) {
            ShadowColor nested = findShadow(child);
            if (nested != null) {
                return nested;
            }
        }
        return null;
    }

    private static Set<Integer> collectColors(Component component) {
        Set<Integer> colors = new LinkedHashSet<>();
        collect(component, colors);
        return colors;
    }

    private static void collect(Component component, Set<Integer> colors) {
        TextColor color = component.color();
        if (color != null) {
            colors.add(color.value());
        }
        if (component instanceof TextComponent text && !text.content().isEmpty() && color != null) {
            colors.add(color.value());
        }
        for (Component child : component.children()) {
            collect(child, colors);
        }
    }
}
