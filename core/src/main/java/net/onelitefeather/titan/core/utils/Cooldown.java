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

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers per key when something last happened and refuses it again until a fixed duration has
 * passed. The time comes from the injected clock, so a test controls it. Every start drops the
 * entries that have run out, so the map does not grow with every visitor.
 *
 * @param <K> what the cooldown is counted for, e.g. a player's id or a pair of players
 */
public final class Cooldown<K> {

    private final Clock clock;
    private final Duration duration;
    private final Map<K, Instant> startedAt = new ConcurrentHashMap<>();

    /**
     * @param clock    where the current time is read
     * @param duration how long a key is refused after a start
     */
    public Cooldown(Clock clock, Duration duration) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
        this.duration = Objects.requireNonNull(duration, "duration must not be null");
    }

    /** @return {@code true} if no cooldown is running for {@code key} */
    public boolean ready(K key) {
        Instant started = this.startedAt.get(key);
        return started == null || expired(started, this.clock.instant());
    }

    /** Starts the cooldown of {@code key}, or restarts a running one. */
    public void start(K key) {
        Instant now = this.clock.instant();
        this.startedAt.values().removeIf(started -> expired(started, now));
        this.startedAt.put(key, now);
    }

    /**
     * Starts the cooldown of {@code key} unless one is running; a refused try does not extend it.
     *
     * @return {@code true} if the cooldown was started
     */
    public boolean tryStart(K key) {
        if (!ready(key)) {
            return false;
        }
        start(key);
        return true;
    }

    /** Ends the cooldown of {@code key} at once, e.g. when the player leaves. */
    public void forget(K key) {
        this.startedAt.remove(key);
    }

    /** How many entries are remembered, for tests. */
    int size() {
        return this.startedAt.size();
    }

    private boolean expired(Instant started, Instant now) {
        return !now.isBefore(started.plus(this.duration));
    }
}
