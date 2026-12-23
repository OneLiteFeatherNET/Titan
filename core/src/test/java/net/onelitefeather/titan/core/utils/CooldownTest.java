/**
 * Copyright 2025 OneLiteFeather Network
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package net.onelitefeather.titan.core.utils;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import net.onelitefeather.titan.core.testfixtures.AdjustableClock;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CooldownTest {

    private static final Duration DURATION = Duration.ofSeconds(3);
    private static final UUID PLAYER = new UUID(1, 2);
    private static final UUID OTHER = new UUID(3, 4);

    private final AdjustableClock clock = new AdjustableClock(Instant.parse("2026-10-23T12:00:00Z"), ZoneOffset.UTC);
    private final Cooldown<UUID> cooldown = new Cooldown<>(this.clock, DURATION);

    @DisplayName("A key without a history is ready")
    @Test
    void unknownKeyIsReady() {
        Assertions.assertTrue(this.cooldown.ready(PLAYER), "nothing was started for the player yet");
    }

    @DisplayName("A started key is not ready within the duration")
    @Test
    void startedKeyIsNotReadyWithinTheDuration() {
        this.cooldown.start(PLAYER);
        this.clock.advance(DURATION.minusMillis(1));

        Assertions.assertFalse(this.cooldown.ready(PLAYER), "one millisecond before the end the cooldown still holds");
    }

    @DisplayName("A started key is ready again exactly after the duration")
    @Test
    void startedKeyIsReadyAfterTheDuration() {
        this.cooldown.start(PLAYER);
        this.clock.advance(DURATION);

        Assertions.assertTrue(this.cooldown.ready(PLAYER), "exactly the duration later the cooldown is over");
    }

    @DisplayName("A try is allowed once and refused while the cooldown runs")
    @Test
    void tryStartIsRefusedWhileRunning() {
        Assertions.assertTrue(this.cooldown.tryStart(PLAYER), "the first try must be allowed");
        Assertions.assertFalse(this.cooldown.tryStart(PLAYER), "a second try within the duration must be refused");
    }

    @DisplayName("A refused try does not extend the cooldown")
    @Test
    void refusedTryDoesNotExtendTheCooldown() {
        this.cooldown.tryStart(PLAYER);
        this.clock.advance(Duration.ofSeconds(2));
        this.cooldown.tryStart(PLAYER);
        this.clock.advance(Duration.ofSeconds(1));

        Assertions.assertTrue(this.cooldown.tryStart(PLAYER), "the duration counts from the last start, not from the last try");
    }

    @DisplayName("One key's cooldown does not hold back another key")
    @Test
    void keysAreIndependent() {
        this.cooldown.start(PLAYER);

        Assertions.assertTrue(this.cooldown.ready(OTHER), "another player is not on this cooldown");
    }

    @DisplayName("Forgetting a key frees it at once")
    @Test
    void forgettingFreesTheKey() {
        this.cooldown.start(PLAYER);
        this.cooldown.forget(PLAYER);

        Assertions.assertTrue(this.cooldown.ready(PLAYER), "a forgotten player must not carry a cooldown into the next session");
    }

    @DisplayName("A start drops the entries that have run out and keeps the running ones")
    @Test
    void startDropsOnlyExpiredEntries() {
        this.cooldown.start(PLAYER);
        this.clock.advance(Duration.ofSeconds(2));
        this.cooldown.start(OTHER);
        Assertions.assertEquals(2, this.cooldown.size(), "both cooldowns are still running");

        this.clock.advance(Duration.ofSeconds(1));
        this.cooldown.start(UUID.randomUUID());

        Assertions.assertEquals(2, this.cooldown.size(), "the expired entry must be gone, so the map does not grow with every visitor");
        Assertions.assertFalse(this.cooldown.ready(OTHER), "the running cooldown must survive the cleanup");
    }
}
