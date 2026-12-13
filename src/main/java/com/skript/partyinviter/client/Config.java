package com.skript.partyinviter.client;

import java.util.ArrayList;
import java.util.List;

public class Config {
   public boolean enabled = true;
   public boolean debugLogging = false;
   public boolean requireForToHost = true;
   public String hostKeyword = "for";
   public int minDigits = 1;
   public int maxDigits = 6;
   public boolean enableOverride = true;
   public String overrideKeyword = "for";
   public boolean stopPartyOnServerChange = true;
   public boolean cancelPartyOnDeniedMessage = true;
   public int hostDenyGraceMs = 2500;
   public List<String> hostDenyPhrases = new ArrayList<>(
      List.of("too quickly", "too similar", "wait before", "slow down", "talking too fast", "sending too fast", "please wait")
   );
   public String inviteCommand = "/p invite {player}";
   public boolean autoInvite = false;
   public int autoInviteCooldownMs = 700;
   public boolean clickWholeMessage = true;
   public boolean recolorNumber = false;
   public boolean appendInviteButton = true;
   public String inviteButtonText = " [+Invite]";
   public boolean dedupeInvites = false;
   public int inviteDedupeMs = 8000;
   public boolean scanSystemMessages = true;
   public boolean scanPlayerMessages = true;
   public boolean ignoreOverlay = true;
   public List<String> messageBlacklist = new ArrayList<>();
   public List<String> senderWhitelist = new ArrayList<>();
   public List<String> senderBlacklist = new ArrayList<>();
   public String nameSeparators = ":»>";
   public List<String> customNameRegex = new ArrayList<>();
   public String highlightColor = "GREEN";
   public boolean underline = true;
   public boolean bold = false;
   public boolean italic = false;
   public boolean translucentUI = false;
   public boolean notifyOnHost = true;
   public boolean notifyOnOverride = true;
   public boolean playSoundOnJoiner = true;
   public String joinerSound = "minecraft:block.note_block.pling";
   public int selfEchoGraceMs = 1500;

   public Config copy() {
      Config c = new Config();
      c.enabled = this.enabled;
      c.debugLogging = this.debugLogging;
      c.requireForToHost = this.requireForToHost;
      c.hostKeyword = this.hostKeyword;
      c.minDigits = this.minDigits;
      c.maxDigits = this.maxDigits;
      c.enableOverride = this.enableOverride;
      c.overrideKeyword = this.overrideKeyword;
      c.stopPartyOnServerChange = this.stopPartyOnServerChange;
      c.cancelPartyOnDeniedMessage = this.cancelPartyOnDeniedMessage;
      c.hostDenyGraceMs = this.hostDenyGraceMs;
      c.hostDenyPhrases = new ArrayList<>(this.hostDenyPhrases);
      c.inviteCommand = this.inviteCommand;
      c.autoInvite = this.autoInvite;
      c.autoInviteCooldownMs = this.autoInviteCooldownMs;
      c.clickWholeMessage = this.clickWholeMessage;
      c.recolorNumber = this.recolorNumber;
      c.appendInviteButton = this.appendInviteButton;
      c.inviteButtonText = this.inviteButtonText;
      c.dedupeInvites = this.dedupeInvites;
      c.inviteDedupeMs = this.inviteDedupeMs;
      c.scanSystemMessages = this.scanSystemMessages;
      c.scanPlayerMessages = this.scanPlayerMessages;
      c.ignoreOverlay = this.ignoreOverlay;
      c.messageBlacklist = new ArrayList<>(this.messageBlacklist);
      c.senderWhitelist = new ArrayList<>(this.senderWhitelist);
      c.senderBlacklist = new ArrayList<>(this.senderBlacklist);
      c.nameSeparators = this.nameSeparators;
      c.customNameRegex = new ArrayList<>(this.customNameRegex);
      c.highlightColor = this.highlightColor;
      c.underline = this.underline;
      c.bold = this.bold;
      c.italic = this.italic;
      c.translucentUI = this.translucentUI;
      c.notifyOnHost = this.notifyOnHost;
      c.notifyOnOverride = this.notifyOnOverride;
      c.playSoundOnJoiner = this.playSoundOnJoiner;
      c.joinerSound = this.joinerSound;
      c.selfEchoGraceMs = this.selfEchoGraceMs;
      return c;
   }
}
