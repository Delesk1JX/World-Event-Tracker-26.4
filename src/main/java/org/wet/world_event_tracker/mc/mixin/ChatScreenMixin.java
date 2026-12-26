package org.wet.world_event_tracker.mc.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.wet.world_event_tracker.mc.mixin.accessors.ChatHudAccessorInvoker;
import org.wet.world_event_tracker.utils.text.TextUtils;
import org.wet.world_event_tracker.utils.text.type.TextParseOptions;

import java.util.List;


@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {
    protected ChatScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void onMouseClicked(MouseButtonEvent event, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        Minecraft client = this.minecraft;
        boolean control = client.hasControlDown();
        boolean alt = client.hasAltDown();
        boolean shift = client.hasShiftDown();
        if (!control && !alt && !shift) return;

        ChatComponent chatHud = client.gui.hud.getChat();
        ChatHudAccessorInvoker chatHudAccessorInvoker = (ChatHudAccessorInvoker) chatHud;

        double scale = chatHudAccessorInvoker.invokeGetScale();
        int chatWidth = chatHudAccessorInvoker.invokeGetWidth();
        int maxWidth = (int) Math.floor(chatWidth / scale);
        if (maxWidth <= 0) return;
        double lineHeight = chatHudAccessorInvoker.invokeGetLineHeight() * scale;
        double chatBottom = Math.floor((this.height - 40) / scale) * scale;
        double clickableWidth = scale * (maxWidth + 8);
        int scrollOffset = chatHudAccessorInvoker.getChatScrollbarPos();
        int visibleLines = chatHud.getLinesPerPage();

        if (event.x() < 0 || event.x() > clickableWidth) return;

        List<GuiMessage> messages = chatHudAccessorInvoker.getAllMessages();
        int line = 0;
        for (GuiMessage message : messages) {
            if (line >= scrollOffset + visibleLines) break;

            int lines = message.splitLines(client.font, maxWidth).size();
            int firstVisible = Math.max(line, scrollOffset);
            int lastVisible = Math.min(line + lines - 1, scrollOffset + visibleLines - 1);
            boolean hit = false;
            for (int current = firstVisible; current <= lastVisible; current++) {
                double bottom = chatBottom - (current - scrollOffset) * lineHeight;
                double top = bottom - lineHeight;
                if (event.y() >= top && event.y() <= bottom) {
                    hit = true;
                    break;
                }
            }

            if (hit) {
                if (control) {
                    client.keyboardHandler.setClipboard(TextUtils.parsePlain(message.content()));
                }
                if (alt) {
                    client.keyboardHandler.setClipboard(TextUtils.parseStyled(message.content(), TextParseOptions.DEFAULT));
                }
                if (shift) {
                    client.keyboardHandler.setClipboard(message.content().toString());
                }
                break;
            }
            line += lines;
        }
        cir.setReturnValue(true);
    }
}
