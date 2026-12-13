package com.skript.partyinviter.client;

import com.mojang.authlib.GameProfile;
import java.util.Locale;
import java.util.regex.Matcher;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;

public final class PartyChatProcessor {
   private PartyChatProcessor() {
   }

   public static Component process(Component original, GameProfile signedSender, boolean overlay) {
      Config cfg = ConfigManager.get();
      if (!cfg.enabled || original == null) {
         return original;
      } else if (overlay && cfg.ignoreOverlay) {
         return original;
      } else {
         String flat = original.getString();
         if (flat != null && !flat.isEmpty()) {
            if (PartyState.getPending() != null) {
               if (cfg.cancelPartyOnDeniedMessage && PartyState.pendingWithinGrace(cfg.hostDenyGraceMs) && matchesDenyPhrase(flat, cfg)) {
                  String p = PartyState.getPending();
                  PartyState.discardPending();
                  if (cfg.notifyOnHost) {
                     ClientFeedback.chat("§7[PartyInviter] Host message blocked — not hosting §f" + p + "§7.");
                  }

                  return original;
               }

               if (PartyState.pendingEchoed(flat)) {
                  PartyState.commitPending();
                  return original;
               }
            }

            String active = PartyState.getActive();
            if (active == null) {
               return original;
            } else if (PartyState.isSelfEcho(flat)) {
               return original;
            } else {
               for (String b : cfg.messageBlacklist) {
                  if (b != null && !b.isEmpty() && flat.contains(b)) {
                     return original;
                  }
               }

               if (!NumberParser.containsNumber(flat, active)) {
                  return original;
               } else {
                  String sender = signedSender != null && signedSender.name() != null ? signedSender.name() : NameParser.parse(flat, cfg);
                  if (isLocalPlayer(signedSender, sender)) {
                     return original;
                  } else if (senderFiltered(sender, cfg)) {
                     return original;
                  } else {
                     boolean hasFor = KeywordUtil.contains(flat, cfg.overrideKeyword);
                     if (hasFor) {
                        if (cfg.enableOverride) {
                           PartyState.clear();
                           if (cfg.notifyOnOverride) {
                              ClientFeedback.chat(
                                 "§c[PartyInviter] Party §f"
                                    + active
                                    + "§c was claimed by §f"
                                    + (sender == null ? "another player" : sender)
                                    + "§c — invites turned off."
                              );
                           }

                           if (cfg.debugLogging) {
                              PartyInviterClient.LOGGER.info("[PartyInviter] party {} overridden by {}", active, sender);
                           }
                        }

                        return original;
                     } else if (sender == null) {
                        return original;
                     } else if (cfg.autoInvite) {
                        PartyState.requestAutoInvite(sender, cfg);
                        return buildClickable(original, flat, active, sender, cfg);
                     } else {
                        boolean seenRecently = PartyState.seenWithin(sender, Math.max(0, cfg.inviteDedupeMs));
                        if (cfg.dedupeInvites && seenRecently) {
                           return original;
                        } else {
                           Component result = buildClickable(original, flat, active, sender, cfg);
                           if (result != original && !seenRecently) {
                              if (cfg.playSoundOnJoiner) {
                                 ClientFeedback.sound(cfg.joinerSound, 1.0F);
                              }

                              PartyState.markSeen(sender);
                           }

                           return result;
                        }
                     }
                  }
               }
            }
         } else {
            return original;
         }
      }
   }

   private static Component buildClickable(Component original, String flat, String number, String sender, Config cfg) {
      boolean wantsClick = cfg.clickWholeMessage || cfg.recolorNumber || cfg.appendInviteButton;
      if (!wantsClick) {
         return original;
      } else {
         String cmd = cfg.inviteCommand.replace("{player}", sender);
         ClickEvent click = new RunCommand(cmd);
         HoverEvent hover = new ShowText(Component.literal("Click to invite §f" + sender + "§r\n§7" + cmd));
         Style accent = Style.EMPTY.withClickEvent(click).withHoverEvent(hover);
         ChatFormatting color = parseColor(cfg.highlightColor);
         if (color != null) {
            accent = accent.withColor(color);
         }

         if (cfg.underline) {
            accent = accent.withUnderlined(true);
         }

         if (cfg.bold) {
            accent = accent.withBold(true);
         }

         if (cfg.italic) {
            accent = accent.withItalic(true);
         }

         MutableComponent out;
         if (cfg.recolorNumber) {
            Matcher m = NumberParser.tokenPattern(number).matcher(flat);
            if (m.find()) {
               out = Component.empty();
               int s = m.start();
               int e = m.end();
               if (s > 0) {
                  out.append(Component.literal(flat.substring(0, s)));
               }

               out.append(Component.literal(flat.substring(s, e)).setStyle(accent));
               if (e < flat.length()) {
                  out.append(Component.literal(flat.substring(e)));
               }

               out.setStyle(original.getStyle());
            } else {
               out = original.copy();
            }
         } else {
            out = original.copy();
         }

         if (cfg.clickWholeMessage) {
            Style base = out.getStyle() == null ? Style.EMPTY : out.getStyle();
            out.setStyle(base.withClickEvent(click).withHoverEvent(hover));
         }

         if (cfg.appendInviteButton && cfg.inviteButtonText != null && !cfg.inviteButtonText.isEmpty()) {
            out.append(Component.literal(cfg.inviteButtonText).setStyle(accent));
         }

         return out;
      }
   }

   private static boolean isLocalPlayer(GameProfile signed, String parsedName) {
      Minecraft mc = Minecraft.getInstance();
      String local = null;
      if (mc.player != null && mc.player.getGameProfile() != null) {
         local = mc.player.getGameProfile().name();
      }

      if (local == null && mc.getUser() != null) {
         local = mc.getUser().getName();
      }

      if (local == null) {
         return false;
      } else {
         return signed != null && signed.name() != null && signed.name().equalsIgnoreCase(local)
            ? true
            : parsedName != null && parsedName.equalsIgnoreCase(local);
      }
   }

   private static boolean senderFiltered(String name, Config cfg) {
      if (name == null) {
         return false;
      } else {
         if (!cfg.senderWhitelist.isEmpty()) {
            boolean ok = false;

            for (String s : cfg.senderWhitelist) {
               if (s != null && s.equalsIgnoreCase(name)) {
                  ok = true;
                  break;
               }
            }

            if (!ok) {
               return true;
            }
         }

         for (String sx : cfg.senderBlacklist) {
            if (sx != null && sx.equalsIgnoreCase(name)) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean matchesDenyPhrase(String flat, Config cfg) {
      String low = flat.toLowerCase();

      for (String p : cfg.hostDenyPhrases) {
         if (p != null && !p.isEmpty() && low.contains(p.toLowerCase())) {
            return true;
         }
      }

      return false;
   }

   private static ChatFormatting parseColor(String name) {
      if (name != null && !name.isEmpty()) {
         try {
            return ChatFormatting.valueOf(name.trim().toUpperCase(Locale.ROOT));
         } catch (IllegalArgumentException var2) {
            return ChatFormatting.GREEN;
         }
      } else {
         return null;
      }
   }

   public static String debug(String text) {
      Config cfg = ConfigManager.get();
      String active = PartyState.getActive();
      String num = NumberParser.firstNumber(text, cfg);
      String sender = NameParser.parse(text, cfg);
      boolean hasFor = KeywordUtil.contains(text, cfg.overrideKeyword);
      StringBuilder sb = new StringBuilder();
      sb.append("§7active=§f").append(active == null ? "(none)" : active);
      sb.append("  §7number=§f").append(num == null ? "(none)" : num);
      sb.append("  §7sender=§f").append(sender == null ? "(none)" : sender);
      sb.append("  §7hasFor=§f").append(hasFor);
      return sb.toString();
   }
}
