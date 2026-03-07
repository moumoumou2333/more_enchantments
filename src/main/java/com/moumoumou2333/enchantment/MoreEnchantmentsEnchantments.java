package com.moumoumou2333.enchantment;

import com.moumoumou2333.MoreEnchantments;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class MoreEnchantmentsEnchantments {

    private static final String modId = MoreEnchantments.MOD_ID;

    public static final Enchantment BUTCHER = register( "butcher", new ButcherEnchantment() );
	public static final Enchantment LIFESTEAL = register( "lifesteal", new LifeStealEnchantment() );
	public static final Enchantment STEADFASTNESS = register( "steadfastness", new SteadfastnessEnchantment() );

    public static final Enchantment SYNERGYSTRIKE = register( "synergystrike", new SynergyStrikeEnchantment() );

	public static final Enchantment OREVEINMINING = register( "oreveinmining", new OreVeinMiningEnchantment() );
    public static final Enchantment OMTEXCAVATION = register( "omtexcavation", new OMTExcavationEnchantment() );
	public static final Enchantment TMTEXCAVATION = register( "tmtexcavation", new TMTExcavationEnchantment() );

    public static final Enchantment SMELTING = register( "smelting", new SmeltingEnchantment() );

    private static < T extends Enchantment > T register( String path, T enchantment ) {
        return Registry.register( Registries.ENCHANTMENT, Identifier.of( modId, path ), enchantment );
    }

    public static void initialize() {
        ButcherEnchantment.initialize();
        OreVeinMiningEnchantment.initialize();
        SmeltingEnchantment.initialize();
        OMTExcavationEnchantment.initialize();
        TMTExcavationEnchantment.initialize();
    }

}