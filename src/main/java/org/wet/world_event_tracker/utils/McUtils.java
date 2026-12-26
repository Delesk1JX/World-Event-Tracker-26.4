package org.wet.world_event_tracker.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.wet.world_event_tracker.World_event_tracker;
import org.wet.world_event_tracker.mc.mixin.accessors.ChatHudAccessorInvoker;
import org.wet.world_event_tracker.utils.text.TextUtils;
import org.wet.world_event_tracker.utils.type.Prepend;

public class McUtils {
    public static String devName = "Samuelblue123";

    public static String playerName() {
        if (World_event_tracker.isDevelopment()) return devName;
        if (player() != null) {
            return player().getName().getString();
        }
        return mc().getUser().getName();
    }

    public static LocalPlayer player() {
        return mc().player;
    }

    public static Minecraft mc() {
        return Minecraft.getInstance();
    }

    public static void sendLocalMessage(Component message, MutableComponent prepend, boolean wynncraftStyle) {
        if (player() == null) {
            World_event_tracker.LOGGER.error("Tried to send local message but player was null.");
            return;
        }
        ChatComponent chatHud = Minecraft.getInstance().gui.hud.getChat();
        ChatHudAccessorInvoker chatHudAccessorInvoker = (ChatHudAccessorInvoker) chatHud;
        Component withPrepend = Component.empty().append(prepend).append(message);
        if (wynncraftStyle) withPrepend = TextUtils.toBlockMessage(withPrepend, prepend.getStyle());
        Prepend.linesSinceBadge += Minecraft.getInstance().font.split(withPrepend, chatHudAccessorInvoker.invokeGetWidth())
                .size();
        player().sendSystemMessage(withPrepend);
    }
}
