package com.skript.partyinviter.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ClientFeedback {
   private ClientFeedback() {
   }

   public static void chat(String legacyText) {
      Minecraft mc = Minecraft.getInstance();
      mc.execute(() -> {
         LocalPlayer player = mc.player;
         if (player != null) {
            player.sendSystemMessage(Component.literal(legacyText));
         }
      });
   }

   public static void actionBar(String legacyText) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         player.sendOverlayMessage(Component.literal(legacyText));
      }
   }

   public static void sound(String id, float volume) {
      try {
         LocalPlayer p = Minecraft.getInstance().player;
         if (p == null) {
            return;
         }

         Identifier rl = Identifier.tryParse(id);
         if (rl == null) {
            return;
         }

         p.playSound(SoundEvent.createVariableRangeEvent(rl), volume, 1.0F);
      } catch (Throwable var4) {
      }
   }

   public static void send(String raw) {
      if (raw != null && !raw.isBlank()) {
         Minecraft mc = Minecraft.getInstance();
         mc.execute(() -> {
            ClientPacketListener nh = mc.getConnection();
            if (nh != null) {
               String trimmed = raw.trim();
               if (trimmed.startsWith("/")) {
                  nh.sendCommand(trimmed.substring(1));
               } else {
                  nh.sendChat(trimmed);
               }
            }
         });
      }
   }
}
