package anightdazingzoroark.riftedvessels.server.tileentities;

import anightdazingzoroark.riftedvessels.RiftedVesselsConfig;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3dc;
import valkyrienwarfare.api.IPhysicsEntity;
import valkyrienwarfare.api.IShipData;
import valkyrienwarfare.api.IShipForces;
import valkyrienwarfare.api.IShipForcesInducer;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Collects all engines on one ship and boosts its existing horizontal movement.
 */
public class ShipEngineController implements IShipForcesInducer {
    private static final double MINIMUM_BOOST_SPEED = 0.05D;
    private static final double MINIMUM_PROPULSION_FORCE = 0.01D;
    private static final Map<World, Map<UUID, ShipEngineController>> CONTROLLERS_BY_WORLD = Collections.synchronizedMap(new WeakHashMap<>());

    private final World world;
    private final UUID shipUuid;
    private final Set<ShipEngineTileEntity> engines;

    @Nullable
    private IPhysicsEntity ship;
    private long lastServerTick = Long.MIN_VALUE;
    private volatile boolean attached;
    private volatile int burningEngineCount;
    private volatile double accelerationPerEngine;
    private volatile double speedBonus;

    private ShipEngineController(@NotNull IPhysicsEntity ship) {
        this.world = ship.getWorld();
        this.shipUuid = ship.getShipData().getUuid();
        this.engines = ConcurrentHashMap.newKeySet();
        this.attachToShip(ship);
    }

    //---static helpers---
    @NotNull
    public static synchronized ShipEngineController attach(@NotNull IPhysicsEntity ship, @NotNull ShipEngineTileEntity engine) {
        Map<UUID, ShipEngineController> worldControllers = CONTROLLERS_BY_WORLD.computeIfAbsent(
                ship.getWorld(), ignored -> new ConcurrentHashMap<>()
        );
        UUID shipUuid = ship.getShipData().getUuid();
        ShipEngineController controller = worldControllers.computeIfAbsent(shipUuid, ignored -> new ShipEngineController(ship));
        controller.attachToShip(ship);
        controller.engines.add(engine);
        return controller;
    }

    public static synchronized void release(@NotNull ShipEngineController controller, @NotNull ShipEngineTileEntity engine) {
        controller.engines.remove(engine);
        if (!controller.engines.isEmpty()) return;

        controller.detachFromShip();
        Map<UUID, ShipEngineController> worldControllers = CONTROLLERS_BY_WORLD.get(controller.world);
        if (worldControllers == null) return;
        worldControllers.remove(controller.shipUuid, controller);
        if (worldControllers.isEmpty()) CONTROLLERS_BY_WORLD.remove(controller.world);
    }

    public static synchronized double getSpeedBonus(@NotNull IPhysicsEntity ship) {
        Map<UUID, ShipEngineController> worldControllers = CONTROLLERS_BY_WORLD.get(ship.getWorld());
        if (worldControllers == null) return 0D;
        ShipEngineController controller = worldControllers.get(ship.getShipData().getUuid());
        if (controller == null || !controller.manages(ship)) return 0D;
        return controller.speedBonus;
    }

    //---internal methods---
    private void attachToShip(@NotNull IPhysicsEntity ship) {
        if (this.ship == ship && this.attached) return;
        this.detachFromShip();
        this.ship = ship;
        this.attached = true;
        ship.addForceInducer(this);
    }

    private void detachFromShip() {
        this.attached = false;
        this.burningEngineCount = 0;
        this.speedBonus = 0D;
        IPhysicsEntity previousShip = this.ship;
        this.ship = null;
        if (previousShip != null) previousShip.removeForceInducer(this);
    }

    public boolean manages(@NotNull IPhysicsEntity ship) {
        return this.ship == ship && this.attached;
    }

    public void tick() {
        if (!this.attached || this.ship == null || this.world.isRemote) return;
        long serverTick = this.world.getTotalWorldTime();
        if (this.lastServerTick == serverTick) return;
        this.lastServerTick = serverTick;

        int activeEngines = 0;
        for (ShipEngineTileEntity engine : this.engines) {
            if (!engine.isInvalid() && engine.isBurning() && !this.world.isBlockPowered(engine.getPos())) activeEngines++;
        }

        this.accelerationPerEngine = RiftedVesselsConfig.shipEngineAcceleration;
        this.speedBonus = Math.min(
                activeEngines * RiftedVesselsConfig.shipEngineSpeedBonus,
                RiftedVesselsConfig.shipEngineMaximumSpeedBonus
        );
        this.burningEngineCount = activeEngines;
    }

    //---force applications---
    @Override
    public void applyForces(@NotNull IShipForces forces) {
        IPhysicsEntity forceShip = forces.getShip();
        IShipData shipData = forceShip.getShipData();
        if (!this.attached || this.ship != forceShip || forceShip.isDeconstructing() || forceShip.isShipAligningToGrid() || !shipData.isPhysicsEnabled()) {
            return;
        }

        double mass = shipData.getMass();
        double configuredAcceleration = this.accelerationPerEngine;
        double configuredMaximumSpeed = RiftedVesselsConfig.shipHelmMaximumSpeed + this.speedBonus;
        int activeEngines = this.burningEngineCount;
        if (mass <= 0D || activeEngines <= 0 || configuredAcceleration <= 0D || configuredMaximumSpeed <= 0D) {
            return;
        }

        Vector3dc linearVelocity = shipData.getLinearVelocity();
        double horizontalSpeed = Math.sqrt(linearVelocity.x() * linearVelocity.x() + linearVelocity.z() * linearVelocity.z());
        if (horizontalSpeed < MINIMUM_BOOST_SPEED || horizontalSpeed >= configuredMaximumSpeed) return;

        double directionX = linearVelocity.x() / horizontalSpeed;
        double directionZ = linearVelocity.z() / horizontalSpeed;
        Vector3dc worldForce = forces.getWorldForce();
        double propulsionForce = worldForce.x() * directionX + worldForce.z() * directionZ;

        //make sure water drag doesn't block propulsion
        Vec3d helmForce = ShipHelmController.getPropulsionForce(forceShip);
        propulsionForce = Math.max(propulsionForce, helmForce.x * directionX + helmForce.z * directionZ);
        if (propulsionForce < MINIMUM_PROPULSION_FORCE) return;

        double forceMagnitude = mass * configuredAcceleration * activeEngines;
        forces.applyWorldForce(new Vec3d(directionX * forceMagnitude, 0D, directionZ * forceMagnitude));
    }

    @Override
    public boolean applyForceLate() {
        return true;
    }
}
