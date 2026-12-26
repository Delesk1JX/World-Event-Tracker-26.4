package org.wet.world_event_tracker.mc.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.wet.world_event_tracker.components.Managers;
import org.wet.world_event_tracker.mc.event.PlayerInfoChangedEvents;
import org.wet.world_event_tracker.mc.event.WynnChatMessage;
import org.wet.world_event_tracker.utils.type.Prepend;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    private static boolean onClientThread() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.packetProcessor() != null && minecraft.packetProcessor().isSameThread();
    }

    @Inject(method = "handleSystemChat", at = @At("HEAD"))
    private void handleSystemChat(ClientboundSystemChatPacket packet, CallbackInfo ci) {
        if (!onClientThread()) return;
        if (!packet.overlay() && Managers.Connection.onWynncraft()) {
            Prepend.lastBadge = "";
            WynnChatMessage.EVENT.invoker().interact(packet.content());
        }
    }

    @Inject(method = "handlePlayerInfoUpdate", at = @At("HEAD"))
    private void handlePlayerInfoUpdate(ClientboundPlayerInfoUpdatePacket packet, CallbackInfo ci) {
        if (!onClientThread()) return;
        if (!Managers.Connection.onWynncraft()) return;
        for (ClientboundPlayerInfoUpdatePacket.Entry entry : packet.entries()) {
            for (ClientboundPlayerInfoUpdatePacket.Action action : packet.actions()) {
                if (action == ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME) {
                    if (entry.displayName() == null) continue;
                    PlayerInfoChangedEvents.DISPLAY.invoker().displayChanged(entry.profileId(), entry.displayName());
                }
            }
        }
    }

    @Inject(method = "handleTabListCustomisation", at = @At("HEAD"))
    private void handleTabListCustomisation(ClientboundTabListPacket packet, CallbackInfo ci) {
        if (!onClientThread()) return;
        PlayerInfoChangedEvents.FOOTER.invoker().footerChanged(packet.footer());
    }
}
