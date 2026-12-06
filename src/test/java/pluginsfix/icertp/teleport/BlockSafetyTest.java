package pluginsfix.icertp.teleport;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

final class BlockSafetyTest {
    @Test
    void allowsSolidSafeGroundWithAirAbove() {
        assertThat(BlockSafety.isSafeGround(Material.GRASS_BLOCK, true)).isTrue();
        assertThat(BlockSafety.isSafeGround(Material.STONE, true)).isTrue();
        assertThat(BlockSafety.isSafeSpace(Material.AIR, true, false)).isTrue();
        assertThat(BlockSafety.isSafeSpace(Material.SHORT_GRASS, false, false)).isTrue();
    }

    @Test
    void rejectsWaterLavaMagmaCactusAndLeaves() {
        assertThat(BlockSafety.isSafeGround(Material.WATER, false)).isFalse();
        assertThat(BlockSafety.isSafeGround(Material.LAVA, false)).isFalse();
        assertThat(BlockSafety.isSafeGround(Material.MAGMA_BLOCK, true)).isFalse();
        assertThat(BlockSafety.isSafeGround(Material.CACTUS, true)).isFalse();
        assertThat(BlockSafety.isSafeGround(Material.OAK_LEAVES, true)).isFalse();
        assertThat(BlockSafety.isSafeGround(Material.POWDER_SNOW, true)).isFalse();
    }

    @Test
    void rejectsSuffocationOrLiquidAtFeetOrHead() {
        assertThat(BlockSafety.isSafeSpace(Material.STONE, false, true)).isFalse();
        assertThat(BlockSafety.isSafeSpace(Material.WATER, false, false)).isFalse();
        assertThat(BlockSafety.isSafeSpace(Material.LAVA, false, false)).isFalse();
        assertThat(BlockSafety.isSafeSpace(Material.FIRE, false, false)).isFalse();
        assertThat(BlockSafety.isSafeSpace(Material.COBWEB, false, false)).isFalse();
    }
}
