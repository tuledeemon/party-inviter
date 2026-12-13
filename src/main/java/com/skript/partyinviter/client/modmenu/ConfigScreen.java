package com.skript.partyinviter.client.modmenu;

import com.skript.partyinviter.client.Config;
import com.skript.partyinviter.client.ConfigManager;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class ConfigScreen extends Screen {
   private final Screen parent;
   private final Config working;
   private static int lastTab = 0;
   private static final String[] TABS = new String[]{"Host", "Joiners", "Filtering", "Appearance"};
   private static final String[] COLOR_NAMES = new String[]{
      "BLACK",
      "DARK_BLUE",
      "DARK_GREEN",
      "DARK_AQUA",
      "DARK_RED",
      "DARK_PURPLE",
      "GOLD",
      "GRAY",
      "DARK_GRAY",
      "BLUE",
      "GREEN",
      "AQUA",
      "RED",
      "LIGHT_PURPLE",
      "YELLOW",
      "WHITE"
   };
   private static final int[] COLOR_RGB = new int[]{
      -16777216, -16777046, -16733696, -16733526, -5636096, -5635926, -22016, -5592406, -11184811, -11184641, -11141291, -11141121, -43691, -43521, -171, -1
   };
   private int panelW;
   private int panelH;
   private int panelX;
   private int panelY;
   private final int sidebarW = 150;
   private int contentX;
   private int contentY;
   private int contentW;
   private int contentH;
   private static final int ROW_H = 44;
   private static final int SEC_H = 26;
   private static final int COLOR_ROW_H = 60;
   private static final int PREVIEW_ROW_H = 56;
   private static final int TOGGLE_W = 36;
   private static final int TOGGLE_H = 18;
   private static final int FIELD_W = 130;
   private static final int FIELD_H = 18;
   private static final int SWATCH_SIZE = 14;
   private static final int SWATCH_GAP = 3;
   private double scrollY = 0.0;
   private double maxScroll = 0.0;
   private final List<ConfigScreen.Row> rows = new ArrayList<>();
   private static final int C_DIM_OVERLAY = -1442840576;
   private static final int C_DIM_OVERLAY_GLASS = 1140850688;
   private static final int C_PANEL_BG = -233038818;
   private static final int C_PANEL_BG_GLASS = 1427905566;
   private static final int C_PANEL_BORDER = 1157627903;
   private static final int C_PANEL_BORDER_GLASS = 1728053247;
   private static final int C_CARD_BG = -13882322;
   private static final int C_CARD_BG_GLASS = 1996488704;
   private static final int C_TAB_SELECT = -12961220;
   private static final int C_TAB_HOVER = 1442840575;
   private static final int C_TEXT = -855310;
   private static final int C_LABEL = -1381654;
   private static final int C_DIM = -7434605;
   private static final int C_DESC = -6776675;
   private static final int C_GREEN = -13577896;
   private static final int C_TOGGLE_OFF = -12040118;
   private static final int C_KNOB = -1;
   private static final int C_DIVIDER = 872415231;
   private static final int C_TITLE = -1;
   private static final int C_INPUT_BG = -14935010;
   private static final int C_SWATCH_OUTLINE = -1;
   private static final int C_PREVIEW_BG = -14935010;

   public ConfigScreen(Screen parent) {
      this(parent, ConfigManager.get());
   }

   public ConfigScreen(Screen parent, Config initial) {
      super(Component.literal("PartyInviter Settings"));
      this.parent = parent;
      this.working = initial.copy();
   }

   protected void init() {
      this.panelW = Math.min(620, this.width - 40);
      this.panelH = Math.min(400, this.height - 40);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      this.contentX = this.panelX + 150 + 8;
      this.contentY = this.panelY + 56;
      this.contentW = this.panelW - 150 - 24;
      this.contentH = this.panelH - 56 - 44;
      this.buildRows();
      int btnW = 80;
      int btnH = 20;
      int by = this.panelY + this.panelH - 30;
      this.addRenderableWidget(
         Button.builder(Component.literal("Cancel"), b -> this.onClose()).bounds(this.panelX + this.panelW - btnW * 2 - 20, by, btnW, btnH).build()
      );
      this.addRenderableWidget(Button.builder(Component.literal("Save"), b -> {
         ConfigManager.apply(this.working);
         this.onClose();
      }).bounds(this.panelX + this.panelW - btnW - 12, by, btnW, btnH).build());
   }

   private void buildRows() {
      this.rows.clear();
      switch (lastTab) {
         case 0:
            this.buildHost();
            break;
         case 1:
            this.buildJoiners();
            break;
         case 2:
            this.buildFiltering();
            break;
         case 3:
            this.buildAppearance();
      }

      this.layoutRows();
   }

   private void buildHost() {
      this.section("General");
      this.bool("Enable mod", "enabled", "Master toggle for the entire mod");
      this.bool("Debug logging", "debugLogging", "Log activity to the console");
      this.section("Hosting (your messages)");
      this.bool("Require 'for' to host", "requireForToHost", "Only start hosting when your message has the keyword");
      this.text("Host keyword", "hostKeyword", "Word that marks a host message, e.g. for");
      this.text("Min digits", "minDigits", "Shortest number that counts as a party");
      this.text("Max digits", "maxDigits", "Longest number that counts as a party");
      this.section("Override (others claiming it)");
      this.bool("Enable override", "enableOverride", "Let others take over your number");
      this.text("Override keyword", "overrideKeyword", "Their number + this word overwrites you");
      this.section("Auto-stop");
      this.bool("Stop on match/server change", "stopPartyOnServerChange", "End the party when you enter a match / sub-server");
      this.bool("Cancel if host msg denied", "cancelPartyOnDeniedMessage", "Cancel if the server blocks your host message");
      this.text("Denied grace (ms)", "hostDenyGraceMs", "Window after hosting to watch for a denial");
      this.text("Denied phrases", "hostDenyPhrases", "Comma-separated anti-spam phrases to detect");
   }

   private void buildJoiners() {
      this.section("Invite action");
      this.text("Invite command", "inviteCommand", "Use {player} for the joiner's name");
      this.bool("Auto-invite (no click)", "autoInvite", "Invite joiners automatically, no click needed");
      this.text("Invite interval (ms)", "autoInviteCooldownMs", "1st joiner instant; rest queued, one per interval");
      this.section("Click display");
      this.bool("Whole message clickable", "clickWholeMessage", "Click anywhere on a joiner's line (keeps colors)");
      this.bool("Recolor the number", "recolorNumber", "Recolor just the number (flattens original colors)");
      this.bool("Append [+Invite] button", "appendInviteButton", "Add a clickable button to the message");
      this.text("Button text", "inviteButtonText", "Text of the appended button");
      this.section("Anti-spam");
      this.bool("Don't re-highlight", "dedupeInvites", "Skip the same joiner twice within the cooldown");
      this.text("Re-highlight cooldown (ms)", "inviteDedupeMs", "Window used for the option above");
      this.section("Sounds & notices");
      this.bool("Sound on joiner", "playSoundOnJoiner", "Play a sound when a joiner is detected");
      this.text("Joiner sound", "joinerSound", "Sound ID, e.g. minecraft:block.note_block.pling");
      this.bool("Notify on host", "notifyOnHost", "Chat message when you start hosting");
      this.bool("Notify on override", "notifyOnOverride", "Chat message when your party is taken");
   }

   private void buildFiltering() {
      this.section("Message sources");
      this.bool("Scan system messages", "scanSystemMessages", "Server-formatted chat (most MCPVP chat)");
      this.bool("Scan player messages", "scanPlayerMessages", "Vanilla signed player chat");
      this.bool("Ignore action bar", "ignoreOverlay", "Skip overlay / hotbar messages");
      this.section("Filters");
      this.text("Message blacklist", "messageBlacklist", "Skip messages containing these strings");
      this.text("Sender whitelist", "senderWhitelist", "Only react to these senders (empty = all)");
      this.text("Sender blacklist", "senderBlacklist", "Never react to these senders");
      this.section("Sender-name parsing");
      this.text("Name separators", "nameSeparators", "Chars that follow a username, e.g. :»>");
      this.text("Custom name regex", "customNameRegex", "Comma-separated; group 1 = name");
      this.section("Advanced");
      this.text("Self-echo grace (ms)", "selfEchoGraceMs", "Ignore the server echoing your own message");
   }

   private void buildAppearance() {
      this.section("Clickable text style");
      this.color("Highlight color", "highlightColor", "Click a swatch to set the chat color");
      this.bool("Underline", "underline", "Underline the clickable text");
      this.bool("Bold", "bold", "Bold the clickable text");
      this.bool("Italic", "italic", "Italicize the clickable text");
      this.section("Preview");
      this.preview();
      this.section("Menu");
      this.bool("Translucent UI", "translucentUI", "Liquid-glass effect on the config menu");
   }

   private void section(String title) {
      this.rows.add(new ConfigScreen.Row(ConfigScreen.Row.Kind.SECTION, title, null, null));
   }

   private void bool(String label, String fieldName, String tip) {
      this.rows.add(new ConfigScreen.Row(ConfigScreen.Row.Kind.BOOL, label, fieldName, tip));
   }

   private void color(String label, String fieldName, String tip) {
      this.rows.add(new ConfigScreen.Row(ConfigScreen.Row.Kind.COLOR, label, fieldName, tip));
   }

   private void preview() {
      this.rows.add(new ConfigScreen.Row(ConfigScreen.Row.Kind.PREVIEW, null, null, null));
   }

   private void text(String label, String fieldName, String tip) {
      ConfigScreen.Row r = new ConfigScreen.Row(ConfigScreen.Row.Kind.TEXT, label, fieldName, tip);

      try {
         Field f = Config.class.getField(fieldName);
         Object v = f.get(this.working);
         String s;
         if (!(v instanceof List<?> list)) {
            s = String.valueOf(v);
         } else {
            StringBuilder sb = new StringBuilder();

            for (Object o : list) {
               if (sb.length() > 0) {
                  sb.append(", ");
               }

               sb.append(String.valueOf(o));
            }

            s = sb.toString();
         }

         EditBox tf = new EditBox(this.font, 0, 0, 130, 18, Component.literal(label));
         tf.setMaxLength(512);
         tf.setValue(s);
         tf.setTextColor(-1);
         tf.setResponder(nv -> this.writeField(fieldName, nv));
         r.field = tf;
         this.addRenderableWidget(tf);
      } catch (Exception var12) {
      }

      this.rows.add(r);
   }

   private void layoutRows() {
      int y = 0;

      for (ConfigScreen.Row r : this.rows) {
         r.y = y;
         r.h = this.heightFor(r.kind);
         y += r.h;
      }

      this.maxScroll = Math.max(0, y - this.contentH);
      if (this.scrollY > this.maxScroll) {
         this.scrollY = this.maxScroll;
      }

      this.positionFields();
   }

   private int heightFor(ConfigScreen.Row.Kind kind) {
      return switch (kind) {
         case SECTION -> 26;
         case BOOL, TEXT -> 44;
         case COLOR -> 60;
         case PREVIEW -> 56;
      };
   }

   private void positionFields() {
      for (ConfigScreen.Row r : this.rows) {
         if (r.field != null) {
            int rowAbsY = this.contentY + r.y - (int)this.scrollY;
            int fy = rowAbsY + 10;
            int fx = this.contentX + this.contentW - 130 - 8;
            r.field.setPosition(fx, fy);
            boolean visible = rowAbsY + 44 > this.contentY && rowAbsY < this.contentY + this.contentH;
            r.field.visible = visible;
            r.field.active = visible;
         }
      }
   }

   private boolean readBool(String name) {
      try {
         return Config.class.getField(name).getBoolean(this.working);
      } catch (Exception var3) {
         return false;
      }
   }

   private void toggleBool(String name) {
      try {
         Field f = Config.class.getField(name);
         f.setBoolean(this.working, !f.getBoolean(this.working));
      } catch (Exception var3) {
      }
   }

   private void setStringField(String name, String v) {
      try {
         Config.class.getField(name).set(this.working, v);
      } catch (Exception var4) {
      }
   }

   private String getStringField(String name) {
      try {
         return String.valueOf(Config.class.getField(name).get(this.working));
      } catch (Exception var3) {
         return "";
      }
   }

   private void writeField(String fieldName, String text) {
      try {
         Field f = Config.class.getField(fieldName);
         Class<?> t = f.getType();
         if (t == int.class) {
            f.setInt(this.working, this.parseIntSafe(text, f.getInt(this.working)));
         } else if (t == long.class) {
            f.setLong(this.working, this.parseLongSafe(text, f.getLong(this.working)));
         } else if (t == double.class) {
            f.setDouble(this.working, this.parseDoubleSafe(text, f.getDouble(this.working)));
         } else if (t == float.class) {
            f.setFloat(this.working, this.parseFloatSafe(text, f.getFloat(this.working)));
         } else if (t == String.class) {
            f.set(this.working, text);
         } else if (List.class.isAssignableFrom(t)) {
            List<String> out = new ArrayList<>();

            for (String s : text.split(",")) {
               String v = s.trim();
               if (!v.isEmpty()) {
                  out.add(v);
               }
            }

            f.set(this.working, out);
         }
      } catch (Exception var11) {
      }
   }

   private int parseIntSafe(String s, int d) {
      try {
         return Integer.parseInt(s.trim());
      } catch (Exception var4) {
         return d;
      }
   }

   private long parseLongSafe(String s, long d) {
      try {
         return Long.parseLong(s.trim());
      } catch (Exception var5) {
         return d;
      }
   }

   private double parseDoubleSafe(String s, double d) {
      try {
         return Double.parseDouble(s.trim());
      } catch (Exception var5) {
         return d;
      }
   }

   private float parseFloatSafe(String s, float d) {
      try {
         return Float.parseFloat(s.trim());
      } catch (Exception var4) {
         return d;
      }
   }

   private int swatchStripX() {
      return this.contentX + 12;
   }

   private int swatchStripY(int rowAbsY) {
      return rowAbsY + 36;
   }

   private int swatchX(int idx) {
      return this.swatchStripX() + idx * 17;
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
      double mx = event.x();
      double my = event.y();
      int ty = this.panelY + 24;
      int tx = this.panelX + 12;
      int tw = 134;
      int th = 28;

      for (int i = 0; i < TABS.length; i++) {
         int yy = ty + i * (th + 4);
         if (mx >= tx && mx <= tx + tw && my >= yy && my <= yy + th) {
            if (lastTab != i) {
               lastTab = i;
               this.scrollY = 0.0;
               Minecraft.getInstance().gui.setScreen(this);
            }

            return true;
         }
      }

      if (mx >= this.contentX && mx <= this.contentX + this.contentW && my >= this.contentY && my <= this.contentY + this.contentH) {
         for (ConfigScreen.Row r : this.rows) {
            int rowAbsY = this.contentY + r.y - (int)this.scrollY;
            if (rowAbsY + r.h >= this.contentY && rowAbsY <= this.contentY + this.contentH) {
               if (r.kind == ConfigScreen.Row.Kind.BOOL) {
                  int tgX = this.contentX + this.contentW - 36 - 8;
                  int tgY = rowAbsY + 10;
                  if (mx >= tgX && mx <= tgX + 36 && my >= tgY && my <= tgY + 18) {
                     this.toggleBool(r.fieldName);
                     return true;
                  }
               } else if (r.kind == ConfigScreen.Row.Kind.COLOR) {
                  int sy = this.swatchStripY(rowAbsY);
                  if (my >= sy && my <= sy + 14) {
                     for (int ix = 0; ix < COLOR_NAMES.length; ix++) {
                        int sx = this.swatchX(ix);
                        if (mx >= sx && mx <= sx + 14) {
                           this.setStringField(r.fieldName, COLOR_NAMES[ix]);
                           return true;
                        }
                     }
                  }
               }
            }
         }
      }

      return super.mouseClicked(event, doubled);
   }

   public boolean mouseScrolled(double mx, double my, double hAmt, double vAmt) {
      if (mx >= this.contentX && mx <= this.contentX + this.contentW && my >= this.contentY && my <= this.contentY + this.contentH) {
         this.scrollY -= vAmt * 18.0;
         if (this.scrollY < 0.0) {
            this.scrollY = 0.0;
         }

         if (this.scrollY > this.maxScroll) {
            this.scrollY = this.maxScroll;
         }

         this.positionFields();
         return true;
      } else {
         return super.mouseScrolled(mx, my, hAmt, vAmt);
      }
   }

   public void extractBackground(GuiGraphicsExtractor ctx, int mx, int my, float delta) {
      super.extractBackground(ctx, mx, my, delta);
      boolean glass = this.working.translucentUI;
      int dimColor = glass ? 1140850688 : -1442840576;
      int panelBg = glass ? 1427905566 : -233038818;
      int panelBorder = glass ? 1728053247 : 1157627903;
      ctx.fill(0, 0, this.width, this.height, dimColor);
      this.drawRoundRect(ctx, this.panelX, this.panelY, this.panelX + this.panelW, this.panelY + this.panelH, 12, panelBg);
      this.drawRoundRectOutline(ctx, this.panelX, this.panelY, this.panelX + this.panelW, this.panelY + this.panelH, 12, panelBorder);
      int ty = this.panelY + 24;
      int tx = this.panelX + 12;
      int tw = 134;
      int th = 28;

      for (int i = 0; i < TABS.length; i++) {
         int yy = ty + i * (th + 4);
         boolean selected = i == lastTab;
         boolean hover = mx >= tx && mx <= tx + tw && my >= yy && my <= yy + th;
         if (selected) {
            this.drawRoundRect(ctx, tx, yy, tx + tw, yy + th, 8, -12961220);
         } else if (hover) {
            this.drawRoundRect(ctx, tx, yy, tx + tw, yy + th, 8, 1442840575);
         }

         int tcol = selected ? -855310 : -1381654;
         ctx.text(this.font, TABS[i], tx + 14, yy + (th - 8) / 2, tcol, false);
      }

      ctx.fill(this.panelX + 150, this.panelY + 14, this.panelX + 150 + 1, this.panelY + this.panelH - 14, 872415231);
      ctx.text(this.font, TABS[lastTab], this.contentX, this.panelY + 26, -1, false);
      ctx.enableScissor(this.contentX - 2, this.contentY, this.contentX + this.contentW + 8, this.contentY + this.contentH);

      for (ConfigScreen.Row r : this.rows) {
         int rowAbsY = this.contentY + r.y - (int)this.scrollY;
         if (rowAbsY + r.h >= this.contentY && rowAbsY <= this.contentY + this.contentH) {
            switch (r.kind) {
               case SECTION:
                  ctx.text(this.font, r.label.toUpperCase(Locale.ROOT), this.contentX + 4, rowAbsY + 26 - 12, -7434605, false);
                  break;
               case BOOL:
                  this.drawCardWithLabel(ctx, r, rowAbsY, 38, () -> {
                     int tgX = this.contentX + this.contentW - 36 - 8;
                     int tgY = rowAbsY + 10;
                     this.drawToggle(ctx, tgX, tgY, this.readBool(r.fieldName));
                  });
                  break;
               case TEXT:
                  this.drawCardWithLabel(ctx, r, rowAbsY, 38, () -> {
                     int fx = this.contentX + this.contentW - 130 - 10;
                     int fy = rowAbsY + 10 - 1;
                     this.drawRoundRect(ctx, fx, fy, fx + 130 + 4, fy + 18 + 2, 4, -14935010);
                  });
                  break;
               case COLOR:
                  this.drawCardWithLabel(ctx, r, rowAbsY, 54, () -> {});
                  String current = this.getStringField(r.fieldName);
                  int sy = this.swatchStripY(rowAbsY);

                  for (int i = 0; i < COLOR_NAMES.length; i++) {
                     int sx = this.swatchX(i);
                     if (COLOR_NAMES[i].equalsIgnoreCase(current)) {
                        this.drawRoundRect(ctx, sx - 2, sy - 2, sx + 14 + 2, sy + 14 + 2, 4, -1);
                     }

                     this.drawRoundRect(ctx, sx, sy, sx + 14, sy + 14, 3, COLOR_RGB[i]);
                  }
                  break;
               case PREVIEW:
                  this.drawRoundRect(ctx, this.contentX, rowAbsY, this.contentX + this.contentW, rowAbsY + 56 - 6, 8, -14935010);
                  MutableComponent line = this.buildPreviewText();
                  int textW = this.font.width(line);
                  int tx2 = this.contentX + (this.contentW - textW) / 2;
                  int ty2 = rowAbsY + 21;
                  ctx.text(this.font, line, tx2, ty2, -1, false);
            }
         }
      }

      ctx.disableScissor();
   }

   private void drawCardWithLabel(GuiGraphicsExtractor ctx, ConfigScreen.Row r, int rowAbsY, int cardH, ConfigScreen.Drawer extra) {
      int cardBg = this.working.translucentUI ? 1996488704 : -13882322;
      this.drawRoundRect(ctx, this.contentX, rowAbsY, this.contentX + this.contentW, rowAbsY + cardH, 8, cardBg);
      ctx.text(this.font, r.label, this.contentX + 12, rowAbsY + 8, -855310, false);
      if (r.tooltip != null && !r.tooltip.isEmpty()) {
         ctx.text(this.font, r.tooltip, this.contentX + 12, rowAbsY + 22, -6776675, false);
      }

      extra.draw();
   }

   private MutableComponent buildPreviewText() {
      ChatFormatting f;
      try {
         f = ChatFormatting.valueOf(this.working.highlightColor.trim().toUpperCase(Locale.ROOT));
      } catch (RuntimeException var4) {
         f = ChatFormatting.GREEN;
      }

      MutableComponent num = Component.literal("222").withStyle(f);
      if (this.working.underline) {
         num = num.withStyle(ChatFormatting.UNDERLINE);
      }

      if (this.working.bold) {
         num = num.withStyle(ChatFormatting.BOLD);
      }

      if (this.working.italic) {
         num = num.withStyle(ChatFormatting.ITALIC);
      }

      MutableComponent btn = Component.literal(this.working.inviteButtonText == null ? "" : this.working.inviteButtonText).withStyle(f);
      return Component.literal("Steve: ").append(num).append(btn);
   }

   public void extractRenderState(GuiGraphicsExtractor ctx, int mx, int my, float delta) {
      super.extractRenderState(ctx, mx, my, delta);
      if (this.maxScroll > 0.0) {
         int sbX = this.contentX + this.contentW + 4;
         int sbY = this.contentY;
         int sbH = this.contentH;
         ctx.fill(sbX, sbY, sbX + 3, sbY + sbH, 872415231);
         int thumbH = (int)Math.max(20.0, sbH * (sbH / (sbH + this.maxScroll)));
         int thumbY = sbY + (int)((sbH - thumbH) * (this.scrollY / this.maxScroll));
         ctx.fill(sbX, thumbY, sbX + 3, thumbY + thumbH, -855638017);
      }
   }

   private void drawToggle(GuiGraphicsExtractor ctx, int x, int y, boolean on) {
      int bg = on ? -13577896 : -12040118;
      this.drawRoundRect(ctx, x, y, x + 36, y + 18, 9, bg);
      int knobR = 7;
      int knobX = on ? x + 36 - 2 - knobR * 2 : x + 2;
      int knobY = y + 2;
      this.drawRoundRect(ctx, knobX, knobY, knobX + knobR * 2, knobY + knobR * 2, knobR, -1);
   }

   private void drawRoundRect(GuiGraphicsExtractor ctx, int x1, int y1, int x2, int y2, int r, int color) {
      if (r <= 0) {
         ctx.fill(x1, y1, x2, y2, color);
      } else {
         ctx.fill(x1 + r, y1, x2 - r, y2, color);
         ctx.fill(x1, y1 + r, x1 + r, y2 - r, color);
         ctx.fill(x2 - r, y1 + r, x2, y2 - r, color);

         for (int i = 0; i < r; i++) {
            int dy = r - 1 - i;
            int dx = (int)Math.round(Math.sqrt(r * r - dy * dy));
            ctx.fill(x1 + r - dx, y1 + i, x1 + r, y1 + i + 1, color);
            ctx.fill(x2 - r, y1 + i, x2 - r + dx, y1 + i + 1, color);
            ctx.fill(x1 + r - dx, y2 - i - 1, x1 + r, y2 - i, color);
            ctx.fill(x2 - r, y2 - i - 1, x2 - r + dx, y2 - i, color);
         }
      }
   }

   private void drawRoundRectOutline(GuiGraphicsExtractor ctx, int x1, int y1, int x2, int y2, int r, int color) {
      ctx.fill(x1 + r, y1, x2 - r, y1 + 1, color);
      ctx.fill(x1 + r, y2 - 1, x2 - r, y2, color);
      ctx.fill(x1, y1 + r, x1 + 1, y2 - r, color);
      ctx.fill(x2 - 1, y1 + r, x2, y2 - r, color);

      for (int i = 0; i < r; i++) {
         int dy = r - 1 - i;
         int dx = (int)Math.round(Math.sqrt(r * r - dy * dy));
         if (i == 0) {
            ctx.fill(x1 + r - dx, y1 + i, x1 + r, y1 + i + 1, color);
            ctx.fill(x2 - r, y1 + i, x2 - r + dx, y1 + i + 1, color);
            ctx.fill(x1 + r - dx, y2 - i - 1, x1 + r, y2 - i, color);
            ctx.fill(x2 - r, y2 - i - 1, x2 - r + dx, y2 - i, color);
         } else {
            int dxPrev = (int)Math.round(Math.sqrt(r * r - (dy + 1) * (dy + 1)));
            ctx.fill(x1 + r - dx, y1 + i, x1 + r - dxPrev + 1, y1 + i + 1, color);
            ctx.fill(x2 - r + dxPrev - 1, y1 + i, x2 - r + dx, y1 + i + 1, color);
            ctx.fill(x1 + r - dx, y2 - i - 1, x1 + r - dxPrev + 1, y2 - i, color);
            ctx.fill(x2 - r + dxPrev - 1, y2 - i - 1, x2 - r + dx, y2 - i, color);
         }
      }
   }

   public void onClose() {
      Minecraft.getInstance().gui.setScreen(this.parent);
   }

   private interface Drawer {
      void draw();
   }

   private static class Row {
      ConfigScreen.Row.Kind kind;
      String label;
      String tooltip;
      String fieldName;
      int y;
      int h;
      EditBox field;

      Row(ConfigScreen.Row.Kind kind, String label, String fieldName, String tooltip) {
         this.kind = kind;
         this.label = label;
         this.fieldName = fieldName;
         this.tooltip = tooltip;
      }

      static enum Kind {
         SECTION,
         BOOL,
         TEXT,
         COLOR,
         PREVIEW;
      }
   }
}
