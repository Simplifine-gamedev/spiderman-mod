package com.spiderman.world.gen;

import com.spiderman.SpidermanMod;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FeatureConfig;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class NYCChunkGenerator {
    // Block palettes for different building styles
    public static final BlockState GLASS = Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState();
    public static final BlockState DARK_GLASS = Blocks.GRAY_STAINED_GLASS.getDefaultState();
    public static final BlockState CONCRETE = Blocks.GRAY_CONCRETE.getDefaultState();
    public static final BlockState DARK_CONCRETE = Blocks.BLACK_CONCRETE.getDefaultState();
    public static final BlockState LIGHT_CONCRETE = Blocks.WHITE_CONCRETE.getDefaultState();
    public static final BlockState BRICK = Blocks.BRICKS.getDefaultState();
    public static final BlockState STONE_BRICK = Blocks.STONE_BRICKS.getDefaultState();
    public static final BlockState IRON = Blocks.IRON_BLOCK.getDefaultState();
    public static final BlockState GOLD = Blocks.GOLD_BLOCK.getDefaultState();
    public static final BlockState COPPER = Blocks.COPPER_BLOCK.getDefaultState();
    public static final BlockState LIGHT = Blocks.SEA_LANTERN.getDefaultState();
    public static final BlockState GLOWSTONE = Blocks.GLOWSTONE.getDefaultState();
    public static final BlockState ROAD = Blocks.BLACK_CONCRETE.getDefaultState();
    public static final BlockState SIDEWALK = Blocks.SMOOTH_STONE.getDefaultState();
    public static final BlockState YELLOW_LINE = Blocks.YELLOW_CONCRETE.getDefaultState();

    public static void generateSkyscraper(StructureWorldAccess world, BlockPos pos, Random random, int height, int width, int depth) {
        // Random building style
        int style = random.nextInt(5);
        BlockState primaryBlock = switch (style) {
            case 0 -> GLASS;
            case 1 -> CONCRETE;
            case 2 -> DARK_GLASS;
            case 3 -> STONE_BRICK;
            default -> LIGHT_CONCRETE;
        };
        BlockState frameBlock = style == 0 || style == 2 ? IRON : DARK_CONCRETE;

        // Build the main structure
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < depth; z++) {
                    BlockPos blockPos = pos.add(x, y, z);

                    // Frame on edges
                    boolean isEdge = x == 0 || x == width - 1 || z == 0 || z == depth - 1;
                    boolean isCorner = (x == 0 || x == width - 1) && (z == 0 || z == depth - 1);

                    // Windows every 4 blocks vertically
                    boolean isWindowLevel = y % 4 == 2 || y % 4 == 3;

                    if (isCorner) {
                        world.setBlockState(blockPos, frameBlock, 2);
                    } else if (isEdge) {
                        if (isWindowLevel && y > 1 && y < height - 1) {
                            world.setBlockState(blockPos, primaryBlock, 2);
                        } else {
                            world.setBlockState(blockPos, frameBlock, 2);
                        }
                    } else if (y == 0 || y == height - 1) {
                        // Floor/ceiling
                        world.setBlockState(blockPos, CONCRETE, 2);
                    } else if (y % 4 == 0) {
                        // Internal floors
                        world.setBlockState(blockPos, CONCRETE, 2);
                    }
                    // else leave interior hollow
                }
            }
        }

        // Add lights on top
        world.setBlockState(pos.add(width / 2, height, depth / 2), LIGHT, 2);

        // Add antenna/spire to tall buildings
        if (height > 40) {
            int spireHeight = height / 5;
            for (int y = 0; y < spireHeight; y++) {
                world.setBlockState(pos.add(width / 2, height + y, depth / 2), IRON, 2);
            }
            world.setBlockState(pos.add(width / 2, height + spireHeight, depth / 2), Blocks.LIGHTNING_ROD.getDefaultState(), 2);
        }
    }

    public static void generateEmpireStateBuilding(StructureWorldAccess world, BlockPos pos) {
        // Base (wide bottom)
        for (int y = 0; y < 30; y++) {
            int shrink = y / 10;
            int size = 20 - shrink * 2;
            int offset = shrink;
            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    BlockPos blockPos = pos.add(x + offset, y, z + offset);
                    boolean isEdge = x == 0 || x == size - 1 || z == 0 || z == size - 1;
                    boolean isWindowLevel = y % 4 == 2 || y % 4 == 3;

                    if (isEdge) {
                        world.setBlockState(blockPos, isWindowLevel ? GLASS : STONE_BRICK, 2);
                    } else if (y % 4 == 0) {
                        world.setBlockState(blockPos, STONE_BRICK, 2);
                    }
                }
            }
        }

        // Middle section (narrower)
        for (int y = 30; y < 80; y++) {
            int size = 14;
            int offset = 3;
            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    BlockPos blockPos = pos.add(x + offset, y, z + offset);
                    boolean isEdge = x == 0 || x == size - 1 || z == 0 || z == size - 1;
                    boolean isWindowLevel = y % 4 == 2 || y % 4 == 3;

                    if (isEdge) {
                        world.setBlockState(blockPos, isWindowLevel ? GLASS : STONE_BRICK, 2);
                    } else if (y % 4 == 0) {
                        world.setBlockState(blockPos, STONE_BRICK, 2);
                    }
                }
            }
        }

        // Tower section
        for (int y = 80; y < 100; y++) {
            int size = 8;
            int offset = 6;
            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    BlockPos blockPos = pos.add(x + offset, y, z + offset);
                    boolean isEdge = x == 0 || x == size - 1 || z == 0 || z == size - 1;

                    if (isEdge) {
                        world.setBlockState(blockPos, STONE_BRICK, 2);
                    }
                }
            }
        }

        // Spire
        for (int y = 100; y < 130; y++) {
            world.setBlockState(pos.add(10, y, 10), IRON, 2);
        }
        world.setBlockState(pos.add(10, 130, 10), Blocks.LIGHTNING_ROD.getDefaultState(), 2);
    }

    public static void generateFlatIronBuilding(StructureWorldAccess world, BlockPos pos) {
        // Famous triangular shape
        int height = 45;
        int maxWidth = 15;

        for (int y = 0; y < height; y++) {
            // Taper slightly as we go up
            int levelWidth = maxWidth - (y / 15);

            for (int x = 0; x < levelWidth; x++) {
                // Triangular shape - depth decreases as x increases
                int depth = (int) ((double)(levelWidth - x) * 0.8);

                for (int z = 0; z < depth; z++) {
                    BlockPos blockPos = pos.add(x, y, z);
                    boolean isEdge = x == 0 || x == levelWidth - 1 || z == 0 || z == depth - 1;
                    boolean isWindowLevel = y % 3 == 1 || y % 3 == 2;

                    if (isEdge) {
                        world.setBlockState(blockPos, isWindowLevel ? GLASS : BRICK, 2);
                    } else if (y % 3 == 0) {
                        world.setBlockState(blockPos, BRICK, 2);
                    }
                }
            }
        }

        // Decorative top
        world.setBlockState(pos.add(0, height, 0), IRON, 2);
    }

    public static void generateChryslerBuilding(StructureWorldAccess world, BlockPos pos) {
        // Art Deco masterpiece with distinctive crown
        int height = 90;

        // Main tower
        for (int y = 0; y < height - 20; y++) {
            int size = 16 - (y / 20);
            int offset = (16 - size) / 2;

            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    BlockPos blockPos = pos.add(x + offset, y, z + offset);
                    boolean isEdge = x == 0 || x == size - 1 || z == 0 || z == size - 1;
                    boolean isWindowLevel = y % 4 == 2 || y % 4 == 3;

                    if (isEdge) {
                        world.setBlockState(blockPos, isWindowLevel ? DARK_GLASS : LIGHT_CONCRETE, 2);
                    } else if (y % 4 == 0) {
                        world.setBlockState(blockPos, LIGHT_CONCRETE, 2);
                    }
                }
            }
        }

        // Art Deco crown (triangular arches)
        for (int y = height - 20; y < height; y++) {
            int level = y - (height - 20);
            int size = 10 - level / 2;
            int offset = (16 - size) / 2;

            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    BlockPos blockPos = pos.add(x + offset, y, z + offset);
                    boolean isEdge = x == 0 || x == size - 1 || z == 0 || z == size - 1;

                    if (isEdge || level > 15) {
                        // Metallic crown
                        world.setBlockState(blockPos, IRON, 2);
                    }
                }
            }
        }

        // Spire
        for (int y = height; y < height + 15; y++) {
            world.setBlockState(pos.add(8, y, 8), IRON, 2);
        }
    }

    public static void generateOneWorldTrade(StructureWorldAccess world, BlockPos pos) {
        // Modern glass tower
        int height = 120;

        for (int y = 0; y < height; y++) {
            // Twisted square shape
            double twist = (double) y / height * Math.PI / 4;
            int size = 18 - (y / 30);
            int center = 9;

            for (int x = -size/2; x < size/2; x++) {
                for (int z = -size/2; z < size/2; z++) {
                    // Apply twist rotation
                    double rx = x * Math.cos(twist) - z * Math.sin(twist);
                    double rz = x * Math.sin(twist) + z * Math.cos(twist);

                    BlockPos blockPos = pos.add((int)(rx + center), y, (int)(rz + center));
                    boolean isEdge = Math.abs(x) == size/2 - 1 || Math.abs(z) == size/2 - 1;

                    if (isEdge) {
                        world.setBlockState(blockPos, GLASS, 2);
                    } else if (y % 4 == 0) {
                        world.setBlockState(blockPos, LIGHT_CONCRETE, 2);
                    }
                }
            }
        }

        // Antenna
        for (int y = height; y < height + 40; y++) {
            world.setBlockState(pos.add(9, y, 9), IRON, 2);
        }
    }

    public static void generateMetropolitanOpera(StructureWorldAccess world, BlockPos pos) {
        // Grand opera house with arches
        int width = 30;
        int depth = 25;
        int height = 20;

        // Main building
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < depth; z++) {
                    BlockPos blockPos = pos.add(x, y, z);
                    boolean isEdge = x == 0 || x == width - 1 || z == 0 || z == depth - 1;

                    if (isEdge || y == 0 || y == height - 1) {
                        world.setBlockState(blockPos, LIGHT_CONCRETE, 2);
                    }
                }
            }
        }

        // Front arches (5 large arches)
        for (int arch = 0; arch < 5; arch++) {
            int archX = 3 + arch * 5;
            for (int y = 1; y < 12; y++) {
                for (int z = 0; z < 3; z++) {
                    // Arch shape
                    int archWidth = 3;
                    int archCenter = archX + 2;
                    double dist = Math.abs(archX + 2 - archCenter);
                    int maxHeight = (int)(12 - dist * dist / 2);

                    if (y < maxHeight) {
                        BlockPos blockPos = pos.add(archX + (z % 3), y, 0);
                        world.setBlockState(blockPos, y == maxHeight - 1 ? LIGHT_CONCRETE : DARK_GLASS, 2);
                    }
                }
            }
        }

        // Interior lights
        for (int x = 5; x < width - 5; x += 5) {
            for (int z = 5; z < depth - 5; z += 5) {
                world.setBlockState(pos.add(x, height - 2, z), GLOWSTONE, 2);
            }
        }
    }

    public static void generateStatueOfLiberty(StructureWorldAccess world, BlockPos pos) {
        // Pedestal
        for (int y = 0; y < 30; y++) {
            int size = 15 - (y / 10);
            int offset = (15 - size) / 2;
            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    BlockPos blockPos = pos.add(x + offset, y, z + offset);
                    world.setBlockState(blockPos, STONE_BRICK, 2);
                }
            }
        }

        // Statue body (simplified copper figure)
        int baseY = 30;
        // Robe/body
        for (int y = 0; y < 50; y++) {
            int bodyWidth = 8 - (y / 10);
            int offset = 4 + (8 - bodyWidth) / 2;
            for (int x = 0; x < bodyWidth; x++) {
                for (int z = 0; z < bodyWidth; z++) {
                    BlockPos blockPos = pos.add(x + offset, baseY + y, z + offset);
                    boolean isEdge = x == 0 || x == bodyWidth - 1 || z == 0 || z == bodyWidth - 1;
                    if (isEdge) {
                        world.setBlockState(blockPos, COPPER, 2);
                    }
                }
            }
        }

        // Head
        for (int y = 50; y < 58; y++) {
            for (int x = 5; x < 10; x++) {
                for (int z = 5; z < 10; z++) {
                    BlockPos blockPos = pos.add(x, baseY + y, z);
                    world.setBlockState(blockPos, COPPER, 2);
                }
            }
        }

        // Crown
        for (int spike = 0; spike < 7; spike++) {
            double angle = spike * Math.PI * 2 / 7;
            int spikeX = 7 + (int)(3 * Math.cos(angle));
            int spikeZ = 7 + (int)(3 * Math.sin(angle));
            for (int y = 58; y < 63; y++) {
                world.setBlockState(pos.add(spikeX, baseY + y, spikeZ), COPPER, 2);
            }
        }

        // Torch arm raised
        for (int y = 40; y < 65; y++) {
            world.setBlockState(pos.add(12, baseY + y, 7), COPPER, 2);
        }
        // Torch flame
        world.setBlockState(pos.add(12, baseY + 65, 7), GOLD, 2);
        world.setBlockState(pos.add(12, baseY + 66, 7), GLOWSTONE, 2);
    }

    public static void generateBrooklynBridge(StructureWorldAccess world, BlockPos pos, int length) {
        // Bridge deck
        for (int x = 0; x < length; x++) {
            for (int z = -3; z < 4; z++) {
                BlockPos blockPos = pos.add(x, 0, z);
                world.setBlockState(blockPos, ROAD, 2);
                // Sidewalks on edges
                if (Math.abs(z) == 3) {
                    world.setBlockState(blockPos, SIDEWALK, 2);
                }
            }
        }

        // Two towers
        int[] towerPositions = {length / 4, 3 * length / 4};
        for (int towerX : towerPositions) {
            // Tower
            for (int y = 0; y < 40; y++) {
                for (int z = -4; z < 5; z++) {
                    // Two columns with gothic arches
                    if (z < -1 || z > 1) {
                        world.setBlockState(pos.add(towerX, y, z), STONE_BRICK, 2);
                        world.setBlockState(pos.add(towerX + 1, y, z), STONE_BRICK, 2);
                    } else if (y > 15 && y < 35) {
                        // Arch opening
                        continue;
                    } else {
                        world.setBlockState(pos.add(towerX, y, z), STONE_BRICK, 2);
                        world.setBlockState(pos.add(towerX + 1, y, z), STONE_BRICK, 2);
                    }
                }
            }
        }

        // Suspension cables
        for (int x = 0; x < length; x++) {
            // Catenary curve approximation
            int nearestTower = x < length / 2 ? towerPositions[0] : towerPositions[1];
            double distFromTower = Math.abs(x - nearestTower);
            int cableHeight = (int)(40 - distFromTower * distFromTower / 200);
            cableHeight = Math.max(cableHeight, 5);

            world.setBlockState(pos.add(x, cableHeight, -3), Blocks.CHAIN.getDefaultState(), 2);
            world.setBlockState(pos.add(x, cableHeight, 3), Blocks.CHAIN.getDefaultState(), 2);

            // Vertical cables
            for (int y = 1; y < cableHeight; y++) {
                if (x % 5 == 0) {
                    world.setBlockState(pos.add(x, y, -3), Blocks.CHAIN.getDefaultState(), 2);
                    world.setBlockState(pos.add(x, y, 3), Blocks.CHAIN.getDefaultState(), 2);
                }
            }
        }
    }

    public static void generateStockExchange(StructureWorldAccess world, BlockPos pos) {
        // Neoclassical building with columns
        int width = 25;
        int depth = 20;
        int height = 18;

        // Base platform
        for (int x = -2; x < width + 2; x++) {
            for (int z = -2; z < 2; z++) {
                world.setBlockState(pos.add(x, 0, z), STONE_BRICK, 2);
            }
        }

        // Columns in front
        for (int col = 0; col < 6; col++) {
            int colX = 2 + col * 4;
            for (int y = 1; y < height - 3; y++) {
                world.setBlockState(pos.add(colX, y, 0), Blocks.QUARTZ_PILLAR.getDefaultState(), 2);
            }
        }

        // Main building behind columns
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 2; z < depth; z++) {
                    BlockPos blockPos = pos.add(x, y, z);
                    boolean isEdge = x == 0 || x == width - 1 || z == depth - 1;

                    if (isEdge || y == 0 || y == height - 1) {
                        world.setBlockState(blockPos, LIGHT_CONCRETE, 2);
                    }
                }
            }
        }

        // Triangular pediment on top
        for (int layer = 0; layer < 5; layer++) {
            int startX = layer;
            int endX = width - layer;
            for (int x = startX; x < endX; x++) {
                world.setBlockState(pos.add(x, height + layer, 0), LIGHT_CONCRETE, 2);
                world.setBlockState(pos.add(x, height + layer, 1), LIGHT_CONCRETE, 2);
            }
        }

        // American flag on top
        world.setBlockState(pos.add(width / 2, height + 6, 1), Blocks.OAK_FENCE.getDefaultState(), 2);
        world.setBlockState(pos.add(width / 2, height + 7, 1), Blocks.OAK_FENCE.getDefaultState(), 2);
        world.setBlockState(pos.add(width / 2, height + 8, 1), Blocks.BLUE_WOOL.getDefaultState(), 2);
        world.setBlockState(pos.add(width / 2 + 1, height + 8, 1), Blocks.RED_WOOL.getDefaultState(), 2);
    }

    public static void generateRoad(StructureWorldAccess world, BlockPos start, BlockPos end) {
        int dx = end.getX() - start.getX();
        int dz = end.getZ() - start.getZ();
        int steps = Math.max(Math.abs(dx), Math.abs(dz));

        for (int i = 0; i <= steps; i++) {
            int x = start.getX() + (dx * i / steps);
            int z = start.getZ() + (dz * i / steps);

            // Road surface
            for (int w = -2; w <= 2; w++) {
                BlockPos roadPos;
                if (Math.abs(dx) > Math.abs(dz)) {
                    roadPos = new BlockPos(x, start.getY(), z + w);
                } else {
                    roadPos = new BlockPos(x + w, start.getY(), z);
                }

                if (w == 0) {
                    // Yellow center line
                    world.setBlockState(roadPos, YELLOW_LINE, 2);
                } else {
                    world.setBlockState(roadPos, ROAD, 2);
                }
            }

            // Sidewalks
            for (int s = -1; s <= 1; s += 2) {
                BlockPos sidePos;
                if (Math.abs(dx) > Math.abs(dz)) {
                    sidePos = new BlockPos(x, start.getY(), z + s * 4);
                } else {
                    sidePos = new BlockPos(x + s * 4, start.getY(), z);
                }
                world.setBlockState(sidePos, SIDEWALK, 2);
            }
        }
    }

    // ============ NEW BUILDING TYPES ============

    public static void generateBrownstone(StructureWorldAccess world, BlockPos pos, Random random) {
        // Classic NYC brownstone row house (4-5 stories)
        int height = 16 + random.nextInt(5);
        int width = 8;
        int depth = 12;

        BlockState brownstone = Blocks.BROWN_TERRACOTTA.getDefaultState();
        BlockState trim = Blocks.STONE_BRICKS.getDefaultState();
        BlockState window = Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.getDefaultState();
        BlockState door = Blocks.DARK_OAK_DOOR.getDefaultState();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < depth; z++) {
                    BlockPos blockPos = pos.add(x, y, z);
                    boolean isEdge = x == 0 || x == width - 1 || z == 0 || z == depth - 1;
                    boolean isFront = z == 0;
                    boolean isWindowLevel = y % 4 == 2 || y % 4 == 3;

                    if (y == 0) {
                        // Foundation
                        world.setBlockState(blockPos, trim, 2);
                    } else if (isEdge) {
                        if (isFront && isWindowLevel && x > 1 && x < width - 2) {
                            // Front windows
                            world.setBlockState(blockPos, window, 2);
                        } else if (isFront && y == 1 && x == width / 2) {
                            // Front door
                            world.setBlockState(blockPos, door, 2);
                        } else {
                            world.setBlockState(blockPos, brownstone, 2);
                        }
                    } else if (y % 4 == 0) {
                        // Floors
                        world.setBlockState(blockPos, Blocks.OAK_PLANKS.getDefaultState(), 2);
                    }
                }
            }
        }

        // Stoop (front steps)
        for (int step = 0; step < 4; step++) {
            world.setBlockState(pos.add(width / 2 - 1, step, -1 - step), trim, 2);
            world.setBlockState(pos.add(width / 2, step, -1 - step), trim, 2);
            world.setBlockState(pos.add(width / 2 + 1, step, -1 - step), trim, 2);
        }

        // Iron railing
        for (int step = 0; step < 4; step++) {
            world.setBlockState(pos.add(width / 2 - 2, step + 1, -1 - step), Blocks.IRON_BARS.getDefaultState(), 2);
            world.setBlockState(pos.add(width / 2 + 2, step + 1, -1 - step), Blocks.IRON_BARS.getDefaultState(), 2);
        }

        // Roof cornice
        for (int x = -1; x <= width; x++) {
            world.setBlockState(pos.add(x, height, 0), trim, 2);
            world.setBlockState(pos.add(x, height, depth - 1), trim, 2);
        }
    }

    public static void generateModernGlassTower(StructureWorldAccess world, BlockPos pos, Random random) {
        // Sleek modern glass office building
        int height = 50 + random.nextInt(40);
        int width = 12 + random.nextInt(6);
        int depth = 12 + random.nextInt(6);

        BlockState glass = Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState();
        BlockState darkGlass = Blocks.BLUE_STAINED_GLASS.getDefaultState();
        BlockState frame = Blocks.CYAN_TERRACOTTA.getDefaultState();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < depth; z++) {
                    BlockPos blockPos = pos.add(x, y, z);
                    boolean isEdge = x == 0 || x == width - 1 || z == 0 || z == depth - 1;
                    boolean isCorner = (x == 0 || x == width - 1) && (z == 0 || z == depth - 1);

                    if (isCorner) {
                        world.setBlockState(blockPos, frame, 2);
                    } else if (isEdge) {
                        // Horizontal bands every 5 blocks
                        if (y % 5 == 0) {
                            world.setBlockState(blockPos, frame, 2);
                        } else {
                            // Alternating glass tints
                            world.setBlockState(blockPos, (y / 5) % 2 == 0 ? glass : darkGlass, 2);
                        }
                    } else if (y == 0 || y % 5 == 0) {
                        world.setBlockState(blockPos, Blocks.GRAY_CONCRETE.getDefaultState(), 2);
                    }
                }
            }
        }

        // Rooftop helipad
        int padSize = Math.min(width, depth) - 4;
        int padOffset = 2;
        for (int x = padOffset; x < padOffset + padSize; x++) {
            for (int z = padOffset; z < padOffset + padSize; z++) {
                world.setBlockState(pos.add(x, height, z), Blocks.GRAY_CONCRETE.getDefaultState(), 2);
            }
        }
        // H marking
        int center = padOffset + padSize / 2;
        world.setBlockState(pos.add(center - 1, height, center), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        world.setBlockState(pos.add(center + 1, height, center), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        world.setBlockState(pos.add(center, height, center), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        world.setBlockState(pos.add(center - 1, height, center - 2), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        world.setBlockState(pos.add(center - 1, height, center + 2), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        world.setBlockState(pos.add(center + 1, height, center - 2), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        world.setBlockState(pos.add(center + 1, height, center + 2), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
    }

    public static void generateArtDecoBuilding(StructureWorldAccess world, BlockPos pos, Random random) {
        // 1920s Art Deco style building with setbacks
        int baseHeight = 25;
        int totalHeight = 55 + random.nextInt(20);
        int baseWidth = 16;
        int baseDepth = 16;

        BlockState limestone = Blocks.SMOOTH_SANDSTONE.getDefaultState();
        BlockState accent = Blocks.GOLD_BLOCK.getDefaultState();
        BlockState window = Blocks.GRAY_STAINED_GLASS.getDefaultState();

        // Base section (wider)
        for (int y = 0; y < baseHeight; y++) {
            for (int x = 0; x < baseWidth; x++) {
                for (int z = 0; z < baseDepth; z++) {
                    BlockPos blockPos = pos.add(x, y, z);
                    boolean isEdge = x == 0 || x == baseWidth - 1 || z == 0 || z == baseDepth - 1;
                    boolean isWindowLevel = y % 4 == 2 || y % 4 == 3;

                    if (isEdge) {
                        if (isWindowLevel && y > 1) {
                            world.setBlockState(blockPos, window, 2);
                        } else {
                            world.setBlockState(blockPos, limestone, 2);
                        }
                    } else if (y % 4 == 0) {
                        world.setBlockState(blockPos, limestone, 2);
                    }
                }
            }
        }

        // Art Deco trim at setback
        for (int x = -1; x <= baseWidth; x++) {
            for (int z = -1; z <= baseDepth; z++) {
                if (x == -1 || x == baseWidth || z == -1 || z == baseDepth) {
                    world.setBlockState(pos.add(x, baseHeight, z), accent, 2);
                }
            }
        }

        // Middle section (narrower)
        int midWidth = 12;
        int midDepth = 12;
        int midOffset = 2;
        for (int y = baseHeight; y < totalHeight - 15; y++) {
            for (int x = 0; x < midWidth; x++) {
                for (int z = 0; z < midDepth; z++) {
                    BlockPos blockPos = pos.add(x + midOffset, y, z + midOffset);
                    boolean isEdge = x == 0 || x == midWidth - 1 || z == 0 || z == midDepth - 1;
                    boolean isWindowLevel = y % 4 == 2 || y % 4 == 3;

                    if (isEdge) {
                        if (isWindowLevel) {
                            world.setBlockState(blockPos, window, 2);
                        } else {
                            world.setBlockState(blockPos, limestone, 2);
                        }
                    } else if (y % 4 == 0) {
                        world.setBlockState(blockPos, limestone, 2);
                    }
                }
            }
        }

        // Crown section with decorative top
        int crownStart = totalHeight - 15;
        for (int y = crownStart; y < totalHeight; y++) {
            int shrink = (y - crownStart) / 3;
            int crownWidth = midWidth - shrink * 2;
            int offset = midOffset + shrink;

            for (int x = 0; x < crownWidth; x++) {
                for (int z = 0; z < crownWidth; z++) {
                    BlockPos blockPos = pos.add(x + offset, y, z + offset);
                    boolean isEdge = x == 0 || x == crownWidth - 1 || z == 0 || z == crownWidth - 1;

                    if (isEdge) {
                        // Decorative crown with gold accents
                        if ((y - crownStart) % 2 == 0) {
                            world.setBlockState(blockPos, accent, 2);
                        } else {
                            world.setBlockState(blockPos, limestone, 2);
                        }
                    }
                }
            }
        }

        // Spire
        for (int y = totalHeight; y < totalHeight + 10; y++) {
            world.setBlockState(pos.add(baseWidth / 2, y, baseDepth / 2), accent, 2);
        }
    }

    public static void generateResidentialHighrise(StructureWorldAccess world, BlockPos pos, Random random) {
        // Modern residential apartment building with balconies
        int height = 35 + random.nextInt(25);
        int width = 14;
        int depth = 10;

        BlockState concrete = Blocks.WHITE_CONCRETE.getDefaultState();
        BlockState balcony = Blocks.GRAY_CONCRETE.getDefaultState();
        BlockState glass = Blocks.LIGHT_GRAY_STAINED_GLASS_PANE.getDefaultState();
        BlockState railing = Blocks.IRON_BARS.getDefaultState();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < depth; z++) {
                    BlockPos blockPos = pos.add(x, y, z);
                    boolean isEdge = x == 0 || x == width - 1 || z == 0 || z == depth - 1;
                    boolean isFront = z == 0;
                    boolean isWindowLevel = y % 3 == 1 || y % 3 == 2;

                    if (y == 0) {
                        // Ground floor - lobby
                        if (isFront && x > 2 && x < width - 3) {
                            world.setBlockState(blockPos, glass, 2);
                        } else {
                            world.setBlockState(blockPos, concrete, 2);
                        }
                    } else if (isEdge) {
                        if (isWindowLevel && !isFront) {
                            world.setBlockState(blockPos, glass, 2);
                        } else if (isFront && isWindowLevel) {
                            // Balconies on front
                            world.setBlockState(blockPos, Blocks.AIR.getDefaultState(), 2);
                        } else {
                            world.setBlockState(blockPos, concrete, 2);
                        }
                    } else if (y % 3 == 0) {
                        world.setBlockState(blockPos, concrete, 2);
                    }
                }
            }

            // Balconies every 3 floors on front
            if (y > 0 && y % 3 == 0) {
                for (int x = 2; x < width - 2; x++) {
                    // Balcony floor
                    world.setBlockState(pos.add(x, y, -1), balcony, 2);
                    world.setBlockState(pos.add(x, y, -2), balcony, 2);
                    // Railing
                    world.setBlockState(pos.add(x, y + 1, -2), railing, 2);
                }
            }
        }

        // Water tower on roof
        generateWaterTower(world, pos.add(width / 2 - 2, height, depth / 2 - 2));
    }

    public static void generateWaterTower(StructureWorldAccess world, BlockPos pos) {
        // Classic NYC wooden water tower
        BlockState wood = Blocks.SPRUCE_PLANKS.getDefaultState();
        BlockState support = Blocks.IRON_BARS.getDefaultState();

        // Supports
        for (int y = 0; y < 6; y++) {
            world.setBlockState(pos.add(0, y, 0), support, 2);
            world.setBlockState(pos.add(4, y, 0), support, 2);
            world.setBlockState(pos.add(0, y, 4), support, 2);
            world.setBlockState(pos.add(4, y, 4), support, 2);
        }

        // Tank
        for (int y = 6; y < 12; y++) {
            for (int x = 0; x < 5; x++) {
                for (int z = 0; z < 5; z++) {
                    BlockPos blockPos = pos.add(x, y, z);
                    boolean isEdge = x == 0 || x == 4 || z == 0 || z == 4;
                    if (isEdge || y == 6 || y == 11) {
                        world.setBlockState(blockPos, wood, 2);
                    }
                }
            }
        }

        // Conical roof
        for (int y = 0; y < 3; y++) {
            int size = 5 - y;
            int offset = y;
            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    if (x == 0 || x == size - 1 || z == 0 || z == size - 1 || y == 2) {
                        world.setBlockState(pos.add(x + offset, 12 + y, z + offset), wood, 2);
                    }
                }
            }
        }
    }

    public static void generateParkingGarage(StructureWorldAccess world, BlockPos pos, Random random) {
        // Multi-level parking garage
        int height = 20;
        int width = 18;
        int depth = 22;
        int floors = 5;

        BlockState concrete = Blocks.GRAY_CONCRETE.getDefaultState();
        BlockState barrier = Blocks.YELLOW_CONCRETE.getDefaultState();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < depth; z++) {
                    BlockPos blockPos = pos.add(x, y, z);
                    boolean isEdge = x == 0 || x == width - 1 || z == 0 || z == depth - 1;
                    boolean isFloor = y % 4 == 0;

                    if (isEdge) {
                        // Open sides with barriers
                        if (y % 4 == 1) {
                            world.setBlockState(blockPos, barrier, 2);
                        } else if (isFloor) {
                            world.setBlockState(blockPos, concrete, 2);
                        }
                        // Leave gaps for ventilation
                    } else if (isFloor) {
                        world.setBlockState(blockPos, concrete, 2);
                    }

                    // Support columns
                    if ((x == 4 || x == width - 5) && (z == 5 || z == depth - 6)) {
                        world.setBlockState(blockPos, concrete, 2);
                    }
                }
            }
        }

        // Ramp structure
        for (int floor = 0; floor < floors - 1; floor++) {
            int baseY = floor * 4;
            for (int rampZ = 0; rampZ < 8; rampZ++) {
                int rampY = baseY + rampZ / 2;
                world.setBlockState(pos.add(width / 2, rampY, 2 + rampZ), concrete, 2);
                world.setBlockState(pos.add(width / 2 + 1, rampY, 2 + rampZ), concrete, 2);
            }
        }
    }

    public static void generateDeli(StructureWorldAccess world, BlockPos pos) {
        // Small corner deli/bodega
        int width = 6;
        int depth = 8;
        int height = 5;

        BlockState brick = Blocks.RED_NETHER_BRICKS.getDefaultState();
        BlockState glass = Blocks.GLASS_PANE.getDefaultState();
        BlockState awning = Blocks.GREEN_WOOL.getDefaultState();

        // Main structure
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < depth; z++) {
                    BlockPos blockPos = pos.add(x, y, z);
                    boolean isEdge = x == 0 || x == width - 1 || z == 0 || z == depth - 1;
                    boolean isFront = z == 0;

                    if (isFront && y > 0 && y < 3 && x > 0 && x < width - 1) {
                        // Storefront windows
                        world.setBlockState(blockPos, glass, 2);
                    } else if (isEdge || y == 0 || y == height - 1) {
                        world.setBlockState(blockPos, brick, 2);
                    }
                }
            }
        }

        // Awning
        for (int x = 0; x < width; x++) {
            world.setBlockState(pos.add(x, 3, -1), awning, 2);
        }

        // Sign
        world.setBlockState(pos.add(width / 2, 4, 0), Blocks.OAK_SIGN.getDefaultState(), 2);
    }
}
