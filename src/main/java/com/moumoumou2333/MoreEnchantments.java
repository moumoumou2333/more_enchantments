package com.moumoumou2333;


import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.moumoumou2333.block.MoreEnchantmentsBlocks;
import com.moumoumou2333.block.entity.MoreEnchantmentsBlockEntityType;
import com.moumoumou2333.enchantment.ButcherEnchantment;
import com.moumoumou2333.enchantment.MoreEnchantmentsEnchantments;
import com.moumoumou2333.item.MoreEnchantmentsItemGroup;
import com.moumoumou2333.item.MoreEnchantmentsItems;
import com.moumoumou2333.network.MoreEnchantmentsMessage;
import com.moumoumou2333.resource.M23_ResourceManagerHelper;
import com.moumoumou2333.screen.MoreEnchantmentsScreenHandlerType;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

public class MoreEnchantments implements ModInitializer {

	public static final String MOD_ID = "more_enchantments";
	public static final Logger LOGGER = LoggerFactory.getLogger( MOD_ID );
	public static final Path CONFIGDIR = FabricLoader.getInstance().getConfigDir().resolve( MOD_ID );
	public static final Path CONFIGFILE = CONFIGDIR.resolve( "config.json" );
	public static final Identifier CONFIGID = new Identifier( MOD_ID, "other/config.json" );

	private void writeConfig( ResourceManager manager ) {
		if( Files.exists( CONFIGFILE ) ) {
			return;
		}
		try {
			Files.createDirectories( CONFIGDIR );
			try ( InputStream stream = manager.getResource( CONFIGID ).get().getInputStream() ) {
				Files.copy( stream, CONFIGFILE );
				LOGGER.info( "Has copied: " + CONFIGID.toString() );
			}
		} catch( Exception e ) {
			LOGGER.warn( "Error occurred when writing the config file" );
		}
	}

	@Override
	public void onInitialize() {

		MoreEnchantmentsBlocks.initialize();
		MoreEnchantmentsBlockEntityType.initialize();
		MoreEnchantmentsEnchantments.initialize();
		MoreEnchantmentsItems.initialize();
		MoreEnchantmentsItemGroup.initialize();
		MoreEnchantmentsScreenHandlerType.initialize();

		MoreEnchantmentsMessage.registerC2SPackets();

		M23_ResourceManagerHelper.load(
			MOD_ID,
			"other",
			new ArrayList<>(
				Arrays.asList(
					this::writeConfig,
					ButcherEnchantment::loadCustomJson
				)
			)
		);

	}

}