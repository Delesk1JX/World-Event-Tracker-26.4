package org.wet.world_event_tracker.models.worldState;

import net.minecraft.network.chat.Component;
import org.wet.world_event_tracker.World_event_tracker;
import org.wet.world_event_tracker.mc.event.PlayerInfoChangedEvents;
import org.wet.world_event_tracker.mod.event.WynncraftConnectionEvents;
import org.wet.world_event_tracker.models.worldState.event.WorldStateEvents;
import org.wet.world_event_tracker.models.worldState.type.WorldState;

import java.util.UUID;
import java.util.regex.Pattern;

public class WorldStateModel {
    private static final Pattern HUB_NAME = Pattern.compile("^\n\u00A76\u00A7l play.wynncraft.com \n$");
    private static final Pattern WORLD_NAME = Pattern.compile("^\u00A7f {2}\u00A7lGlobal \\[(.*)]$");
    private WorldState currentState = WorldState.NOT_CONNECTED;
    private Component currentTabListFooter = Component.empty();

    public void init() {
        WynncraftConnectionEvents.JOIN.register(this::connecting);
        WynncraftConnectionEvents.LEAVE.register(this::disconnected);
        WynncraftConnectionEvents.CHANGE.register(this::changing);
        PlayerInfoChangedEvents.DISPLAY.register(this::onDisplayChanged);
        PlayerInfoChangedEvents.FOOTER.register(this::onTabListFooter);
    }

    public void connecting() {
        if (World_event_tracker.isDevelopment()) {
            World_event_tracker.LOGGER.info("Connected");
            setState(WorldState.WORLD);
            return;
        }
        setState(WorldState.CONNECTING);
        currentTabListFooter = Component.empty();
    }

    public void disconnected() {
        setState(WorldState.NOT_CONNECTED);
    }

    public void changing() {
        if (currentState == WorldState.WORLD)
            setState(WorldState.CONNECTING);
    }

    public void onDisplayChanged(UUID uuid, Component text) {
//        if (!uuid.equals(WORLD_NAME_UUID)) return;
        if (WORLD_NAME.matcher(text.getString()).find()) {
            setState(WorldState.WORLD);
        }
    }

    public void onTabListFooter(Component footer) {
        if (footer.equals(currentTabListFooter)) return;
        currentTabListFooter = footer;
        // getString() preserves literal legacy formatting codes sent by Wynncraft,
        // while tryCollapseToString() returns null for styled/multi-part footers.
        String literal = footer.getString();
        if (HUB_NAME.matcher(literal).find()) {
            setState(WorldState.HUB);
        }
    }

    private void setState(WorldState state) {
        if (currentState != state) {
            World_event_tracker.LOGGER.info("worldstate: {}", state.name());
            currentState = state;
            WorldStateEvents.CHANGE.invoker().changed(state);
        }
    }

    public boolean onWorld() {
        return currentState == WorldState.WORLD;
    }
}
