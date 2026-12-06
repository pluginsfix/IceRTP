package pluginsfix.icertp.teleport;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

final class CoordinateGeneratorTest {
    @Test
    void generatesWithinAnnulusAndWorldBorder() {
        for (int i = 0; i < 200; i++) {
            CoordinateGenerator.Point point = CoordinateGenerator.randomInAnnulus(
                    0, 0, 500, 3000,
                    -10000.0, 10000.0,
                    -10000.0, 10000.0
            );
            double dist = Math.hypot(point.x(), point.z());
            assertThat(dist).isBetween(498.0, 3002.0);
            assertThat(point.x()).isBetween(-10000, 10000);
            assertThat(point.z()).isBetween(-10000, 10000);
        }
    }

    @Test
    void clampsToWorldBorderWhenTargetIsNearEdge() {
        for (int i = 0; i < 100; i++) {
            CoordinateGenerator.Point point = CoordinateGenerator.randomInAnnulus(
                    9950, 9950, 200, 500,
                    -10000.0, 10000.0,
                    -10000.0, 10000.0
            );
            assertThat(point.x()).isBetween(-10000, 10000);
            assertThat(point.z()).isBetween(-10000, 10000);
        }
    }
}
