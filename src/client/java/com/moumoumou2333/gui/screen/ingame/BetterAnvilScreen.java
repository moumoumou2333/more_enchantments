package com.moumoumou2333.gui.screen.ingame;

import com.moumoumou2333.network.MoreEnchantmentsMessage;
import com.moumoumou2333.screen.BetterAnvilScreenHandler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.ForgingScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

@Environment( EnvType.CLIENT )
public class BetterAnvilScreen extends ForgingScreen< BetterAnvilScreenHandler > {

    private static final Identifier TEXTURE = new Identifier( "textures/gui/container/anvil.png" );
    private TextFieldWidget nameField;
    private final PlayerEntity player;

    public BetterAnvilScreen( BetterAnvilScreenHandler handler, PlayerInventory inventory, Text title ) {
        super( handler, inventory, title, TEXTURE );
        this.player = inventory.player;
        this.titleX = 60;
    }

    @Override
    public void handledScreenTick() {
        super.handledScreenTick();
        this.nameField.tick();
    }

    @Override
    protected void setup() {
        this.nameField = new TextFieldWidget( this.textRenderer, ( this.width - this.backgroundWidth ) / 2 + 62, ( this.height - this.backgroundHeight ) / 2 + 24, 103, 12, Text.translatable( "container.repair" ) );
        this.nameField.setFocusUnlocked( false );
        this.nameField.setEditableColor( -1 );
        this.nameField.setUneditableColor( -1 );
        this.nameField.setDrawsBackground( false );
        this.nameField.setMaxLength( 50 );
        this.nameField.setChangedListener( this::onRenamed );
        this.nameField.setText( "" );
        this.addSelectableChild( this.nameField );
        this.setInitialFocus( this.nameField );
        this.nameField.setEditable( false );
    }

    @Override
    public void resize( MinecraftClient client, int width, int height ) {
        this.init( client, width, height );
        this.nameField.setText( this.nameField.getText() );
    }

    @Override
    public boolean keyPressed( int keyCode, int scanCode, int modifiers ) {
        if( keyCode == 256 ) {
            this.client.player.closeHandledScreen();
        }
        return !this.nameField.keyPressed( keyCode, scanCode, modifiers ) && !this.nameField.isActive() ? super.keyPressed( keyCode, scanCode, modifiers ) : true;
    }

    private void onRenamed( String name ) {
        Slot slot = ( ( BetterAnvilScreenHandler )this.handler ).getSlot( 0 );
        if( slot.hasStack() ) {
            String string = name;
            if( !slot.getStack().hasCustomName() && name.equals( slot.getStack().getName().getString() ) ) {
                string = "";
            }
            if( ( ( BetterAnvilScreenHandler )this.handler ).setNewItemName( string ) ) {
                ClientPlayNetworking.send( MoreEnchantmentsMessage.BETTER_ANVIL_RENAME, PacketByteBufs.create().writeString( string ) );
            }
        }
    }

    @Override
    protected void drawForeground( DrawContext context, int mouseX, int mouseY ) {
        super.drawForeground( context, mouseX, mouseY );
        int i = ( ( BetterAnvilScreenHandler )this.handler ).getLevelCost();
        if( i <= 0 ) {
            return;
        }
        Slot slot = ( ( BetterAnvilScreenHandler )this.handler ).getSlot( 2 );
        if( !slot.hasStack() ) {
            return;
        }
        Text text = Text.translatable( "container.repair.cost", i );
        int j = slot.canTakeItems( this.player ) ? 8453920 : 16736352;
        int k = this.backgroundWidth - 8 - this.textRenderer.getWidth( ( StringVisitable )text ) - 2;
        context.fill( k - 2, 67, this.backgroundWidth - 8, 79, 1325400064 );
        context.drawTextWithShadow( this.textRenderer, ( Text )text, k, 69, j );
    }

    @Override
    protected void drawBackground( DrawContext context, float delta, int mouseX, int mouseY ) {
        super.drawBackground( context, delta, mouseX, mouseY );
        context.drawTexture( TEXTURE, this.x + 59, this.y + 20, 0, this.backgroundHeight + ( ( ( BetterAnvilScreenHandler )this.handler ).getSlot( 0 ).hasStack() ? 0 : 16 ), 110, 16 );
    }

    @Override
    public void renderForeground( DrawContext context, int mouseX, int mouseY, float delta ) {
        this.nameField.render( context, mouseX, mouseY, delta );
    }

    @Override
    protected void drawInvalidRecipeArrow( DrawContext context, int x, int y ) {
        if( ( ( ( BetterAnvilScreenHandler )this.handler ).getSlot( 0 ).hasStack() || ( ( BetterAnvilScreenHandler )this.handler ).getSlot( 1 ).hasStack() ) && !( ( BetterAnvilScreenHandler )this.handler ).getSlot( ( ( BetterAnvilScreenHandler )this.handler ).getResultSlotIndex() ).hasStack() ) {
            context.drawTexture( TEXTURE, x + 99, y + 45, this.backgroundWidth, 0, 28, 21 );
        }
    }

    @Override
    public void onSlotUpdate( ScreenHandler handler, int slotId, ItemStack stack ) {
        if( slotId == 0 ) {
            this.nameField.setText( stack.isEmpty() ? "" : stack.getName().getString() );
            this.nameField.setEditable( !stack.isEmpty() );
            this.setFocused( this.nameField );
        }
    }

}