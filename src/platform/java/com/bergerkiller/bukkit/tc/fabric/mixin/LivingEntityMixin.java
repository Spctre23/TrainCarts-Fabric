package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.attribute.CraftAttributeMap;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    // Name is that of CraftBukkit, as used by BKCommonLib
    private CraftAttributeMap craftAttributes;

    @Shadow
    public abstract AttributeMap getAttributes();

    @Inject(method = "<init>", at = @At("RETURN"))
    private void traincarts$initAttributes(CallbackInfo ci) {
        craftAttributes = new CraftAttributeMap(getAttributes());
    }

    @WrapOperation(method = "drop(Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/util/Prediction;)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean traincarts$onDropItem(Level level, Entity entity, Operation<Boolean> original,
                                          @Local(argsOnly = true) boolean thrownFromHand) {
        if (thrownFromHand && (Object) this instanceof ServerPlayer player && !CraftEventFactory.playerDropItem(player, (ItemEntity) entity)) {
            // Put it back where it came from
            ItemStack item = ((ItemEntity) entity).getItem();
            Inventory inventory = player.getInventory();
            ItemStack selected = inventory.getSelectedItem();
            if (selected.isEmpty()) {
                inventory.setSelectedItem(item);
            } else if (ItemStack.isSameItemSameComponents(selected, item) && selected.getCount() + item.getCount() <= selected.getMaxStackSize()) {
                selected.grow(item.getCount());
            } else if (!inventory.add(item)) {
                return original.call(level, entity);
            }
            player.containerMenu.sendAllDataToRemote();
            return false;
        }
        return original.call(level, entity);
    }
}
