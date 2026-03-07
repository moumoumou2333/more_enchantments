package com.moumoumou2333.item;

import com.moumoumou2333.MoreEnchantments;
import com.moumoumou2333.block.MoreEnchantmentsBlocks;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class MoreEnchantmentsItems {

    private static final String modId = MoreEnchantments.MOD_ID;

    public static final Item BETTER_ANVIL = register( "better_anvil", new BlockItem( MoreEnchantmentsBlocks.BETTER_ANVIL , new FabricItemSettings() ) );
    public static final Item DISENCHANTING_TABLE = register( "disenchanting_table", new BlockItem( MoreEnchantmentsBlocks.DISENCHANTING_TABLE, new FabricItemSettings() ) );

    private static < T extends Item > T register( String path, T item ) {
        return Registry.register( Registries.ITEM, new Identifier( modId, path ), item );
    }

    public static void initialize() {}

}