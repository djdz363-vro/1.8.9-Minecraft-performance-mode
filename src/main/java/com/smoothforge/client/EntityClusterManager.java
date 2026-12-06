package com.smoothforge.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.smoothforge.config.SmoothForgeConfig;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/**
 * Builds local, client-only visual groups. No entity is removed, merged, moved,
 * or modified by this manager.
 */
public final class EntityClusterManager {

    private static final double SCAN_RANGE = 48.0D;

    private final IdentityHashMap<EntityXPOrb, OrbCluster> orbClusters =
        new IdentityHashMap<EntityXPOrb, OrbCluster>();
    private final IdentityHashMap<EntityItem, ItemCluster> itemClusters =
        new IdentityHashMap<EntityItem, ItemCluster>();

    private int orbClusterCount;
    private int itemClusterCount;

    public void clear() {
        orbClusters.clear();
        itemClusters.clear();
        orbClusterCount = 0;
        itemClusterCount = 0;
    }

    public int getOrbClusterCount() {
        return orbClusterCount;
    }

    public int getItemClusterCount() {
        return itemClusterCount;
    }

    public OrbCluster getOrbCluster(EntityXPOrb orb) {
        return orbClusters.get(orb);
    }

    public ItemCluster getItemCluster(EntityItem item) {
        return itemClusters.get(item);
    }

    public void rebuild(World world, EntityPlayer player) {
        clear();
        if (world == null || player == null) {
            return;
        }

        AxisAlignedBB searchBox = player.getEntityBoundingBox().expand(
            SCAN_RANGE, SCAN_RANGE, SCAN_RANGE
        );

        if (SmoothForgeConfig.XP_ORB_CLUSTERING_ENABLED) {
            rebuildOrbClusters(
                world.getEntitiesWithinAABB(EntityXPOrb.class, searchBox),
                player
            );
        }

        if (SmoothForgeConfig.DROPPED_ITEM_CLUSTERING_ENABLED) {
            rebuildItemClusters(
                world.getEntitiesWithinAABB(EntityItem.class, searchBox),
                player
            );
        }
    }

    private void rebuildOrbClusters(List<EntityXPOrb> orbs, EntityPlayer player) {
        Map<CellKey, List<OrbCluster>> cells = new HashMap<CellKey, List<OrbCluster>>();
        double radius = SmoothForgeConfig.XP_ORB_CLUSTER_RADIUS;
        double radiusSquared = radius * radius;

        for (EntityXPOrb orb : orbs) {
            if (orb == null || orb.isDead
                || orb.getDistanceSqToEntity(player) > SCAN_RANGE * SCAN_RANGE) {
                continue;
            }

            CellKey cell = CellKey.from(orb.posX, orb.posY, orb.posZ, radius);
            OrbCluster selected = findOrbCluster(cells, cell, orb, radiusSquared);

            if (selected == null) {
                selected = new OrbCluster(orb);
                addCellValue(cells, cell, selected);
            } else {
                selected.add(orb, player);
            }

            orbClusters.put(orb, selected);
        }

        IdentityHashMap<OrbCluster, Boolean> seen = new IdentityHashMap<OrbCluster, Boolean>();
        for (OrbCluster cluster : orbClusters.values()) {
            if (!seen.containsKey(cluster)) {
                seen.put(cluster, Boolean.TRUE);
                if (cluster.memberCount > 1) {
                    orbClusterCount++;
                }
            }
        }
    }

    private OrbCluster findOrbCluster(
        Map<CellKey, List<OrbCluster>> cells,
        CellKey cell,
        EntityXPOrb orb,
        double radiusSquared
    ) {
        OrbCluster best = null;
        double bestDistance = Double.MAX_VALUE;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    List<OrbCluster> nearby = cells.get(cell.offset(dx, dy, dz));
                    if (nearby == null) {
                        continue;
                    }

                    for (OrbCluster candidate : nearby) {
                        double distance =
                            candidate.representative.getDistanceSqToEntity(orb);
                        if (distance <= radiusSquared && distance < bestDistance) {
                            best = candidate;
                            bestDistance = distance;
                        }
                    }
                }
            }
        }
        return best;
    }

    private void rebuildItemClusters(List<EntityItem> items, EntityPlayer player) {
        Map<CellKey, List<ItemCluster>> cells = new HashMap<CellKey, List<ItemCluster>>();
        double radius = SmoothForgeConfig.DROPPED_ITEM_CLUSTER_RADIUS;
        double radiusSquared = radius * radius;

        for (EntityItem item : items) {
            if (item == null || item.isDead || item.getEntityItem() == null
                || item.getEntityItem().stackSize <= 0
                || item.getDistanceSqToEntity(player) > SCAN_RANGE * SCAN_RANGE) {
                continue;
            }

            CellKey cell = CellKey.from(item.posX, item.posY, item.posZ, radius);
            ItemCluster selected = findItemCluster(cells, cell, item, radiusSquared);

            if (selected == null) {
                selected = new ItemCluster(item);
                addCellValue(cells, cell, selected);
            } else {
                selected.add(item, player);
            }

            itemClusters.put(item, selected);
        }

        IdentityHashMap<ItemCluster, Boolean> seen =
            new IdentityHashMap<ItemCluster, Boolean>();
        for (ItemCluster cluster : itemClusters.values()) {
            if (!seen.containsKey(cluster)) {
                seen.put(cluster, Boolean.TRUE);
                if (cluster.memberCount > 1) {
                    itemClusterCount++;
                }
            }
        }
    }

    private ItemCluster findItemCluster(
        Map<CellKey, List<ItemCluster>> cells,
        CellKey cell,
        EntityItem item,
        double radiusSquared
    ) {
        ItemStack itemStack = item.getEntityItem();
        ItemCluster best = null;
        double bestDistance = Double.MAX_VALUE;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    List<ItemCluster> nearby = cells.get(cell.offset(dx, dy, dz));
                    if (nearby == null) {
                        continue;
                    }

                    for (ItemCluster candidate : nearby) {
                        ItemStack representativeStack =
                            candidate.representative.getEntityItem();
                        if (representativeStack == null
                            || !itemStack.isItemEqual(representativeStack)
                            || !ItemStack.areItemStackTagsEqual(itemStack, representativeStack)) {
                            continue;
                        }

                        double distance =
                            candidate.representative.getDistanceSqToEntity(item);
                        if (distance <= radiusSquared && distance < bestDistance) {
                            best = candidate;
                            bestDistance = distance;
                        }
                    }
                }
            }
        }
        return best;
    }

    private static <T> void addCellValue(
        Map<CellKey, List<T>> cells,
        CellKey cell,
        T value
    ) {
        List<T> values = cells.get(cell);
        if (values == null) {
            values = new ArrayList<T>();
            cells.put(cell, values);
        }
        values.add(value);
    }

    private static final class CellKey {
        private final int x;
        private final int y;
        private final int z;

        private CellKey(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        private static CellKey from(double x, double y, double z, double cellSize) {
            return new CellKey(
                (int)Math.floor(x / cellSize),
                (int)Math.floor(y / cellSize),
                (int)Math.floor(z / cellSize)
            );
        }

        private CellKey offset(int dx, int dy, int dz) {
            return new CellKey(x + dx, y + dy, z + dz);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof CellKey)) {
                return false;
            }
            CellKey that = (CellKey)other;
            return x == that.x && y == that.y && z == that.z;
        }

        @Override
        public int hashCode() {
            int result = x;
            result = 31 * result + y;
            result = 31 * result + z;
            return result;
        }
    }

    public static final class OrbCluster {
        public EntityXPOrb representative;
        public int memberCount = 1;

        private OrbCluster(EntityXPOrb first) {
            representative = first;
        }

        private void add(EntityXPOrb orb, EntityPlayer player) {
            memberCount++;
            if (orb.getDistanceSqToEntity(player)
                < representative.getDistanceSqToEntity(player)) {
                representative = orb;
            }
        }
    }

    public static final class ItemCluster {
        public EntityItem representative;
        public int memberCount = 1;
        public int totalStackSize;

        private ItemCluster(EntityItem first) {
            representative = first;
            totalStackSize = first.getEntityItem().stackSize;
        }

        private void add(EntityItem item, EntityPlayer player) {
            memberCount++;
            totalStackSize = Math.min(4096, totalStackSize + item.getEntityItem().stackSize);
            if (item.getDistanceSqToEntity(player)
                < representative.getDistanceSqToEntity(player)) {
                representative = item;
            }
        }
    }
}
