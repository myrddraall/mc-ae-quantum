package io.github.myrddraall.ae_quantum.common.data.teleporter;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TeleporterArea extends AABB {
    public final ServerLevel level;

    public TeleporterArea(ServerLevel level, BlockPos pos) {
        super(pos);
        this.level = level;
    }

    public TeleporterArea(ServerLevel level, double minX, double minY, double minZ, double maxX, double maxY,
            double maxZ) {
        super(minX, minY, minZ, maxX, maxY, maxZ);
        this.level = level;
    }

    public TeleporterArea(ServerLevel level, BlockPos pos1, BlockPos pos2) {
        super(pos1, pos2);
        this.level = level;
    }

    public TeleporterArea(ServerLevel level, Vec3 start, Vec3 end) {
        super(start, end);
        this.level = level;
    }
    
    public TeleporterArea(ServerLevel level, AABB rect) {
        this(level, rect.minX, rect.minY, rect.minZ, rect.maxX, rect.maxY, rect.maxZ);
    }
}
