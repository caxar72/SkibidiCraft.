package ru.skibidicraft;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class LaserSwordItem extends Item {
    public LaserSwordItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient() && user.getOffHandStack().isEmpty()) {
            ItemStack heldStack = user.getStackInHand(hand);

            // Find a second sword in the inventory, not the one already held.
            for (int slot = 0; slot < user.getInventory().size(); slot++) {
                ItemStack candidate = user.getInventory().getStack(slot);

                if (candidate != heldStack && candidate.isOf(this)) {
                    ItemStack secondSword = candidate.copyWithCount(1);
                    candidate.decrement(1);
                    user.equipStack(EquipmentSlot.OFFHAND, secondSword);
                    break;
                }
            }
        }

        user.swingHand(hand);
        return ActionResult.SUCCESS;
    }
}
