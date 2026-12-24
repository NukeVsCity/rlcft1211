package net.silentchaos512.scalinghealth.lib;

import java.util.Calendar;
import javax.annotation.Nullable;
import net.silentchaos512.scalinghealth.ScalingHealth;

/** 1.12 EnumResetTime (RLCraft: NONE for both difficulty and health). The 1.12 bug comparing today's month/year with itself is kept. */
public enum EnumResetTime {
   NONE,
   SUNDAY,
   MONDAY,
   TUESDAY,
   WEDNESDAY,
   THURSDAY,
   FRIDAY,
   SATURDAY,
   DAILY,
   MONTHLY;

   public boolean shouldReset(Calendar today, Calendar lastTimePlayed) {
      int todayDate = today.get(Calendar.DATE);
      int lastDate = lastTimePlayed.get(Calendar.DATE);
      int todayMonth = today.get(Calendar.MONTH);
      int lastMonth = today.get(Calendar.MONTH);
      int todayYear = today.get(Calendar.YEAR);
      int lastYear = today.get(Calendar.YEAR);
      boolean isSameDate = todayDate == lastDate && todayMonth == lastMonth && todayYear == lastYear;
      switch (this) {
         case NONE:
            return false;
         case DAILY:
            return !isSameDate;
         case MONTHLY:
            return todayMonth != lastMonth;
         case SUNDAY:
         case MONDAY:
         case TUESDAY:
         case WEDNESDAY:
         case THURSDAY:
         case FRIDAY:
         case SATURDAY:
            Calendar nextReset = this.getNextResetDay(lastTimePlayed);
            return !today.before(nextReset);
         default:
            ScalingHealth.LOGGER.warn("Unknown EnumResetTime: " + this);
            return false;
      }
   }

   @Nullable
   private Calendar getNextResetDay(Calendar lastTimePlayed) {
      Calendar nextReset = Calendar.getInstance();
      nextReset.setTime(lastTimePlayed.getTime());
      nextReset.set(Calendar.HOUR, 0);
      nextReset.set(Calendar.MINUTE, 1);
      nextReset.set(Calendar.SECOND, 1);
      nextReset.set(Calendar.AM_PM, 0);
      nextReset.add(Calendar.DATE, 1);
      int nextResetDayOfWeek = this.getNextResetDayOfWeek();
      if (nextResetDayOfWeek < 0) {
         return null;
      }
      while (nextReset.get(Calendar.DAY_OF_WEEK) != nextResetDayOfWeek) {
         nextReset.add(Calendar.DATE, 1);
      }
      return nextReset;
   }

   private int getNextResetDayOfWeek() {
      switch (this) {
         case SUNDAY:
            return 1;
         case MONDAY:
            return 2;
         case TUESDAY:
            return 3;
         case WEDNESDAY:
            return 4;
         case THURSDAY:
            return 5;
         case FRIDAY:
            return 6;
         case SATURDAY:
            return 7;
         default:
            return -1;
      }
   }
}
