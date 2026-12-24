package c4.champions.common.affix;

import java.util.ArrayDeque;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;

/**
 * 1.12 LivingKnockBackEvent carried the attacker (getOriginalAttacker); the 1.21 event does not. The champions mixins push the attacker
 * around LivingEntity.hurt (the source's attacker, like 1.12 attackEntityFrom's knockBack(trueSource, ...)) and Mob.doHurtTarget (the
 * mob itself, like 1.12 EntityMob.attackEntityAsMob's knockBack(this, ...)).
 */
public final class KnockbackContext {
   private static final ThreadLocal<ArrayDeque<Object>> STACK = ThreadLocal.withInitial(ArrayDeque::new);
   private static final Object NONE = new Object();

   private KnockbackContext() {
   }

   public static void push(@Nullable LivingEntity attacker) {
      STACK.get().push(attacker == null ? NONE : attacker);
   }

   public static void pop() {
      ArrayDeque<Object> s = STACK.get();
      if (!s.isEmpty()) {
         s.pop();
      }
   }

   /** cleared every server tick, in case an exception skipped a pop */
   public static void reset() {
      STACK.get().clear();
   }

   @Nullable
   public static LivingEntity current() {
      Object o = STACK.get().peek();
      return o instanceof LivingEntity l ? l : null;
   }
}
