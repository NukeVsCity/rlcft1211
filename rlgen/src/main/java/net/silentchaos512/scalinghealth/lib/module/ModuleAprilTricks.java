package net.silentchaos512.scalinghealth.lib.module;

import java.util.Calendar;

/** 1.12 ModuleAprilTricks (RLCraft: enabled, not forced): April 1st and 2nd. */
public class ModuleAprilTricks {
   public static ModuleAprilTricks instance = new ModuleAprilTricks();
   public Calendar today;
   private boolean rightDay = this.checkDate();
   boolean moduleEnabled = true;
   boolean forcedOn = false;

   private boolean checkDate() {
      this.today = Calendar.getInstance();
      int month = this.today.get(Calendar.MONTH);
      int date = this.today.get(Calendar.DATE);
      this.rightDay = month == 3 && date >= 1 && date <= 2;
      return this.rightDay;
   }

   public boolean isEnabled() {
      return this.moduleEnabled || this.forcedOn;
   }

   public boolean isRightDay() {
      return this.rightDay || this.forcedOn;
   }

   public boolean isForcedOn() {
      return this.forcedOn;
   }
}
