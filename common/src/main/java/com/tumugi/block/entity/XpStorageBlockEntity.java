package com.tumugi.block.entity;

import com.tumugi.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class XpStorageBlockEntity extends BlockEntity {

    private static final String TAG_STORED_XP = "StoredXp";

    private int storedXp = 0;

    public XpStorageBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistries.xpStorageBlockEntityType(), pos, state);
    }

    public int getStoredXp() {
        return this.storedXp;
    }

    public void setStoredXp(int xp) {
        int clamped = Math.max(0, xp);
        if (this.storedXp != clamped) {
            this.storedXp = clamped;
            this.setChanged();
        }
    }

    public int addXp(int amount) {
        if (amount <= 0) {
            return 0;
        }
        int room = Integer.MAX_VALUE - this.storedXp;
        int added = Math.min(amount, room);
        if (added > 0) {
            this.storedXp += added;
            this.setChanged();
        }
        return added;
    }

    public int takeXp(int maxAmount) {
        if (maxAmount <= 0 || this.storedXp <= 0) {
            return 0;
        }
        int taken = Math.min(maxAmount, this.storedXp);
        this.storedXp -= taken;
        this.setChanged();
        return taken;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.storedXp = Math.max(0, tag.getInt(TAG_STORED_XP));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(TAG_STORED_XP, this.storedXp);
    }
}
