> **Canine Crew - FTC Team #24549** | BIOBUZZ (2026-27) | Code for the Canine Crew robot ONLY. Den Defenders #24202 has separate code.

# Canine Crew #24549 — BIOBUZZ Robot Code: Setup & Driver Guide

Built for **FTC SDK 12.0** (BIOBUZZ, 2026–27).
Autonomous = **Java**. TeleOp = **Blocks**, powered by Java "myBlocks".

---

## 1. What's in here

```
teamcode/
  RobotConstants.java      <- EVERY number you tune lives here (look for "TUNE ME")
  Robot.java               <- the "brain": holds all parts, runs them every loop
  subsystems/              <- one file per robot part
    Drivetrain  Localizer  Launcher  Turret  Intake  Handoff
  vision/
    LimelightVision        <- finds our CELL's AprilTags (aiming + distance)
    PollenCamera           <- webcam on the intake, finds yellow POLLEN
  routines/                <- automatic actions (state machines)
    DriveToShootingPosition  IntakeNearestPollen  ShootAllRoutine  ParkRoutine  DriveToPoseRoutine
  teleop/
    RobotBlocks            <- the myBlocks you use in the Blocks editor
    TeleopController       <- turns buttons into actions (used by Blocks AND the Java backups)
    OneDriverTeleOpJava / TwoDriverTeleOpJava   <- Java backup copies of the Blocks TeleOps
  auto/
    AutoBase               <- shared auto toolbox: driveTo, shoot, intakeBalls, park
    RedNearAuto  RedFarAuto  BlueNearAuto  BlueFarAuto  ShootPreloadAndPark
  tuning/
    HardwareTest  TurretCalibration  LauncherTuner  PositionFinder
```

**Install:** copy this `TeamCode` folder over the `TeamCode` folder in your FtcRobotController
project (SDK 12.0 or newer). The code lands in `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`. If you already have files named `Robot.java` or `RobotConstants.java`,
rename the old ones first. Build and install the app from Android Studio.

---

## 2. Important: the AprilTags MOVE this season

The SDK 12.0 notes say BIOBUZZ AprilTags are **not suitable for field localization**:
the HIVE tips, so the CELLs and their tags move. So this code:

- uses the **Limelight only to aim the turret and measure distance** to our CELL
- tracks field position with **drive-motor encoders + the IMU** (no odometry pods yet)
- when it can't see the tags, points the turret at a **rough guess** of where the CELL is, from
  `RED_CELL_AUDIENCE` / `RED_CELL_FAR`, so the Limelight finds them fast
- skips CELLs that are **upside down** (they can't be scored)

Each CELL has 4 tags in a row: 30–33 red far, 34–37 red audience, 38–41 blue audience,
42–45 blue far. The code aims at the **middle of the row** even when only 1–3 tags are visible.

---

## 3. Robot Configuration (Driver Station)

| Device | Type | Name (must match exactly) |
|---|---|---|
| Front-left drive | goBILDA 5203 (Yellow Jacket) | `m.left.front` |
| Front-right drive | goBILDA 5203 | `m.right.front` |
| Back-left drive | goBILDA 5203 | `m.left.back` |
| Back-right drive | goBILDA 5203 | `m.right.back` |
| Launcher | goBILDA 5203 | `m.launcher` |
| Turret | goBILDA 5203 | `m.turret` |
| Intake | goBILDA 5203 | `m.intake` |
| Handoff | goBILDA 5203 | `m.handoff` |
| Left sweeper wheel | **Continuous Rotation Servo** | `left.intake` |
| Right sweeper wheel | **Continuous Rotation Servo** | `right.intake` |
| Intake webcam | Webcam | `PollenVision` |
| Turret camera: webcam *(for now)* **or** Limelight 3A *(later)* | Webcam / Limelight3A | `AprilTagVision` |
| IMU | REV internal IMU (BHI260AP) | `imu` |

Then set `HUB_LOGO_DIRECTION` and `HUB_USB_DIRECTION` in RobotConstants to match how the
Control Hub is mounted.

## 3b. Turret camera: webcam now, Limelight later

The turret can use **either** a regular webcam or the Limelight. One line in RobotConstants
picks which:

```java
public static TurretCameraType TURRET_CAMERA = TurretCameraType.WEBCAM;     // now
public static TurretCameraType TURRET_CAMERA = TurretCameraType.LIMELIGHT;  // when the Limelight arrives
```

Aiming, launcher speed, upside-down CELL checks, and telemetry all work the same with both.
The screen shows which camera is in use ("Turret webcam" or "Limelight").

**Using the turret webcam:**
- Measure the **black square** of a field AprilTag (edge to edge) and set `TAG_SIZE_INCHES`.
  This is how the webcam measures distance, so a wrong size means wrong launcher speeds.
- Plug the two webcams into **different USB ports** on the Control Hub (one in the blue USB 3.0
  port, one in the USB 2.0 port). Two cameras on one port can overload it.
- Both webcams use compressed pictures (MJPEG) to save USB bandwidth, and the Robot Controller
  preview splits in half to show both.
- The webcam is slower than a Limelight, because the Control Hub does the tag-finding work. If
  aiming feels laggy, raise `TURRET_WEBCAM_DECIMATION` to 3 (faster, shorter range). If far tags
  are missed, lower it to 1.
- Use **640 x 480** if your webcam supports it. The SDK has built-in lens data (calibration) for
  common webcams like the Logitech C270/C920 at that size, which makes distances accurate.

**Our cameras:** turret = **Logitech C920**, intake = **Logitech C270**. The C920's calibration
numbers (from FIRST's own C920 calibration, at 640 x 480) are already typed into
`TURRET_WEBCAM_FX / FY / CX / CY`. Newer C920s report a different USB ID than the one the SDK
knows, which is what caused the warning. The C270 doesn't need calibration, since color blobs
don't measure distance.

**"User did not provide a camera calibration" warning:** the SDK doesn't know your webcam's
lens. Tags are still found and aiming still works. The turret keeps adjusting until the CELL is
centered in the picture, so lens errors barely matter for aim. Distance numbers may be a little
off, but the launcher table is tuned with those same numbers, so it mostly cancels out. To fix it anyway:
1. **Easiest:** use a webcam the SDK already knows, at 640 x 480. That includes the Logitech
   C270, C310, and C920, the Microsoft LifeCam HD-3000, and the goBILDA USB camera.
2. **Otherwise, calibrate:** follow FTC Docs' *Camera Calibration* guide. Capture pictures of a
   checkerboard with the SDK's *UtilityCameraFrameCapture* sample at 640 x 480, then run them
   through **3DF Zephyr Free** (Windows). It gives 4 numbers: `fx, fy, cx, cy`. Type them into
   `TURRET_WEBCAM_FX / FY / CX / CY` in RobotConstants.
3. **After calibrating, re-run the Launcher Tuner**, since distances will change slightly.
(The intake webcam doesn't need calibration; color blobs don't use distance.)

**Quick calibration fix (no checkerboard):** with `TURRET_WEBCAM_ESTIMATE_FROM_FOV = true`, the code
estimates the lens numbers from `TURRET_WEBCAM_HFOV_DEGREES` (the webcam's horizontal field of view),
and the warning goes away. Dial in the number with a tape measure:
1. Run **Turret Aim Test**. Put the robot so the turret webcam is exactly **48 in** from the middle
   of a CELL's row of tags, facing it straight on.
2. Read the distance in "Our CELL: ... in".
3. **Reads MORE than 48?** Make `TURRET_WEBCAM_HFOV_DEGREES` bigger. **Reads LESS?** Make it smaller.
   A few degrees changes it a lot. Repeat until it reads about 48.
4. Check again at 24 in and 96 in.
Spec sheets often list the *diagonal* field of view. Horizontal is about 0.8 times that, and
less again if the camera crops its picture at 640 x 480.

**When the Limelight arrives:**
1. Mount it where the webcam was. In the Robot Configuration, delete the `AprilTagVision` webcam and add the Limelight with the same name, `AprilTagVision`.
2. Do the Limelight setup below.
3. Change `TURRET_CAMERA` to `LIMELIGHT`.
4. **Re-check** `TURRET_AIM_OFFSET_DEGREES` and the launcher distance table with the Launcher
   Tuner. The new camera may sit in a slightly different spot and measure distance slightly differently.

## 4. Limelight setup (in the Limelight web page, once it arrives)

1. Pipeline **0** = AprilTag pipeline, family **36h11**.
2. Set the **tag size** to match the field tags (check the game manual).
3. Turn on **Full 3D** targeting. The code needs each tag's 3D position compared to the camera.
4. You do **not** need a field map or "robot pose" setup, because we don't use botpose this season.

---

## 5. Tuning order (do these in order)

| # | OpMode | What it sets |
|---|---|---|
| 1 | **Hardware Test** (robot on blocks!) | every `_REVERSED` setting; check the IMU heading goes UP when turning left |
| 2 | **Turret Calibration** (no soft stops - go slowly!) | `TURRET_TICKS_PER_DEGREE`, `TURRET_REVERSED`. Do this **before** trusting the 90° soft stops. |
| 2b | **Turret Aim Test** | checks turret direction, camera direction (`TURRET_CAMERA_UPSIDE_DOWN`), alliance tags, and camera-only aiming |
| 3 | **Hardware Test** → Sweepers | `LEFT_SWEEPER_REVERSED`, `RIGHT_SWEEPER_REVERSED` (stick UP = both wheels spin toward the center) |
| 4 | **Position Finder** | `ODOMETRY_FORWARD_SCALE`, `ODOMETRY_STRAFE_SCALE`, then every field position (it prints `FieldPose.fromDegrees(...)` for you to copy) |
| 4b | Tape measure | `ROBOT_HALF_LENGTH_INCHES`, `ROBOT_HALF_WIDTH_INCHES` (center of robot to bumper), `FIELD_WALL_DISTANCE_INCHES` (field center to inside of wall) |
| 5 | **Launcher Tuner** | the `SHOT_DISTANCES_INCHES` / `SHOT_RPMS` table, `LAUNCHER_SHOT_DIP_RPM` |
| 5b | **Pollen Camera Test** | can it see POLLEN, `POLLEN_CAMERA_UPSIDE_DOWN`, `POLLEN_TARGET_X_PIXELS`, `POLLEN_CLOSE_RADIUS_PIXELS`, steering (hold A to chase) |
| 6 | 1-Driver TeleOp | `TURRET_KP`, `POLLEN_*` camera numbers, `TAG_SPACING_INCHES` |
| 7 | Autos | `PRELOAD_COUNT`, `AUTO_CYCLES`, timing |
| any | **Clear Saved Shooting Spots** | erases the drivers' saved spots (hold A + B) |

**How auto-aim picks where to point** (the debug page shows which one is active, as "Aiming by"):
1. **camera**: our CELL is in view, so center it.
2. **holding last sighting**: lost it for under 1 second (`TURRET_HOLD_AFTER_LOST_SECONDS`), so stay put.
3. **position guess**: only **after an Autonomous**, when the robot knows where it is, it points
   where the CELL *should* be, so the camera finds it fast.
4. **waiting (no target)**: practice without an Autonomous, so it doesn't guess. It stays still.
Auto-aim only aims at **our alliance's** tags (red 30-37, blue 38-45). Testing with the other
alliance's tags looks like "the turret ignores the tags".

**Tuning turret aim (in Turret Aim Test, hold A):**
- **Overshoots, then swings back once or twice:** raise `TURRET_WEBCAM_LATENCY_MS` by 20, or
  raise `TURRET_KD` a little.
- **Stops short and creeps the rest of the way:** lower `TURRET_WEBCAM_LATENCY_MS` by 20, or
  raise `TURRET_KS`.
- **Slow to get there:** raise `TURRET_KP` a little (bouncing again? go back down).
- The Limelight measures its own picture age, so the latency setting only matters for the webcam.

**Turret soft stops:** the turret may turn **90° each side** of straight forward
(`TURRET_MIN_DEGREES` / `TURRET_MAX_DEGREES`). It slows down in the last 15° before a stop so it
doesn't coast past, and it can always turn back toward center. The stops apply in every mode:
auto-aim, driver stick, and Hardware Test. The only exception is Turret Calibration.
The stops are only in the right place once `TURRET_TICKS_PER_DEGREE` is calibrated.

**Turret rule:** the turret has no limit switch. It **must point straight forward** when an
Autonomous is initialized. Put alignment marks on the robot.

---

### Troubleshooting: sweepers don't move

The sweepers are **spinning wheels** driven by continuous rotation servos. They spin toward
the center whenever the intake pulls in, and outward when it spits out. In **Hardware Test**,
select *Sweepers*: **left stick** spins the left wheel, **right stick** spins the right wheel.
Push UP, and both should spin **toward the center** of the robot. If one spins the wrong way,
flip its `_REVERSED` setting. If a wheel doesn't spin at all:

1. **Configuration type:** in the Robot Configuration, `left.intake` and `right.intake` must be
   type **Continuous Rotation Servo**, not plain *Servo*. With the wrong type, the robot crashes
   or the wheels won't spin.
2. **Servo mode:** the servo itself must be in **continuous** mode. Some servos (like the REV
   Smart Robot Servo) ship in "angular" mode and need a servo programmer to switch.
3. **Right port, right hub:** check each servo is in the port number and on the hub listed in
   the configuration (Control Hub vs Expansion Hub).
4. **Plug direction:** the black/brown wire goes on the "−" pin.
5. **Creeping when it should be stopped?** Continuous servos sometimes need their center trimmed.
   Some have a tiny adjustment screw, others need a servo programmer.

## 6. Building the Blocks TeleOps

After installing the app, open the Blocks editor (`192.168.43.1:8080` on the Control Hub's Wi-Fi).
Our blocks are under **Java Classes → RobotBlocks**.

### 1 Driver TeleOp
Create a new Blocks OpMode named exactly **`1 Driver TeleOp`** (the autos auto-select this name
when they finish). Build this, top to bottom:

```
to runOpMode
  call RobotBlocks.initRobot
  repeat while  call opModeInInit
      call RobotBlocks.chooseAlliance   Red button = gamepad1.B   Blue button = gamepad1.X
  call RobotBlocks.startMatch
  repeat while  call opModeIsActive
      -- Driving --
      call RobotBlocks.driveWithTurbo   gamepad1.LeftStickY, gamepad1.LeftStickX, gamepad1.RightStickX,
                                        gamepad1.LeftBumper (slow), gamepad1.LeftStickButton (turbo)
      call RobotBlocks.squareToWallButton            gamepad1.Back
      call RobotBlocks.resetHeadingButton            gamepad1.Start
      -- Intake --
      call RobotBlocks.intakeButtons   (gamepad1.RightTrigger > 0.5), (gamepad1.LeftTrigger > 0.5)
      -- Shooting --
      call RobotBlocks.launcherToggleButton          gamepad1.DpadUp
      call RobotBlocks.shootButton                   gamepad1.RightBumper
      -- Turret --
      call RobotBlocks.turretButtons                 gamepad1.DpadLeft, gamepad1.DpadRight
      call RobotBlocks.autoAimButton                 gamepad1.RightStickButton
      -- Automatic routines --
      call RobotBlocks.intakeNearestPollenButton     gamepad1.A
      call RobotBlocks.driveToShootingPositionButton gamepad1.Y
      call RobotBlocks.shootAllButton                gamepad1.X
      call RobotBlocks.parkButton                    gamepad1.DpadDown
      call RobotBlocks.cancelButton                  gamepad1.B
      call RobotBlocks.debugPageButton               gamepad2.Back
      -- ALWAYS LAST --
      call RobotBlocks.updateRobot
  call RobotBlocks.stopRobot
```

### 2 Driver TeleOp
Same frame. Name it **`2 Driver TeleOp`**. Inside the main loop:

```
      -- DRIVER 1: drives --
      call RobotBlocks.driveWithTurbo   gamepad1.LeftStickY, gamepad1.LeftStickX, gamepad1.RightStickX,
                                        (gamepad1.LeftTrigger > 0.5) (slow), (gamepad1.RightTrigger > 0.5) (turbo)
      call RobotBlocks.snapTurnButtons               gamepad1.LeftBumper, gamepad1.RightBumper
      call RobotBlocks.squareToWallButton            gamepad1.Back
      call RobotBlocks.resetHeadingButton            gamepad1.Start
      call RobotBlocks.intakeNearestPollenButton     gamepad1.A
      call RobotBlocks.driveToShootingPositionButton gamepad1.Y          (closest HIVE)
      call RobotBlocks.driveToLeftHiveButton         gamepad1.DpadLeft
      call RobotBlocks.driveToRightHiveButton        gamepad1.DpadRight
      call RobotBlocks.parkButton                    gamepad1.DpadDown
      call RobotBlocks.saveShootingSpotButton        gamepad1.LeftStickButton
      -- DRIVER 2: scores --
      call RobotBlocks.intakeButtons   (gamepad2.RightTrigger > 0.5), (gamepad2.LeftTrigger > 0.5)
      call RobotBlocks.sweepButton                   gamepad2.LeftBumper   (sweepers only)
      call RobotBlocks.launcherToggleButton          gamepad2.DpadUp
      call RobotBlocks.shootButton                   gamepad2.RightBumper
      call RobotBlocks.unjamButton                   gamepad2.DpadDown
      call RobotBlocks.shootAllButton                gamepad2.X
      call RobotBlocks.turretStick                   gamepad2.RightStickX
      call RobotBlocks.autoAimButton                 gamepad2.RightStickButton
      -- BOTH --
      call RobotBlocks.cancelButton    (gamepad1.B  or  gamepad2.B)
      call RobotBlocks.debugPageButton               gamepad2.Back
      call RobotBlocks.updateRobot
```

**Tips for students**
- Each `...Button` block reacts **once per press**. Blocks that say "hold" act while held.
- To change the button layout, just plug a different gamepad block in. No Java needed!
- `updateRobot` **must be the last block** in the loop. Without it, nothing moves.
- Info blocks (`isReadyToShoot`, `isRoutineRunning`, `canSeeTarget`) are great for custom
  telemetry or for your own rumble/LED ideas.
- The Java backup TeleOps (group "Backup") do exactly the same thing. Use them to test before the Blocks versions are built.

---

## 7. Driver cheat sheet

**Automatic routines.** Pushing a drive stick hard, or pressing **B**, cancels any routine.
The gamepad rumbles when a routine finishes.

| Routine | What it does |
|---|---|
| Intake Nearest Pollen | webcam finds the closest yellow ball, steers to it, gulps it in |
| Drive to Shooting Position | drives to the shooting spot of the **closest HIVE** while spinning up and aiming |
| Drive to LEFT / RIGHT HIVE | same, but for the HIVE on the drivers' left or right (2-driver: Driver 1 Dpad left/right) |
| Shoot All | aims, waits for speed, fires every ball (you can still drive) |
| Park | turns off scoring parts, centers the turret, drives to the closest park spot |
| Save Shooting Spot | "this is my favorite spot" for the **closest HIVE**. Save once near each HIVE to set both spots. Spots are saved in a file on the Control Hub, so they're **remembered from match to match**, even after the robot is turned off. |

**Shooting safety:** holding Shoot only feeds a ball when the launcher is **at speed AND aimed**.
If it can't lock on for 1.5 s, it shoots anyway at the right speed.

**Speed:** normal driving is **75%**. Hold **SLOW** for 50% when lining up, or **TURBO** for
100% when crossing the field. 1-driver: left bumper = slow, **click the left stick in** = turbo.
2-driver: Driver 1 left trigger = slow, right trigger = turbo. Change the numbers with
`NORMAL_SPEED`, `SLOW_SPEED`, `TURBO_SPEED`.

**Heading lock (automatic):** let go of the turn stick and the robot keeps facing the same way.
Bumps and wheel slip can't slowly twist it off course. Touch the turn stick and you're in full
control. Wobbles after letting go? Lower `HEADING_LOCK_KP`. Turn it off with `HEADING_LOCK_ENABLED = false`.

**Smooth acceleration (automatic):** the robot reaches full speed in about 0.2 s instead of
instantly. That means less wheel slip and less tipping for a tall turret robot. Stopping stays quick.
Tune with `DRIVE_MAX_ACCEL`.

**Launcher auto spin-up (automatic):** the flywheel turns itself on when you've just used the
intake (you probably have balls) or the turret camera sees our CELL, so it's already at speed
when you shoot. It turns off by itself to save battery. The **launcher button** now switches
between **AUTO** and **OFF**. Holding **Shoot** always spins it up.

**Fire when ready:** hold **Shoot** and each ball releases the instant the launcher is at speed
AND the turret is aimed. No need to time it yourself.

**Cycle timer:** under the match clock, the driver page shows
`Cycles 3 | last 18.2 s | avg 19.5 s | best 16.1 s | balls 9`. A cycle ends when a group of shots
finishes (no shot for 2 s). Use it in practice: write down the average for each driver and
work to bring it down. (It counts shots using the launcher's speed dips, so tune
`LAUNCHER_SHOT_DIP_RPM` first.)

**Snap turn:** flick the **turn stick** (right stick) **twice quickly** left or right, and the
robot turns exactly **90°** that way. You can keep driving with the left stick while it turns.
Double-flick again during the turn for 180°. In the 2-driver layout, Driver 1 can also press the
**left / right bumper** for an exact 90° left / right turn. Holding the turn stick (normal turning) cancels a
snap turn. A single flick or a held stick is just normal turning.

**Field-centric driving:** stick-forward = away from the driver, no matter which way the robot
faces.
- **No Autonomous first (practice / bench testing):** "forward" = the way the robot faces when
  you press PLAY. Set the robot down facing away from the drivers, then press PLAY.
- **After an Autonomous:** "forward" comes from `RED_DRIVER_FORWARD_DEGREES`. To set it: put the
  robot on the field facing directly away from the red drivers, run **Position Finder** from the
  red start spot, and type the heading it shows into `RED_DRIVER_FORWARD_DEGREES`.
- Prefer robot-centric (like an RC car)? Set `FIELD_CENTRIC_BY_DEFAULT = false`.

**After a hard hit: Square to Wall (Back).** Push the robot **flat** against any field wall,
then press **Back**. The robot snaps its heading to the nearest 90 degrees and fixes its distance
from that wall. The Driver Station shows what got fixed. Square to two different walls (a side wall
and an end wall) to fix both x and y. The robot refuses if it's more than 25 degrees crooked.

**Emergency: Start** resets "stick forward" to the way the robot faces right now. Use it only
if field-centric feels wrong and you can't reach a wall. Don't press Start together with A or B,
because that combination re-assigns gamepads on the Driver Station.

**IMU glitch guard (automatic):** a hard hit can make the Control Hub lose power for a split
second and restart its IMU, which suddenly reads "heading = 0". The code notices when the
heading jumps 30+ degrees in one loop while the wheels didn't turn, and ignores the jump.
If this happens, the gamepad gives a **long rumble** and the Driver Station shows a warning.
Square to a wall at your next chance, just to be safe. Many glitches in one match usually mean
a loose battery or power wire.

---

**Two HIVEs, two shooting spots.** Each alliance has a HIVE on the audience side (NEAR) and
one on the far side (FAR). Each gets its own spot: `RED_NEAR_SHOOT` and `RED_FAR_SHOOT` in
RobotConstants (blue is flipped automatically), unless drivers saved their own. Set
`RED_DRIVERS_HAVE_AUDIENCE_ON_LEFT` by standing in the red drivers' spot, so the LEFT/RIGHT
buttons match what drivers see. Blue is flipped for you, since blue drivers face the other way.

**Saved spots work for both alliances.** A spot saved while RED is automatically flipped when
you're BLUE (and the other way around). The Autonomous init checklist shows whether each
HIVE is using a saved spot or the default. To erase them (new event, robot changed, bad save),
run **Clear Saved Shooting Spots** (Tuning group) and hold **A + B for 1 second**. To turn
remembering off, set `REMEMBER_SHOOTING_SPOTS_BETWEEN_MATCHES = false`.

> Tip: save spots right after squaring to a wall or after an Autonomous, when the robot's
> position estimate is most accurate. A spot saved while the robot is "lost" will be off.

## 7a2. Avoiding HIVEs and getting stuck (automatic)

Every automatic drive (Drive to Shooting Position, the left/right HIVE buttons, Park, and every
Autonomous `driveTo`) does two things:

**1. Plans around the HIVE stands.** Each of the 4 HIVE stands (both alliances') is a "keep-out
circle". If the straight line to the target crosses one, the robot adds a **detour point**
beside the stand and drives around it. The routine name shows "(1 detour)" when it does this,
and the debug page shows the full path.
- Placeholders to measure: `RED_HIVE_AUDIENCE_CENTER`, `RED_HIVE_FAR_CENTER` (center of each
  stand's base) and `HIVE_BASE_RADIUS_INCHES` (center to edge of the base). Blue is flipped
  automatically.
- `HIVE_SAFETY_MARGIN_INCHES` adds room for position drift. If the robot clips stands, raise it.
  If detours are too wide, lower it.
- If a target spot is very close to a stand, the planner uses a tighter "never, ever" circle
  (stand + half the robot) so the robot can still get there. A spot *inside* the stand can't be
  reached safely. Fix that spot in RobotConstants or re-save it.

**2. Stall detection (any direction).** If the wheels are pushing but the robot isn't getting
closer for 0.75 s, something is in the way (usually another robot). The robot **stops immediately**, to avoid pushing
penalties and motor damage.

The robot does **not** see other robots coming. Drivers should cancel a routine (stick or B)
if a robot is about to cross its path. When a drive gives up, the driver page shows an orange
notice (like "Blocked (pushing but not moving) - stopped") and the gamepad rumbles. In Autonomous, the plan just continues from where the
robot is. The turret aims itself, so shooting from there still works.

## 7a. Endgame rumble (automatic)

TeleOp starts a 2:00 clock when drivers press PLAY. Both drivers' gamepads buzz in patterns
you can **feel**, so nobody has to look at the clock:

| Time left | Rumble | Gamepad lights* | Screen |
|---|---|---|---|
| `ENDGAME_SECONDS` (30) | "ba-dum... ba-dum" heartbeat | amber | amber **ENDGAME** |
| `PARK_WARNING_SECONDS` (15) | long buzz that fades out | red | big red **PARK NOW!** |
| last 5 seconds | one quick tap each second | red | counts down |
| 0:00 | two big thumps | | |

*Lights only on PS4/PS5-style gamepads. **The Logitech F310 has no rumble motors**, so use a
gamepad that rumbles (PS4/PS5-style or the REV/Etpark gamepad).

**Set these in RobotConstants:** check the game manual for the real endgame length
(`ENDGAME_SECONDS`). Then time your Park routine from the farthest spot on the field and set
`PARK_WARNING_SECONDS` to that time plus a few seconds. Want different patterns? They're in
`util/RumblePatterns.java`. Each step is (left motor strength, right motor strength, milliseconds).
Set `ENDGAME_RUMBLE_ENABLED = false` to turn it all off.

Start TeleOp right when the referees start the driver-controlled period, so the clock matches
the field clock.

## 7b. Reading the Driver Station screen

The screen uses **colors**, so drivers can glance instead of read.

| Color | Means |
|---|---|
| **Green** | good / ready / locked on |
| **Amber** | working on it, wait (spinning up, aiming, searching) |
| **Orange** | needs attention (manual turret, no target, robot-centric drive) |
| **Red** | problem! (missing camera, IMU glitch, almost out of auto time) |
| **Blue** | a routine is running |
| **Gray** | off / not seen |

**DRIVER page (default):** the big top line is the one that matters most:
`READY - SHOOT!` (green), `AIMING...` / `SPINNING UP` (amber), `NO TARGET - aiming at guess`
(orange), or `LAUNCHER OFF` (gray). Red warnings appear right under it. Below that are short
colored lines for Routine, Target, Launcher, Turret, Pollen seen, and Alliance.

**DEBUG page:** every number (pose, RPM, shot count, turret ticks, tag roll, webcam pixels,
loop time). In TeleOp, **gamepad 2 Back** flips pages, so a programmer can watch numbers during
practice without bothering the driver. In Autonomous, **gamepad 1 Back** flips pages.

**Autonomous init** shows a pre-match **CHECKLIST**: Limelight connected, webcam streaming,
can see our CELL, plus reminders to check the turret and start position. Anything red, fix it
before the match! During the auto, the timer turns amber, then red as time runs out.

If you ever see raw text like `<font color=...>`, HTML mode isn't on for that OpMode
(the tuning OpModes use plain text on purpose).

## 8. Autonomous

| OpMode | Start | Plan |
|---|---|---|
| Red Near Auto | red, audience side | shoot preload → collect POLLEN with webcam → shoot → park |
| Red Far Auto | red, far side | same |
| Blue Near Auto | blue, audience side | same (red positions flipped) |
| Blue Far Auto | blue, far side | same |
| Shoot Preload and Park | **pick in init**: X blue, B red, ←near, →far | shoot preload → park |

In every auto during init, **Dpad up/down** sets a start delay (0–10 s) so you can stay out of a
partner's way. Every auto saves the end position, so TeleOp knows where the robot is. The autos
always save `PARK_TIME_RESERVE_SECONDS` to park.

To write a new auto, copy `RedNearAuto.java` and replace `standardPlan();` with your own steps:
```java
robot.launcherOn();
driveTo(RobotConstants.RED_NEAR_SHOOT);
shoot(3);
park(RobotConstants.RED_NEAR_PARK);
```

---

## 9. Still missing / next upgrades (biggest impact first)

1. **Odometry pods (goBILDA Pinpoint + 2 pods).** Wheel encoders drift as mecanum wheels slip and robots
   collide. Pinpoint would make Drive to Shooting Position, Park, and autos much more reliable,
   and opens the door to Pedro Pathing.
2. **A ball sensor in the handoff** (color/distance sensor or beam break). It lets the robot know when it's
   loaded, count balls exactly, and stop intaking when full.
3. **NECTAR.** It's also a scoring element. The webcam only looks for yellow POLLEN right now.
   Once you know NECTAR's color, add a second color range to `PollenCamera`.
4. **Turret limit switch** to auto-zero the turret, so a bumped turret can't throw off aim.
5. **Read the manual for:** preload count, possession limits, where parking scores, and any
   launch-zone rules. Then update `PRELOAD_COUNT`, park spots, and shooting spots.
6. **FTC Dashboard** for live tuning. The constants are already `public static`, so they're ready for it.
7. **Upside-down check:** set `SKIP_UPSIDE_DOWN_CELLS = false`, run Hardware Test, and read the
   "roll" next to the CELL with it upright and then tipped. Upright should be near 0, tipped near 180.
   If so, turn the setting back to `true`. If not, leave it `false` and adjust `UPSIDE_DOWN_ROLL_DEGREES`.
