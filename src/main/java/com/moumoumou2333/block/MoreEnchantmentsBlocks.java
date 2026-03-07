package com.moumoumou2333.block;

import com.moumoumou2333.MoreEnchantments;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.Instrument;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public class MoreEnchantmentsBlocks {

    private static final String modId = MoreEnchantments.MOD_ID;

    public static final Block BETTER_ANVIL = register( "better_anvil", new BetterAnvilBlock( AbstractBlock.Settings.create().mapColor( MapColor.IRON_GRAY ).requiresTool().strength( 5.0F, 1200.0F ).sounds( BlockSoundGroup.ANVIL ).pistonBehavior( PistonBehavior.BLOCK ) ) );
    public static final Block DISENCHANTING_TABLE = register( "disenchanting_table", new DisenchantingTableBlock( AbstractBlock.Settings.create().mapColor( MapColor.BLUE ).instrument( Instrument.BASEDRUM ).requiresTool().luminance( ( state ) -> { return 7; } ).strength( 5.0F, 1200.0F ) ) );

    private static < T extends Block > T register( String path, T block ) {
        return Registry.register( Registries.BLOCK, Identifier.of( modId, path ), block );
    }

    public static void initialize() {}

}