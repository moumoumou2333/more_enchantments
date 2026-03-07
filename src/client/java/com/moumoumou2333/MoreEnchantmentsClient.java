package com.moumoumou2333;

import com.moumoumou2333.block.entity.MoreEnchantmentsBlockEntityType;
import com.moumoumou2333.gui.screen.ingame.BetterAnvilScreen;
import com.moumoumou2333.render.entity.DisenchantingTableBlockEntityRenderer;
import com.moumoumou2333.screen.MoreEnchantmentsScreenHandlerType;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

@Environment( EnvType.CLIENT )
public class MoreEnchantmentsClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {

		BlockEntityRendererFactories.register( MoreEnchantmentsBlockEntityType.DISENCHANTING_TABLE, DisenchantingTableBlockEntityRenderer::new );
		DisenchantingTableBlockEntityRenderer.loadConfig();

		HandledScreens.register( MoreEnchantmentsScreenHandlerType.BETTER_ANVIL, BetterAnvilScreen::new );

	}

}