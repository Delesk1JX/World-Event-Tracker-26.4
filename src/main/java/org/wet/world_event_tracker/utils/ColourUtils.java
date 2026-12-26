package org.wet.world_event_tracker.utils;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;

public class ColourUtils {
    public static Style GREEN = getColourStyle(ChatFormatting.GREEN);
    public static Style RED = getColourStyle(ChatFormatting.RED);
    public static Style YELLOW = getColourStyle(ChatFormatting.YELLOW);
    public static Style GOLD = getColourStyle(ChatFormatting.GOLD);
    public static Style AQUA = getColourStyle(ChatFormatting.AQUA);
    public static Style LIGHT_PURPLE = getColourStyle(ChatFormatting.LIGHT_PURPLE);

    public static Style getColourStyle(ChatFormatting formatting) {
        return Style.EMPTY.withColor(formatting);
    }

}
