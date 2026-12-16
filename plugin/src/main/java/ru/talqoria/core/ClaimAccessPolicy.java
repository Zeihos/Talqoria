package ru.talqoria.core;

import java.util.Objects;
import java.util.UUID;

/**
 * Paper-independent access and boundary policies.
 *
 * Claim ownership is represented by a town ID, not by a player ID.
 * A non-null claim represents protected territory; null means unclaimed.
 */
public final class ClaimAccessPolicy {
    private ClaimAccessPolicy() { }

    /** Unknown damage sources cannot destroy protected vehicles. */
    public static boolean denyUnattributedVehicleDestruction(boolean databaseLocked,
                                                             boolean inSpawn, boolean inClaim) {
        return databaseLocked || inSpawn || inClaim;
    }

    /**
     * No direct PvP is allowed into spawn, from spawn, or via a projectile that
     * originated inside spawn. A launch marker is stronger than using the
     * projectile's current impact location.
     */
    public static boolean denySpawnPvP(boolean victimInSpawn, boolean attackerInSpawn,
                                       boolean projectileLaunchedInSpawn) {
        return victimInSpawn || attackerInSpawn || projectileLaunchedInSpawn;
    }

    public static boolean denyEdit(boolean databaseLocked, boolean staffBypass,
                                   boolean inSpawn, boolean membershipAllowsBuild) {
        if (databaseLocked) return true;
        return !staffBypass && (inSpawn || !membershipAllowsBuild);
    }

    /** A physical automation with an unknown endpoint cannot be authorized safely. */
    public static boolean denyUnlocatedTransfer(boolean databaseLocked,
                                                boolean sourceLocated, boolean destinationLocated) {
        return databaseLocked || !sourceLocated || !destinationLocated;
    }

    /**
     * True when a physical transfer (fluid, piston, hopper, dispenser)
     * crosses the spawn boundary or a different town's claim.
     */
    public static boolean denyBoundaryTransfer(boolean databaseLocked,
                                               boolean sourceSpawn, boolean destinationSpawn,
                                               UUID sourceTown, UUID destinationTown) {
        if (databaseLocked) return true;
        if (sourceSpawn != destinationSpawn) return true;
        return !Objects.equals(sourceTown, destinationTown)
            && (sourceTown != null || destinationTown != null);
    }
}
