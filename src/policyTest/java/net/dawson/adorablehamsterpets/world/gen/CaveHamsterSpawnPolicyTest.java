package net.dawson.adorablehamsterpets.world.gen;

import java.util.List;

public final class CaveHamsterSpawnPolicyTest {
    public static void main(String[] args) {
        require(!CaveHamsterSpawnPolicy.shouldAttempt(0, 0), "zero weight must disable attempts");
        require(CaveHamsterSpawnPolicy.shouldAttempt(100, 99), "full weight must accept every roll");
        require(CaveHamsterSpawnPolicy.shouldAttempt(20, 19), "last eligible percentage roll");
        require(!CaveHamsterSpawnPolicy.shouldAttempt(20, 20), "first ineligible percentage roll");
        require(!CaveHamsterSpawnPolicy.isCavePosition(false, false, 59, 64), "five blocks below surface is not a cave");
        require(CaveHamsterSpawnPolicy.isCavePosition(false, false, 58, 64), "six blocks below surface is a cave");
        require(!CaveHamsterSpawnPolicy.isCavePosition(false, true, -20, 64), "exposed positions are not caves");
        require(CaveHamsterSpawnPolicy.isCavePosition(true, true, 64, 64), "explicit cave biome classification wins");
        require(CaveHamsterSpawnPolicy.limitGroupSize(9, 4) == 1, "group must not exceed local population cap");
        require(CaveHamsterSpawnPolicy.limitGroupSize(10, 4) == 0, "full population must stop spawning");
        require(CaveHamsterSpawnPolicy.limitGroupSize(12, 4) == 0, "overpopulation must never produce negative group sizes");

        var origin = new CaveHamsterSpawnPolicy.PlayerPosition(0, 0);
        var boundary = new CaveHamsterSpawnPolicy.PlayerPosition(256, 0);
        var separate = new CaveHamsterSpawnPolicy.PlayerPosition(257, 0);
        require(CaveHamsterSpawnPolicy.spawnAreasOverlap(origin, boundary), "touching spawn areas overlap");
        require(!CaveHamsterSpawnPolicy.spawnAreasOverlap(origin, separate), "separate spawn areas stay independent");
        require(CaveHamsterSpawnPolicy.selectRepresentatives(List.of(origin, boundary, separate))
                .equals(List.of(origin, separate)), "nearby players must not multiply spawn attempts");
        require(CaveHamsterSpawnPolicy.selectRepresentatives(List.of()).isEmpty(), "empty world needs no representatives");
        require(CaveHamsterSpawnPolicy.isInitializationCaveEnvironment(true, false), "supplemental spawn must retain cave genetics");
        require(!CaveHamsterSpawnPolicy.isInitializationCaveEnvironment(false, false), "ordinary spawn must retain biome genetics");
        System.out.println("Cave spawn policy: checks passed");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
