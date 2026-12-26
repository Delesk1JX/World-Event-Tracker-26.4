package org.wet.world_event_tracker.utils.type;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.wet.world_event_tracker.utils.text.TextUtils;
import org.wet.world_event_tracker.utils.text.type.TextParseOptions;

public enum Prepend {
    DEFAULT(Component.literal("[World Event Tracker] ").setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD))),
    EMPTY(Component.empty()),
    WE(
            Component.literal("\uDAFF\uDFFC\uE00D\uDAFF\uDFFF\uE002\uDAFF\uDFFE ")
                    .setStyle(Style.EMPTY
                            .withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("minecraft", "chat/prefix")))
                            .withColor(ChatFormatting.DARK_AQUA)
                    ),

            Component.literal("\uDAFF\uDFFC\uE001\uDB00\uDC06 ")
                    .setStyle(Style.EMPTY
                            .withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("minecraft", "chat/prefix")))
                            .withColor(ChatFormatting.DARK_AQUA)
                    )
    );

    public static String lastBadge = "";
    public static int linesSinceBadge = 0;
    private final MutableComponent prepend;
    private final MutableComponent blockIndicator;

    Prepend(MutableComponent prepend) {
        this.prepend = prepend;
        this.blockIndicator = prepend;
    }


    Prepend(MutableComponent prepend, MutableComponent blockIndicator) {
        this.prepend = prepend;
        this.blockIndicator = blockIndicator;
    }

    public MutableComponent get() {
        if (lastBadge.equals(TextUtils.parseStyled(prepend, TextParseOptions.DEFAULT)) && linesSinceBadge < 18)
            return blockIndicator.copy();
        else {
            lastBadge = TextUtils.parseStyled(prepend, TextParseOptions.DEFAULT);
            linesSinceBadge = 0;
            return prepend.copy();
        }
    }

    public MutableComponent getWithStyle(Style style) {
        MutableComponent prependWithStyle = TextUtils.fillStyle(prepend.copy(), style);
        if (lastBadge.equals(TextUtils.parseStyled(prependWithStyle, TextParseOptions.DEFAULT)) && linesSinceBadge < 18)
            return TextUtils.fillStyle(blockIndicator.copy(), style);
        else {
            lastBadge = TextUtils.parseStyled(prependWithStyle, TextParseOptions.DEFAULT);
            linesSinceBadge = 0;
            return prependWithStyle;
        }
    }
}
