package pluginsfix.icertp.teleport;

import org.junit.jupiter.api.Test;
import pluginsfix.icertp.config.RtpType;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

final class CooldownTrackerTest {
    @Test
    void tracksAndExpiresCooldownsPerType() {
        CooldownTracker tracker = new CooldownTracker();
        UUID id = UUID.randomUUID();
        long t0 = 1_000_000L;

        tracker.markUsed(id, RtpType.NORMAL, 30, t0);
        assertThat(tracker.remainingSeconds(id, RtpType.NORMAL, t0 + 5_000L)).isEqualTo(25);
        assertThat(tracker.remainingSeconds(id, RtpType.FAR, t0 + 5_000L)).isZero();
        assertThat(tracker.remainingSeconds(id, RtpType.NORMAL, t0 + 30_000L)).isZero();

        tracker.purgeExpired(t0 + 30_000L);
        assertThat(tracker.snapshot(id)).isEmpty();
    }
}
