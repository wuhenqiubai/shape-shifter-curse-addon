package net.jackcooper.shapeShifterCurseAddon.state;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;

/** 道具固定的独立来源；不复用、更不清除 SSC 的本能锁。 */
public final class InstinctAnchorComponent implements AutoSyncedComponent {
    private boolean locked;

    public boolean isLocked() { return locked; }
    public void setLocked(boolean locked) { this.locked = locked; }

    @Override
    public void readFromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        locked = nbt.getBoolean("locked");
    }

    @Override
    public void writeToNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        nbt.putBoolean("locked", locked);
    }
}