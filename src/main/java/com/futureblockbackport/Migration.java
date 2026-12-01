package com.futureblockbackport;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;

public final class Migration {

    static final int LEGACY_META = 1;

    private static final int VOLUME = 16 * 16 * 256;
    private static final int SLICE = 64;
    private static final long TICK_BUDGET = 2000000L;

    private final ConcurrentMap<Integer, World> worlds = new ConcurrentHashMap<Integer, World>();
    private final ConcurrentMap<Integer, ConcurrentLinkedQueue<Cursor>> queues = new ConcurrentHashMap<Integer, ConcurrentLinkedQueue<Cursor>>();
    private final Set<Long> queued = Collections.newSetFromMap(new ConcurrentHashMap<Long, Boolean>());

    private int converted;

    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (event.world == null || event.world.isRemote) {
            return;
        }
        if (ModBlocks.venusSurface == null || ModBlocks.venusSand == null) {
            return;
        }
        Chunk chunk = event.getChunk();
        if (chunk == null) {
            return;
        }
        Integer dim = Integer.valueOf(event.world.provider.dimensionId);
        worlds.put(dim, event.world);
        if (!queued.add(Long.valueOf(pack(dim.intValue(), chunk.xPosition, chunk.zPosition)))) {
            return;
        }
        ConcurrentLinkedQueue<Cursor> queue = queues.get(dim);
        if (queue == null) {
            ConcurrentLinkedQueue<Cursor> created = new ConcurrentLinkedQueue<Cursor>();
            queue = queues.putIfAbsent(dim, created);
            if (queue == null) {
                queue = created;
            }
        }
        queue.add(new Cursor(chunk.xPosition, chunk.zPosition));
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event.world == null || event.world.isRemote) {
            return;
        }
        Integer dim = Integer.valueOf(event.world.provider.dimensionId);
        worlds.remove(dim);
        ConcurrentLinkedQueue<Cursor> queue = queues.remove(dim);
        if (queue == null) {
            return;
        }
        for (Cursor cursor : queue) {
            queued.remove(Long.valueOf(pack(dim.intValue(), cursor.x, cursor.z)));
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || queues.isEmpty()) {
            return;
        }
        long deadline = System.nanoTime() + TICK_BUDGET;
        Iterator<Map.Entry<Integer, ConcurrentLinkedQueue<Cursor>>> it = queues.entrySet()
            .iterator();
        while (it.hasNext() && System.nanoTime() < deadline) {
            Map.Entry<Integer, ConcurrentLinkedQueue<Cursor>> entry = it.next();
            Integer dim = entry.getKey();
            World world = worlds.get(dim);
            ConcurrentLinkedQueue<Cursor> queue = entry.getValue();
            if (world == null) {
                for (Cursor cursor : queue) {
                    queued.remove(Long.valueOf(pack(dim.intValue(), cursor.x, cursor.z)));
                }
                it.remove();
                continue;
            }
            scan(world, dim.intValue(), queue, deadline);
            if (queue.isEmpty()) {
                it.remove();
            }
        }
        if (queues.isEmpty() && converted > 0) {
            FutureBlockBackport.LOG.info("Replaced {} legacy Venus sand blocks with the new block.", converted);
            converted = 0;
        }
    }

    private void scan(World world, int dim, ConcurrentLinkedQueue<Cursor> queue, long deadline) {
        while (!queue.isEmpty()) {
            Cursor cursor = queue.peek();
            if (!world.getChunkProvider()
                .chunkExists(cursor.x, cursor.z)) {
                drop(dim, queue, cursor);
                continue;
            }
            Chunk chunk = world.getChunkFromChunkCoords(cursor.x, cursor.z);
            int baseX = cursor.x << 4;
            int baseZ = cursor.z << 4;
            while (cursor.index < VOLUME) {
                int index = cursor.index;
                if ((index & (SLICE - 1)) == 0 && System.nanoTime() >= deadline) {
                    return;
                }
                cursor.index = index + 1;
                int x = index & 15;
                int z = (index >> 4) & 15;
                int y = index >> 8;
                if (chunk.getBlock(x, y, z) != ModBlocks.venusSurface) {
                    continue;
                }
                if (chunk.getBlockMetadata(x, y, z) != LEGACY_META) {
                    continue;
                }
                world.setBlock(baseX + x, y, baseZ + z, ModBlocks.venusSand, 0, 2);
                converted++;
            }
            drop(dim, queue, cursor);
        }
    }

    private void drop(int dim, ConcurrentLinkedQueue<Cursor> queue, Cursor cursor) {
        queue.poll();
        queued.remove(Long.valueOf(pack(dim, cursor.x, cursor.z)));
    }

    private static long pack(int dim, int x, int z) {
        return ((long) (dim & 0xFFFF) << 48) | ((long) (x & 0xFFFFFF) << 24) | (z & 0xFFFFFFL);
    }

    private static final class Cursor {

        final int x;
        final int z;
        int index;

        Cursor(int x, int z) {
            this.x = x;
            this.z = z;
        }
    }
}
