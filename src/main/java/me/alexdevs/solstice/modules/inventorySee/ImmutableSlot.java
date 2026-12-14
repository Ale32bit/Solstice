package me.alexdevs.solstice.modules.inventorySee;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ImmutableSlot extends Slot {

    public ImmutableSlot(Container inventory, int index, int x, int y) {
        //? >= 26.4
        //super(inventory, index, x, y, Slot.Section.CONTAINER);
        //? < 26.4
        super(inventory, index, x, y);
    }

    @Override
    public boolean mayPickup(Player playerEntity) {
        return false;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    @Override
    public boolean allowModification(Player player) {
        return false;
    }
}
