/**
 * ROLE: Physics & Ratio Calculation Engine
 * WORK: Calculates required constant throttle eta using the derived algebraic formula
 * at the moment of engine ignition and updates kinematics via numerical integration.
 */
public class Physics {
    // Safe ignition height thresholds spanning a full 1000-meter operational range (300m to 1300m)
    public static final double MIN_SAFE_HEIGHT = 300.0;  // Floor threshold (300m)
    public static final double MAX_SAFE_HEIGHT = 1300.0; // Ceiling threshold (1300m - 1000m span)


    /**
     * Calculates raw required constant throttle eta at ignition:
     * eta = (m_avg / T_max) * ((v_burn^2 / (2 * h_burn)) + g)
     */
    public static double calculateRequiredThrottle(double hBurn, double vBurn, double ignitionMass) {
        double estimatedAvgMass = ignitionMass - 450.0;


        // Step 1: Compute kinematic deceleration term: v_burn^2 / (2 * h_burn)
        double kinematicDeceleration = Math.pow(vBurn, 2) / (2.0 * hBurn);


        // Step 2: Apply exact algebraic formula with average mass
        double eta = (estimatedAvgMass / RocketConfig.MAX_THRUST) * (kinematicDeceleration + RocketConfig.G);
        return eta;
    }


    public static void updateState(RocketState rocket, boolean isEngineIgnited, double targetThrottle) {
        double thrustForce = 0.0;
        double massChangeRate = 0.0;


        // Enforce physical thruster limits (40% minimum floor, 100% ceiling)
        double actualThrottle = Math.max(0.4, Math.min(1.0, targetThrottle));


        if (isEngineIgnited && rocket.fuelMass > 0.0 && rocket.altitude > 0.0) {
            rocket.currentThrottle = actualThrottle;
            thrustForce = RocketConfig.MAX_THRUST * actualThrottle;
            massChangeRate = RocketConfig.MAX_BURN_RATE * actualThrottle;
        } else {
            rocket.currentThrottle = 0.0;
        }


        // Apply propellant consumption
        double fuelBurnedThisStep = massChangeRate * RocketConfig.DT;
        if (fuelBurnedThisStep > rocket.fuelMass) {
            fuelBurnedThisStep = rocket.fuelMass;
            thrustForce = 0.0;
            rocket.currentThrottle = 0.0;
        }
        rocket.fuelMass -= fuelBurnedThisStep;


        // F_net = F_thrust - F_gravity
        double netForce = thrustForce - (rocket.getTotalMass() * RocketConfig.G);
        double acceleration = netForce / rocket.getTotalMass();


        // Numerical Integration using velocity at the start of the time step
        double previousVelocity = rocket.velocity;
        rocket.velocity += acceleration * RocketConfig.DT;
        rocket.altitude += (previousVelocity * RocketConfig.DT)
                         + (0.5 * acceleration * Math.pow(RocketConfig.DT, 2));
        rocket.elapsedSeconds += RocketConfig.DT;
    }
}
