package com.spiderman.item;

import com.spiderman.web.WebManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class WebShooterItem extends Item {

    public WebShooterItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        if (!world.isClient) {
            // Server-side: try to attach web
            WebManager.getInstance().tryShootWeb(player);
        }

        return TypedActionResult.success(stack, world.isClient);
    }

}
