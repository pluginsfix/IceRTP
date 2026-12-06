package pluginsfix.icertp.teleport;

import org.bukkit.Material;

import java.util.EnumSet;
import java.util.Set;

public final class BlockSafety {
    private static final Set<Material> UNSAFE_GROUND = EnumSet.of(
            Material.AIR,
            Material.CAVE_AIR,
            Material.VOID_AIR,
            Material.WATER,
            Material.LAVA,
            Material.BUBBLE_COLUMN,
            Material.MAGMA_BLOCK,
            Material.CACTUS,
            Material.FIRE,
            Material.SOUL_FIRE,
            Material.CAMPFIRE,
            Material.SOUL_CAMPFIRE,
            Material.SWEET_BERRY_BUSH,
            Material.POWDER_SNOW,
            Material.POINTED_DRIPSTONE,
            Material.WITHER_ROSE,
            Material.COBWEB,
            Material.BAMBOO,
            Material.SCAFFOLDING
    );

    private static final Set<Material> UNSAFE_SPACE = EnumSet.of(
            Material.WATER,
            Material.LAVA,
            Material.BUBBLE_COLUMN,
            Material.FIRE,
            Material.SOUL_FIRE,
            Material.CAMPFIRE,
            Material.SOUL_CAMPFIRE,
            Material.SWEET_BERRY_BUSH,
            Material.POWDER_SNOW,
            Material.POINTED_DRIPSTONE,
            Material.WITHER_ROSE,
            Material.COBWEB,
            Material.CACTUS
    );

    private BlockSafety() {
    }

    public static boolean isSafeGround(Material material, boolean solid) {
        if (material == null || !solid) {
            return false;
        }
        if (UNSAFE_GROUND.contains(material)) {
            return false;
        }
        return !material.name().endsWith("_LEAVES");
    }

    public static boolean isSafeSpace(Material material, boolean air, boolean solid) {
        if (material == null) {
            return false;
        }
        if (air) {
            return true;
        }
        if (solid) {
            return false;
        }
        return !UNSAFE_SPACE.contains(material);
    }

    public static boolean isSafeSpot(Material ground, Material feet, Material head) {
        return isSafeGround(ground, ground != null && ground.isSolid())
                && isSafeSpace(feet, feet != null && feet.isAir(), feet != null && feet.isSolid())
                && isSafeSpace(head, head != null && head.isAir(), head != null && head.isSolid());
    }
}
