package com.moumoumou2333.block;

import java.util.Map;

import com.moumoumou2333.block.entity.DisenchantingTableBlockEntity;
import com.moumoumou2333.enchantment.M23_EnchantmentHelper;
import com.moumoumou2333.item.M23_ItemGroupHelper;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

@SuppressWarnings( "deprecation" )
public class DisenchantingTableBlock extends BlockWithEntity {

    protected static final VoxelShape SHAPE = Block.createCuboidShape( 0.0, 0.0, 0.0, 16.0, 12.0, 16.0 );

    public DisenchantingTableBlock( AbstractBlock.Settings settings ) {
        super( settings );
    }

    @Override
    public VoxelShape getOutlineShape( BlockState state, BlockView world, BlockPos pos, ShapeContext context ) {
        return SHAPE;
    }

    @Override
    public BlockRenderType getRenderType( BlockState state ) {
        return BlockRenderType.MODEL;
    }

    @Override
    public BlockEntity createBlockEntity( BlockPos pos, BlockState state ) {
        return new DisenchantingTableBlockEntity( pos, state );
    }

    @Override
	public ActionResult onUse( BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit ) {
        if( !( world.getBlockEntity( pos ) instanceof DisenchantingTableBlockEntity blockEntity ) ) {
            return ActionResult.PASS;
        }
        if( addItem( blockEntity, world, pos, player, hand ) ) {
            return ActionResult.SUCCESS;
        }
        if( use( blockEntity, world, pos, player, hand ) ) {
            return ActionResult.SUCCESS;
        }
        if( returnItem( blockEntity, world, pos, player, hand ) ) {
            return ActionResult.SUCCESS;
        }
        ItemStack itemStack = player.getStackInHand( hand );
        return !itemStack.isEmpty() && itemStack.getItem() instanceof BlockItem ? ActionResult.CONSUME : ActionResult.PASS;
    }

    private boolean addItem( DisenchantingTableBlockEntity blockEntity, World world, BlockPos pos, PlayerEntity player, Hand hand ) {
        if( !blockEntity.getStack( 0 ).isEmpty() ) {
            return false;
        }
        ItemStack itemStack = player.getStackInHand( hand );
        if( itemStack.isEmpty() ) {
            return false;
        }
        blockEntity.setStack( 0, itemStack.copyWithCount( 1 ) );
        if( !player.getAbilities().creativeMode ) {
			itemStack.decrement( 1 );
		}
        world.playSound( player, pos, SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM, SoundCategory.BLOCKS, 1f, 1f );
        return true;
    }

    private boolean use( DisenchantingTableBlockEntity blockEntity, World world, BlockPos pos, PlayerEntity player, Hand hand ) {
        if( !player.getAbilities().creativeMode && player.experienceLevel < 5 ) {
            return false;
        }
        ItemStack itemStack = blockEntity.getStack( 0 );
        if( itemStack.isEmpty() ) {
            return false;
        }
        Map< Enchantment, Integer > map = EnchantmentHelper.get( itemStack );
        if( map.isEmpty() ) {
            return false;
        }
        Enchantment[] enchantments = map.keySet().toArray( new Enchantment[ 0 ] );
        Enchantment firstEnch = null;
        int index = 0;
        int size = map.size();
        for( int i = 0; i < size; i ++ ) {
            if( !enchantments[ i ].isCursed() ) {
                firstEnch = enchantments[ i ];
                index = i;
                break;
            }
        }
        if( firstEnch == null ) {
            return false;
        }
        int level = map.get( firstEnch ).intValue();
        ItemStack itemStackInHand = player.getStackInHand( hand );
        if( itemStackInHand.isOf( Items.BOOK ) ) {
            player.getInventory().offerOrDrop( M23_ItemGroupHelper.getEnchantedBook( firstEnch, level ) );
            if( !player.getAbilities().creativeMode ) {
                itemStackInHand.decrement( 1 );
            }
        } else {
            return false;
        }
        blockEntity.setStack( 0, M23_EnchantmentHelper.removeEnchantment( itemStack, index ) );
        if( !player.getAbilities().creativeMode ) {
            player.addExperienceLevels( -5 );
        }
        world.playSound( player, pos, SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.BLOCKS, 1f, 1f );
        return true;
    }

    private boolean returnItem( DisenchantingTableBlockEntity blockEntity, World world, BlockPos pos, PlayerEntity player, Hand hand ) {
        if( hand != Hand.MAIN_HAND || blockEntity.getStack( 0 ).isEmpty() ) {
            return false;
        }
        ItemStack itemStack = player.getStackInHand( hand );
        if( !itemStack.isEmpty() ) {
            return false;
        }
        if ( blockEntity.getStack( 0 ).getMaxCount() == 1 ) {
			player.setStackInHand( hand, blockEntity.getStack( 0 ).copy() );
		} else {
			player.getInventory().offerOrDrop( blockEntity.getStack( 0 ).copy() );
		}
		blockEntity.setStack( 0, ItemStack.EMPTY );
        world.playSound( player, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.5f, 1f );
        return true;
    }

    @Override
    public void onStateReplaced( BlockState state, World world, BlockPos pos, BlockState newState, boolean moved ) {
		if ( state.getBlock() != newState.getBlock() ) {
            BlockEntity blockEntity = world.getBlockEntity( pos );
            if ( blockEntity instanceof DisenchantingTableBlockEntity ) {
                ItemScatterer.spawn( world, pos, ( DisenchantingTableBlockEntity )blockEntity );
                world.updateComparators( pos, this );
            }
            super.onStateReplaced( state, world, pos, newState, moved );
        }
    }

}