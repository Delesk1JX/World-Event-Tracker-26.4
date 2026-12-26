package org.wet.world_event_tracker;

import com.google.gson.*;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.wet.world_event_tracker.components.Handlers;
import org.wet.world_event_tracker.components.Managers;
import org.wet.world_event_tracker.components.Models;
import org.wet.world_event_tracker.utils.FileUtils;
import org.wet.world_event_tracker.utils.McUtils;
import org.wet.world_event_tracker.utils.type.Prepend;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class World_event_tracker implements ClientModInitializer {
    public static final String MOD_ID = "wet_unofficial_port";
    public static final Logger LOGGER = LoggerFactory.getLogger("weTracker");
    public static FileUtils fileUtils = new FileUtils();
    public static String fileName = "config/WET/tracked.json";
    public static JsonObject fileData;
    public static File configFile;
    public static ModContainer MOD_CONTAINER;
    public static String MOD_VERSION;
    public static JsonObject secrets;
    public static LiteralArgumentBuilder<FabricClientCommandSource> BASE_COMMAND = ClientCommands.literal("wet")
            .executes((context) -> {
                McUtils.sendLocalMessage(Component.literal("\u00A7a\u00A7lWorld Event Tracker \u00A7r\u00A7av" + MOD_VERSION + " by \u00A7lSamuelblue123\u00A7r\u00A7a.\n\u00A7fType /wet help for a list of commands. If you encounter any problems please let Samuelblue123 know on discord."), Prepend.DEFAULT.get(), false);
                return Command.SINGLE_SUCCESS;
            });
    private static boolean development;

    public static boolean isDevelopment() {
        return development;
    }

    public static boolean isTesting() {
        return false;
    }

    @Override
    public void onInitializeClient() {
        development = FabricLoader.getInstance().isDevelopmentEnvironment();
        if (FabricLoader.getInstance().getModContainer(MOD_ID).isPresent()) {
            MOD_CONTAINER = FabricLoader.getInstance().getModContainer(MOD_ID).get();
            MOD_VERSION = MOD_CONTAINER.getMetadata().getVersion().getFriendlyString();
        }

        if ((configFile = new File(fileName)).exists()) {
            try {
                String configs = fileUtils.readFile(configFile);
                fileData = JsonParser.parseString(configs).getAsJsonObject();
                if (!fileData.has("settings")) {
                    JsonObject settings = new JsonObject();
                    settings.add("sound", new JsonPrimitive(true));
                    fileData.add("settings", settings);
                }
                fileUtils.writeFile(configFile, fileData.toString());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        else {
            try {
                configFile = fileUtils.createFile(fileName);
                var obj = new JsonObject();
                JsonArray initEvents = new JsonArray();
                JsonObject initSettings = new JsonObject();
                initSettings.add("sound", new JsonPrimitive(true));
                obj.add("events", initEvents);
                obj.add("settings", initSettings);
                fileUtils.writeFile(configFile, obj.toString());
                fileData = obj;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            final LiteralCommandNode<FabricClientCommandSource> baseCommandNode = dispatcher.register(BASE_COMMAND);
            dispatcher.register(ClientCommands.literal("wet").executes(baseCommandNode.getCommand())
                    .redirect(baseCommandNode));
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                    World_event_tracker.BASE_COMMAND.then(
                            ClientCommands.literal("credits")
                                    .executes(context -> {
                                        McUtils.sendLocalMessage(Component.literal("\u00A7aMod made by Samuelblue123 and JustCactus. Unofficial port for Minecraft 26.4."), Prepend.DEFAULT.get(), false);
                                        return Command.SINGLE_SUCCESS;
                                    })
                    )
            );
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                    World_event_tracker.BASE_COMMAND.then(
                            ClientCommands.literal("list")
                                    .executes(context -> {
                                        JsonArray eventList = fileData.get("events").getAsJsonArray();
                                        StringBuilder eventString = new StringBuilder();
                                        for (JsonElement event : eventList) {
                                            eventString.append(event.getAsString()).append(", ");
                                        }
                                        if (!eventString.toString().isEmpty()) {
                                            eventString.setLength(eventString.length() - 2);
                                            McUtils.sendLocalMessage(Component.literal("\u00A7aYou are tracking: " + eventString), Prepend.DEFAULT.get(), false);
                                            return Command.SINGLE_SUCCESS;
                                        }
                                        McUtils.sendLocalMessage(Component.literal("\u00A7aYou are not tracking anything, add some events to your list and get tracking!"), Prepend.DEFAULT.get(), false);
                                        return Command.SINGLE_SUCCESS;
                                    })));
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                    World_event_tracker.BASE_COMMAND.then(
                            ClientCommands.literal("toggle").then(
                                    ClientCommands.literal("sound")
                                    .executes(context -> {
                                        JsonObject settings = fileData.get("settings").getAsJsonObject();
                                        if (settings.get("sound") == null) {
                                            try {
                                                settings.add("sound", new JsonPrimitive(true));
                                                fileData.remove("settings");
                                                fileData.add("settings", settings);
                                                fileUtils.writeFile(configFile, fileData.toString());
                                                McUtils.sendLocalMessage(Component.literal("\u00A7aSound effects set to ON"), Prepend.DEFAULT.get(), false);
                                            } catch (IOException e) {
                                                throw new RuntimeException(e);
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        }
                                        if (settings.get("sound").getAsBoolean()) {
                                            try {
                                                settings.remove("sound");
                                                settings.add("sound", new JsonPrimitive(false));
                                                fileData.remove("settings");
                                                fileData.add("settings", settings);
                                                fileUtils.writeFile(configFile, fileData.toString());
                                                McUtils.sendLocalMessage(Component.literal("\u00A7aSound effects set to OFF"), Prepend.DEFAULT.get(), false);
                                            } catch (IOException e) {
                                                throw new RuntimeException(e);
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        }
                                        else {
                                            try {
                                                settings.remove("sound");
                                                settings.add("sound", new JsonPrimitive(true));
                                                fileData.remove("settings");
                                                fileData.add("settings", settings);
                                                fileUtils.writeFile(configFile, fileData.toString());
                                                McUtils.sendLocalMessage(Component.literal("\u00A7aSound effects set to ON"), Prepend.DEFAULT.get(), false);
                                            } catch (IOException e) {
                                                throw new RuntimeException(e);
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        }
                                    })
                            )
                    )
            );
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {

            // World event options
            String[] allowedEvents = new String[]{
                    "HaywireDefender", "ApproachingRaid", "SkitteringSpiders", "OvertakenFarm", "ArachnidAmbush", "EncroachingBlaze",
                    "DarkDeacons", "EncroachingDestruction", "CorruptedSpring", "NecromanticSite", "RisenReturn", "EncroachingMisery",
                    "TaintedShoreline", "AeonOrigin", "BowelsoftheRoots", "EncroachingReanimation", "ImproperBurialRites",
                    "Blood-EncrustedMastaba", "EncroachingConflagration", "FailedHunt", "CanineAmbush", "BlazingCombustion", "LonelyIslet",
                    "EncroachingAblation", "RogueWyrmling", "SlimySchism", "SwashbucklingBrawl", "DesperateAmbush",
                    "ABurningMemory", "EncroachingExtinction", "PeculiarGrotto", "LightEmissaries", "UnsettlingEncounters",
                    "VisitfromBeyond", "AbandonedSentinels", "RealmicAntigen", "TerritorialTrolls", "ColossiIngrain", "EnragedEagle",
                    "DespermechOccupation", "DecommissionedWarMachines", "BubblingTerrace", "InfernalCaldera",
                    "MaarAshpit", "ShatteredRoosts", "AhmsMonuments", "IncomprehensibleCynosure", "ShapesintheDark", "AllEyesonMe",
                    "MonumenttoLoss", "PestilentialDownpour", "OtherworldlyExhibition", "SwamplandSquabble", "AutumnPoachers",
                    "StackpeakPinnacle", "KaroshiUnion", "SteelSkirmish", "BiohazardousBloom", "Tree-TopCradle", "ApiaryHive", "FossilFighters",
                    "GlacialTraining", "PatrollingSoldiers", "MoleMeet-Up", "CitadelBarracks", "RoyalAlchemists", "PalaceGuards",
                    "RestingGrounds"
            };
            dispatcher.register(World_event_tracker.BASE_COMMAND.then(ClientCommands.literal("untrack").then(ClientCommands.literal("all").executes(context -> {
                JsonArray initFile = new JsonArray();
                fileData.remove("events");
                fileData.add("events", initFile);
                try {
                    fileUtils.writeFile(configFile, fileData.toString());
                    McUtils.sendLocalMessage(Component.literal("\u00A7aSuccessfully deregistered from ALL events."), Prepend.DEFAULT.get(), false);
                } catch (IOException e) {
                    McUtils.sendLocalMessage(Component.literal("\u00A7cUnable to be deregistered from ALL events."), Prepend.DEFAULT.get(), false);
                    throw new RuntimeException(e);
                }
                return Command.SINGLE_SUCCESS;
            }))));
            dispatcher.register(World_event_tracker.BASE_COMMAND.then(ClientCommands.literal("track").then(ClientCommands.literal("all").executes(context -> {
                JsonArray eventList = new JsonArray();
                for (String event : allowedEvents) {
                    eventList.add(event);
                }
                fileData.remove("events");
                fileData.add("events", eventList);
                try {
                    fileUtils.writeFile(configFile, fileData.toString());
                    McUtils.sendLocalMessage(Component.literal("\u00A7aSuccessfully registered for ALL events."), Prepend.DEFAULT.get(), false);
                } catch (IOException e) {
                    McUtils.sendLocalMessage(Component.literal("\u00A7cUnable to init for ALL events."), Prepend.DEFAULT.get(), false);
                    throw new RuntimeException(e);
                }
                return Command.SINGLE_SUCCESS;
            }))));

            SuggestionProvider<FabricClientCommandSource> worldEventSuggestions = (context, builder) -> SuggestionContext.suggest(allowedEvents, builder);

            LiteralArgumentBuilder<FabricClientCommandSource> trackCommand = ClientCommands.literal("track")
                    .then(ClientCommands.argument("world_event", StringArgument.string())
                            .suggests(worldEventSuggestions)
                            .executes(context -> {
                                String event = StringArgument.getString(context, "world_event");
                                if (event.equals("RuffTumble")) event = "Ruff&Tumble";
                                JsonElement jsonEvent = JsonParser.parseString(event);
                                if (fileData.getAsJsonArray("events").contains(jsonEvent)) {
                                    McUtils.sendLocalMessage(Component.literal("\u00A7cYou were already registered for the " + event + "."), Prepend.DEFAULT.get(), false);
                                    return Command.SINGLE_SUCCESS;
                                }
                                fileData.getAsJsonArray("events").add(event);
                                try {
                                    fileUtils.writeFile(configFile, fileData.toString());
                                    McUtils.sendLocalMessage(Component.literal("\u00A7aSuccessfully registered for the " + event + "."), Prepend.DEFAULT.get(), false);
                                } catch (IOException e) {
                                    McUtils.sendLocalMessage(Component.literal("\u00A7cUnable to init for the " + event + "."), Prepend.DEFAULT.get(), false);
                                    throw new RuntimeException(e);
                                }
                                return Command.SINGLE_SUCCESS;
                            }));

            LiteralArgumentBuilder<FabricClientCommandSource> untrackCommand = ClientCommands.literal("untrack")
                    .then(ClientCommands.argument("world_event", StringArgument.string())
                            .suggests(worldEventSuggestions)
                            .executes(context -> {
                                String event = StringArgument.getString(context, "world_event");
                                if (event.equals("RuffTumble")) event = "Ruff&Tumble";
                                JsonElement jsonEvent = JsonParser.parseString(event);
                                fileData.getAsJsonArray("events").remove(jsonEvent);
                                try {
                                    fileUtils.writeFile(configFile, fileData.toString());
                                    McUtils.sendLocalMessage(Component.literal("\u00A7aSuccessfully deregistered for the " + event + "."), Prepend.DEFAULT.get(), false);
                                } catch (IOException e) {
                                    McUtils.sendLocalMessage(Component.literal("\u00A7cUnable to deregister for the " + event + "."), Prepend.DEFAULT.get(), false);
                                    throw new RuntimeException(e);
                                }
                                return Command.SINGLE_SUCCESS;
                            }));

            dispatcher.register(World_event_tracker.BASE_COMMAND.then(trackCommand).then(untrackCommand));
        });


        try {
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("WEsecrets.json");
            if (inputStream == null) {
                throw new IOException("Secret file not found");
            }
            secrets = JsonParser.parseReader(new InputStreamReader(inputStream)).getAsJsonObject();
            World_event_tracker.LOGGER.info("Secrets loaded successfully.");
        } catch (Exception e) {
            World_event_tracker.LOGGER.error("Failed to load or parse secrets configuration: ", e);
            secrets = new JsonObject();
            Minecraft.getInstance().execute(() -> {
                McUtils.sendLocalMessage(
                        Component.literal("\u00A7cConfiguration corruption detected. Please reinstall or reset your mod configuration."),
                        Prepend.DEFAULT.get(), true);
            });
        }
        Handlers.ServerMessage.init();
        Managers.Connection.init();
        Managers.Net.init();
        Managers.Feature.init();
        Managers.ChatMessageInit.init();
        Models.WorldState.init();
    }
}
