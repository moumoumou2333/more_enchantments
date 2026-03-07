package com.moumoumou2333.enchantment;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;

public class HealthEnchantment extends Enchantment {

    public HealthEnchantment() {
        super( Rarity.RARE, EnchantmentTarget.WEAPON, new EquipmentSlot[] { EquipmentSlot.MAINHAND } );
    }

    @Override
    public boolean isTreasure() {
        return true;
    }

    @Override
    public boolean isAcceptableItem( ItemStack stack ) {
        return stack.getItem() instanceof SwordItem;
    }

    @Override
    public boolean canAccept( Enchantment other ) {
        return !( other instanceof HealthEnchantment );
    }

}