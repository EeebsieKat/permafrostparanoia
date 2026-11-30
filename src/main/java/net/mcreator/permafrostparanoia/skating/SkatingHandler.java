package net.mcreator.permafrostparanoia.skating;

import net.mcreator.permafrostparanoia.PermafrostParanoia;
import net.mcreator.permafrostparanoia.item.CryoBladesItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = PermafrostParanoia.MODID)
public final class SkatingHandler {

    private static final ResourceLocation SKATE_SPEED_ID =
            PermafrostParanoia.id("skate_speed");

    private static final Map<UUID, SkateData> DATA = new HashMap<>();

    private SkatingHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;

        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        boolean blades = boots.getItem() instanceof CryoBladesItem;

        SkateData data = DATA.computeIfAbsent(player.getUUID(), u -> new SkateData());

        if (!blades) {
            removeSpeedModifier(player);
            data.clearWindow();
            data.driftCooldown = 0;
            data.driftTicksLeft = 0;
            return;
        }

        BlockState ground = player.level().getBlockState(player.blockPosition().below());
        boolean skating = SkateTuning.isSkateable(ground) && player.onGround();

        double hSpeedMps = horizontalSpeedMps(player, data);

        if (skating) {
            applySpeedModifier(player, SkateTuning.multiplierFor(ground));
        } else {
            removeSpeedModifier(player);
            data.clearWindow();
        }

        if (skating && hSpeedMps > 5.0 && ++data.dustTick >= SkateTuning.DUST_WAKE_INTERVAL_TICKS) {
            data.dustTick = 0;
            spawnDustWake((ServerLevel) player.level(), player);
        }

        if (data.driftTicksLeft > 0) {
            player.setDeltaMovement(player.getDeltaMovement().add(
                    data.driftVec.scale(SkateTuning.DRIFT_IMPULSE_BPT)));
            player.hurtMarked = true;
            spawnDriftSlideDust((ServerLevel) player.level(), player, data.driftVec);
            data.driftTicksLeft--;
        }

        if (data.driftCooldown > 0) data.driftCooldown--;

        float yawNow = player.getYRot();
        float yawDelta = Mth.wrapDegrees(yawNow - data.yawPrev);
        data.yawPrev = yawNow;

        if (skating && hSpeedMps >= SkateTuning.DRIFT_SPEED_MIN_MPS) {
            data.pushYawDelta(yawDelta);
            if (Math.abs(data.yawSum) >= SkateTuning.DRIFT_YAW_THRESHOLD
                    && data.driftCooldown == 0) {
                fireDrift(player, data, data.yawSum);
            }
        } else {
            data.clearWindow();
        }
    }

    private static void fireDrift(Player player, SkateData data, double turnSum) {
        data.driftCooldown = SkateTuning.DRIFT_COOLDOWN_TICKS;
        data.driftTicksLeft = SkateTuning.DRIFT_IMPULSE_TICKS;
        data.clearWindow();

        Vec3 look = player.getLookAngle();
        data.lookAtDrift = look;

        float yaw = player.getYRot();
        double yawRad = Math.toRadians(yaw);
        Vec3 rightOfFacing = new Vec3(-Math.cos(yawRad), 0.0, -Math.sin(yawRad));
        data.driftVec = turnSum > 0 ? rightOfFacing.scale(-1.0) : rightOfFacing;

        ServerLevel level = (ServerLevel) player.level();

        level.sendParticles(ParticleTypes.CLOUD,
                player.getX(), player.getY() + 0.1, player.getZ(),
                12, 0.35, 0.05, 0.35, 0.02);
        level.sendParticles(ParticleTypes.SNOWFLAKE,
                player.getX(), player.getY() + 0.4, player.getZ(),
                20, 0.6, 0.3, 0.6, 0.05);

        level.playSound(null, player.blockPosition(),
                SoundEvents.POWDER_SNOW_BREAK, SoundSource.PLAYERS,
                1.0f, 0.7f);

        // PART 2 HOOK: chill += SkateTuning.DRIFT_CHILL_BONUS
    }

    private static void applySpeedModifier(Player player, double multiplier) {
        AttributeInstance attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr == null) return;
        attr.removeModifier(SKATE_SPEED_ID);
        attr.addTransientModifier(new AttributeModifier(
                SKATE_SPEED_ID, multiplier - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static void removeSpeedModifier(Player player) {
        AttributeInstance attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr != null) attr.removeModifier(SKATE_SPEED_ID);
    }

    /** Speed from actual position change per tick - ServerPlayer.getDeltaMovement()
     *  is always ~zero because player movement arrives as packets, not physics. */
    private static double horizontalSpeedMps(Player player, SkateData data) {
        Vec3 pos = player.position();
        if (!data.posInitialized) {
            data.lastPos = pos;
            data.posInitialized = true;
            return 0.0;
        }
        double dx = pos.x - data.lastPos.x;
        double dz = pos.z - data.lastPos.z;
        data.lastPos = pos;
        return Math.sqrt(dx * dx + dz * dz) * 20.0;
    }

    private static void spawnDustWake(ServerLevel level, Player player) {
        Vec3 back = player.getDeltaMovement().scale(-0.5);
        level.sendParticles(ParticleTypes.SNOWFLAKE,
                player.getX() + back.x, player.getY() + 0.15, player.getZ() + back.z,
                4, 0.15, 0.05, 0.15, 0.01);
    }

    private static void spawnDriftSlideDust(ServerLevel level, Player player, Vec3 driftVec) {
        Vec3 trail = driftVec.scale(-0.4);
        level.sendParticles(ParticleTypes.SNOWFLAKE,
                player.getX() + trail.x, player.getY() + 0.1, player.getZ() + trail.z,
                2, 0.1, 0.03, 0.1, 0.01);
    }
}