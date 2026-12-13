package com.skript.partyinviter.client;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class PartyState {
   private static volatile String activeNumber = null;
   private static volatile long activeSince = 0L;
   private static volatile String lastSentMessage = null;
   private static volatile long lastSentAt = 0L;
   private static volatile String pendingNumber = null;
   private static volatile String pendingMessage = null;
   private static volatile long pendingSince = 0L;
   private static final ConcurrentMap<String, Long> seen = new ConcurrentHashMap<>();
   private static final Object queueLock = new Object();
   private static final Deque<String> queue = new ArrayDeque<>();
   private static final Set<String> handled = new HashSet<>();
   private static long nextAllowedAt = 0L;

   private PartyState() {
   }

   public static void onLocalChat(String message) {
      Config cfg = ConfigManager.get();
      if (cfg.enabled && message != null) {
         lastSentMessage = message;
         lastSentAt = System.currentTimeMillis();
         if (pendingNumber != null) {
            commitPending();
         }

         String num = NumberParser.findHostNumber(message, cfg);
         if (num != null) {
            if (cfg.cancelPartyOnDeniedMessage) {
               pendingNumber = num;
               pendingMessage = message;
               pendingSince = System.currentTimeMillis();
               if (cfg.debugLogging) {
                  PartyInviterClient.LOGGER.info("[PartyInviter] pending host {} (awaiting confirm)", num);
               }
            } else {
               startHosting(num);
            }
         }
      }
   }

   private static void startHosting(String num) {
      Config cfg = ConfigManager.get();
      setActive(num);
      if (cfg.notifyOnHost) {
         ClientFeedback.chat(
            "§a[PartyInviter] Hosting party §f"
               + num
               + "§a — players who type it become clickable to invite"
               + (cfg.autoInvite ? " §7(auto-invite on)" : "")
               + "."
         );
      }

      if (cfg.debugLogging) {
         PartyInviterClient.LOGGER.info("[PartyInviter] hosting party number {}", num);
      }
   }

   public static String getPending() {
      return pendingNumber;
   }

   public static boolean pendingWithinGrace(long ms) {
      return pendingNumber != null && System.currentTimeMillis() - pendingSince < Math.max(0L, ms);
   }

   public static boolean pendingEchoed(String flat) {
      return pendingMessage != null && flat != null && flat.contains(pendingMessage);
   }

   public static void discardPending() {
      if (pendingNumber != null && ConfigManager.get().debugLogging) {
         PartyInviterClient.LOGGER.info("[PartyInviter] host {} blocked — not starting party", pendingNumber);
      }

      pendingNumber = null;
      pendingMessage = null;
   }

   public static void commitPending() {
      String n = pendingNumber;
      pendingNumber = null;
      pendingMessage = null;
      if (n != null) {
         startHosting(n);
      }
   }

   public static void tickPending() {
      if (pendingNumber != null) {
         long ms = Math.max(0, ConfigManager.get().hostDenyGraceMs);
         if (System.currentTimeMillis() - pendingSince >= ms) {
            commitPending();
         }
      }
   }

   public static String getActive() {
      return activeNumber;
   }

   public static long activeSince() {
      return activeSince;
   }

   public static void setActive(String num) {
      activeNumber = num;
      activeSince = System.currentTimeMillis();
      resetSession();
   }

   public static void clear() {
      activeNumber = null;
      pendingNumber = null;
      pendingMessage = null;
      resetSession();
   }

   private static void resetSession() {
      seen.clear();
      synchronized (queueLock) {
         queue.clear();
         handled.clear();
         nextAllowedAt = 0L;
      }
   }

   public static boolean isSelfEcho(String flat) {
      Config cfg = ConfigManager.get();
      if (lastSentMessage != null && !lastSentMessage.isEmpty() && flat != null) {
         long window = Math.max(500, cfg.selfEchoGraceMs);
         return System.currentTimeMillis() - lastSentAt > window ? false : flat.contains(lastSentMessage);
      } else {
         return false;
      }
   }

   public static boolean seenWithin(String name, long withinMs) {
      if (name == null) {
         return false;
      } else {
         Long t = seen.get(name.toLowerCase());
         return t != null && System.currentTimeMillis() - t < withinMs;
      }
   }

   public static void markSeen(String name) {
      if (name != null) {
         seen.put(name.toLowerCase(), System.currentTimeMillis());
      }
   }

   public static void requestAutoInvite(String name, Config cfg) {
      if (name != null) {
         String key = name.toLowerCase();
         synchronized (queueLock) {
            if (!handled.contains(key)) {
               handled.add(key);
               long now = System.currentTimeMillis();
               long interval = Math.max(0, cfg.autoInviteCooldownMs);
               if (now >= nextAllowedAt) {
                  fireInvite(name, cfg);
                  nextAllowedAt = now + interval;
               } else {
                  queue.addLast(name);
                  if (cfg.debugLogging) {
                     PartyInviterClient.LOGGER.info("[PartyInviter] queued {} (queue size {})", name, queue.size());
                  }
               }
            }
         }
      }
   }

   public static void tickAutoInvite() {
      Config cfg = ConfigManager.get();
      if (cfg.enabled && cfg.autoInvite) {
         synchronized (queueLock) {
            if (!queue.isEmpty()) {
               long now = System.currentTimeMillis();
               if (now >= nextAllowedAt) {
                  String name = queue.pollFirst();
                  if (name != null) {
                     fireInvite(name, cfg);
                     nextAllowedAt = now + Math.max(0, cfg.autoInviteCooldownMs);
                  }
               }
            }
         }
      }
   }

   public static int queueSize() {
      synchronized (queueLock) {
         return queue.size();
      }
   }

   private static void fireInvite(String name, Config cfg) {
      ClientFeedback.send(cfg.inviteCommand.replace("{player}", name));
      if (cfg.playSoundOnJoiner) {
         ClientFeedback.sound(cfg.joinerSound, 1.0F);
      }

      if (cfg.debugLogging) {
         PartyInviterClient.LOGGER.info("[PartyInviter] auto-invited {} to party {}", name, activeNumber);
      }
   }
}
