// package org.firstinspires.ftc.teamcode;
// 
// import com.qualcomm.hardware.dfrobot.HuskyLens;
// import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
// import com.qualcomm.robotcore.hardware.Servo;
// import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
// import com.qualcomm.robotcore.hardware.DcMotor;
// import com.qualcomm.robotcore.hardware.DcMotorEx;
// import com.qualcomm.robotcore.hardware.VoltageSensor;
// 
// @TeleOp(name = "TeleopComp_Scrimmage_2Power")
// public class TeleopComp_Scrimmage_2Power extends LinearOpMode {
// 
//     private DcMotor FRAsDcMotor;
//     private DcMotor RRAsDcMotor;
//     private DcMotor intakeAsDcMotor;
//     private DcMotor FLAsDcMotor;
//     private DcMotor RLAsDcMotor;
//     private DcMotor Belt;
//     private Servo DennisRodman;
// 
//     // Outtake motors
//     private DcMotorEx outake_leftAsDcMotor;
//     private DcMotorEx outake_rightAsDcMotor;
// 
//     // Battery voltage sensor
//     private VoltageSensor batteryVoltageSensor;
// 
//     // ===== Shooter power control =====
//     private static final double FINE_STEP = 0.01;   // DPad UP/DOWN
//     private static final double COARSE_STEP = 0.03; // DPad LEFT/RIGHT
//     private static final double MIN_POWER = 0.0;
//     private static final double MAX_POWER = 1.0;
// 
//     // Default tuned shooter power
//     private static final double DEFAULT_SHOOTER_POWER = 0.63;
// 
//     // ===== Filtered Voltage Compensation =====
//     private static final double NOMINAL_VOLTAGE = 13.2;
//     private static final double MIN_VALID_VOLTAGE = 10.5;
//     private static final double VOLTAGE_ALPHA = 0.95;
//     private static final double MAX_BOOST_ABS = 0.10;
// 
//     // ------ HUSKYLENS CONSTANTS (kept for future iteration) ------
//     private static final double DISTANCE_CONSTANT_C = 8.2993321479;
//     private static final double DISTANCE_OFFSET_B   = -8.2167604933;
//     private static final double SCREEN_WIDTH = 320.0;
//     private static final double SCREEN_HEIGHT = 240.0;
//     private static final double SCREEN_AREA = SCREEN_WIDTH * SCREEN_HEIGHT;
// 
//     private HuskyLens huskyLens;
// 
//     private enum ElevatorState { OFF, FORWARD, REVERSE }
// 
//     @Override
//     public void runOpMode() {
// 
//         // --- Hardware Mapping ---
//         FRAsDcMotor = hardwareMap.get(DcMotor.class, "FR");
//         RRAsDcMotor = hardwareMap.get(DcMotor.class, "BR");
//         FLAsDcMotor = hardwareMap.get(DcMotor.class, "FL");
//         RLAsDcMotor = hardwareMap.get(DcMotor.class, "BL");
// 
//         outake_leftAsDcMotor  = hardwareMap.get(DcMotorEx.class, "Outake Motor Left");
//         outake_rightAsDcMotor = hardwareMap.get(DcMotorEx.class, "Outake Motor Right");
// 
//         intakeAsDcMotor = hardwareMap.get(DcMotor.class, "Intake");
//         Belt = hardwareMap.get(DcMotor.class, "Pulley Mechanism");
//         DennisRodman = hardwareMap.get(Servo.class, "Dennis Rodman");
// 
//         batteryVoltageSensor = hardwareMap.voltageSensor.iterator().next();
// 
//         // ------ HuskyLens Mapping (kept, safe if it fails) ------
//         huskyLens = hardwareMap.get(HuskyLens.class, "Huskylens");
//         try {
//             huskyLens.initialize();
//             huskyLens.selectAlgorithm(HuskyLens.Algorithm.TAG_RECOGNITION);
//         } catch (Exception e) {
//             telemetry.addData("HuskyLens", "Init FAILED (ok for scrimmage)");
//             telemetry.update();
//         }
// 
//         // --- Motor Directions ---
//         FLAsDcMotor.setDirection(DcMotor.Direction.REVERSE);
//         FRAsDcMotor.setDirection(DcMotor.Direction.FORWARD);
//         RRAsDcMotor.setDirection(DcMotor.Direction.FORWARD);
//         RLAsDcMotor.setDirection(DcMotor.Direction.FORWARD);
// 
//         // --- Drivetrain BRAKE ---
//         FLAsDcMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//         FRAsDcMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//         RLAsDcMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//         RRAsDcMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
// 
//         // --- Outtake motors FLOAT ---
//         outake_leftAsDcMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
//         outake_rightAsDcMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
// 
//         telemetry.addData("Status", "Initialized (Power shooter + filtered V + eff power)");
//         telemetry.update();
// 
//         waitForStart();
// 
//         boolean intakeOn = false;
//         boolean outtakeOn = false;
// 
//         boolean prevRB = false;
//         boolean prevRT = false;
// 
//         ElevatorState elevatorState = ElevatorState.OFF;
//         boolean prevLB = false;
//         boolean prevLT = false;
//         boolean dennisOn = false;
//         boolean prevCircle = false;
// 
// 
//         double shooterPower = DEFAULT_SHOOTER_POWER;
// 
//         boolean prevDpadUp = false;
//         boolean prevDpadDown = false;
//         boolean prevDpadLeft = false;
//         boolean prevDpadRight = false;
// 
//         double filteredVoltage = batteryVoltageSensor.getVoltage();
//         if (filteredVoltage < MIN_VALID_VOLTAGE) filteredVoltage = MIN_VALID_VOLTAGE;
// 
//         while (opModeIsActive()) {
// 
//             // --- Emergency Stop ---
//             if (gamepad1.guide) {
//                 outake_leftAsDcMotor.setPower(0);
//                 outake_rightAsDcMotor.setPower(0);
//                 intakeAsDcMotor.setPower(0);
//                 Belt.setPower(0);
// 
//                 FLAsDcMotor.setPower(0);
//                 FRAsDcMotor.setPower(0);
//                 RLAsDcMotor.setPower(0);
//                 RRAsDcMotor.setPower(0);
// 
//                 telemetry.addLine("EMERGENCY STOP ACTIVE");
//                 telemetry.update();
//                 continue;
//             }
// 
//             // ===========================
//             // Shooter Power Adjust (DPad)
//             // ===========================
//             boolean dpadUp = gamepad1.dpad_up;
//             boolean dpadDown = gamepad1.dpad_down;
//             boolean dpadLeft = gamepad1.dpad_left;
//             boolean dpadRight = gamepad1.dpad_right;
// 
//             if (dpadUp && !prevDpadUp)
//                 shooterPower = Math.min(MAX_POWER, shooterPower + FINE_STEP);
//             if (dpadDown && !prevDpadDown)
//                 shooterPower = Math.max(MIN_POWER, shooterPower - FINE_STEP);
//             if (dpadRight && !prevDpadRight)
//                 shooterPower = Math.min(MAX_POWER, shooterPower + COARSE_STEP);
//             if (dpadLeft && !prevDpadLeft)
//                 shooterPower = Math.max(MIN_POWER, shooterPower - COARSE_STEP);
// 
//             prevDpadUp = dpadUp;
//             prevDpadDown = dpadDown;
//             prevDpadLeft = dpadLeft;
//             prevDpadRight = dpadRight;
// 
//             // ===========================
//             // Elevator
//             // ===========================
//            // ===========================
// // Elevator (HOLD)
// // ===========================
//             boolean lb = gamepad1.left_bumper;
//             boolean lt = (gamepad1.left_trigger > 0.5);
//             
//             if (lb && !lt) {
//                 // Forward
//                 Belt.setPower(1.0);
//             } else if (lt && !lb) {
//                 // Reverse
//                 Belt.setPower(-1.0);
//             } else {
//                 // Stop
//                 Belt.setPower(0.0);
//             }
// 
// 
//             // ===========================
//             // Intake
//             // ===========================
//             boolean rb = gamepad1.right_bumper;
//             if (rb && !prevRB) intakeOn = !intakeOn;
//             prevRB = rb;
// 
//             intakeAsDcMotor.setPower(intakeOn ? 1.0 : 0.0);
// 
//             // ===========================
//             // Outtake (RT toggle)
//             // ===========================
//             boolean rt = (gamepad1.right_trigger > 0.5);
//             if (rt && !prevRT) outtakeOn = !outtakeOn;
//             prevRT = rt;
// 
//             // ===== Filtered Voltage Boost-Only Compensation =====
//             double rawV = batteryVoltageSensor.getVoltage();
//             if (rawV < MIN_VALID_VOLTAGE) rawV = MIN_VALID_VOLTAGE;
// 
//             filteredVoltage = (VOLTAGE_ALPHA * filteredVoltage) + ((1.0 - VOLTAGE_ALPHA) * rawV);
// 
//             double compensatedPower = shooterPower;
// 
//             if (filteredVoltage < NOMINAL_VOLTAGE) {
//                 compensatedPower = shooterPower * (NOMINAL_VOLTAGE / filteredVoltage);
// 
//                 double maxAllowed = Math.min(MAX_POWER, shooterPower + MAX_BOOST_ABS);
//                 if (compensatedPower > maxAllowed) compensatedPower = maxAllowed;
// 
//                 compensatedPower = Math.max(MIN_POWER, Math.min(MAX_POWER, compensatedPower));
//             }
// 
//             if (outtakeOn) {
//                 outake_leftAsDcMotor.setPower(compensatedPower);
//                 outake_rightAsDcMotor.setPower(-compensatedPower);
//             } else {
//                 outake_leftAsDcMotor.setPower(0);
//                 outake_rightAsDcMotor.setPower(0);
//             }
// 
//             // ===========================
//             // Servo
//             // ===========================
//             // ===========================
// // Servo (Dennis Rodman TOGGLE)
// // ===========================
//             boolean circle = gamepad1.circle;
//             
//             if (circle && !prevCircle) {
//                 dennisOn = !dennisOn;
//             }
//             
//             prevCircle = circle;
//             
//             DennisRodman.setPosition(dennisOn ? 0.25 : 0.0);
// 
//             // ===========================
//             // Drive
//             // ===========================
//             float LSY = gamepad1.left_stick_y;
//             float RSX = gamepad1.left_stick_x;
//             float LSX = gamepad1.right_stick_x;
// 
//             FLAsDcMotor.setPower(LSY + LSX + RSX);
//             FRAsDcMotor.setPower(LSY - LSX - RSX);
//             RLAsDcMotor.setPower(LSY - LSX + RSX);
//             RRAsDcMotor.setPower(LSY + LSX - RSX);
// 
//             // ===========================
//             // Telemetry (4 lines)
//             // ===========================
//             telemetry.addData("Shooter ON", outtakeOn);
//             telemetry.addData("Shooter Base Pwr", "%.2f", shooterPower);
//             telemetry.addData("Battery FILT (V)", "%.2f", filteredVoltage);
//             telemetry.addData("Shooter Eff Pwr", "%.2f", compensatedPower);
//             telemetry.update();
//         }
//     }
// 
//     // ---------------- HUSKYLENS (KEPT FOR FUTURE) ----------------
//     private double getDistanceScale() {
//         if (huskyLens == null) return 0.7;
//         HuskyLens.Block[] blocks = huskyLens.blocks();
//         if (blocks.length == 0) return 0.7;
// 
//         HuskyLens.Block b = blocks[0];
//         double pixelArea = b.width * b.height;
//         double normalizedTa = pixelArea / SCREEN_AREA;
// 
//         if (normalizedTa <= 0.0001) return 0.7;
//         double d = DISTANCE_CONSTANT_C / Math.sqrt(normalizedTa) + DISTANCE_OFFSET_B;
// 
//         if (d >= 55 && d < 60) return 0.6;
//         if (d >= 60 && d < 65) return 0.65;
//         if (d >= 65 && d < 80) return 0.7;
//         return 0.7;
//     }
// 
//     private double getDistance() {
//         if (huskyLens == null) return -1;
//         HuskyLens.Block[] blocks = huskyLens.blocks();
//         if (blocks.length == 0) return -1;
// 
//         HuskyLens.Block b = blocks[0];
//         double pixelArea = b.width * b.height;
//         double normalizedTa = pixelArea / SCREEN_AREA;
// 
//         if (normalizedTa <= 0.0001) return -1;
//         return DISTANCE_CONSTANT_C / Math.sqrt(normalizedTa) + DISTANCE_OFFSET_B;
//     }
// }
// 