package ro.blazemc.multiplescoreboards.format;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;

/**
 * Deserializes MiniMessage, including nested color/decoration tags, multi-stop gradients
 * and Adventure {@code <shadow>} tags (real component shadow, not fake characters).
 */
public final class MiniMessageParser {

    private final MiniMessage miniMessage;

    public MiniMessageParser() {
        MiniMessage built;
        try {
            built = MiniMessage.builder()
                    .tags(StandardTags.defaults())
                    .strict(false)
                    .build();
        } catch (Throwable ignored) {
            built = MiniMessage.miniMessage();
        }
        this.miniMessage = built;
        if (!shadowSupported()) {
            throw new IllegalStateException(
                    "Paper/Adventure on this server does not expose MiniMessage <shadow> / ShadowColor. "
                            + "Shadow formatting cannot be approximated; use a Paper 26.1.2+ build.");
        }
    }

    public Component deserialize(String miniMessageText) {
        if (miniMessageText == null || miniMessageText.isEmpty()) {
            return Component.empty();
        }
        try {
            return miniMessage.deserialize(miniMessageText);
        } catch (Exception exception) {
            try {
                return MiniMessage.miniMessage().deserialize(miniMessageText);
            } catch (Exception ignored) {
                return Component.text(miniMessageText);
            }
        }
    }

    public boolean shadowSupported() {
        try {
            StandardTags.shadowColor();
            Class.forName("net.kyori.adventure.text.format.ShadowColor");
            return true;
        } catch (Throwable missing) {
            return false;
        }
    }

    public MiniMessage miniMessage() {
        return miniMessage;
    }
}
