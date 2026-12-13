package com.skript.partyinviter.client;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class NameParser {
   private static final Pattern COLOR_CODES = Pattern.compile("(?i)[§&][0-9A-FK-OR]");
   private static final Pattern WORD_TOKEN = Pattern.compile("[A-Za-z0-9_]{1,16}");

   private NameParser() {
   }

   public static String parse(String flat, Config cfg) {
      if (flat != null && !flat.isEmpty()) {
         String s = COLOR_CODES.matcher(flat).replaceAll("");

         for (String rx : cfg.customNameRegex) {
            if (rx != null && !rx.isEmpty()) {
               try {
                  Matcher m = Pattern.compile(rx).matcher(s);
                  if (m.find() && m.groupCount() >= 1) {
                     String g = m.group(1);
                     if (g != null && !g.isEmpty()) {
                        return g;
                     }
                  }
               } catch (Exception var8) {
               }
            }
         }

         String seps = cfg.nameSeparators != null && !cfg.nameSeparators.isEmpty() ? cfg.nameSeparators : ":";
         int idx = -1;

         for (int i = 0; i < s.length(); i++) {
            if (seps.indexOf(s.charAt(i)) >= 0) {
               idx = i;
               break;
            }
         }

         if (idx <= 0) {
            return null;
         } else {
            String before = s.substring(0, idx);
            Matcher m = WORD_TOKEN.matcher(before);
            String last = null;

            while (m.find()) {
               last = m.group();
            }

            return last;
         }
      } else {
         return null;
      }
   }
}
