package com.moumoumou2333.enchantment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.moumoumou2333.tag.MoreEnchantmentsTags;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class TMTExcavationEnchantment extends ExcavationEnchantment {

    public TMTExcavationEnchantment() {
        super();
    }

    private static void breakBlock( World world, PlayerEntity player, BlockPos pos, Map< Item, Integer > drop, float[] exp ) {
        if( world.isClient ) {
            return;
        }
        Direction direction = player.getHorizontalFacing();
        List< BlockPos > poss = new ArrayList<>( Arrays.asList( pos, pos.up(), pos.down() ) );
        poss.addAll( direction == Direction.EAST || direction == Direction.WEST ? Arrays.asList( pos.north(), pos.south(), pos.north().up(), pos.south().up(), pos.north().down(), pos.south().down() ) : Arrays.asList( pos.east(), pos.west(), pos.east().up(), pos.west().up(), pos.east().down(), pos.west().down() ) );
        for( BlockPos blockPos : poss ) {
            BlockState state = world.getBlockState( blockPos );
            Block block = state.getBlock();
            if( !state.isIn( MoreEnchantmentsTags.STONES ) || !player.canHarvest( state ) ) {
                continue;
            }
            if( world.removeBlock( blockPos, false ) ) {
                block.onBroken( world, blockPos, state );
                if( !player.isCreative() ) {
                    ItemStack itemStack = player.getMainHandStack();
                    if( block instanceof ExperienceDroppingBlock eBlock ) {
                        exp[ 0 ] += ( float )eBlock.m23_getExperienceDropped( ( ServerWorld )world );
                    }
                    for( ItemStack stack : Block.getDroppedStacks( state, ( ServerWorld )world, blockPos, null, player, itemStack ) ) {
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

    public static void initialize() {
        PlayerBlockBreakEvents.BEFORE.register(
            ( world, player, pos, state, blockEntity ) -> {
                if( !player.canHarvest( state ) ) {
                    return true;
                }
                ItemStack itemStack = player.getMainHandStack();
                if( state.isIn( MoreEnchantmentsTags.STONES ) && EnchantmentHelper.getLevel( MoreEnchantmentsEnchantments.TMTEXCAVATION, itemStack ) != 0 ) {
                    Map< Item, Integer > drop = new HashMap<>();
                    float[] exp = new float[ 1 ];
                    breakBlock( world, player, pos, drop, exp );
                    dropItem( world, pos, EnchantmentHelper.getLevel( MoreEnchantmentsEnchantments.SMELTING, itemStack ) == 0 ? drop : SmeltingEnchantment.getSmeltingItem( drop, world, exp ) );
                    dropExperience( world, pos, exp );
                    return false;
                }
                return true;
            }
        );
    }

}