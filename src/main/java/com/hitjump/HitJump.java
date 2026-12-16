package com.hitjump;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Khi người chơi bị người chơi khác đánh, tự động nhảy một cú như bấm space.
 * Không thay đổi knockback.
 */
public class HitJump implements ModInitializer {
	/** Vận tốc nhảy lên (0.42 = bằng một cú nhảy bình thường). */
	private static final double JUMP_VELOCITY = 0.42;

	@Override
	public void onInitialize() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
			if (blocked || !(entity instanceof ServerPlayerEntity player)) return;
			if (!isMeleeHit(source)) return;
			if (!player.isOnGround() || player.isTouchingWater() || player.isClimbing()
					|| player.getAbilities().flying || player.hasVehicle()) return;

			Vec3d v = player.getVelocity();
			player.setVelocity(v.x, Math.max(v.y, JUMP_VELOCITY), v.z);
			player.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(player));
		});
	}

	private static boolean isMeleeHit(DamageSource source) {
		return source.getAttacker() instanceof PlayerEntity && source.getSource() == source.getAttacker();
	}
}
