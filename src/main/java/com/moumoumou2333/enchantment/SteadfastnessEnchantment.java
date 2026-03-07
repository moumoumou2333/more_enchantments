package com.moumoumou2333.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.player.PlayerEntity;

public class SteadfastnessEnchantment extends HealthEnchantment {

    public SteadfastnessEnchantment() {
        super();
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public void onTargetDamaged( LivingEntity user, Entity target, int level ) {
        if( user instanceof PlayerEntity player && player.isAlive() && player.getRandom().nextBoolean() ) {
            if( !( target instanceof LivingEntity || target instanceof EnderDragonPart ) || player.getHungerManager().getFoodLevel() == 0 ) {
                return;
            }
            int playerHealth = ( int )player.getHealth();
            int new_playerHealth = ( int )player.getMaxHealth() * level >> 2;
            if( playerHealth >= new_playerHealth ) {
                return;
            }
            player.setHealth( ( float )new_playerHealth );
            player.addExhaustion( ( float )( new_playerHealth - playerHealth >> 1 ) );
        }
    }

}