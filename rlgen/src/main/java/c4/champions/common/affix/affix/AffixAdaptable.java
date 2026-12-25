package c4.champions.common.affix.affix;

import c4.champions.common.affix.core.AffixBase;
import c4.champions.common.affix.core.AffixCategory;
import c4.champions.common.affix.core.AffixNBT;
import c4.champions.common.capability.IChampionship;
import c4.champions.common.config.ConfigHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;

/** 1.12 AffixAdaptable: consecutive hits of the same damage type (1.21 damage type message id) do 15% less each, down to 10% */
public class AffixAdaptable extends AffixBase {
   public AffixAdaptable() {
      super("adaptable", AffixCategory.DEFENSE);
   }

   @Override
   public float onHurt(Mob entity, IChampionship cap, DamageSource source, float amount, float newAmount) {
      String type = source.getMsgId();
      DamageType damageType = AffixNBT.getData(cap, this.getIdentifier(), DamageType::new);
      if (damageType.name.equalsIgnoreCase(type)) {
         newAmount = (float)((double)newAmount - (double)amount * ConfigHandler.affix.adaptable.damageReductionIncrement * (double)damageType.count);
         damageType.count++;
      } else {
         damageType.name = type;
         damageType.count = 0;
      }
      damageType.saveData(entity);
      return Math.max(amount * (float)(1.0 - ConfigHandler.affix.adaptable.maxDamageReduction), newAmount);
   }

   public static class DamageType extends AffixNBT {
      String name;
      int count;

      @Override
      public void readFromNBT(CompoundTag tag) {
         this.name = tag.getString("name");
         this.count = tag.getInt("count");
      }

      @Override
      public CompoundTag writeToNBT() {
         CompoundTag compound = new CompoundTag();
         compound.putString("name", this.name);
         compound.putInt("count", this.count);
         return compound;
      }
   }
}
