package com.moumoumou2333.block.entity;

import org.jetbrains.annotations.Nullable;

import com.moumoumou2333.inventory.M23_Inventory;
import com.moumoumou2333.network.M23_SyncHelper;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;

public class DisenchantingTableBlockEntity extends BlockEntity implements M23_Inventory {

    private final DefaultedList< ItemStack > items = DefaultedList.ofSize( 1, ItemStack.EMPTY );

    public DisenchantingTableBlockEntity( BlockPos pos, BlockState state ) {
        super( MoreEnchantmentsBlockEntityType.DISENCHANTING_TABLE, pos, state );
    }

    @Override
    public void readNbt( NbtCompound nbt ) {
        super.readNbt( nbt );
        Inventories.readNbt( nbt, this.getItems() );
    }

    @Override
    public void writeNbt( NbtCompound nbt ) {
        super.writeNbt( nbt );
        Inventories.writeNbt( nbt, this.getItems() );
    }

    @Nullable
    @Override
    public Packet< ClientPlayPacketListener > toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create( this );
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        NbtCompound nbt = new NbtCompound();
        this.writeNbt( nbt );
        return nbt;
    }

    @Override
    public boolean isValid( int slot, ItemStack stack ) {
        return false;
    }

    @Override
    public boolean canTransferTo( Inventory hopperInventory, int slot, ItemStack stack ) {
        return false;
    }

    @Override
    public DefaultedList< ItemStack > getItems() {
        return this.items;
    }

    @Override
    public void markDirty() {
        M23_SyncHelper.syncInventory( world, this.getItems(), this.pos );
        super.markDirty();
    }

}