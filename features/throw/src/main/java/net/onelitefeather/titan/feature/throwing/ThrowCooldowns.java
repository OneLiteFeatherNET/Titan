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
package net.onelitefeather.titan.feature.throwing;

import java.time.Clock;
import java.time.Duration;
import java.util.UUID;
import net.onelitefeather.titan.core.utils.Cooldown;

/**
 * The limits against harassment: a thrower waits after a throw, a target waits between pickups
 * whoever picks up, and a pair waits after the target escaped. Everything is in memory and reads
 * time from the injected clock.
 */
final class ThrowCooldowns {

    static final Duration THROWER_AFTER_THROW = Duration.ofSeconds(5);
    static final Duration TARGET_BETWEEN_PICKUPS = Duration.ofSeconds(20);
    static final Duration PAIR_AFTER_ESCAPE = Duration.ofSeconds(60);

    private final Cooldown<UUID> throwers;
    private final Cooldown<UUID> targets;
    private final Cooldown<Pair> pairs;

    ThrowCooldowns(Clock clock) {
        this.throwers = new Cooldown<>(clock, THROWER_AFTER_THROW);
        this.targets = new Cooldown<>(clock, TARGET_BETWEEN_PICKUPS);
        this.pairs = new Cooldown<>(clock, PAIR_AFTER_ESCAPE);
    }

    boolean throwerMayPickUp(UUID thrower) {
        return this.throwers.ready(thrower);
    }

    void throwerThrew(UUID thrower) {
        this.throwers.start(thrower);
    }

    boolean targetMayBePickedUp(UUID target) {
        return this.targets.ready(target);
    }

    void targetPickedUp(UUID target) {
        this.targets.start(target);
    }

    boolean pairMayPickUp(UUID thrower, UUID target) {
        return this.pairs.ready(new Pair(thrower, target));
    }

    void pairEscaped(UUID thrower, UUID target) {
        this.pairs.start(new Pair(thrower, target));
    }

    private record Pair(UUID thrower, UUID target) {
    }
}
