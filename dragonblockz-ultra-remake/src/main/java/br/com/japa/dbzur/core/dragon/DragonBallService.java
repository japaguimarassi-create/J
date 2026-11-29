package br.com.japa.dbzur.core.dragon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;

public final class DragonBallService {
    private static final double COLLECTION_DISTANCE_SQUARED = 16.0D;

    private DragonBallService() {
    }

    public static Result register(ServerPlayer player, int id, BlockPos position) {
        if (player == null || position == null) {
            return Result.failure("invalid_request");
        }
        DragonBallLedger ledger = DragonBallLedger.get(player.getServer());
        boolean registered = ledger.register(id, player.level().dimension().location(), position);
        return registered
            ? Result.success("registered", ledger.cycle())
            : Result.failure("invalid_id_or_already_registered");
    }

    public static Result collect(ServerPlayer player, int id) {
        if (player == null) {
            return Result.failure("invalid_player");
        }
        DragonBallLedger ledger = DragonBallLedger.get(player.getServer());
        DragonBallLedger.BallRecord ball = ledger.getBall(id);
        if (ball == null) {
            return Result.failure("not_registered");
        }
        ResourceLocation currentDimension = player.level().dimension().location();
        if (!ball.dimension().equals(currentDimension)) {
            return Result.failure("wrong_dimension");
        }
        if (ball.collected()) {
            return Result.failure("already_collected");
        }
        if (player.distanceToSqr(
            ball.position().getX() + 0.5D,
            ball.position().getY() + 0.5D,
            ball.position().getZ() + 0.5D
        ) > COLLECTION_DISTANCE_SQUARED) {
            return Result.failure("too_far_away");
        }
        boolean collected = ledger.collect(id, player.getUUID());
        return collected
            ? Result.success("collected", ledger.cycle())
            : Result.failure("collection_rejected");
    }

    public static Result nextCycle(ServerPlayer player) {
        if (player == null) {
            return Result.failure("invalid_player");
        }
        DragonBallLedger ledger = DragonBallLedger.get(player.getServer());
        if (!ledger.isComplete()) {
            return Result.failure("all_seven_balls_must_be_collected");
        }
        return ledger.beginNextCycle()
            ? Result.success("new_cycle", ledger.cycle())
            : Result.failure("cycle_limit_reached");
    }

    public record Result(boolean success, String reason, long cycle) {
        private static Result success(String reason, long cycle) {
            return new Result(true, reason, cycle);
        }

        private static Result failure(String reason) {
            return new Result(false, reason, 0L);
        }
    }
}
