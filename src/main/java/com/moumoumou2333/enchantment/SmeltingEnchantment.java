package com.moumoumou2333.enchantment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.SmeltingRecipe;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SmeltingEnchantment extends Enchantment {

    public SmeltingEnchantment() {
        super( Rarity.VERY_RARE, EnchantmentTarget.DIGGER, new EquipmentSlot[] { EquipmentSlot.MAINHAND } );
    }

    @Override
    public boolean isTreasure() {
        return true;
    }

    private static void breakBlock( World world, PlayerEntity player, BlockPos pos, Map< Item, Integer > drop, float[] exp ) {
        if( world.isClient ) {
            return;
        }
        BlockState state = world.getBlockState( pos );
        Block block = state.getBlock();
        if( world.removeBlock( pos, false ) ) {
            block.onBroken( world, pos, state );
            if( !player.isCreative() ) {
                ItemStack itemStack = player.getMainHandStack();
                if( block instanceof ExperienceDroppingBlock eBlock ) {
                    exp[ 0 ] += ( float )eBlock.m23_getExperienceDropped( ( ServerWorld )world );
                }
                for ( ItemStack stack : Block.getDroppedStacks( state, ( ServerWorld )world, pos, null, player, itemStack ) ) {
                    if( stack.isEmpty() ) {
                        continue;
                    }
                    Item item = stack.getItem();
                    drop.put( item, Integer.valueOf( stack.getCount() + ( drop.containsKey( item ) ? drop.get( item ).intValue() : 0 ) ) );
                }
                if( itemStack.isDamageable() ) {
                    itemStack.damage( 1, player, ( e ) -> e.sendToolBreakStatus( Hand.MAIN_HAND ) );
                }
            }
        }
    }

    private static void dropItem( World world, BlockPos pos, Map< Item, Integer > drop ) {
        for( Item item : drop.keySet() ) {
            int count = drop.get( item ).intValue();
            while( count > 0 ) {
                int decrement = Math.min( item.getMaxCount(), count );
                count -= decrement;
                ItemScatterer.spawn( world, ( double )pos.getX(), ( double )pos.getY(), ( double )pos.getZ(), new ItemStack( item, decrement ) );
            }
        }
    }

    private static void dropExperience( World world, BlockPos pos, float[] exp ) {
        if( world instanceof ServerWorld serverWorld ) {
            int i = MathHelper.floor( exp[ 0 ] );
            float f = MathHelper.fractionalPart( exp[ 0 ] );
            ExperienceOrbEntity.spawn( serverWorld, pos.toCenterPos(), f != 0.0F && Math.random() < ( double )f ? i + 1 : i );
        }
    }

    public static Map< Item, Integer > getSmeltingItem( Map< Item, Integer > drop, World world, float[] exp ) {
        Map< Item, Integer > newItems = new HashMap<>();
        for( Item item : drop.keySet() ) {
            Optional< SmeltingRecipe > match = world.getRecipeManager().getFirstMatch( RecipeType.SMELTING, new SimpleInventory( new ItemStack( item ) ), world );
            Integer integer = drop.get( item );
            if( match.isPresent() ) {
                newItems.put( match.get().getOutput( null ).copy().getItem(), integer );
                exp[ 0 ] += match.get().getExperience() * integer.floatValue();
            } else {
                newItems.put( item, integer );
            }
        }
        return newItems;
    }

    private static boolean enchHasRelation( ItemStack itemStack ) {
        List< Enchantment > enchantments = new ArrayList<>(
            Arrays.asList(
                MoreEnchantmentsEnchantments.OREVEINMINING,
                MoreEnchantmentsEnchantments.OMTEXCAVATION,
                MoreEnchantmentsEnchantments.TMTEXCAVATION
            )
        );
        for( Enchantment ench : enchantments ) {
            if( EnchantmentHelper.getLevel( ench, itemStack ) != 0 ) {
                return true;
            }
        }
        return false;
    }

    public static void initialize() {
        PlayerBlockBreakEvents.BEFORE.register(
            ( world, player, pos, state, blockEntity ) -> {
                if( !player.canHarvest( state ) ) {
                    return true;
                }
                ItemStack itemStack = player.getMainHandStack();
                if( EnchantmentHelper.getLevel( MoreEnchantmentsEnchantments.SMELTING, itemStack ) != 0 && !enchHasRelation( itemStack ) ) {
                    Map< Item, Integer > drop = new HashMap<>();
                    float[] exp = new float[ 1 ];
                    breakBlock( world, player, pos, drop, exp );
                    dropItem( world, pos, getSmeltingItem( drop, world, exp ) );
                    dropExperience( world, pos, exp );
                    return false;
                }
                return true;
            }
        );
    }

}