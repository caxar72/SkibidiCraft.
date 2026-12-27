package ru.skibidicraft;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Первая версия лазерного меча.
 * ЛКМ использует обычную атаку Minecraft. ПКМ выполняет отдельный удар
 * вторым мечом, если такой меч находится в другой руке.
 */
public class LaserSwordItem extends Item {
    public LaserSwordItem(Settings settings) {
        super(settings);
    }

    @Override
    public net.minecraft.util.TypedActionResult<ItemStack> use(
            World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        Hand otherHand = hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
        ItemStack other = user.getStackInHand(otherHand);

        if (!world.isClient && other.getItem() instanceof LaserSwordItem) {
            LivingEntity target = findTarget(user);
            if (target != null) {
                user.attack(target);
                user.getItemCooldownManager().set(this, 8);
            }
        }
        user.swingHand(hand);
        return net.minecraft.util.TypedActionResult.success(stack, world.isClient());
    }

    private LivingEntity findTarget(PlayerEntity player) {
        var hit = player.raycast(3.5, 0.0F, false);
        if (!(hit instanceof net.minecraft.util.hit.EntityHitResult entityHit)) {
            return null;
        }
        return entityHit.getEntity() instanceof LivingEntity living ? living : null;
    }
}
