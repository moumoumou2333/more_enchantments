package com.moumoumou2333.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.player.PlayerEntity;

public class LifeStealEnchantment extends HealthEnchantment {

    public LifeStealEnchantment() {
        super();
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public void onTargetDamaged( LivingEntity user, Entity target, int level ) {
        if( user instanceof PlayerEntity player && player.isAlive() ) {
            LivingEntity entity;
            if( target instanceof LivingEntity ) {
                entity = ( LivingEntity )target;
            } else if( target instanceof EnderDragonPart part ) {
                entity = part.owner;
            } else {
                return;
            }
            if( player.getHealth() >= player.getMaxHealth() || player.getHungerManager().getFoodLevel() == 0 ) {
                return;
            }
            int heal = ( int )entity.m23_getLastDamageTaken() * level / 10;
            player.heal( ( float )heal );
            player.addExhaustion( ( float )( heal >> 1 ) );
            System.out.println( heal );
        }
    }

}