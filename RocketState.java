

/**
 * ROLE: State Telemetry Tracker
 * WORK: Tracks position y(t), velocity v(t), mass m(t), and throttle over time.
 */
public class RocketState {
    public double altitude;        // y(t) - Height above ground (m)
    public double velocity;        // v(t) - Rate of change of position dy/dt (m/s)
    public double fuelMass;        // m_fuel(t) - Propellant mass (kg)
    public double elapsedSeconds;  // Cumulative time t (seconds)
    public double currentThrottle; // Active throttle level (0.0 or 0.40 to 1.00)


    public RocketState(double initialAltitude, double initialVelocity, double initialFuel) {
        this.altitude = initialAltitude;
        this.velocity = initialVelocity;
        this.fuelMass = initialFuel;
        this.elapsedSeconds = 0.0;
        this.currentThrottle = 0.0;
    }


    // Total instantaneous mass m(t) = m_dry + m_fuel(t)
    public double getTotalMass() {
        return RocketConfig.MASS_DRY + this.fuelMass;
    }
}
