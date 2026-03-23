package com.example.cartpvphelper;

import com.example.cartpvphelper.client.KeybindHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class CartPvpHelperMod implements ClientModInitializer {

    private static final double RANGE = 4.0;
    private static final double FOV = 25.0;
    private static final double STRENGTH = 0.08;

    @Override
    public void onInitializeClient() {
        KeybindHandler.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            KeybindHandler.tick();
            if (!KeybindHandler.modEnabled) return;
            if (client.player == null || client.world == null) return;

            PlayerEntity target = findTarget(client);
            if (target != null) {
                aimAt(client, target);
            }
        });
    }

    private PlayerEntity findTarget(MinecraftClient client) {
        PlayerEntity best = null;
        double bestAngle = FOV;

        Vec3d look = client.player.getRotationVec(1.0f).normalize();

        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player) continue;

            Vec3d toTarget = player.getEyePos().subtract(client.player.getEyePos()).normalize();
            double dot = look.dotProduct(toTarget);
            if (dot < 0.5) continue;

            double angle = Math.toDegrees(Math.acos(dot));
            if (angle > FOV) continue;

            double distance = client.player.distanceTo(player);
            if (distance > RANGE) continue;

            if (angle < bestAngle) {
                bestAngle = angle;
                best = player;
            }
        }
        return best;
    }

    private void aimAt(MinecraftClient client, PlayerEntity target) {
        Vec3d eyes = client.player.getEyePos();
        Vec3d targetPos = target.getEyePos();

        Vec3d diff = targetPos.subtract(eyes);

        double targetYaw = Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90;
        double targetPitch = -Math.toDegrees(Math.atan2(diff.y,
                Math.sqrt(diff.x * diff.x + diff.z * diff.z)));

        float currentYaw = client.player.getYaw();
        float currentPitch = client.player.getPitch();

        float newYaw = smoothAngle(currentYaw, (float) targetYaw);
        float newPitch = smoothAngle(currentPitch, (float) targetPitch);

        client.player.setYaw(newYaw);
        client.player.setPitch(newPitch);
    }

    private float smoothAngle(float current, float target) {
        float diff = wrapDegrees(target - current);

        float maxStep = 2.0f;
        if (diff > maxStep) diff = maxStep;
        if (diff < -maxStep) diff = -maxStep;

        return current + diff * (float) STRENGTH;
    }

    private float wrapDegrees(float value) {
        value = value % 360.0f;
        if (value >= 180.0f) value -= 360.0f;
        if (value < -180.0f) value += 360.0f;
        return value;
    }
}
