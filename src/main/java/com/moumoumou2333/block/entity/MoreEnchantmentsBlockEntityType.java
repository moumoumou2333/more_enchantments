package com.moumoumou2333.block.entity;

import com.moumoumou2333.MoreEnchantments;
import com.moumoumou2333.block.MoreEnchantmentsBlocks;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class MoreEnchantmentsBlockEntityType {

    private static final String modId = MoreEnchantments.MOD_ID;

    public static final BlockEntityType< DisenchantingTableBlockEntity > DISENCHANTING_TABLE = register( "disenchanting_table", FabricBlockEntityTypeBuilder.< DisenchantingTableBlockEntity >create( DisenchantingTableBlockEntity::new, MoreEnchantmentsBlocks.DISENCHANTING_TABLE ).build() );

    private static < T extends BlockEntityType< ? > > T register( String path, T blockEntityType ) {
        return Registry.register( Registries.BLOCK_ENTITY_TYPE, Identifier.of( modId, path ), blockEntityType );
    }

    public static void initialize() {}

}