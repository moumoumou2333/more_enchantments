package com.moumoumou2333.enchantment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import org.slf4j.Logger;

import com.google.gson.JsonParser;
import com.moumoumou2333.MoreEnchantments;
import com.moumoumou2333.tag.MoreEnchantmentsTags;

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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class OreVeinMiningEnchantment extends Enchantment {

    private static final Logger logger = MoreEnchantments.LOGGER;
    private static final Path configFile = MoreEnchantments.CONFIGFILE;
    private static int MAX_DEPTH = 64;

    public OreVeinMiningEnchantment() {
        super( Rarity.RARE, EnchantmentTarget.DIGGER, new EquipmentSlot[] { EquipmentSlot.MAINHAND } );
    }

    @Override
    public boolean isTreasure() {
        return true;
    }

    @Override
    public boolean isAcceptableItem( ItemStack stack ) {
        return stack.getItem() instanceof PickaxeItem;
    }

    private static void loadConfig() {
        try {
            if( Files.exists( configFile ) ) {
                MAX_DEPTH = Math.min( JsonHelper.getInt( JsonHelper.getElement( JsonParser.parseString( Files.readString( configFile ) ).getAsJsonObject(), "oreveinmining" ).getAsJsonObject(), "max_depth" ), 64 );
                return;
            }
        } catch( Exception e ) {
            logger.warn( "Error occurred while loading config json {}", configFile.toString(), e );
        }
        MAX_DEPTH = 64;
    }

    private static void breakBlock( World world, PlayerEntity player, BlockPos originalPos, Identifier id, Map< Item, Integer > drop, float[] exp ) {
        if( world.isClient ) {
            return;
        }
        Set< BlockPos > posSet = new HashSet<>();
        searchBlocks( world, originalPos, id, posSet, 0 );
        List< BlockPos > posList = sortBlocks( originalPos, posSet );
        for( BlockPos pos : posList ) {
            BlockState state = world.getBlockState( pos );
            if( !player.canHarvest( state ) ) {
                break;
            }
            Block block = state.getBlock();
            if( world.removeBlock( pos, false ) ) {
                block.onBroken( world, pos, state );
                if( !player.isCreative() ) {
                    ItemStack itemStack = player.getMainHandStack();
                    if( block instanceof ExperienceDroppingBlock eBlock ) {
                        exp[ 0 ] += ( float )eBlock.m23_getExperienceDropped( ( ServerWorld )world );
                    }
                    for( ItemStack stack : Block.getDroppedStacks( state, ( ServerWorld )world, pos, null, player, itemStack ) ) {
                        if( stack.isEmpty() ) {
                            continue;
                        }
                        Item item = stack.getItem();
                        drop.put( item, Integer.valueOf( stack.getCount() + ( drop.containsKey( item ) ? drop.get( item ).intValue() : 0 ) ) );
                    }
                    if( itemStack.isDamageable() ) {
                        itemStack.damage( 1, player, ( e ) -> e.sendToolBreakStatus( Hand.MAIN_HAND ) );
                    }
                    player.addExhaustion( 1 );
                }
            }
        }
    }

    private static void searchBlocks( World world, BlockPos originalPos, Identifier id, Set< BlockPos > posSet, int deep ) {
        Queue< BlockPos > queue = new ArrayDeque<>();
        queue.add( originalPos );
        int currentDepth = 0;
        while( !queue.isEmpty() && currentDepth <= MAX_DEPTH ) {
            int size = queue.size();
            for( int i = 0; i < size; ++ i ) {
                BlockPos pos = queue.poll();
                if( posSet.contains( pos ) || !Registries.BLOCK.getId( world.getBlockState( pos ).getBlock() ).equals( id ) ) {
                    continue;
                }
                posSet.add( pos );
                for( int dx = -1; dx <= 1; ++ dx ) {
                    for( int dy = -1; dy <= 1; ++ dy ) {
                        for( int dz = -1; dz <= 1; ++ dz ) {
                            if( dx == 0 && dy == 0 && dz == 0 ) {
                                continue;
                            }
                            queue.add( pos.add( dx, dy, dz ) );
                        }
                    }
                }
            }
            ++ currentDepth;
        }
    }

    private static List< BlockPos > sortBlocks( BlockPos originalPos, Set< BlockPos > posSet ) {
        List< BlockPos > list = new ArrayList<>( posSet );
        list.sort( Comparator.comparingInt( originalPos::getManhattanDistance ) );
        return list;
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
                if( state.isIn( MoreEnchantmentsTags.ORES ) && EnchantmentHelper.getLevel( MoreEnchantmentsEnchantments.OREVEINMINING, itemStack ) != 0 ) {
                    Map< Item, Integer > drop = new HashMap<>();
                    float[] exp = new float[ 1 ];
                    breakBlock( world, player, pos, Registries.BLOCK.getId( state.getBlock() ), drop, exp );
                    dropItem( world, pos, EnchantmentHelper.getLevel( MoreEnchantmentsEnchantments.SMELTING, itemStack ) == 0 ? drop : SmeltingEnchantment.getSmeltingItem( drop, world, exp ) );
                    dropExperience( world, pos, exp );
                    return false;
                }
                return true;
            }
        );
    }

}