package pl.armorenchants.mixin;

import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.armorenchants.Opt;

@Mixin(EntityRenderDispatcher.class)
public class EntityMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void armorenchants$hide(Entity e, Frustum frustum, double x, double y, double z,
                                    CallbackInfoReturnable<Boolean> cir) {
        if (Opt.ITEMS.on && e instanceof ItemEntity
                || Opt.STANDS.on && e instanceof ArmorStandEntity
                || Opt.ORBS.on && e instanceof net.minecraft.entity.ExperienceOrbEntity
                || Opt.PAINTINGS.on && e instanceof net.minecraft.entity.decoration.painting.PaintingEntity
                || Opt.FALLING.on && e instanceof net.minecraft.entity.FallingBlockEntity
                || Opt.ANIMALS.on && e instanceof net.minecraft.entity.passive.AnimalEntity
                || Opt.FRAMES.on && e instanceof ItemFrameEntity
                || Opt.FAR_MOBS.on && e instanceof MobEntity && e.squaredDistanceTo(x, y, z) > 576) {
            cir.setReturnValue(false);
        }
    }
}
