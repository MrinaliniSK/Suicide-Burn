/**
 * ROLE: Interactive Ratio Tester
 * WORK: Displays operational thresholds in the console, accepts any height input,
 * clamps it within the 1000-meter span window, locks constant throttle at ignition,
 * and logs descent telemetry.
 */
import java.util.Scanner;


public class Simulator {


    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean testing = true;


        System.out.println("==========================================================");
        System.out.println("  FALCON 9 IGNITION ALTITUDE vs. THROTTLE RATIO TESTER");
        System.out.println("==========================================================");


        while (testing) {
            double startAltitude = 1500.0; // Started higher to accommodate up to 1300m ignition triggers
            double startVelocity = -80.0;
            double startFuel = 10000.0;


            RocketState booster = new RocketState(startAltitude, startVelocity, startFuel);


            System.out.println("\n--- NEW DESCENT TRIAL ---");
            System.out.println("----------------------------------------------------------");
            System.out.printf(" OPERATIONAL WINDOW: Floor = %.1fm | Ceiling = %.1fm (1000m Span)%n",
                    Physics.MIN_SAFE_HEIGHT, Physics.MAX_SAFE_HEIGHT);
            System.out.println("----------------------------------------------------------");
            System.out.print("Enter ANY Ignition Height Trigger (meters): ");
            double rawUserHeight = scanner.nextDouble();


            double activeHeight = rawUserHeight;


            // Automatic Threshold Clamping based on the defined limits
            if (rawUserHeight < Physics.MIN_SAFE_HEIGHT) {
                activeHeight = Physics.MIN_SAFE_HEIGHT;
                System.out.printf("NOTICE: Height below floor threshold (%.1fm). Automatically clamped to %.1fm.%n",
                        Physics.MIN_SAFE_HEIGHT, activeHeight);
            } else if (rawUserHeight > Physics.MAX_SAFE_HEIGHT) {
                activeHeight = Physics.MAX_SAFE_HEIGHT;
                System.out.printf("NOTICE: Height above ceiling threshold (%.1fm). Automatically clamped to %.1fm.%n",
                        Physics.MAX_SAFE_HEIGHT, activeHeight);
            } else {
                System.out.printf("INFO: Entered height accepted within the 1000m safe operational window.%n");
            }


            boolean engineIgnited = false;
            double rawComputedThrottle = 0.0;
            int stepCount = 0;


            System.out.println("\nExecuting descent loop...");
            System.out.printf("%-8s | %-12s | %-14s | %-12s | %-10s%n",
                    "Time (s)", "Altitude (m)", "Velocity (m/s)", "Fuel (kg)", "Throttle");
            System.out.println("------------------------------------------------------------------");


            while (booster.altitude > 0.0) {
                // Lock open-loop throttle at the exact step the rocket reaches activeHeight
                if (!engineIgnited && booster.altitude <= activeHeight) {
                    engineIgnited = true;
                    rawComputedThrottle = Physics.calculateRequiredThrottle(
                            booster.altitude, booster.velocity, booster.getTotalMass()
                    );
                    System.out.printf(">>> IGNITION at %.2fm | v_burn = %.2f m/s | Raw Throttle = %.1f%% (Clamped = %.0f%%)%n",
                            booster.altitude,
                            booster.velocity,
                            rawComputedThrottle * 100.0,
                            Math.max(40.0, Math.min(100.0, rawComputedThrottle * 100.0)));
                }


                Physics.updateState(booster, engineIgnited, rawComputedThrottle);


                if (stepCount % 50 == 0) {
                    System.out.printf("%-8.1f | %-12.2f | %-14.2f | %-12.2f | %-9.0f%%%n",
                            booster.elapsedSeconds,
                            booster.altitude,
                            booster.velocity,
                            booster.fuelMass,
                            booster.currentThrottle * 100);
                }
                stepCount++;
            }


            System.out.println("------------------------------------------------------------------");
            System.out.printf("RAW FORMULA THROTTLE: %.1f%%%n", rawComputedThrottle * 100.0);
            System.out.printf("TOUCHDOWN VELOCITY:   %.2f m/s%n", booster.velocity);
            System.out.printf("REMAINING FUEL:       %.2f kg%n", booster.fuelMass);


            System.out.print("\nRun another trial? (y/n): ");
            String ans = scanner.next().trim().toLowerCase();
            if (!ans.equals("y")) {
                testing = false;
            }
        }


        System.out.println("\nTesting complete!");
        scanner.close();
    }
}
