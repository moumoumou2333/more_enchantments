package com.moumoumou2333.render.entity;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.moumoumou2333.MoreEnchantments;
import com.moumoumou2333.block.entity.DisenchantingTableBlockEntity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;

@Environment( EnvType.CLIENT )
public class DisenchantingTableBlockEntityRenderer implements BlockEntityRenderer< DisenchantingTableBlockEntity > {

    private static final Logger logger = MoreEnchantments.LOGGER;
    private static final Path configFile = MoreEnchantments.CONFIGFILE;
    private static boolean RENDER_TEXT = true;
    private static String COLOR = "white";
    private static String COLOR_ISCURSED = "red";

    public DisenchantingTableBlockEntityRenderer( BlockEntityRendererFactory.Context context ) {}

    public static void loadConfig() {
        try {
            if( Files.exists( configFile ) ) {
                JsonObject jsonObject = JsonHelper.getElement( JsonParser.parseString( Files.readString( configFile ) ).getAsJsonObject(), "disenchantingtablerenderer" ).getAsJsonObject();
                RENDER_TEXT = JsonHelper.getBoolean( jsonObject, "display" );
                COLOR = JsonHelper.getString( jsonObject, "color" );
                COLOR_ISCURSED = JsonHelper.getString( jsonObject, "color_iscursed" );
                return;
            }
        } catch( Exception e ) {
            logger.warn( "Error occurred while loading config json {}" + configFile.toString(), e );
        }
        RENDER_TEXT = true;
        COLOR = "white";
        COLOR_ISCURSED = "red";
    }

    @Override
    public void render( DisenchantingTableBlockEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay ) {
        World world = entity.getWorld();
        if ( !world.isClient ) {
            return;
        }
        ItemStack itemStack = entity.getStack( 0 );
        if( itemStack.isEmpty() ) {
            return;
        }
        matrices.push();
        matrices.translate( 0.5, 1.0, 0.5 );
        float time = world.getTime() + tickDelta;
        matrices.translate( 0, ( float )Math.sin( time * 0.1f ) * 0.1f, 0 );
        matrices.multiply( RotationAxis.POSITIVE_Y.rotationDegrees( ( time * 3.0f ) % 360 ) );
        MinecraftClient client = MinecraftClient.getInstance();
        client.getItemRenderer().renderItem( itemStack, ModelTransformationMode.GROUND, light, overlay, matrices, vertexConsumers, world, 1 );
        matrices.pop();
        if( RENDER_TEXT ) {
            matrices.push();
            matrices.translate( 0.5, 1.65, 0.5 );
            matrices.multiply( client.getEntityRenderDispatcher().getRotation() );
            matrices.scale( -0.025F, -0.025F, 0.025F );
            List< Text > enchantTexts = new ArrayList<>();
            EnchantmentHelper.get( itemStack ).forEach( ( ench, level ) -> enchantTexts.add( ench.m23_getName( level.intValue(), COLOR, COLOR_ISCURSED ) ) );
            if( !enchantTexts.isEmpty() ) {
                TextRenderer textRenderer = client.textRenderer;
                int y = 0;
                for( Text text : enchantTexts ) {
                    textRenderer.draw( text, -textRenderer.getWidth( text ) / 2.0F, y, 0x00FFFFFF, false, matrices.peek().getPositionMatrix(), vertexConsumers, TextLayerType.NORMAL, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE );
                    y -= 10;
                }
            }
            matrices.pop();
        }
    }

}