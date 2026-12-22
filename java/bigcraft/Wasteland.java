package bigcraft;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// Серая пустошь с АЭС: одна на мир, строится по кусочкам, когда игрок подходит
@Mod.EventBusSubscriber(modid = "bigcraft")
public class Wasteland {
    static final int RADIUS = 128;   // радиус пустоши
    static final int HALF = 64;      // половина стороны АЭС
    static final int REACTOR = 45;   // радиус реактора (90 блоков в ширину)
    static final int SIDE = RADIUS * 2 / 16 + 1; // сколько чанков в стороне квадрата

    static final ResourceKey<Biome> BIOME =
        ResourceKey.create(Registries.BIOME, new ResourceLocation("bigcraft", "gray_wasteland"));

    public static class Data extends SavedData {
        boolean chosen;
        int x, z, y, done, heat;
        boolean exploded, mobs;

        static Data load(CompoundTag t) {
            Data d = new Data();
            d.chosen = t.getBoolean("chosen");
            d.x = t.getInt("x");
            d.z = t.getInt("z");
            d.y = t.getInt("y");
            d.done = t.getInt("done");
            d.heat = t.getInt("heat");
            d.exploded = t.getBoolean("exploded");
            d.mobs = t.getBoolean("mobs");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            t.putBoolean("chosen", chosen);
            t.putInt("x", x);
            t.putInt("z", z);
            t.putInt("y", y);
            t.putInt("done", done);
            t.putInt("heat", heat);
            t.putBoolean("exploded", exploded);
            t.putBoolean("mobs", mobs);
            return t;
        }
    }

    static Data data(ServerLevel level) {
        Data d = level.getDataStorage().computeIfAbsent(Data::load, Data::new, "bigcraft_wasteland");
        if (!d.chosen) {
            d.chosen = true;
            d.x = level.getSharedSpawnPos().getX() + 600;
            d.z = level.getSharedSpawnPos().getZ();
            d.setDirty();
        }
        return d;
    }

    private static Component where(Data d) {
        return Component.literal("Серая пустошь и АЭС: X = " + d.x + ", Z = " + d.z);
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) p.sendSystemMessage(where(data(p.server.overworld())));
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(net.minecraft.commands.Commands.literal("pustosh").executes(c -> {
            c.getSource().sendSystemMessage(where(data(c.getSource().getServer().overworld())));
            return 1;
        }));
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;
        Data d = data(level);
        if (d.done >= SIDE * SIDE) {
            run(level, d);
            return;
        }
        boolean near = level.players().stream()
            .anyMatch(p -> Math.abs(p.getX() - d.x) < 300 && Math.abs(p.getZ() - d.z) < 300);
        if (!near) return;
        if (d.done == 0) {
            level.getChunk(d.x >> 4, d.z >> 4);
            int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR, d.x, d.z) - 1;
            // если в центре дерево, спускаемся до земли
            while (y > level.getSeaLevel() && (level.getBlockState(new BlockPos(d.x, y, d.z)).is(BlockTags.LOGS)
                    || level.getBlockState(new BlockPos(d.x, y, d.z)).is(BlockTags.LEAVES)
                    || level.getBlockState(new BlockPos(d.x, y, d.z)).isAir())) y--;
            d.y = Math.max(level.getSeaLevel(), y);
        }
        for (int i = 0; i < 2 && d.done < SIDE * SIDE; i++) {
            int cx = ((d.x - RADIUS) >> 4) + d.done % SIDE;
            int cz = ((d.z - RADIUS) >> 4) + d.done / SIDE;
            build(level, level.getChunk(cx, cz), d);
            d.done++;
            d.setDirty();
        }
    }

    // Жизнь АЭС: мобы, нагрев и взрыв огромного реактора
    private static void run(ServerLevel level, Data d) {
        List<ServerPlayer> near = level.players().stream()
            .filter(p -> Math.abs(p.getX() - d.x) < 110 && Math.abs(p.getZ() - d.z) < 110).toList();
        if (near.isEmpty() || !level.hasChunk(d.x >> 4, d.z >> 4)) return;
        if (!d.mobs) {
            if (!level.isPositionEntityTicking(new BlockPos(d.x, d.y, d.z))) return;
            d.mobs = true;
            d.setDirty();
            for (int i = -1; i <= 1; i += 2) {
                for (int j = -1; j <= 1; j += 2) {
                    spawn(level, Npp.GUARD.get(), d.x + i * 55, d.y + 1, d.z + j * 8);
                    spawn(level, Npp.GUARD.get(), d.x + i * 8, d.y + 1, d.z + j * 55);
                }
            }
            for (int i = 0; i < 6; i++) spawn(level, Npp.SCIENTIST.get(), d.x - 18, d.y + 1, d.z - 9 + i * 3);
            spawn(level, Npp.MOTH.get(), d.x, d.y + 33, d.z);
        }
        if (d.exploded) return;
        if (level.getGameTime() % 2 == 0) {
            d.heat++;
            d.setDirty();
        }
        if (level.getGameTime() % 20 == 0) {
            for (ServerPlayer p : near) {
                if (Math.abs(p.getX() - d.x) <= HALF && Math.abs(p.getZ() - d.z) <= HALF) {
                    p.displayClientMessage(Component.literal("Реактор АЭС: " + d.heat / 100 + "%"), true);
                }
            }
        }
        if (d.heat >= 10000) explode(level, d);
    }

    private static void spawn(ServerLevel level, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type,
                              int x, int y, int z) {
        type.spawn(level, new BlockPos(x, y, z), net.minecraft.world.entity.MobSpawnType.EVENT);
    }

    private static void explode(ServerLevel level, Data d) {
        d.exploded = true;
        d.setDirty();
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                level.explode(null, d.x + i * 20 + 0.5, d.y + 10, d.z + j * 20 + 0.5, 25F, Level.ExplosionInteraction.TNT);
            }
        }
        // в радиусе 100 блоков заражение, которое уже не вылечить водой
        for (ServerPlayer p : level.players()) {
            double dx = p.getX() - d.x, dz = p.getZ() - d.z;
            if (dx * dx + dz * dz > 10000 || p.isCreative() || p.isSpectator()) continue;
            CompoundTag t = p.getPersistentData();
            t.putInt("radT", Math.max(t.getInt("radT"), Radiation.STEP));
        }
        for (int i = 0; i < 2000; i++) {
            int x = d.x + level.random.nextInt(201) - 100, z = d.z + level.random.nextInt(201) - 100;
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            BlockPos p = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
            if (level.getBlockState(p).isAir()) set(level, p, BigCraft.RADIATION_BLOCK.get().defaultBlockState());
        }
    }

    static void cool(Data d, int amount) {
        d.heat = Math.max(0, d.heat - amount);
        d.setDirty();
    }

    // Ближайшая точка у ядра, куда несут охлаждение
    static BlockPos core(Data d, BlockPos from) {
        BlockPos best = new BlockPos(d.x - 12, d.y + 1, d.z);
        for (BlockPos p : new BlockPos[] {new BlockPos(d.x, d.y + 1, d.z - 12), new BlockPos(d.x, d.y + 1, d.z + 12)}) {
            if (p.distSqr(from) < best.distSqr(from)) best = p;
        }
        return best;
    }

    // Ближайший из 4 сундуков с охлаждением в зале реактора
    static BlockPos chest(Data d, BlockPos from) {
        return new BlockPos(d.x + (from.getX() < d.x ? -22 : 22), d.y + 1, d.z + (from.getZ() < d.z ? -22 : 22));
    }

    private static void build(ServerLevel level, LevelChunk chunk, Data d) {
        setBiome(level, chunk, d);
        for (int x = chunk.getPos().getMinBlockX(); x <= chunk.getPos().getMaxBlockX(); x++) {
            for (int z = chunk.getPos().getMinBlockZ(); z <= chunk.getPos().getMaxBlockZ(); z++) {
                int dx = x - d.x, dz = z - d.z;
                if (dx * dx + dz * dz > RADIUS * RADIUS) continue;
                if (Math.abs(dx) <= HALF && Math.abs(dz) <= HALF) station(level, x, z, dx, dz, d.y);
                else ground(level, x, z);
            }
        }
    }

    private static void setBiome(ServerLevel level, LevelChunk chunk, Data d) {
        Holder<Biome> gray = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(BIOME);
        chunk.fillBiomesFromNoise((qx, qy, qz, sampler) -> {
            int dx = qx * 4 - d.x, dz = qz * 4 - d.z;
            return dx * dx + dz * dz <= RADIUS * RADIUS ? gray : chunk.getNoiseBiome(qx, qy, qz);
        }, level.getChunkSource().randomState().sampler());
        chunk.setUnsaved(true);
        level.getChunkSource().chunkMap.resendBiomesForChunks(List.of(chunk));
    }

    private static void set(ServerLevel level, BlockPos p, BlockState s) {
        level.setBlock(p, s, 18); // 2 = показать игроку, 16 = без обновления соседей
    }

    // Делает серыми землю, камень и деревья
    private static void ground(ServerLevel level, int x, int z) {
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = top; y > top - 40 && y > level.getMinBuildHeight(); y--) {
            p.set(x, y, z);
            BlockState s = level.getBlockState(p);
            if (s.isAir()) continue;
            if (!s.getFluidState().isEmpty()) return;
            if (s.is(BlockTags.LEAVES)) {
                set(level, p, Gray.LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
            } else if (s.is(BlockTags.LOGS)) {
                BlockState log = Gray.LOG.get().defaultBlockState();
                if (s.hasProperty(RotatedPillarBlock.AXIS)) {
                    log = log.setValue(RotatedPillarBlock.AXIS, s.getValue(RotatedPillarBlock.AXIS));
                }
                set(level, p, log);
            } else if (s.canBeReplaced() || s.is(BlockTags.FLOWERS) || s.is(BlockTags.SAPLINGS)) {
                set(level, p, Blocks.AIR.defaultBlockState());
            } else {
                boolean soil = s.is(BlockTags.DIRT) || s.is(BlockTags.SAND);
                if (!soil && !s.is(BlockTags.BASE_STONE_OVERWORLD)) continue;
                set(level, p, (soil ? Gray.SOIL.get() : Gray.STONE.get()).defaultBlockState());
                BlockPos above = p.above();
                if (level.random.nextInt(120) == 0 && level.getBlockState(above).isAir()) {
                    set(level, above, BigCraft.RADIATION_BLOCK.get().defaultBlockState());
                }
                return;
            }
        }
    }

    private static void station(ServerLevel level, int x, int z, int dx, int dz, int y0) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        // опора под полом
        for (int h = -1; h >= -30; h--) {
            p.set(x, y0 + h, z);
            BlockState s = level.getBlockState(p);
            if (!s.canBeReplaced()) break;
            set(level, p, Gray.STONE.get().defaultBlockState());
        }
        int top = Math.max(y0 + 45, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z));
        for (int y = y0; y <= top; y++) {
            p.set(x, y, z);
            BlockState s = block(dx, y - y0, dz);
            if (!s.isAir() || !level.getBlockState(p).isAir()) set(level, p, s);
            if (s.is(Blocks.CHEST) && Math.abs(dx) == 22 && Math.abs(dz) == 22
                    && level.getBlockEntity(p) instanceof ChestBlockEntity store) {
                store.setItem(11, new ItemStack(net.minecraft.world.item.Items.SNOWBALL, 16));
                store.setItem(15, new ItemStack(net.minecraft.world.item.Items.WATER_BUCKET));
            } else if (s.is(Blocks.CHEST) && level.getBlockEntity(p) instanceof ChestBlockEntity chest) {
                chest.setItem(11, new ItemStack(BigCraft.PLASTIC.get(), 5 + level.random.nextInt(5)));
                chest.setItem(15, new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 2 + level.random.nextInt(6)));
            }
        }
    }

    // Чертёж АЭС: какой блок стоит в точке (dx, h, dz) от центра пола
    private static BlockState block(int dx, int h, int dz) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState wall = Gray.STONE.get().defaultBlockState();
        BlockState iron = Blocks.IRON_BLOCK.defaultBlockState();
        int ax = Math.abs(dx), az = Math.abs(dz);
        double r = Math.sqrt(dx * dx + dz * dz);

        if (h == 0) return wall;
        // лестница по стене ядра наверх, в комнату королевы
        if (dx == 11 && dz == 0 && h <= 30) {
            return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST);
        }
        // комната королевы на самом верху
        if (h > 30 && ax <= 14 && az <= 14) {
            if (h == 38) return wall;
            if (h > 38) return air;
            if (ax == 14 || az == 14) return h == 33 || h == 34 ? Blocks.TINTED_GLASS.defaultBlockState() : iron;
            if (h == 31 && ax == 12 && az == 12) return Blocks.CHEST.defaultBlockState();
            return air;
        }
        // реактор
        if (r <= REACTOR) {
            if (h == 30) return iron;                                       // крыша реактора
            if (h > 30) return air;
            if (r > 43) return (ax <= 2 || az <= 2) && h <= 4 ? air : wall; // стена и 4 входа
            if (r <= 8) return Blocks.VERDANT_FROGLIGHT.defaultBlockState(); // светящееся ядро
            if (r <= 10.2) return iron;
            if (h == 1 && ax == 22 && az == 22) return Blocks.CHEST.defaultBlockState();
            if ((h == 8 || h == 18) && (ax <= 1 || az <= 1)) return iron;    // трубы
            return air;
        }
        // внешняя стена с 4 воротами
        if (ax == HALF || az == HALF) return h <= 8 && !((ax <= 3 || az <= 3) && h <= 5) ? wall : air;
        // заброшенные комнаты
        int noise = Math.floorMod(dx * 73428767 ^ dz * 912931, 1000);
        if (h == 7) return noise < 150 ? air : wall;                          // дырявая крыша
        if (h > 7) return air;
        if (dx % 16 == 0 || dz % 16 == 0) {
            boolean door = (Math.floorMod(dx, 16) >= 7 && Math.floorMod(dx, 16) <= 9)
                || (Math.floorMod(dz, 16) >= 7 && Math.floorMod(dz, 16) <= 9);
            return door && h <= 3 ? air : wall;
        }
        if (Math.floorMod(dx, 32) == 4 && Math.floorMod(dz, 32) == 4 && h == 1) {
            return Blocks.CHEST.defaultBlockState();
        }
        if (h == 1) {
            if (noise < 20) return iron;
            if (noise < 40) return Blocks.IRON_BARS.defaultBlockState();
            if (noise < 55) return Blocks.GRAVEL.defaultBlockState();
            if (noise < 62) return BigCraft.RADIATION_BLOCK.get().defaultBlockState();
        }
        if (noise > 985) return Blocks.IRON_BARS.defaultBlockState();          // стойки труб
        if (h == 6 && noise > 940) return Blocks.COBWEB.defaultBlockState();
        return air;
    }
}
