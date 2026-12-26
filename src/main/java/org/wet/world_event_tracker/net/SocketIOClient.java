package org.wet.world_event_tracker.net;

import com.mojang.brigadier.Command;
import io.socket.client.IO;
import io.socket.client.Socket;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.wet.world_event_tracker.World_event_tracker;
import org.wet.world_event_tracker.components.Models;
import org.wet.world_event_tracker.handlers.server.event.S2CServerEvents;
import org.wet.world_event_tracker.models.worldState.event.WorldStateEvents;
import org.wet.world_event_tracker.models.worldState.type.WorldState;
import org.wet.world_event_tracker.net.type.Api;
import org.wet.world_event_tracker.utils.ColourUtils;
import org.wet.world_event_tracker.utils.McUtils;
import org.wet.world_event_tracker.utils.type.Pair;
import org.wet.world_event_tracker.utils.type.Prepend;

import java.net.URI;
import java.util.*;
import java.util.function.Consumer;


public class SocketIOClient extends Api {
    private static SocketIOClient instance;
    private final ArrayList<Pair<String, Consumer<Object[]>>> listeners = new ArrayList<>();
    public Socket serverSocket;
    private boolean firstConnect = true;
    private int connectAttempt = 0;
    private boolean queuedReconnect = false;
    private IO.Options options;

    public SocketIOClient() {
        super("socket", List.of(SocketIOClient.class));
        instance = this;
    }

    public void emit(Socket socket, String event, Object data) {
        if (socket != null && socket.connected()) {
            World_event_tracker.LOGGER.info("emitting, {}", data);
            socket.emit(event, data);
        } else {
            World_event_tracker.LOGGER.warn("skipped event because of missing or inactive socket");
        }
    }

    @Override
    protected void ready() {
        boolean reloadSocket = false;
        initSocket(reloadSocket);
        super.enable();

    }

    public void reconnectSocket() {
        if (serverSocket != null && !serverSocket.connected()) {
            Minecraft.getInstance().execute(() -> McUtils.sendLocalMessage(Component.literal("\u00A7eReconnecting to chat server..."),
                    Prepend.WE.getWithStyle(ColourUtils.YELLOW), true));
            connectAttempt = 1;
            serverSocket.connect();
        } else if (serverSocket != null && serverSocket.connected()) {
            World_event_tracker.LOGGER.info("Socket is already connected.");
        }
    }

    private void initSocket(boolean reloadSocket) {
        if (reloadSocket) {
            firstConnect = true;
            for (Pair<String, Consumer<Object[]>> listener : listeners) {
                registerServerListener(listener.getLeft(), listener.getRight());
            }
        }
        if (World_event_tracker.isDevelopment() || Models.WorldState.onWorld()) {
            serverSocket.connect();
            World_event_tracker.LOGGER.info("Socket connecting.");
        }

    }

    public void addServerListener(String name, Consumer<Object[]> listener) {
        listeners.add(new Pair<>(name, listener));
        registerServerListener(name, listener);
    }

    public void registerServerListener(String name, Consumer<Object[]> listener) {
        if (serverSocket != null)
            serverSocket.on(name, listener::accept);
    }

    private void worldStateChanged(WorldState state) {
        if (state == WorldState.WORLD) {
            World_event_tracker.LOGGER.info("WorldState is WORLD, attempting to connect socket.");
            McUtils.sendLocalMessage(Component.literal("\u00A7eConnecting to chat server..."),
                    Prepend.WE.getWithStyle(ColourUtils.YELLOW), true);
            // enable() triggers ready() -> initSocket() -> serverSocket.connect()
            this.enable();
        } else {
            this.disable();
            connectAttempt = 999;
            if (serverSocket != null && serverSocket.connected()) {
                serverSocket.disconnect();
                World_event_tracker.LOGGER.info("server socket off");
            }
        }
    }

    @Override
    public void init() {
        String queryString = String.format("username=%s&modVersion=%s",
                McUtils.playerName(), World_event_tracker.MOD_VERSION);
        options = IO.Options.builder()
                .setExtraHeaders(new HashMap<>(Map.of("user-agent",
                        Collections.singletonList(World_event_tracker.MOD_ID + "/" + World_event_tracker.MOD_VERSION))))
                .setTimeout(60000)
                .setReconnection(false)
                .build();
        options.query = queryString;
        serverSocket = IO.socket(URI.create(World_event_tracker.secrets.get("url").getAsString()), options);
        for (Pair<String, Consumer<Object[]>> listener : listeners) {
            registerServerListener(listener.getLeft(), listener.getRight());
        }
        serverSocket.on(Socket.EVENT_CONNECT, args -> {
            Minecraft.getInstance().execute(() -> {
                McUtils.sendLocalMessage(Component.literal("\u00A7aSuccessfully connected to chat server."),
                        Prepend.WE.getWithStyle(Style.EMPTY.withColor(ChatFormatting.GREEN)), true);
            });
        });

        serverSocket.on(Socket.EVENT_CONNECT_ERROR, args -> {
            Minecraft.getInstance().execute(() -> {
                McUtils.sendLocalMessage(Component.literal("\u00A7cUnable to connect to chat server. Type /wet reconnect to try again."),
                        Prepend.WE.getWithStyle(Style.EMPTY.withColor(ChatFormatting.RED)), true);
            });
        });

        serverSocket.on(Socket.EVENT_DISCONNECT, args -> {
            if (!isDisabled() && Models.WorldState.onWorld()) {
                Minecraft.getInstance().execute(() -> {
                    McUtils.sendLocalMessage(Component.literal("\u00A7cDisconnected from chat server, attempting to reconnect."),
                            Prepend.WE.getWithStyle(Style.EMPTY.withColor(ChatFormatting.RED)), true);
                });
                reconnectSocket();
            }
        });
        WorldStateEvents.CHANGE.register(this::worldStateChanged);
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommands.literal("wet").then(ClientCommands.literal("reconnect")
                    .executes((context) -> {
                        if (isDisabled() && !World_event_tracker.isDevelopment()) {
                            queuedReconnect = true;
                            McUtils.sendLocalMessage(Component.literal("\u00A7eYou are not currently in a world. Chat server reconnect queued."),
                                    Prepend.WE.getWithStyle(ColourUtils.YELLOW), true);
                            return Command.SINGLE_SUCCESS;
                        }
                        if (serverSocket == null) {
                            McUtils.sendLocalMessage(Component.literal("\u00A7cCould not find chat server."), Prepend.WE.getWithStyle(ColourUtils.RED), true);
                            return 0;
                        }
                        if (!serverSocket.connected()) {
                            McUtils.sendLocalMessage(Component.literal("\u00A7eConnecting to chat server..."),
                                    Prepend.WE.getWithStyle(ColourUtils.YELLOW), true);
                            connectAttempt = 1;
                            serverSocket.connect();
                            return Command.SINGLE_SUCCESS;
                        } else {
                            McUtils.sendLocalMessage(Component.literal("\u00A7aYou are already connected to the chat server!"),
                                    Prepend.WE.getWithStyle(ColourUtils.GREEN), true);
                            return 0;
                        }
                    })));
            if (World_event_tracker.isTesting()) {
                dispatcher.register(ClientCommands.literal("testmessage")
                        .then(ClientCommands.argument("message", StringArgument.greedyString())
                                .executes((context) -> {
                                    emit(serverSocket, "wynnMessage", StringArgument.getString(context, "message")
                                            .replaceAll("&", "\u00A7"));
                                    return Command.SINGLE_SUCCESS;
                                })));
            }
        });
    }

    @Override
    protected void unready() {
        super.unready();
        if (serverSocket != null)
            serverSocket.disconnect();
        if (options != null && options.extraHeaders != null) {
            options.extraHeaders.clear();
            options.extraHeaders.put("user-agent", Collections.singletonList(World_event_tracker.MOD_ID + "/" + World_event_tracker.MOD_VERSION));
        }
        firstConnect = true;
        connectAttempt = 0;

    }
}
