
package ru.skibidicraft;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class LaserSwordItem extends Item {

    public LaserSwordItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        Hand otherHand = hand == Hand.MAIN_HAND
                ? Hand.OFF_HAND : Hand.MAIN_HAND;

        ItemStack other = user.getStackInHand(otherHand);

        if (other.getItem() instanceof LaserSwordItem) {
            if (!world.isClient()) {
                LivingEntity target = findTarget(world, user);

                if (target != null) {
                    user.attack(target);
                }

                user.getItemCooldownManager().set(stack, 8);
            }

            user.swingHand(hand);
            return ActionResult.SUCCESS;
        }

        return ActionResult.PASS;
    }

    private LivingEntity findTarget(World world, PlayerEntity player) {
        Vec3d look = player.getRotationVec(1.0F);
        Vec3d eye = player.getEyePos();

        Box searchBox = player.getBoundingBox().expand(3.5);

        LivingEntity best = null;
        double bestDistance = 12.25;

        for (Entity entity : world.getOtherEntities(
                player,
                searchBox,
                candidate -> candidate instanceof LivingEntity
                        && candidate.isAttackable()
        )) {
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }

            Vec3d difference =
                    living.getBoundingBox().getCenter().subtract(eye);

            double distance = difference.lengthSquared();

            if (distance >= bestDistance || distance == 0.0) {
                continue;
            }

            if (look.dotProduct(difference.normalize()) > 0.35) {
                best = living;
                bestDistance = distance;
            }
        }

        return best;
    }
}

