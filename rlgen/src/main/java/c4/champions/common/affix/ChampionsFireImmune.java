package c4.champions.common.affix;

/** 1.12 AffixMolten set Entity.isImmuneToFire by reflection; this is that field (added to Entity by c4.champions.mixin.EntityMixin). */
public interface ChampionsFireImmune {
   void champions$setFireImmune(boolean immune);
}
