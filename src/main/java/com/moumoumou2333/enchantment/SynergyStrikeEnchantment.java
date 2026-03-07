package com.moumoumou2333.enchantment;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.Registries;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;

public class SynergyStrikeEnchantment extends Enchantment {

    public SynergyStrikeEnchantment() {
        super( Rarity.VERY_RARE, EnchantmentTarget.WEAPON, new EquipmentSlot[] { EquipmentSlot.MAINHAND } );
    }

    @Override
    public boolean isTreasure() {
        return true;
    }

    @Override
    public boolean isAcceptableItem( ItemStack stack ) {
        return ( stack.getItem() instanceof AxeItem || stack.getItem() instanceof TridentItem ) ? true : super.isAcceptableItem( stack );
    }

    @Override
    public void onTargetDamaged( LivingEntity user, Entity target, int level ) {
        if( user instanceof PlayerEntity player ) {
            LivingEntity entity;
            if( target instanceof LivingEntity ) {
                entity = ( LivingEntity )target;
            } else if( target instanceof EnderDragonPart part ) {
                entity = part.owner;
            } else {
                return;
            }
            Item mainItem = player.getMainHandStack().getItem();
            if( player.getItemCooldownManager().isCoolingDown( mainItem ) ) {
                return;
            }
            player.getItemCooldownManager().set( mainItem, 100 );
            Set< Identifier > itemStacks = new HashSet<>();
            itemStacks.add( Registries.ITEM.getId( mainItem ) );
            List< ItemStack > list = new ArrayList<>();
            list.add( player.getStackInHand( Hand.OFF_HAND ) );
            PlayerInventory inventory = player.getInventory();
            DefaultedList< ItemStack > defaultedList = inventory.main;
            int size = defaultedList.size();
            for( int i = 0; i < size; ++ i ) {
                ItemStack itemStack = defaultedList.get( i );
                if( !itemStack.isEmpty() ) {
                    list.add( itemStack );
                }
            }
            for( ItemStack itemStack : list ) {
                Identifier id = Registries.ITEM.getId( itemStack.getItem() );
                if( EnchantmentHelper.getLevel( MoreEnchantmentsEnchantments.SYNERGYSTRIKE, itemStack ) == 0 || itemStacks.contains( id ) ) {
                    continue;
                }
                itemStacks.add( id );
                entity.timeUntilRegen = 0;
                if( entity.damage( player.getDamageSources().playerAttack( player ), getAttackDamage( itemStack, player, entity ) ) ) {
                    itemStack.postHit( entity, player );
                }
            }
        }
    }

    private static float getAttackDamage( ItemStack itemStack, PlayerEntity player, LivingEntity entity ) {
        double d = 0;
        for( Map.Entry< EntityAttribute, EntityAttributeModifier > entry : itemStack.getAttributeModifiers( EquipmentSlot.MAINHAND ).entries() ) {
            EntityAttributeModifier entityAttributeModifier = ( EntityAttributeModifier )entry.getValue();
            if( entityAttributeModifier.getId().equals( UUID.fromString( "CB3F55D3-645C-4F38-A497-9C13A33DB5CF" ) ) ) {
                d = entityAttributeModifier.getValue();
                d += player.getAttributeBaseValue( EntityAttributes.GENERIC_ATTACK_DAMAGE );
                d += ( double )EnchantmentHelper.getAttackDamage( itemStack, entity.getGroup() );
                break;
            }
        }
        return ( float )d;
    }

}