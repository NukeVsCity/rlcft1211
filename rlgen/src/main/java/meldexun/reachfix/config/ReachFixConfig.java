package meldexun.reachfix.config;

/** ReachFixConfig 1.0.8 with the values of RLCraft 2.9.3 config/reachfix.cfg (the server-synced copy is the same). */
public class ReachFixConfig {
   private static final ReachFixConfig INSTANCE = new ReachFixConfig();
   public boolean enabled = true;
   public double entityReach = 4.0;
   public double entityReachCreative = 4.5;
   public boolean forceInteractionInsideVehicles = true;
   public double reach = 4.5;
   public double reachCreative = 5.0;

   public static ReachFixConfig getInstance() {
      return INSTANCE;
   }
}
