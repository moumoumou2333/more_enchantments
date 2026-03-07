package com.moumoumou2333.enchantment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;

import com.google.gson.JsonParser;
import com.moumoumou2333.MoreEnchantments;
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
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class OMTExcavationEnchantment extends ExcavationEnchantment {

    private static final Logger logger = MoreEnchantments.LOGGER;
    private static final Path configFile = MoreEnchantments.CONFIGFILE;
    private static boolean UP = false;

    public OMTExcavationEnchantment() {
        super();
    }

    private static void loadConfig() {
        try {
            if( Files.exists( configFile ) ) {
                UP = JsonHelper.getBoolean( JsonHelper.getElement( JsonParser.parseString( Files.readString( configFile ) ).getAsJsonObject(), "omtexcavation" ).getAsJsonObject(), "up" );
                return;
            }
        } catch( Exception e ) {
            logger.warn( "Error occurred while loading config json {}", configFile.toString(), e );
        }
        UP = false;
    }

    private static void breakBlock( World world, PlayerEntity player, BlockPos pos, Map< Item, Integer > drop, float[] exp ) {
        if( world.isClient ) {
            return;
        }
        for( BlockPos blockPos : Arrays.asList( pos, pos.add( 0, UP ? 1 : -1, 0 ) ) ) {
            BlockState state = world.getBlockState( blockPos );
            if( !state.isIn( MoreEnchantmentsTags.STONES ) || !player.canHarvest( state ) ) {
                continue;
            }
            Block block = state.getBlock();
            if( world.removeBlock( blockPos, false ) ) {
                block.onBroken( world, blockPos, state );
                if( !player.isCreative() ) {
                    ItemStack itemStack = player.getMainHandStack();
                    if( block instanceof ExperienceDroppingBlock eBlock ) {
                        exp[ 0 ] += ( float )eBlock.m23_getExperienceDropped( ( ServerWorld )world );
                    }
                    for ( ItemStack stack : Block.getDroppedStacks( state, ( ServerWorld )world, blockPos, null, player, itemStack ) ) {
                        if( stack.isEmpty() ) {
                            continue;
                        }
                        Item item = stack.getItem();
                        drop.put( item, Integer.valueOf( stack.getCount() + ( drop.containsKey( item ) ? drop.get( item ).intValue() : 0 ) ) );
                    }
                    if ( itemStack.isDamageable() ) {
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
        loadConfig();
        PlayerBlockBreakEvents.BEFORE.register(
            ( world, player, pos, state, blockEntity ) -> {
                if( !player.canHarvest( state ) ) {
                    return true;
                }
                ItemStack itemStack = player.getMainHandStack();
                if( state.isIn( MoreEnchantmentsTags.STONES ) && EnchantmentHelper.getLevel( MoreEnchantmentsEnchantments.OMTEXCAVATION, itemStack ) != 0 ) {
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