package com.moumoumou2333.item;

import com.moumoumou2333.MoreEnchantments;
import com.moumoumou2333.enchantment.MoreEnchantmentsEnchantments;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class MoreEnchantmentsItemGroup {

    private static final String modId = MoreEnchantments.MOD_ID;

    public static final ItemGroup MOREENCHANTMENTSITEMGROUP = Registry.register( Registries.ITEM_GROUP, new Identifier( modId, "main" ), FabricItemGroup.builder()
        .icon( () -> new ItemStack( MoreEnchantmentsItems.DISENCHANTING_TABLE ) )
        .displayName( Text.translatable( new Identifier( modId, "main" ).toTranslationKey( "itemGroup" ) ) )
        .entries(
            ( context, entries ) -> {
                entries.add( MoreEnchantmentsItems.BETTER_ANVIL );
                entries.add( MoreEnchantmentsItems.DISENCHANTING_TABLE );
                entries.add( M23_ItemGroupHelper.getEnchantedBook( MoreEnchantmentsEnchantments.BUTCHER ) );
                entries.add( M23_ItemGroupHelper.getEnchantedBook( MoreEnchantmentsEnchantments.LIFESTEAL ) );
                entries.add( M23_ItemGroupHelper.getEnchantedBook( MoreEnchantmentsEnchantments.STEADFASTNESS ) );
                entries.add( M23_ItemGroupHelper.getEnchantedBook( MoreEnchantmentsEnchantments.SYNERGYSTRIKE ) );
                entries.add( M23_ItemGroupHelper.getEnchantedBook( MoreEnchantmentsEnchantments.OREVEINMINING ) );
                entries.add( M23_ItemGroupHelper.getEnchantedBook( MoreEnchantmentsEnchantments.OMTEXCAVATION ) );
                entries.add( M23_ItemGroupHelper.getEnchantedBook( MoreEnchantmentsEnchantments.TMTEXCAVATION ) );
                entries.add( M23_ItemGroupHelper.getEnchantedBook( MoreEnchantmentsEnchantments.SMELTING ) );
            }
        )
        .build()
    );

    public static void initialize() {}

}