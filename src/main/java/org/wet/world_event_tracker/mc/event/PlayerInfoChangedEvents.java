package org.wet.world_event_tracker.mc.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.network.chat.Component;

import java.util.UUID;

public class PlayerInfoChangedEvents {
    public static final Event<Footer> FOOTER = EventFactory.createArrayBacked(Footer.class, (listeners) -> (footer) -> {
        for (Footer listener : listeners) {
            listener.footerChanged(footer);
        }
    });
    public static final Event<Display> DISPLAY = EventFactory.createArrayBacked(Display.class, (listeners) -> (uuid, display) -> {
        for (Display listener : listeners) {
            listener.displayChanged(uuid, display);
        }
    });

    public interface Footer {
        void footerChanged(Component footer);
    }

    public interface Display {
        void displayChanged(UUID uuid, Component display);
    }
}
