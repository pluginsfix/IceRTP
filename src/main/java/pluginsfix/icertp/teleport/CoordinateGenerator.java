package pluginsfix.icertp.teleport;

import java.util.concurrent.ThreadLocalRandom;

public final class CoordinateGenerator {
    public record Point(int x, int z) {
    }

    private CoordinateGenerator() {
    }

    public static Point randomInAnnulus(
            int originX,
            int originZ,
            int minRadius,
            int maxRadius,
            double minBorderX,
            double maxBorderX,
            double minBorderZ,
            double maxBorderZ
    ) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double angle = random.nextDouble() * Math.PI * 2.0;
        double minSq = (double) minRadius * minRadius;
        double maxSq = (double) maxRadius * maxRadius;
        double distance = Math.sqrt(minSq + random.nextDouble() * (maxSq - minSq));

        int rawX = originX + (int) Math.round(Math.cos(angle) * distance);
        int rawZ = originZ + (int) Math.round(Math.sin(angle) * distance);

        int minX = (int) Math.ceil(minBorderX);
        int maxX = (int) Math.floor(maxBorderX);
        int minZ = (int) Math.ceil(minBorderZ);
        int maxZ = (int) Math.floor(maxBorderZ);

        int clampedX = Math.max(minX, Math.min(maxX, rawX));
        int clampedZ = Math.max(minZ, Math.min(maxZ, rawZ));
        return new Point(clampedX, clampedZ);
    }
}
