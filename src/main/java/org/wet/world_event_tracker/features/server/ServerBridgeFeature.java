package org.wet.world_event_tracker.features.server;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import org.wet.world_event_tracker.World_event_tracker;
import org.wet.world_event_tracker.components.Feature;
import org.wet.world_event_tracker.components.Managers;
import org.wet.world_event_tracker.handlers.chat.event.ChatMessageReceived;
import org.wet.world_event_tracker.handlers.server.event.S2CServerEvents;
import org.wet.world_event_tracker.net.SocketIOClient;
import org.wet.world_event_tracker.utils.McUtils;
import org.wet.world_event_tracker.utils.text.FontUtils;
import org.wet.world_event_tracker.utils.text.TextUtils;
import org.wet.world_event_tracker.utils.text.type.TextParseOptions;
import org.wet.world_event_tracker.utils.type.Prepend;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.wet.world_event_tracker.World_event_tracker.fileData;


public class ServerBridgeFeature extends Feature {
    private final Pattern WE_PATTERN = Pattern.compile("^\u00A70((\uDAFF\uDFFC\uE00D\uDAFF\uDFFF\uE002\uDAFF\uDFFE)|(\uDAFF\uDFFC\uE001\uDB00\uDC06))\u00A70 \u00A70The (?<worldevent>.+)+ World Event starts in (?<time>.+)+!");
    private final Pattern ANNIE_PATTERN = Pattern.compile("^\u00A70\uDAFF\uDFFC\uE001\uDB00\uDC06\u00A70 \u00A7cPrepare to defend the province at the Corruption Portal in (?<time>.+)+!");
    private SocketIOClient socketIOClient;

    @Override
    public void init() {
        socketIOClient = Managers.Net.socket;
        ChatMessageReceived.EVENT.register(this::onWynnMessage);
        S2CServerEvents.MESSAGE.register(this::onServerMessage);
    }

    //TODO: blood encrusted mastaba has formatting between the minutes and seconds causing it to return the seconds part as
    // black color code formatted, try fix this before next release.

    private void onWynnMessage(Component message) {
        String m = TextUtils.parseStyled(message, TextParseOptions.DEFAULT.withExtractUsernames(true));
        if (World_event_tracker.isDevelopment()) {
            m = m.replaceFirst("&", "\u00A7");
            m = m.replaceFirst("&", "\u00A7");
            m = m.replaceFirst("&", "\u00A7");
        }
        Matcher weMatcher = WE_PATTERN.matcher(m);
        Matcher annieMatcher = ANNIE_PATTERN.matcher(m);
        if (!m.contains("\uE003") && weMatcher.find()) {
            socketIOClient.emit(socketIOClient.serverSocket, "wynnMessage", weMatcher.group("worldevent") + ":" + weMatcher.group("time"));
        }
        if (!m.contains("\uE004") && annieMatcher.find()) {
            socketIOClient.emit(socketIOClient.serverSocket, "annieMessage", annieMatcher.group("time"));
        }
    }

    private void onServerMessage(Object message) {
        Minecraft.getInstance().execute(() -> {
            try {
                McUtils.sendLocalMessage(
                        Component.empty()
                                .append(TextUtils.fillStyle(FontUtils.BannerPillFont.parseStringWithFill("server"),
                                        Style.EMPTY.withColor(ChatFormatting.DARK_AQUA)))
                                .append(" ")
                                .append(TextUtils.fillStyle(Component.literal(message.toString()),
                                        Style.EMPTY.withColor(ChatFormatting.BLUE))),
                        Prepend.WE.getWithStyle(Style.EMPTY.withColor(ChatFormatting.DARK_BLUE)),
                        true
                );

                Minecraft client = Minecraft.getInstance();

                if (client.player != null && fileData.get("settings").getAsJsonObject().get("sound").getAsBoolean()) {
                    client.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
                }
            } catch (Exception e) {
                World_event_tracker.LOGGER.info("server message error: {} {}", e, e.getMessage());
            }
        });
    }


}
