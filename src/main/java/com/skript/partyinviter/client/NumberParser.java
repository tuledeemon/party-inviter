package com.skript.partyinviter.client;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class NumberParser {
   private NumberParser() {
   }

   public static Pattern tokenPattern(String number) {
      return Pattern.compile("(?<![\\w])" + Pattern.quote(number) + "(?![\\w])");
   }

   public static boolean containsNumber(String text, String number) {
      return text != null && number != null && !number.isEmpty() ? tokenPattern(number).matcher(text).find() : false;
   }

   private static Pattern anyNumberPattern(Config cfg) {
      int min = Math.max(1, cfg.minDigits);
      int max = Math.max(min, cfg.maxDigits);
      return Pattern.compile("(?<![\\w])(\\d{" + min + "," + max + "})(?![\\w])");
   }

   public static String findHostNumber(String text, Config cfg) {
      if (text == null || text.isEmpty()) {
         return null;
      } else if (cfg.requireForToHost && !KeywordUtil.contains(text, cfg.hostKeyword)) {
         return null;
      } else {
         Matcher m = anyNumberPattern(cfg).matcher(text);
         return m.find() ? m.group(1) : null;
      }
   }

   public static String firstNumber(String text, Config cfg) {
      if (text != null && !text.isEmpty()) {
         Matcher m = anyNumberPattern(cfg).matcher(text);
         return m.find() ? m.group(1) : null;
      } else {
         return null;
      }
   }
}
