package com.oblivioussp.spartanweaponry.item;

/** 1.12 IBlockingWeapon (the parrying dagger, switched off in RLCraft). */
public interface IBlockingWeapon {
   boolean canBlockMelee();

   boolean canBlockProjectiles();
}
