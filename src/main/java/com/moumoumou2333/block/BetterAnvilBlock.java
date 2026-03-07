package com.moumoumou2333.block;

import org.jetbrains.annotations.Nullable;

import com.moumoumou2333.screen.BetterAnvilScreenHandler;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BlockState;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BetterAnvilBlock extends AnvilBlock {

    private static final Text TITLE = Text.translatable( "container.repair" );

    public BetterAnvilBlock( AbstractBlock.Settings settings ) {
        super( settings );
    }

    @Nullable
    @Override
    public NamedScreenHandlerFactory createScreenHandlerFactory( BlockState state, World world, BlockPos pos ) {
        return new SimpleNamedScreenHandlerFactory(
            ( syncId, inventory, player ) -> {
                return new BetterAnvilScreenHandler( syncId, inventory, ScreenHandlerContext.create( world, pos ) );
            },
            TITLE
        );
    }

}