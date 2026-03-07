package com.moumoumou2333.screen;

import com.moumoumou2333.MoreEnchantments;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.ScreenHandlerType.Factory;
import net.minecraft.util.Identifier;

public class MoreEnchantmentsScreenHandlerType {

    private static final String modId = MoreEnchantments.MOD_ID;

    public static final ScreenHandlerType< BetterAnvilScreenHandler > BETTER_ANVIL = register( "better_anvil", BetterAnvilScreenHandler::new );

    private static < T extends ScreenHandler > ScreenHandlerType< T > register( String path, Factory< T > factory ) {
        return Registry.register( Registries.SCREEN_HANDLER, Identifier.of( modId, path ), new ScreenHandlerType<>( factory, FeatureFlags.VANILLA_FEATURES ) );
    }

    public static void initialize() {}

}