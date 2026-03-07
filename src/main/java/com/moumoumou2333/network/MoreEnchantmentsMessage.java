package com.moumoumou2333.network;

import com.moumoumou2333.MoreEnchantments;
import com.moumoumou2333.screen.BetterAnvilScreenHandler;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;

public class MoreEnchantmentsMessage {

    private static final String modId = MoreEnchantments.MOD_ID;

    public static final Identifier BETTER_ANVIL_RENAME = new Identifier( modId, "better_anvil_rename" );

    public static void registerC2SPackets() {
        ServerPlayNetworking.registerGlobalReceiver(
            BETTER_ANVIL_RENAME,
            ( server, player, handler, buf, responseSender ) -> {
                if( player == null || player.isDisconnected() || !( player.currentScreenHandler instanceof BetterAnvilScreenHandler anvilHandler ) ) {
                    return;
                }
                anvilHandler.setNewItemName( buf.readString() );
            }
        );
    }

}