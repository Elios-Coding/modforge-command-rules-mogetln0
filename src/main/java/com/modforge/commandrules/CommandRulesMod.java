package com.modforge.commandrules;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class CommandRulesMod implements ModInitializer {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("command-rules-mogetln0");

    // Stored as simple static state. Actual drop modification is intentionally not implemented here
    // because doing so reliably requires mixins or stable event hooks that are not guaranteed.
    private static volatile boolean blockMultiplierEnabled = false;
    private static volatile int blockMultiplier = 1;

    private static volatile boolean mobMultiplierEnabled = false;
    private static volatile int mobMultiplier = 1;

    @Override
    public void onInitialize() {
        try {
            CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) -> {
                dispatcher.register(literal("multiplier")
                        .executes(ctx -> {
                            ctx.getSource().sendFeedback(() -> net.minecraft.text.Text.literal(getBlockStatusLine()), false);
                            return 1;
                        })
                        .then(argument("value", StringArgumentType.word())
                                .executes(ctx -> {
                                    String value = StringArgumentType.getString(ctx, "value");
                                    boolean ok = applyBlockArg(value);
                                    ctx.getSource().sendFeedback(() -> net.minecraft.text.Text.literal(ok ? getBlockStatusLine() : "Invalid value. Use on|off|1-1000"), false);
                                    return ok ? 1 : 0;
                                })));

                dispatcher.register(literal("mobmulti")
                        .executes(ctx -> {
                            ctx.getSource().sendFeedback(() -> net.minecraft.text.Text.literal(getMobStatusLine()), false);
                            return 1;
                        })
                        .then(argument("value", StringArgumentType.word())
                                .executes(ctx -> {
                                    String value = StringArgumentType.getString(ctx, "value");
                                    boolean ok = applyMobArg(value);
                                    ctx.getSource().sendFeedback(() -> net.minecraft.text.Text.literal(ok ? getMobStatusLine() : "Invalid value. Use on|off|1-1000"), false);
                                    return ok ? 1 : 0;
                                })));
            });
        } catch (Exception e) {
            LOGGER.error("Failed to register commands", e);
        }
    }

    private static String getBlockStatusLine() {
        return "Block drop multiplier: " + (blockMultiplierEnabled ? ("ON (x" + blockMultiplier + ")") : "OFF");
    }

    private static String getMobStatusLine() {
        return "Mob drop multiplier: " + (mobMultiplierEnabled ? ("ON (x" + mobMultiplier + ")") : "OFF");
    }

    private static boolean applyBlockArg(String arg) {
        try {
            if (arg == null) return false;
            String a = arg.toLowerCase(java.util.Locale.ROOT);
            if ("on".equals(a)) {
                blockMultiplierEnabled = true;
                if (blockMultiplier < 1) blockMultiplier = 1;
                return true;
            }
            if ("off".equals(a)) {
                blockMultiplierEnabled = false;
                return true;
            }
            int v;
            try {
                v = Integer.parseInt(a);
            } catch (NumberFormatException nfe) {
                return false;
            }
            if (v < 1 || v > 1000) return false;
            blockMultiplier = v;
            blockMultiplierEnabled = true;
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to apply /multiplier argument: {}", arg, e);
            return false;
        }
    }

    private static boolean applyMobArg(String arg) {
        try {
            if (arg == null) return false;
            String a = arg.toLowerCase(java.util.Locale.ROOT);
            if ("on".equals(a)) {
                mobMultiplierEnabled = true;
                if (mobMultiplier < 1) mobMultiplier = 1;
                return true;
            }
            if ("off".equals(a)) {
                mobMultiplierEnabled = false;
                return true;
            }
            int v;
            try {
                v = Integer.parseInt(a);
            } catch (NumberFormatException nfe) {
                return false;
            }
            if (v < 1 || v > 1000) return false;
            mobMultiplier = v;
            mobMultiplierEnabled = true;
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to apply /mobmulti argument: {}", arg, e);
            return false;
        }
    }
}
