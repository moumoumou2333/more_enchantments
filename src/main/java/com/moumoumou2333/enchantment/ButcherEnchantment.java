package com.moumoumou2333.enchantment;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Random;

import org.slf4j.Logger;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.moumoumou2333.MoreEnchantments;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

public class ButcherEnchantment extends Enchantment {

    private static final String modId = MoreEnchantments.MOD_ID;
    private static final Logger logger = MoreEnchantments.LOGGER;
    private static final Map< String, List< LootItem > > LOOT_CACHE = new HashMap<>();

    public ButcherEnchantment() {
        super( Rarity.RARE, EnchantmentTarget.WEAPON, new EquipmentSlot[] { EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND } );
    }

    @Override
    public boolean isTreasure() {
        return true;
    }

    private static class LootItem {

        public Item item;
        public double chance;
        public int min;
        public int max;

        ItemStack get_ItemStack() {
            return new ItemStack( item, new Random().nextInt( max - min + 1 ) + min );
        }

    }

    public static void loadCustomJson( ResourceManager resourceManager ) {
        Identifier id = new Identifier( modId, "other/creature_loot_tables.json" );
        LOOT_CACHE.clear();
        try {
            Resource resource = resourceManager.getResource( id ).orElseThrow();
            try( InputStreamReader reader = new InputStreamReader( resource.getInputStream() ) ) {
                for( Entry< String, JsonElement > entry : JsonHelper.deserialize( reader ).entrySet() ) {
                    List< LootItem > lootList = new ArrayList<>();
                    for( JsonElement element : entry.getValue().getAsJsonArray() ) {
                        JsonObject itemObject = element.getAsJsonObject();
                        LootItem loot = new LootItem();
                        Optional< Item > itemOptional = Registries.ITEM.getOrEmpty( Identifier.tryParse( JsonHelper.getString( itemObject, "item" ) ) );
                        if( itemOptional.isPresent() ) {
                            loot.item = itemOptional.get();
                        } else {
                            continue;
                        }
                        loot.chance = JsonHelper.getDouble( itemObject, "chance", 1 );
                        if( loot.chance <= 0 ) {
                            continue;
                        }
                        JsonElement countElement = itemObject.get( "count" );
                        if( countElement == null ) {
                            continue;
                        } else if( countElement.isJsonObject() ) {
                            JsonObject countObject = countElement.getAsJsonObject();
                            loot.min = JsonHelper.getInt( countObject, "min" );
                            loot.max = JsonHelper.getInt( countObject, "max" );
                        } else {
                            loot.min = loot.max = JsonHelper.getInt( itemObject, "count" );
                        }
                        lootList.add( loot );
                    }
                    if( !lootList.isEmpty() ) {
                        LOOT_CACHE.put( entry.getKey(), lootList );
                    }
                }
            }
        } catch( Exception e ) {
            LOOT_CACHE.clear();
            logger.warn( "Error occurred while loading internal resource json {}", id.toString(), e );
        }
    }

    private static void dropItem( LivingEntity entity, PlayerEntity player ) {
        if( LOOT_CACHE.isEmpty() ) {
            return;
        }
        List< LootItem > lootList = LOOT_CACHE.get( EntityType.getId( entity.getType() ).toString() );
        if( lootList == null ) {
            return;
        }
        for( LootItem lootiItem : lootList ) {
            if( player.getRandom().nextFloat() <= lootiItem.chance ) {
                entity.dropStack( lootiItem.get_ItemStack() );
            }
        }
    }

    public static void initialize() {
        ServerLivingEntityEvents.AFTER_DEATH.register(
            ( entity, damageSource ) -> {
                if( damageSource.getAttacker() instanceof PlayerEntity player && EnchantmentHelper.getLevel( MoreEnchantmentsEnchantments.BUTCHER, player.getMainHandStack() ) != 0 ) {
                    dropItem( entity, player );
                }
            }
        );
    }

}