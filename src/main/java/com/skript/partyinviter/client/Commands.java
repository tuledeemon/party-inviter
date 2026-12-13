package com.skript.partyinviter.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.skript.partyinviter.client.modmenu.ConfigScreen;
import java.util.List;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;

public final class Commands {
   private Commands() {
   }

   public static void register() {
      ClientCommandRegistrationCallback.EVENT
         .register(
            (ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> {
               LiteralArgumentBuilder<FabricClientCommandSource> root = ClientCommands.literal("pinv");
               root.then(ClientCommands.literal("toggle").executes(ctx -> {
                  Config c = ConfigManager.get();
                  c.enabled = !c.enabled;
                  ConfigManager.save();
                  ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§7PartyInviter: " + (c.enabled ? "§aenabled" : "§cdisabled")));
                  return 1;
               }));
               root.then(
                  ClientCommands.literal("status")
                     .executes(
                        ctx -> {
                           String active = PartyState.getActive();
                           Config c = ConfigManager.get();
                           ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§7── PartyInviter ──"));
                           ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§7enabled: " + (c.enabled ? "§atrue" : "§cfalse")));
                           ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§7hosting: §f" + (active == null ? "(none)" : active)));
                           ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§7invite command: §f" + c.inviteCommand));
                           ((FabricClientCommandSource)ctx.getSource())
                              .sendFeedback(
                                 Component.literal(
                                    "§7auto-invite: "
                                       + (c.autoInvite ? "§aon" : "§7off")
                                       + (c.autoInvite ? " §7(interval " + c.autoInviteCooldownMs + "ms, queued " + PartyState.queueSize() + ")" : "")
                                 )
                              );
                           return 1;
                        }
                     )
               );
               root.then(ClientCommands.literal("host").then(ClientCommands.argument("number", StringArgumentType.word()).executes(ctx -> {
                  String n = StringArgumentType.getString(ctx, "number");
                  PartyState.setActive(n);
                  ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§a[PartyInviter] Hosting party §f" + n));
                  return 1;
               })));
               root.then(ClientCommands.literal("clear").executes(ctx -> {
                  PartyState.clear();
                  ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§7[PartyInviter] party cleared — invites off."));
                  return 1;
               }));
               root.then(ClientCommands.literal("reload").executes(ctx -> {
                  ConfigManager.load();
                  ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§7[PartyInviter] config reloaded."));
                  return 1;
               }));
               root.then(ClientCommands.literal("set").then(ClientCommands.argument("key", StringArgumentType.word()).suggests((ctx, b) -> {
                  for (String k : ConfigManager.listKeys()) {
                     b.suggest(k);
                  }

                  return b.buildFuture();
               }).then(ClientCommands.argument("value", StringArgumentType.greedyString()).executes(ctx -> {
                  String key = StringArgumentType.getString(ctx, "key");
                  String val = StringArgumentType.getString(ctx, "value");

                  try {
                     String result = ConfigManager.setField(key, val);
                     if (result == null) {
                        ((FabricClientCommandSource)ctx.getSource()).sendError(Component.literal("Unknown key: " + key));
                     } else {
                        ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§7" + key + " §f= §a" + result));
                     }
                  } catch (Exception var4) {
                     ((FabricClientCommandSource)ctx.getSource()).sendError(Component.literal("Invalid value: " + var4.getMessage()));
                  }

                  return 1;
               }))));
               root.then(ClientCommands.literal("get").then(ClientCommands.argument("key", StringArgumentType.word()).suggests((ctx, b) -> {
                  for (String k : ConfigManager.listKeys()) {
                     b.suggest(k);
                  }

                  return b.buildFuture();
               }).executes(ctx -> {
                  String key = StringArgumentType.getString(ctx, "key");
                  String v = ConfigManager.getField(key);
                  if (v == null) {
                     ((FabricClientCommandSource)ctx.getSource()).sendError(Component.literal("Unknown key: " + key));
                  } else {
                     ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§7" + key + " §f= §a" + v));
                  }

                  return 1;
               })));
               root.then(ClientCommands.literal("list").executes(ctx -> {
                  List<String> keys = ConfigManager.listKeys();
                  ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§7── PartyInviter config (" + keys.size() + " keys) ──"));

                  for (String k : keys) {
                     ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§7" + k + " §f= §a" + ConfigManager.getField(k)));
                  }

                  ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§8config file: " + ConfigManager.path()));
                  return 1;
               }));
               root.then(ClientCommands.literal("test").then(ClientCommands.argument("text", StringArgumentType.greedyString()).executes(ctx -> {
                  String t = StringArgumentType.getString(ctx, "text");
                  ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal(PartyChatProcessor.debug(t)));
                  return 1;
               })));
               root.then(
                  ClientCommands.literal("clicktest")
                     .executes(
                        ctx -> {
                           Component msg = Component.literal("§7[PartyInviter] click here → ")
                              .append(
                                 Component.literal("[+Invite Steve]")
                                    .setStyle(
                                       Style.EMPTY
                                          .withClickEvent(new RunCommand("/p invite Steve"))
                                          .withHoverEvent(new ShowText(Component.literal("Run /p invite Steve")))
                                          .withColor(ChatFormatting.GREEN)
                                          .withUnderlined(true)
                                    )
                              );
                           ((FabricClientCommandSource)ctx.getSource()).sendFeedback(msg);
                           ((FabricClientCommandSource)ctx.getSource())
                              .sendFeedback(Component.literal("§8If the button above isn't clickable, the issue is your client/version, not the mod."));
                           return 1;
                        }
                     )
               );
               root.then(ClientCommands.literal("config").executes(ctx -> {
                  Minecraft mc = Minecraft.getInstance();
                  mc.execute(() -> mc.gui.setScreen(new ConfigScreen(mc.gui.screen())));
                  return 1;
               }));
               root.then(ClientCommands.literal("help").executes(Commands::help));
               root.executes(Commands::help);
               dispatcher.register(root);
            }
         );
   }

   private static int help(CommandContext<FabricClientCommandSource> ctx) {
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§7── PartyInviter ──"));
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§fType a number + 'for' (e.g. §a222 for axe§f) to host a party."));
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§f/pinv toggle §7— enable / disable"));
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§f/pinv status §7— show current party + settings"));
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§f/pinv host <number> §7— start hosting a number manually"));
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§f/pinv clear §7— stop hosting / disable invites"));
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§f/pinv set <key> <value> §7— change config (tab-completes)"));
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§f/pinv get <key> §7— show one value"));
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§f/pinv list §7— print every option"));
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§f/pinv test <text> §7— preview parsing of a chat line"));
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§f/pinv clicktest §7— send a known-clickable message (debug)"));
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§f/pinv config §7— open the config GUI"));
      ((FabricClientCommandSource)ctx.getSource()).sendFeedback(Component.literal("§f/pinv reload §7— reload config from disk"));
      return 1;
   }
}
