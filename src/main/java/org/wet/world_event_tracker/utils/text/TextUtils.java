package org.wet.world_event_tracker.utils.text;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Unit;
import org.wet.world_event_tracker.mc.mixin.accessors.ChatHudAccessorInvoker;
import org.wet.world_event_tracker.utils.text.type.TextParseOptions;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class TextUtils {
    private static final Pattern BLOCK_MARKER_PATTERN = Pattern.compile("^(\u00A7.)?\uDAFF\uDFFC\uE001\uDB00\uDC06(\u00A7.)?$");
    private static final String LEGACY_COLOR_CODES = "0123456789abcdef";

    public static String parseStyled(FormattedText text, TextParseOptions options) {
        TextVisitors.first = true;
        TextVisitors.options = options;
        TextVisitors.currentVisit = new StringBuilder();
        text.visitWithoutResult(TextVisitors.STYLED_VISITOR, Style.EMPTY);
        return TextVisitors.currentVisit.toString();
    }

    public static String parsePlain(FormattedText text) {
        TextVisitors.currentVisit = new StringBuilder();
        text.visitWithoutResult(TextVisitors.PLAIN_VISITOR, Style.EMPTY);
        return TextVisitors.currentVisit.toString();
    }

    public static Component stringVisitableToText(FormattedText visitable) {
        MutableComponent out = Component.empty();
        visitable.visitWithoutResult((style, asString) -> {
            out.append(Component.literal(asString).setStyle(style));
            return Optional.empty();
        }, Style.EMPTY);
        return out;
    }

    /**
     * Emulates the old {@code MutableText.fillStyle(Style)} behaviour: attributes already set on
     * the component are kept, missing attributes are filled from the parent style.
     */
    public static MutableComponent fillStyle(MutableComponent component, Style parentStyle) {
        component.setStyle(component.getStyle().applyTo(parentStyle));
        return component;
    }

    public static Component toBlockMessage(Component text, Style prependStyle) {
        Minecraft client = Minecraft.getInstance();
        ChatComponent chatHud = client.gui.hud.getChat();
        ChatHudAccessorInvoker chatHudAccessorInvoker = (ChatHudAccessorInvoker) chatHud;
        List<FormattedText> lines = client.font.getSplitter().splitLines(text, chatHudAccessorInvoker.invokeGetWidth(), text.getStyle());
        MutableComponent out = Component.empty();
        for (int i = 0; i < lines.size(); ++i) {
            if (i > 0) out.append("\n");
            out.append(stringVisitableToText(lines.get(i)));
        }
        return out;
    }

    static class TextVisitors {
        static StringBuilder currentVisit;
        public static final FormattedText.StyledContentConsumer<Unit> PLAIN_VISITOR = (style, asString) -> {
            currentVisit.append(asString.replaceAll("\u00A7.", ""));
            return Optional.empty();
        };
        static boolean first = false;
        static boolean afterBlockMarker;
        static TextParseOptions options;
        public static final FormattedText.StyledContentConsumer<Unit> STYLED_VISITOR = (style, asString) -> {

            handleStyles(style, asString);

            return Optional.empty();
        };

        private static void handleStyles(Style style, String asString) {
            if (BLOCK_MARKER_PATTERN.matcher(asString).find() && !first) {
                afterBlockMarker = true;
                return;
            }
            if (!afterBlockMarker) {
                TextColor color = style.getColor();
                if (color != null) {
                    char colorCode = '0';
                    ChatFormatting[] formats = ChatFormatting.values();
                    for (int i = 0; i < LEGACY_COLOR_CODES.length() && i < formats.length; i++) {
                        TextColor legacy = TextColor.fromLegacyFormat(formats[i]);
                        if (legacy != null && legacy.getValue() == color.getValue()) {
                            colorCode = LEGACY_COLOR_CODES.charAt(i);
                            break;
                        }
                    }
                    TextVisitors.currentVisit.append(options.formatCode).append(colorCode);
                }
                if (style.isBold()) {
                    TextVisitors.currentVisit.append(options.formatCode).append('l');
                }
                if (style.isItalic()) {
                    TextVisitors.currentVisit.append(options.formatCode).append('o');
                }
                if (style.isUnderlined()) {
                    TextVisitors.currentVisit.append(options.formatCode).append('n');
                }
                if (style.isStrikethrough()) {
                    TextVisitors.currentVisit.append(options.formatCode).append('m');
                }
                if (style.isObfuscated()) {
                    TextVisitors.currentVisit.append(options.formatCode).append('k');
                }
            } else {
                afterBlockMarker = false;
                asString = asString.substring(1);
            }
            TextVisitors.currentVisit.append(asString.replaceAll("\\n", options.newline)
                    .replaceAll("\u00A7", options.formatCode));
            if (first) first = false;
        }
    }
}
