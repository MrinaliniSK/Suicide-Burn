/**
 * ROLE: Physical Constants & Real-World Specifications
 * WORK: Stores environmental constants and baseline Falcon 9 parameters.
 */
public class RocketConfig {
    // Physical Constants
    public static final double G = 9.81;              // Gravitational acceleration (m/s^2)
    public static final double DT = 0.01;             // Discrete time step (dt) for integration (seconds)


    // Falcon 9 First Stage (Booster) Specifications
    public static final double MASS_DRY = 25600.0;    // Dry mass of first stage only (kg)
    public static final double MAX_THRUST = 845000.0; // Single Merlin 1D max thrust at sea level (N)
    public static final double MAX_BURN_RATE = 300.0; // Max rate of mass loss dm/dt (kg/s)
}
