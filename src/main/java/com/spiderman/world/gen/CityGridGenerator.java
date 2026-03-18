package com.spiderman.world.gen;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;

/**
 * Generates a proper NYC-style city grid with:
 * - Avenues running north-south (every 60 blocks)
 * - Streets running east-west (every 40 blocks)
 * - Buildings placed in city blocks between streets
 * - Intersections with crosswalks
 */
public class CityGridGenerator {
    // Grid spacing - smaller for denser city
    public static final int AVENUE_SPACING = 50; // N-S avenues every 50 blocks
    public static final int STREET_SPACING = 50; // E-W streets every 50 blocks
    public static final int ROAD_WIDTH = 7; // Road width (including lanes)
    public static final int SIDEWALK_WIDTH = 3; // Sidewalk on each side
    public static final int TOTAL_STREET_WIDTH = ROAD_WIDTH + SIDEWALK_WIDTH * 2; // 13 blocks total

    // Ground level
    public static final int GROUND_Y = 64;

    // Block palette
    public static final BlockState ROAD = Blocks.BLACK_CONCRETE.getDefaultState();
    public static final BlockState YELLOW_LINE = Blocks.YELLOW_CONCRETE.getDefaultState();
    public static final BlockState WHITE_LINE = Blocks.WHITE_CONCRETE.getDefaultState();
    public static final BlockState CROSSWALK = Blocks.WHITE_CONCRETE.getDefaultState();
    public static final BlockState SIDEWALK = Blocks.SMOOTH_STONE.getDefaultState();
    public static final BlockState CURB = Blocks.STONE_BRICKS.getDefaultState();
    public static final BlockState MANHOLE = Blocks.IRON_BLOCK.getDefaultState();

    /**
     * Check if a position is on a street (avenue or street)
     */
    public static boolean isOnStreet(int x, int z) {
        // Check if on an avenue (north-south road)
        int avenueOffset = Math.floorMod(x, AVENUE_SPACING);
        if (avenueOffset < TOTAL_STREET_WIDTH) {
            return true;
        }

        // Check if on a street (east-west road)
        int streetOffset = Math.floorMod(z, STREET_SPACING);
        if (streetOffset < TOTAL_STREET_WIDTH) {
            return true;
        }

        return false;
    }

    /**
     * Check if a position is at an intersection
     */
    public static boolean isIntersection(int x, int z) {
        int avenueOffset = Math.floorMod(x, AVENUE_SPACING);
        int streetOffset = Math.floorMod(z, STREET_SPACING);
        return avenueOffset < TOTAL_STREET_WIDTH && streetOffset < TOTAL_STREET_WIDTH;
    }

    /**
     * Generate the appropriate block for a street position
     */
    public static void generateStreetBlock(StructureWorldAccess world, int x, int z, Random random) {
        int avenueOffset = Math.floorMod(x, AVENUE_SPACING);
        int streetOffset = Math.floorMod(z, STREET_SPACING);

        boolean onAvenue = avenueOffset < TOTAL_STREET_WIDTH;
        boolean onStreet = streetOffset < TOTAL_STREET_WIDTH;
        boolean atIntersection = onAvenue && onStreet;

        // Determine if this is road or sidewalk
        boolean isSidewalk = false;
        if (onAvenue) {
            isSidewalk = avenueOffset < SIDEWALK_WIDTH || avenueOffset >= TOTAL_STREET_WIDTH - SIDEWALK_WIDTH;
        }
        if (onStreet) {
            boolean streetSidewalk = streetOffset < SIDEWALK_WIDTH || streetOffset >= TOTAL_STREET_WIDTH - SIDEWALK_WIDTH;
            if (!onAvenue) isSidewalk = streetSidewalk;
            else if (streetSidewalk && isSidewalk) isSidewalk = true; // Corner
        }

        // Sidewalks at GROUND_Y, roads at GROUND_Y - 1 (roads are lower like real curbs)
        int roadY = isSidewalk ? GROUND_Y : GROUND_Y - 1;
        BlockPos pos = new BlockPos(x, roadY, z);

        // Build foundation below to fill any gaps from terrain
        for (int y = roadY - 1; y >= roadY - 5; y--) {
            BlockPos foundationPos = new BlockPos(x, y, z);
            world.setBlockState(foundationPos, Blocks.STONE.getDefaultState(), 2);
        }

        // Clear space above street
        for (int y = 1; y <= 6; y++) {
            world.setBlockState(new BlockPos(x, GROUND_Y + y, z), Blocks.AIR.getDefaultState(), 2);
        }
        // Also clear at road level if it's sidewalk (to remove any terrain blocks)
        if (isSidewalk) {
            world.setBlockState(new BlockPos(x, GROUND_Y - 1, z), Blocks.STONE.getDefaultState(), 2);
        }

        if (atIntersection) {
            // Intersection logic - pass x,z so it can set correct Y levels
            generateIntersectionBlock(world, x, z, avenueOffset, streetOffset);
        } else if (onAvenue) {
            // Avenue (north-south)
            generateAvenueBlock(world, pos, avenueOffset, z);
        } else if (onStreet) {
            // Street (east-west)
            generateStreetBlockEW(world, pos, streetOffset, x);
        }
    }

    private static void generateAvenueBlock(StructureWorldAccess world, BlockPos pos, int offset, int z) {
        // offset 0-2: west sidewalk
        // offset 3-9: road (with center line at 6)
        // offset 10-12: east sidewalk

        if (offset < SIDEWALK_WIDTH) {
            // West sidewalk
            world.setBlockState(pos, SIDEWALK, 2);
            if (offset == SIDEWALK_WIDTH - 1) {
                world.setBlockState(pos, CURB, 2); // Curb edge
            }
        } else if (offset >= TOTAL_STREET_WIDTH - SIDEWALK_WIDTH) {
            // East sidewalk
            world.setBlockState(pos, SIDEWALK, 2);
            if (offset == TOTAL_STREET_WIDTH - SIDEWALK_WIDTH) {
                world.setBlockState(pos, CURB, 2); // Curb edge
            }
        } else {
            // Road
            int roadOffset = offset - SIDEWALK_WIDTH;
            int roadCenter = ROAD_WIDTH / 2;

            if (roadOffset == roadCenter) {
                // Yellow center line (dashed)
                if (Math.floorMod(z, 8) < 4) {
                    world.setBlockState(pos, YELLOW_LINE, 2);
                } else {
                    world.setBlockState(pos, ROAD, 2);
                }
            } else if (roadOffset == 1 || roadOffset == ROAD_WIDTH - 2) {
                // Lane dividers (white dashed)
                if (Math.floorMod(z, 12) < 3) {
                    world.setBlockState(pos, WHITE_LINE, 2);
                } else {
                    world.setBlockState(pos, ROAD, 2);
                }
            } else {
                world.setBlockState(pos, ROAD, 2);
            }
        }
    }

    private static void generateStreetBlockEW(StructureWorldAccess world, BlockPos pos, int offset, int x) {
        // Similar to avenue but east-west oriented

        if (offset < SIDEWALK_WIDTH) {
            // North sidewalk
            world.setBlockState(pos, SIDEWALK, 2);
            if (offset == SIDEWALK_WIDTH - 1) {
                world.setBlockState(pos, CURB, 2);
            }
        } else if (offset >= TOTAL_STREET_WIDTH - SIDEWALK_WIDTH) {
            // South sidewalk
            world.setBlockState(pos, SIDEWALK, 2);
            if (offset == TOTAL_STREET_WIDTH - SIDEWALK_WIDTH) {
                world.setBlockState(pos, CURB, 2);
            }
        } else {
            // Road
            int roadOffset = offset - SIDEWALK_WIDTH;
            int roadCenter = ROAD_WIDTH / 2;

            if (roadOffset == roadCenter) {
                // Yellow center line (dashed)
                if (Math.floorMod(x, 8) < 4) {
                    world.setBlockState(pos, YELLOW_LINE, 2);
                } else {
                    world.setBlockState(pos, ROAD, 2);
                }
            } else {
                world.setBlockState(pos, ROAD, 2);
            }
        }
    }

    private static void generateIntersectionBlock(StructureWorldAccess world, int x, int z, int avenueOffset, int streetOffset) {
        boolean inAvenueSidewalk = avenueOffset < SIDEWALK_WIDTH || avenueOffset >= TOTAL_STREET_WIDTH - SIDEWALK_WIDTH;
        boolean inStreetSidewalk = streetOffset < SIDEWALK_WIDTH || streetOffset >= TOTAL_STREET_WIDTH - SIDEWALK_WIDTH;

        if (inAvenueSidewalk && inStreetSidewalk) {
            // Corner - sidewalk at GROUND_Y (raised)
            BlockPos sidewalkPos = new BlockPos(x, GROUND_Y, z);
            world.setBlockState(sidewalkPos, SIDEWALK, 2);
            // Foundation below sidewalk
            world.setBlockState(new BlockPos(x, GROUND_Y - 1, z), Blocks.STONE.getDefaultState(), 2);
        } else if (inAvenueSidewalk || inStreetSidewalk) {
            // Crosswalk area - at road level (GROUND_Y - 1)
            BlockPos roadPos = new BlockPos(x, GROUND_Y - 1, z);
            boolean isCrosswalk = false;

            // Crosswalk stripes - zebra pattern (alternating)
            if (inAvenueSidewalk) {
                // E-W crosswalk crossing the avenue
                int roadOffset = streetOffset - SIDEWALK_WIDTH;
                // Create zebra stripes perpendicular to walking direction
                if (Math.floorMod(roadOffset, 2) == 0) {
                    isCrosswalk = true;
                }
            } else {
                // N-S crosswalk crossing the street
                int roadOffset = avenueOffset - SIDEWALK_WIDTH;
                // Create zebra stripes perpendicular to walking direction
                if (Math.floorMod(roadOffset, 2) == 0) {
                    isCrosswalk = true;
                }
            }

            if (isCrosswalk) {
                world.setBlockState(roadPos, CROSSWALK, 2);
            } else {
                world.setBlockState(roadPos, ROAD, 2);
            }
        } else {
            // Middle of intersection - plain road at GROUND_Y - 1
            BlockPos roadPos = new BlockPos(x, GROUND_Y - 1, z);
            world.setBlockState(roadPos, ROAD, 2);
        }
    }

    /**
     * Generate street furniture (lamp posts, traffic lights, etc.)
     */
    public static void generateStreetFurniture(StructureWorldAccess world, int chunkX, int chunkZ, Random random) {
        int startX = chunkX * 16;
        int startZ = chunkZ * 16;

        for (int x = startX; x < startX + 16; x++) {
            for (int z = startZ; z < startZ + 16; z++) {
                int avenueOffset = Math.floorMod(x, AVENUE_SPACING);
                int streetOffset = Math.floorMod(z, STREET_SPACING);

                // Lamp posts on sidewalk corners every ~20 blocks
                if (avenueOffset == 1 && Math.floorMod(z, 20) == 0 && !isIntersection(x, z)) {
                    generateLampPost(world, new BlockPos(x, GROUND_Y, z));
                }
                if (streetOffset == 1 && Math.floorMod(x, 20) == 0 && !isIntersection(x, z)) {
                    generateLampPost(world, new BlockPos(x, GROUND_Y, z));
                }

                // Traffic lights at intersection corners
                if (isIntersection(x, z)) {
                    if (avenueOffset == 1 && streetOffset == 1) {
                        generateTrafficLight(world, new BlockPos(x, GROUND_Y, z));
                    }
                }

                // Manholes occasionally on road
                if (!isIntersection(x, z) && avenueOffset == SIDEWALK_WIDTH + 2 && Math.floorMod(z, 30) == 0) {
                    world.setBlockState(new BlockPos(x, GROUND_Y, z), MANHOLE, 2);
                }
            }
        }
    }

    private static void generateLampPost(StructureWorldAccess world, BlockPos base) {
        BlockState pole = Blocks.IRON_BARS.getDefaultState();
        BlockState lamp = Blocks.LANTERN.getDefaultState();

        for (int y = 1; y <= 5; y++) {
            world.setBlockState(base.up(y), pole, 2);
        }
        world.setBlockState(base.up(6), lamp, 2);
    }

    private static void generateTrafficLight(StructureWorldAccess world, BlockPos base) {
        BlockState pole = Blocks.GRAY_CONCRETE.getDefaultState();

        // Vertical pole
        for (int y = 1; y <= 6; y++) {
            world.setBlockState(base.up(y), pole, 2);
        }

        // Horizontal arm
        BlockPos arm = base.up(6);
        for (int i = 1; i <= 3; i++) {
            world.setBlockState(arm.south(i), pole, 2);
        }

        // Traffic light
        BlockPos lightBase = arm.south(3);
        world.setBlockState(lightBase, Blocks.BLACK_CONCRETE.getDefaultState(), 2);
        world.setBlockState(lightBase.down(), Blocks.RED_CONCRETE.getDefaultState(), 2);
        world.setBlockState(lightBase.down(2), Blocks.YELLOW_CONCRETE.getDefaultState(), 2);
        world.setBlockState(lightBase.down(3), Blocks.LIME_CONCRETE.getDefaultState(), 2);
    }
}
