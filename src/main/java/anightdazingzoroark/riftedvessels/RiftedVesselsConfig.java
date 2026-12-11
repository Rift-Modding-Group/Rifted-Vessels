package anightdazingzoroark.riftedvessels;

import net.minecraftforge.common.config.Config;

@Config(modid = RiftedVessels.MOD_ID)
@Config.RequiresMcRestart
public class RiftedVesselsConfig {
    //---helm---
    @Config.Name("Ship Helm Breakable On Ships")
    @Config.Comment("Allow Ship Helms to be broken when on an active ship.")
    public static boolean shipHelmCanBreakOnShip = false;

    @Config.Name("Ship Helm Acceleration")
    @Config.Comment("Horizontal acceleration in blocks per second squared while piloting with a Ship Helm.")
    @Config.RangeDouble(min = 0.1D, max = 100D)
    public static double shipHelmAcceleration = 3D;

    @Config.Name("Ship Helm Maximum Speed")
    @Config.Comment("Maximum horizontal speed in blocks per second while piloting with a Ship Helm.")
    @Config.RangeDouble(min = 0.1D, max = 1000D)
    public static double shipHelmMaximumSpeed = 12D;

    @Config.Name("Ship Helm Turn Acceleration")
    @Config.Comment("Turning acceleration in degrees per second squared while piloting with a Ship Helm.")
    @Config.RangeDouble(min = 0.1D, max = 360D)
    public static double shipHelmTurnAcceleration = 30D;

    @Config.Name("Ship Helm Maximum Turn Speed")
    @Config.Comment("Maximum turning speed in degrees per second while piloting with a Ship Helm.")
    @Config.RangeDouble(min = 0.1D, max = 360D)
    public static double shipHelmMaximumTurnSpeed = 45D;

    @Config.Name("Ship Helm Blacklist")
    @Config.Comment("Blocks to not be included when assembling a ship using the Ship Helm.")
    public static String[] shipHelmBlacklist = {
            "minecraft:air", "minecraft:dirt", "minecraft:grass", "minecraft:stone",
            "minecraft:tallgrass", "minecraft:water", "minecraft:flowing_water", "minecraft:sand",
            "minecraft:sandstone", "minecraft:gravel", "minecraft:ice", "minecraft:snow",
            "minecraft:snow_layer", "minecraft:lava", "minecraft:flowing_lava", "minecraft:grass_path",
            "minecraft:bedrock", "minecraft:end_portal_frame", "minecraft:end_portal",
            "minecraft:end_gateway", "minecraft:portal", "minecraft:clay", "minecraft:netherrack",
            "minecraft:magma", "minecraft:end_stone",

            "oe:seagrass", "oe:kelp", "oe:dulse", "oe:sea_pickle",
            "oe:blue_coral_block", "oe:pink_coral_block", "oe:purple_coral_block",
            "oe:red_coral_block", "oe:yellow_coral_block",
            "oe:blue_coral_block_dead", "oe:pink_coral_block_dead", "oe:purple_coral_block_dead",
            "oe:red_coral_block_dead", "oe:yellow_coral_block_dead",
            "oe:blue_coral_fan", "oe:pink_coral_fan", "oe:purple_coral_fan",
            "oe:red_coral_fan", "oe:yellow_coral_fan",
            "oe:blue_coral_fan_dead", "oe:pink_coral_fan_dead", "oe:purple_coral_fan_dead",
            "oe:red_coral_fan_dead", "oe:yellow_coral_fan_dead",
            "oe:blue_coral", "oe:pink_coral", "oe:purple_coral",
            "oe:red_coral", "oe:yellow_coral",
            "oe:blue_coral_dead", "oe:pink_coral_dead", "oe:purple_coral_dead",
            "oe:red_coral_dead", "oe:yellow_coral_dead",

            "subaquatic:kelp", "subaquatic:seagrass", "subaquatic:sea_pickle",
            "subaquatic:tube_coral_block", "subaquatic:brain_coral_block", "subaquatic:bubble_coral_block",
            "subaquatic:fire_coral_block", "subaquatic:horn_coral_block",
            "subaquatic:tube_coral_fan", "subaquatic:brain_coral_fan", "subaquatic:bubble_coral_fan",
            "subaquatic:fire_coral_fan", "subaquatic:horn_coral_fan",
            "subaquatic:tube_coral_fin", "subaquatic:brain_coral_fin", "subaquatic:bubble_coral_fin",
            "subaquatic:fire_coral_fin", "subaquatic:horn_coral_fin"
    };

    //---engine---
    @Config.Name("Ship Engine Speed Bonus")
    @Config.Comment("Additional maximum speed in blocks per second provided by each burning Ship Engine.")
    @Config.RangeDouble(min = 0D, max = 100D)
    public static double shipEngineSpeedBonus = 2D;

    @Config.Name("Ship Engine Maximum Speed Bonus")
    @Config.Comment("Maximum combined speed bonus in blocks per second that burning Ship Engines can provide to a ship.")
    @Config.RangeDouble(min = 0D, max = 1000D)
    public static double shipEngineMaximumSpeedBonus = 20D;

    @Config.Name("Ship Engine Acceleration")
    @Config.Comment("Acceleration in blocks per second squared provided by each burning Ship Engine.")
    @Config.RangeDouble(min = 0D, max = 100D)
    public static double shipEngineAcceleration = 1D;

    //---floater---
    @Config.Name("Floater Buoyancy")
    @Config.Comment("Force of the buoyancy in Newtons provided by a floater.")
    @Config.RangeInt(min = 0)
    public static int floaterBuoyancy = 160000;

    @Config.Name("Floaters Must Touch Water To Apply Buoyancy")
    @Config.Comment({
            "Whether or not floaters must touch water to apply buoyancy.",
            "If false, the floater will use its position + the bottom of a ship's",
            "AABB as the basis for touching water."
    })
    public static boolean floaterMustTouchWater = true;

    //---balloon---
    @Config.Name("Minimum Balloons For Vertical Movement")
    @Config.Comment("Number of Balloons a ship must have before its Ship Helm can control vertical movement.")
    @Config.RangeInt(min = 1)
    public static int shipBalloonMinimumCount = 4;

    @Config.Name("Ship Balloon Vertical Acceleration")
    @Config.Comment("Vertical acceleration in blocks per second squared while controlling a balloon ship.")
    @Config.RangeDouble(min = 0.1D, max = 100D)
    public static double shipBalloonVerticalAcceleration = 3D;

    @Config.Name("Ship Balloon Maximum Ascent Speed")
    @Config.Comment("Maximum upward speed in blocks per second while controlling a balloon ship.")
    @Config.RangeDouble(min = 0.1D, max = 100D)
    public static double shipBalloonMaximumAscentSpeed = 4D;

    @Config.Name("Ship Balloon Maximum Descent Speed")
    @Config.Comment("Maximum downward speed in blocks per second while controlling a balloon ship.")
    @Config.RangeDouble(min = 0.1D, max = 100D)
    public static double shipBalloonMaximumDescentSpeed = 4D;
    //---submarine tank---
    @Config.Name("Minimum Submarine Tanks For Vertical Movement")
    @Config.Comment("Number of Submarine Tanks a ship needs for underwater vertical movement. Balloons take priority.")
    @Config.RangeInt(min = 1)
    public static int shipSubmarineTankMinimumCount = 4;

    @Config.Name("Ship Submarine Tank Vertical Acceleration")
    @Config.Comment("Vertical acceleration in blocks per second squared while controlling a submarine.")
    @Config.RangeDouble(min = 0.1D, max = 100D)
    public static double shipSubmarineTankVerticalAcceleration = 3D;

    @Config.Name("Ship Submarine Tank Maximum Ascent Speed")
    @Config.Comment("Maximum underwater upward speed in blocks per second while controlling a submarine.")
    @Config.RangeDouble(min = 0.1D, max = 100D)
    public static double shipSubmarineTankMaximumAscentSpeed = 4D;

    @Config.Name("Ship Submarine Tank Maximum Descent Speed")
    @Config.Comment("Maximum underwater downward speed in blocks per second while controlling a submarine.")
    @Config.RangeDouble(min = 0.1D, max = 100D)
    public static double shipSubmarineTankMaximumDescentSpeed = 4D;
}
