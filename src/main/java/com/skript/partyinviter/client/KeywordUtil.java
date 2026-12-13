package com.skript.partyinviter.client;

import java.util.regex.Pattern;

public final class KeywordUtil {
   private KeywordUtil() {
   }

   public static boolean contains(String text, String keyword) {
      if (text != null && keyword != null && !keyword.isEmpty()) {
         Pattern p = Pattern.compile("(?i)(?<![\\p{L}])" + Pattern.quote(keyword) + "(?![\\p{L}])");
         return p.matcher(text).find();
      } else {
         return false;
      }
   }
}
