package pluginsfix.icertp.teleport;

import pluginsfix.icertp.config.RtpType;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CooldownTracker {
    private final Map<UUID, Map<RtpType, Long>> expirations = new ConcurrentHashMap<>();

    public long remainingSeconds(UUID playerId, RtpType type, long nowMillis) {
        Map<RtpType, Long> byType = expirations.get(playerId);
        if (byType == null) {
            return 0;
        }
        Long expiresAt = byType.get(type);
        if (expiresAt == null || expiresAt <= nowMillis) {
            return 0;
        }
        return (expiresAt - nowMillis + 999) / 1000;
    }

    public void markUsed(UUID playerId, RtpType type, int cooldownSeconds, long nowMillis) {
        if (cooldownSeconds <= 0) {
            return;
        }
        long expiresAt = nowMillis + cooldownSeconds * 1000L;
        expirations.computeIfAbsent(playerId, id -> new ConcurrentHashMap<>()).put(type, expiresAt);
    }

    public void purgeExpired(long nowMillis) {
        expirations.entrySet().removeIf(entry -> {
            entry.getValue().entrySet().removeIf(e -> e.getValue() <= nowMillis);
            return entry.getValue().isEmpty();
        });
    }

    public Map<RtpType, Long> snapshot(UUID playerId) {
        Map<RtpType, Long> byType = expirations.get(playerId);
        if (byType == null) {
            return Map.of();
        }
        return new EnumMap<>(byType);
    }
}
