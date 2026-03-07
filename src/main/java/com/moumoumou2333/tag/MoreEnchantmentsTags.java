package com.moumoumou2333.tag;

import com.moumoumou2333.MoreEnchantments;

import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public class MoreEnchantmentsTags {

    private static final String modId = MoreEnchantments.MOD_ID;

    public static final TagKey< Block > ORES = TagKey.of( RegistryKeys.BLOCK, new Identifier( modId, "ores" ) );
    public static final TagKey< Block > STONES = TagKey.of( RegistryKeys.BLOCK, new Identifier( modId, "stones" ) );

}