package com.bubbleaero;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The whole world as a pure function of position, so structures never break at chunk borders.
 * A chest is returned as a chest state; lootAt() says which loot it holds.
 */
public final class AeroStructures {
    private AeroStructures() {
    }

    public static final int MEADOW = 0, CITY = 1, LAGOON = 2, GROVE = 3, BLOOM = 4;
    public static final int SEA = 62;
    public static final int CLOUD_Y = 150;
    public static final int TOP = 180;
    private static final int REGION = 256;
    private static final int TOWER = 22;
    private static final int PLOT = 40;
    private static final int SKY = 56;

    static int hash(int x, int z, int salt) {
        int h = x * 374761393 + z * 668265263 + salt * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        return (h ^ (h >>> 16)) & 0x7fffffff;
    }

    public static int biome(int x, int z) {
        // wobbly borders
        int wx = x + (int) (18 * Math.sin(z / 41.0)), wz = z + (int) (18 * Math.sin(x / 53.0));
        int cx = Math.floorDiv(wx + REGION / 2, REGION), cz = Math.floorDiv(wz + REGION / 2, REGION);
        if (cx == 0 && cz == 0) return MEADOW;
        if (cx == 0 && cz == -1) return CITY;
        if (cx == 1 && cz == 0) return LAGOON;
        if (cx == -1 && cz == 0) return GROVE;
        if (cx == 0 && cz == 1) return BLOOM;
        return hash(cx, cz, 20) % 5;
    }

    private static double base(int biome, int x, int z) {
        return switch (biome) {
            case CITY -> 66;
            case LAGOON -> 58 + 7 * Math.sin(x / 19.0) * Math.sin(z / 23.0);
            case GROVE -> 70 + 6 * Math.sin(x / 23.0) * Math.cos(z / 31.0);
            case BLOOM -> 68 + 3 * Math.sin((x - z) / 27.0);
            default -> 66 + 4 * Math.sin(x / 37.0) * Math.cos(z / 29.0) + 2 * Math.sin((x + z) / 61.0);
        };
    }

    public static int ground(int x, int z) {
        double sum = 0;
        for (int dx = -12; dx <= 12; dx += 12) {
            for (int dz = -12; dz <= 12; dz += 12) sum += base(biome(x + dx, z + dz), x, z);
        }
        double h = sum / 9;
        double flat = Math.max(Math.abs(x), Math.abs(z));
        if (flat < 40) h = flat < 26 ? 66 : 66 + (h - 66) * (flat - 26) / 14;
        return (int) Math.round(h);
    }

    static BlockState air() {
        return Blocks.AIR.defaultBlockState();
    }

    private static BlockState b(String name) {
        return ModContent.state(name);
    }

    private static BlockState leaves(String name) {
        return b(name).setValue(LeavesBlock.PERSISTENT, true);
    }

    private static BlockState chair(Direction back) {
        return b("gloss_chair").setValue(StairBlock.FACING, back);
    }

    private static BlockState chest() {
        return Blocks.CHEST.defaultBlockState();
    }

    public static BlockState blockAt(int x, int y, int z, int ground) {
        if (y == 0) return Blocks.BEDROCK.defaultBlockState();
        BlockState s = liftAt(x, y, z);
        if (s == null) s = loungeAt(x, y, z);
        if (s == null) s = towerAt(x, y, z);
        if (s == null) s = houseAt(x, y, z);
        if (s != null) return s;
        if (y <= ground) return terrain(x, y, z, ground);
        if (y <= SEA) {
            if (biome(x, z) == LAGOON && y == ground + 1 && hash(x, z, 30) % 23 == 0) return b("glow_coral");
            return Blocks.WATER.defaultBlockState();
        }
        s = decorAt(x, y, z, ground);
        if (s == null) s = skyBubbleAt(x, y, z);
        if (s == null) s = cloudAt(x, y, z);
        return s == null ? air() : s;
    }

    private static BlockState terrain(int x, int y, int z, int ground) {
        if (y < ground - 3) return Blocks.STONE.defaultBlockState();
        if (y < ground) return Blocks.DIRT.defaultBlockState();
        if (ground <= SEA) return b("lagoon_sand");
        return switch (biome(x, z)) {
            case CITY -> {
                int lx = Math.floorMod(x, TOWER), lz = Math.floorMod(z, TOWER);
                if (lx == 0 || lz == 0) yield b("speed_track");
                yield b(lx == 1 || lz == 1 || lx == TOWER - 1 || lz == TOWER - 1 ? "sky_tile" : "glossy_tile");
            }
            case LAGOON -> b("lagoon_sand");
            case GROVE -> b("eco_moss");
            case BLOOM -> b("bloom_grass");
            default -> b("aero_grass");
        };
    }

    // ---------------- plants, trees and toys ----------------

    private static BlockState decorAt(int x, int y, int z, int ground) {
        int biome = biome(x, z);
        BlockState tree = treeAt(x, y, z);
        if (tree != null) return tree;
        if (y != ground + 1 || ground <= SEA || biome == CITY) return null;
        int h = hash(x, z, 31);
        if (h % 2311 == 7) return b("wish_fountain");
        if (h % 1201 == 3) return b("chime_block");
        if (h % 1499 == 5) return b("bounce_pad");
        if (h % 17 != 0) return null;
        return switch (biome) {
            case GROVE -> b((h >> 8) % 3 == 0 ? "lucky_clover" : "glow_fern");
            case BLOOM -> b((h >> 8) % 2 == 0 ? "pink_puff" : "sun_orchid");
            case LAGOON -> b("aqua_daisy");
            default -> b(new String[]{"bubble_tulip", "aqua_daisy", "lucky_clover", "pink_puff"}[(h >> 8) % 4]);
        };
    }

    private static BlockState treeAt(int x, int y, int z) {
        int gx = Math.floorDiv(x, 9), gz = Math.floorDiv(z, 9);
        int tx = gx * 9 + 4, tz = gz * 9 + 4;
        int biome = biome(tx, tz);
        if (biome == CITY || biome == LAGOON || Math.abs(tx) < 32 && Math.abs(tz) < 32) return null;
        int chance = biome == MEADOW ? 6 : 2;
        if (hash(gx, gz, 4) % chance != 0 || nearHouse(tx, tz) || nearLift(tx, tz)) return null;
        int g = ground(tx, tz);
        if (g <= SEA || y <= g || y > g + 14) return null;
        int dx = x - tx, dz = z - tz;
        if (biome == GROVE) {
            int h = 5 + hash(gx, gz, 5) % 7;
            if (dx == 0 && dz == 0) return y <= g + h ? b("eco_bamboo") : y == g + h + 1 ? b("leaf_lamp") : null;
            return y == g + h && Math.abs(dx) + Math.abs(dz) <= 2 ? leaves("aero_leaves") : null;
        }
        int trunk = 3 + hash(gx, gz, 5) % 3;
        if (dx == 0 && dz == 0 && y <= g + trunk) return b(biome == BLOOM ? "bloom_log" : "aero_log");
        int dy = y - (g + trunk + 1);
        if (dx * dx + dz * dz + dy * dy > 10) return null;
        if (biome == BLOOM) {
            if (dy == -1 && hash(x, z, 6) % 9 == 0) return b("sunset_lantern");
            return leaves(hash(gx, gz, 7) % 3 == 0 ? "sunfruit_leaves" : "bloom_leaves");
        }
        return leaves(hash(gx, gz, 7) % 6 == 0 ? "sunfruit_leaves" : "aero_leaves");
    }

    // ---------------- city towers, each floor furnished ----------------

    private static int floors(int gx, int gz) {
        return 3 + hash(gx, gz, 2) % 8;
    }

    private static boolean hasTower(int gx, int gz) {
        int cx = gx * TOWER + 11, cz = gz * TOWER + 11;
        if (Math.abs(cx) < 40 && Math.abs(cz) < 40) return false;
        for (int dx = -8; dx <= 8; dx += 8) {
            for (int dz = -8; dz <= 8; dz += 8) if (biome(cx + dx, cz + dz) != CITY) return false;
        }
        return true;
    }

    private static BlockState towerAt(int x, int y, int z) {
        if (y < 66 || y > 66 + 10 * 6 + 8) return null;
        int gx = Math.floorDiv(x, TOWER), gz = Math.floorDiv(z, TOWER);
        int dx = x - gx * TOWER - 11, dz = z - gz * TOWER - 11;
        int ax = Math.abs(dx), az = Math.abs(dz);
        if (ax > 7 || az > 7 || !hasTower(gx, gz)) return null;
        int floors = floors(gx, gz), up = y - 66, roof = floors * 6;
        boolean ladder = dx == 0 && dz == -6;
        if (up > roof) {
            // rooftop garden with a glass rail
            if (up == roof + 1) {
                if (ax == 7 || az == 7) return b("aqua_glass");
                if (ladder) return air();
                if (dx == 0 && dz == 0) return b("wish_fountain");
                if (ax == 5 && az == 5) return leaves("aero_leaves");
                if (dx == 5 && dz == 0) return b("bounce_pad");
                if (hash(x, z, 33) % 7 == 0 && ax <= 4 && az <= 4) return b("aqua_daisy");
                return air();
            }
            return dx == 0 && dz == 0 && up > roof + 4 && up <= roof + 8 ? b("chrome_block") : null;
        }
        if (ladder && up >= 1) {
            return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH);
        }
        int level = up % 6;
        if (up == 0 || level == 0) {
            if (ax == 7 || az == 7) return b("chrome_block");
            return b(up == 0 ? "glossy_tile" : up == roof ? "eco_moss" : "glossy_tile");
        }
        if (ax == 7 || az == 7) {
            if (dz == 7 && ax <= 1 && up <= 3) return air(); // front door
            if (ax == 7 && az == 7 || dx == 0 && dz == -7) return b("chrome_block");
            return b("tower_glass");
        }
        BlockState f = furniture(gx, gz, up / 6, level, dx, dz);
        return f == null ? air() : f;
    }

    private static BlockState furniture(int gx, int gz, int floor, int h, int dx, int dz) {
        int ax = Math.abs(dx), az = Math.abs(dz);
        if (h == 5) return ax == 4 && az == 4 ? b("orb_lamp") : null;
        if (floor == 0) {
            // lobby
            if (dz == -2 && ax <= 2) return h == 1 ? b("chrome_block") : h == 2 && dx == 0 ? b("aero_console") : null;
            if (ax == 6 && dz == 4 && h == 1) return b("vending_machine");
            if (ax == 6 && dz == 6) return h == 1 ? b("eco_moss") : h == 2 ? leaves("aero_leaves") : null;
            return null;
        }
        return switch (hash(gx * 31 + floor, gz, 8) % 7) {
            case 0 -> { // office
                if (ax == 4 && az <= 4 && az % 2 == 0) yield h == 1 ? b("gloss_table") : null;
                if (ax == 3 && az <= 4 && az % 2 == 0) yield h == 1 ? chair(dx > 0 ? Direction.WEST : Direction.EAST) : null;
                if (ax == 5 && az <= 4 && az % 2 == 0) yield h == 1 ? b("aero_console") : null;
                yield dx == 0 && dz == 5 && h == 1 ? chest() : null;
            }
            case 1 -> { // cafe
                if (dx == -6 && az <= 3) yield h == 1 ? b(dz == 0 ? "vending_machine" : "chrome_block") : null;
                if (dx == -4 && az <= 3 && az % 2 == 1) yield h == 1 ? b("chrome_slab") : null;
                if (dx == 3 && az == 3) yield h == 1 ? b("gloss_table") : null;
                if (dx == 4 && az == 3) yield h == 1 ? chair(Direction.EAST) : null;
                yield dx == 6 && dz == 6 && h == 1 ? chest() : null;
            }
            case 2 -> { // aquarium hall
                if (ax == 4 && az <= 3) yield h <= 3 ? b(h == 2 && az % 2 == 0 ? "aquarium_block" : "aqua_glass") : null;
                if (dx == 0 && az <= 1) yield h == 1 ? b("gloss_table") : null;
                yield ax == 6 && az == 6 && h <= 3 ? b("jelly_lamp") : null;
            }
            case 3 -> { // arcade
                if (ax == 6 && az <= 4 && az % 2 == 0) yield h == 1 ? b("prize_machine") : h == 2 ? b("neon_block") : null;
                if (dx == 0 && dz == 4) yield h == 1 ? b("bubble_maker") : null;
                yield ax <= 1 && az <= 1 && h == 1 ? b("bounce_pad") : null;
            }
            case 4 -> { // lounge, like the glowing aqua room
                if (ax <= 2 && az <= 2 && h == 1) yield dx == 0 && dz == 0 ? b("aurora_block") : null;
                if (dz == 5 && ax <= 3) yield h == 1 ? chair(Direction.SOUTH) : null;
                if (ax == 3 && az == 3) yield h == 4 ? b("jelly_lamp") : null;
                if (dx == 6 && az <= 2) yield h == 1 ? b("aero_console") : h == 2 && dz == 0 ? b("aquarium_block") : null;
                yield dx == -6 && dz == 6 && h == 1 ? chest() : null;
            }
            case 5 -> { // spa
                if (ax == 4 && az <= 2 && az != 1) yield h == 1 ? b("spa_pod") : null;
                if (ax == 6 && az == 6) yield h <= 2 ? b("pearl_block") : null;
                yield ax == 1 && az == 4 && h == 1 ? b("gloss_table") : null;
            }
            default -> { // greenhouse
                if (ax >= 2 && ax <= 5 && az % 3 == 0) {
                    yield h == 1 ? b("eco_moss") : h == 2 ? b(dx > 0 ? "sun_orchid" : "bubble_tulip") : null;
                }
                yield dx == 0 && dz == 5 && h == 1 ? b("chime_block") : null;
            }
        };
    }

    // ---------------- houses outside the city ----------------

    private static boolean hasHouse(int gx, int gz) {
        int cx = gx * PLOT + 20, cz = gz * PLOT + 20;
        if (Math.abs(cx) < 48 && Math.abs(cz) < 48) return false;
        for (int dx = -8; dx <= 8; dx += 8) {
            for (int dz = -8; dz <= 8; dz += 8) if (biome(cx + dx, cz + dz) == CITY) return false;
        }
        return hash(gx, gz, 11) % 3 == 0;
    }

    private static boolean nearHouse(int x, int z) {
        int gx = Math.floorDiv(x, PLOT), gz = Math.floorDiv(z, PLOT);
        return hasHouse(gx, gz) && Math.abs(x - gx * PLOT - 20) <= 10 && Math.abs(z - gz * PLOT - 20) <= 10;
    }

    private static int houseFloor(int gx, int gz) {
        return Math.max(ground(gx * PLOT + 20, gz * PLOT + 20), SEA + 1);
    }

    private static BlockState houseAt(int x, int y, int z) {
        if (y < 40 || y > 100) return null;
        int gx = Math.floorDiv(x, PLOT), gz = Math.floorDiv(z, PLOT);
        int dx = x - gx * PLOT - 20, dz = z - gz * PLOT - 20;
        if (Math.abs(dx) > 8 || Math.abs(dz) > 8 || !hasHouse(gx, gz)) return null;
        int floor = houseFloor(gx, gz), h = y - floor;
        if (h > 9) return null;
        int biome = biome(gx * PLOT + 20, gz * PLOT + 20);
        double r = Math.sqrt(dx * dx + dz * dz);
        String wall = switch (biome) {
            case LAGOON -> "aqua_glass";
            case GROVE -> "lime_glass";
            case BLOOM -> "sunset_glass";
            default -> "violet_glass";
        };
        String trim = switch (biome) {
            case LAGOON -> "aqua_tile";
            case GROVE -> "lime_tile";
            case BLOOM -> "pink_tile";
            default -> "sky_tile";
        };
        if (h <= 0) {
            if (r > 8) return null;
            if (h == 0) return b(r > 6.5 ? trim : "glossy_tile");
            return y > ground(x, z) && (Math.abs(dx) == 5 && Math.abs(dz) == 5) ? b("chrome_block") : null;
        }
        // domed glass house
        double d = Math.sqrt(dx * dx + h * h * 1.3 + dz * dz);
        if (d > 8) return null;
        if (dz > 0 && Math.abs(dx) <= 1 && h <= 3 && r >= 5) return air(); // door faces south
        if (d > 6.9) return b(h % 4 == 0 || dx == 0 && dz < 0 ? trim : wall);
        if (h == 6 && dx == 0 && dz == 0) return b("jelly_lamp");
        if (h == 1) {
            if (dz == -5 && dx == 0) return chest();
            if (dz == -5 && Math.abs(dx) == 2) return b("aero_console");
            if (dx == -4 && dz == 0) return b("gloss_table");
            if (dx == -4 && Math.abs(dz) == 2) return chair(dz > 0 ? Direction.SOUTH : Direction.NORTH);
            if (dx == 5 && dz == 0) return b(biome == LAGOON ? "spa_pod" : biome == GROVE ? "vending_machine"
                    : biome == BLOOM ? "chime_block" : "bubble_maker");
            if (dx == 4 && Math.abs(dz) == 3) return b("orb_lamp");
            if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) return b(trim);
        }
        return air();
    }

    /** The glowing aqua room, a short walk east of where you arrive. */
    private static BlockState loungeAt(int x, int y, int z) {
        if (x < 8 || x > 24 || z < -8 || z > 8 || y < 66 || y > 73) return null;
        if (y == 66) return b(x >= 13 && x <= 17 && Math.abs(z) <= 2 ? "aero_grass" : "glossy_tile");
        boolean wall = x == 8 || x == 24 || Math.abs(z) == 8;
        if (x == 8 && Math.abs(z) <= 1 && y <= 69) return air();
        if (y == 73) return b("aqua_glass");
        if (wall) return b(y == 72 ? "chrome_block" : "aqua_glass");
        if ((x == 12 || x == 19) && Math.abs(z) == 3) {
            if (y == 71) return b("jelly_lamp");
            if (y == 72) return b("chrome_block");
        }
        if (x == 22 && Math.abs(z) <= 4) {
            if (y == 67) return b(z == 0 ? "aero_console" : "gloss_table");
            if (y == 68 && Math.abs(z) == 3) return b("aquarium_block");
        }
        if (y == 67) {
            if (x == 21 && z == 0) return chair(Direction.WEST);
            if (x == 22 && Math.abs(z) == 6) return b("vending_machine");
            if (x == 10 && z == 6) return chest();
            if (x == 10 && z == -6) return b("bubble_maker");
            if (x == 17 && z == -6) return b("spa_pod");
        }
        return air();
    }

    // ---------------- sky ----------------

    private static int skyX(int gx) {
        return gx * SKY + SKY / 2;
    }

    private static int liftGround(int gx, int gz) {
        return Math.max(ground(skyX(gx), skyX(gz)), SEA + 1);
    }

    private static boolean nearLift(int x, int z) {
        return Math.abs(Math.floorMod(x, SKY) - SKY / 2) <= 3 && Math.abs(Math.floorMod(z, SKY) - SKY / 2) <= 3;
    }

    /** A pad on the ground and its twin on the cloud straight above it. */
    private static BlockState liftAt(int x, int y, int z) {
        int gx = Math.floorDiv(x, SKY), gz = Math.floorDiv(z, SKY);
        int dx = x - skyX(gx), dz = z - skyX(gz);
        if (Math.abs(dx) > 2 || Math.abs(dz) > 2) return null;
        if (y >= CLOUD_Y && y <= CLOUD_Y + 3) {
            if (dx == 0 && dz == 0 && y == CLOUD_Y) return b("sky_lift");
            return y == CLOUD_Y ? b("cloud_block") : air();
        }
        if (y < 40 || y > 90) return null;
        int g = liftGround(gx, gz);
        if (y == g) return b(dx == 0 && dz == 0 ? "sky_lift" : "sky_tile");
        return y > g && y <= g + 3 ? air() : null;
    }

    /** Twelve cloud shapes, each with its own colour and secret. */
    static int cloudType(int x, int z) {
        return Math.floorMod(Math.floorDiv(x, SKY) + 5 * Math.floorDiv(z, SKY), 12);
    }

    private static BlockState cloudAt(int x, int y, int z) {
        if (y < CLOUD_Y - 6 || y >= TOP) return null;
        int gx = Math.floorDiv(x, SKY), gz = Math.floorDiv(z, SKY);
        int dx = x - skyX(gx), dz = z - skyX(gz), dy = y - CLOUD_Y;
        int type = cloudType(x, z);
        int size = 13 + hash(gx, gz, 12) % 7;
        if (dx == 7 && dz == 0 && dy == 1) return chest();
        // a little ledge so the chest never floats
        if (Math.abs(dx - 7) <= 1 && Math.abs(dz) <= 1 && dy == 0) return b("cloud_block");
        double r = Math.sqrt(dx * dx + dz * dz);
        double lump = 2.2 * Math.sin((dx + gx * 7) / 3.1) * Math.cos((dz + gz * 5) / 2.7);
        boolean disc = dy <= 0 && r + lump <= size + dy * 2.5;
        return switch (type) {
            case 0 -> disc || puff(dx + 6, dy, dz + 5, 6) || puff(dx - 3, dy, dz - 7, 5) ? b("cloud_block") : null;
            case 1 -> dy <= 0 && dy >= -2 && r <= size && r >= size - 5 || dy == 0 && (Math.abs(dz) <= 1)
                    ? b("mint_cloud") : dy == 1 && dx == 0 && dz == -size + 2 ? b("wish_fountain") : null;
            case 2 -> { // heart
                double hx = dx / (size * 0.75), hz = -dz / (size * 0.75);
                double v = Math.pow(hx * hx + hz * hz - 1, 3) - hx * hx * hz * hz * hz;
                yield dy <= 0 && dy >= -3 && v <= 0 ? b("pink_cloud") : dy == 1 && dx == -6 && dz == -4 ? b("spa_pod") : null;
            }
            case 3 -> { // star
                double a = Math.atan2(dz, dx);
                yield dy <= 0 && dy >= -2 && r <= size * (0.45 + 0.55 * Math.pow(Math.abs(Math.cos(a * 2.5)), 4)) + 3
                        ? b("gold_cloud") : null;
            }
            case 4 -> { // stairway spiral
                int step = (int) ((Math.atan2(dz, dx) + Math.PI) * 2.5);
                yield disc ? b("lavender_cloud") : r >= 9 && r <= 13 && dy == step ? b("lavender_cloud")
                        : dy == 17 && r <= 4 ? b("gold_cloud") : dy == 18 && dx == 0 && dz == 0 ? b("chime_block") : null;
            }
            case 5 -> { // rainbow arch
                double arch = Math.sqrt(dx * dx + dy * dy);
                yield disc ? b("cloud_block") : Math.abs(dz) <= 1 && dy > 0 && arch >= 14 && arch <= 16 ? b("rainbow_block") : null;
            }
            case 6 -> { // castle
                if (disc) yield b("cloud_block");
                int ax = Math.abs(dx), az = Math.abs(dz);
                if (ax >= 8 && ax <= 10 && az >= 8 && az <= 10) yield dy <= 9 ? b("pearl_block") : dy == 10 ? b("pink_tile") : null;
                yield (ax == 9 && az < 8 || az == 9 && ax < 8) && dy <= 4 && !(az <= 2 && dy <= 3) ? b("violet_glass") : null;
            }
            case 7 -> { // crescent
                double other = Math.sqrt((dx + 9) * (dx + 9) + dz * dz);
                yield dy <= 0 && dy >= -3 && r <= size && (other > size - 4 || r <= 4) ? b("lavender_cloud")
                        : dy == 1 && dz == size - 4 && dx == 0 ? b("orb_lamp") : null;
            }
            case 8 -> { // hollow cloud hiding a secret room
                double d = Math.sqrt(dx * dx + dz * dz + (dy - 3) * (dy - 3) * 2.0);
                if (dy == 0 && r <= 11) yield b("pink_cloud");
                if (dy > 0 && dx <= -5 && Math.abs(dz) <= 1 && dy <= 3) yield null;
                if (dy >= 0 && d <= 13 && d > 10.5) yield b("cloud_block");
                yield dy == 1 && dx == 0 && dz == -7 ? b("prize_machine") : dy == 1 && dx == 0 && dz == 7 ? b("vending_machine") : null;
            }
            case 9 -> disc ? b("mint_cloud") : dy == 1 && r > 4 && r < size - 2 && hash(x, z, 40) % 9 == 0 ? b("bounce_pad") : null;
            case 10 -> { // pyramid
                int m = Math.max(Math.abs(dx), Math.abs(dz));
                yield dy <= 0 && dy >= -2 && m <= 14 ? b("gold_cloud")
                        : dy > 0 && dy <= 5 && m == 14 - dy && !(Math.abs(dz) <= 1 && dx > 0 && dy <= 3) ? b("gold_cloud") : null;
            }
            default -> disc ? b("rainbow_block") : dy == 1 && r >= 10 && r <= 10.8 && hash(x, z, 41) % 3 == 0 ? b("jelly_lamp") : null;
        };
    }

    private static boolean puff(int dx, int dy, int dz, int r) {
        return dy >= -1 && dx * dx + dz * dz + dy * dy * 2 <= r * r;
    }

    /** Giant hollow glass bubbles. */
    private static BlockState skyBubbleAt(int x, int y, int z) {
        if (y < 100 || y > 140) return null;
        int gx = Math.floorDiv(x, 80), gz = Math.floorDiv(z, 80);
        if (hash(gx, gz, 6) % 3 != 0) return null;
        int r = 6 + hash(gx, gz, 7) % 7;
        double dx = x - (gx * 80 + 40), dz = z - (gz * 80 + 40), dy = y - (118 + hash(gx, gz, 8) % 8);
        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return d <= r && d > r - 1.1 ? b(hash(gx, gz, 9) % 4 == 0 ? "pink_glass" : "aqua_glass") : null;
    }

    // ---------------- loot and goals ----------------

    public static String lootAt(int x, int y, int z) {
        if (y > CLOUD_Y - 6) return "cloud" + cloudType(x, z);
        return biome(x, z) == CITY ? "tower" : "house";
    }

    public static boolean isIndoors(int x, int y, int z) {
        if (x > 8 && x < 24 && Math.abs(z) < 8 && y > 66 && y < 73) return true;
        int gx = Math.floorDiv(x, TOWER), gz = Math.floorDiv(z, TOWER);
        if (Math.abs(x - gx * TOWER - 11) < 7 && Math.abs(z - gz * TOWER - 11) < 7 && hasTower(gx, gz)) {
            return y > 66 && y < 66 + floors(gx, gz) * 6;
        }
        int hx = Math.floorDiv(x, PLOT), hz = Math.floorDiv(z, PLOT);
        int dx = x - hx * PLOT - 20, dz = z - hz * PLOT - 20;
        if (dx * dx + dz * dz > 36 || !hasHouse(hx, hz)) return false;
        int h = y - houseFloor(hx, hz);
        return h > 0 && h < 6;
    }

    public static boolean isRooftop(int x, int y, int z) {
        int gx = Math.floorDiv(x, TOWER), gz = Math.floorDiv(z, TOWER);
        return Math.abs(x - gx * TOWER - 11) <= 7 && Math.abs(z - gz * TOWER - 11) <= 7 && hasTower(gx, gz)
                && y > 66 + floors(gx, gz) * 6 && y < 66 + floors(gx, gz) * 6 + 4;
    }
}
