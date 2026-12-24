package c4.champions.mixin;

/** 1.12 AffixMolten set Entity.isImmuneToFire by reflection; this is that field (added to Entity by {@link EntityMixin}). */
public interface ChampionsFireImmune {
   void champions$setFireImmune(boolean immune);
}
