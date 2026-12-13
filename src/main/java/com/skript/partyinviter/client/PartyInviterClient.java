package com.skript.partyinviter.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PartyInviterClient implements ClientModInitializer {
   public static final String MOD_ID = "partyinviter";
   public static final Logger LOGGER = LoggerFactory.getLogger("partyinviter");

   public void onInitializeClient() {
      ConfigManager.init();
      Commands.register();
      ClientSendMessageEvents.CHAT.register(PartyState::onLocalChat);
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         if (client.player != null) {
            PartyState.tickPending();
            PartyState.tickAutoInvite();
         }
      });
      ClientPlayConnectionEvents.JOIN.register((Join)(handler, sender, client) -> {
         Config cfg = ConfigManager.get();
         if (cfg.stopPartyOnServerChange && PartyState.getActive() != null) {
            PartyState.clear();
            if (cfg.notifyOnOverride) {
               ClientFeedback.chat("§7[PartyInviter] Entered a new server/match — party stopped.");
            }
         }
      });
      LOGGER.info("MCPVP Party Inviter loaded — config at {}", ConfigManager.path());
   }
}
