package com.zhousproudphoenix.hollow.common.teleport;

import com.zhousproudphoenix.hollow.common.network.MessagesRegistration;
import com.zhousproudphoenix.hollow.common.network.s2c.TeleportStartPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 传送过场的服务端会话。
 *
 * <p>流程（总时长 {@link #DURATION_TICKS} tick = 3.5 秒）：
 * <ol>
 *   <li>触发时冻结玩家（每 tick 纠回原位）、给隐身与无敌、发 {@link TeleportStartPacket} 让客户端播动画</li>
 *   <li>第 {@link #TELEPORT_TICK} tick（约 2.3 秒，客户端黑屏盖满那一刻）真正传送</li>
 *   <li>第 {@link #DURATION_TICKS} tick 收尾：解冻、撤销效果</li>
 * </ol>
 *
 * <p>时序完全由服务端掌握，客户端只负责表现；即使客户端卡住/断线，也会在
 * {@link #TIMEOUT_TICKS} 后强制收尾，不会把玩家永久钉住。
 */
public final class TeleportSessions {

    /** 过场总时长（tick），必须和客户端 TeleportSequence 的时长一致 */
    public static final int DURATION_TICKS = 70;

    /** 真正执行传送的时刻（tick），对应客户端黑屏完全盖满那一段 */
    public static final int TELEPORT_TICK = 50;

    /** 超时保护：超过这个 tick 数强制收尾 */
    public static final int TIMEOUT_TICKS = 200;

    /** 冻结时允许的位置漂移，超过才纠偏，避免每 tick 都发位置包 */
    private static final double FREEZE_EPSILON_SQR = 0.0025D;

    private static final Map<UUID, Session> ACTIVE = new HashMap<>();

    private TeleportSessions() {
    }

    public static final class Session {
        final ServerPlayer player;
        /** 冻结位置；传送后会被更新成目标点，继续钉住直到收尾 */
        double freezeX;
        double freezeY;
        double freezeZ;
        final double targetX;
        final double targetY;
        final double targetZ;
        int elapsed;
        boolean teleported;

        Session(ServerPlayer player, double targetX, double targetY, double targetZ) {
            this.player = player;
            this.freezeX = player.getX();
            this.freezeY = player.getY();
            this.freezeZ = player.getZ();
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
        }
    }

    /** 开始一次传送过场。玩家已在过场中时直接忽略。 */
    public static void begin(ServerPlayer player, double targetX, double targetY, double targetZ) {
        UUID id = player.getUUID();
        if (ACTIVE.containsKey(id)) {
            return;
        }

        Session session = new Session(player, targetX, targetY, targetZ);
        ACTIVE.put(id, session);

        // 定在原地：清速度、停止骑乘之外的移动由 tick() 每 tick 纠偏
        player.setDeltaMovement(0.0D, 0.0D, 0.0D);
        player.hurtMarked = true;
        player.fallDistance = 0.0F;
        // 过场期间不该被看到、也不该被打断
        player.setInvulnerable(true);
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,
                DURATION_TICKS + 40, 0, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,
                DURATION_TICKS + 40, 4, false, false, false));

        MessagesRegistration.sendToPlayer(
                new TeleportStartPacket(DURATION_TICKS, targetX, targetY, targetZ), player);
    }

    /** 每 tick 由玩家 tick 事件驱动（仅服务端） */
    public static void tick(ServerPlayer player) {
        Session session = ACTIVE.get(player.getUUID());
        if (session == null) {
            return;
        }

        session.elapsed++;

        // 钉住：传送前钉在触发点，传送后钉在落点，一直持续到收尾
        double dx = player.getX() - session.freezeX;
        double dy = player.getY() - session.freezeY;
        double dz = player.getZ() - session.freezeZ;
        if (dx * dx + dy * dy + dz * dz > FREEZE_EPSILON_SQR) {
            player.teleportTo(session.freezeX, session.freezeY, session.freezeZ);
        }
        player.setDeltaMovement(0.0D, 0.0D, 0.0D);
        player.fallDistance = 0.0F;

        if (!session.teleported && session.elapsed >= TELEPORT_TICK) {
            session.teleported = true;
            session.freezeX = session.targetX;
            session.freezeY = session.targetY;
            session.freezeZ = session.targetZ;
            player.teleportTo(session.targetX, session.targetY, session.targetZ);
            player.setDeltaMovement(0.0D, 0.0D, 0.0D);
            player.fallDistance = 0.0F;
        }

        if (session.elapsed >= DURATION_TICKS || session.elapsed >= TIMEOUT_TICKS) {
            finish(session);
        }
    }

    public static boolean isActive(UUID playerId) {
        return ACTIVE.containsKey(playerId);
    }

    /** 玩家登出/死亡时兜底清理 */
    public static void cancel(ServerPlayer player) {
        Session session = ACTIVE.get(player.getUUID());
        if (session != null) {
            finish(session);
        }
    }

    private static void finish(Session session) {
        ACTIVE.remove(session.player.getUUID());
        session.player.setInvulnerable(false);
        session.player.removeEffect(MobEffects.INVISIBILITY);
        session.player.removeEffect(MobEffects.DAMAGE_RESISTANCE);
    }
}
