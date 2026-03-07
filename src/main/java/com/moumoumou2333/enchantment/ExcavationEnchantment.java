package com.moumoumou2333.enchantment;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;

public class ExcavationEnchantment extends Enchantment {

    public ExcavationEnchantment() {
        super( Rarity.RARE, EnchantmentTarget.DIGGER, new EquipmentSlot[] { EquipmentSlot.MAINHAND } );
    }

    @Override
    public boolean isTreasure() {
        return true;
    }

    @Override
    public boolean canAccept( Enchantment other ) {
        return !( other instanceof ExcavationEnchantment );
    }

    @Override
    public boolean isAcceptableItem( ItemStack stack ) {
        return stack.getItem() instanceof PickaxeItem;
    }

}