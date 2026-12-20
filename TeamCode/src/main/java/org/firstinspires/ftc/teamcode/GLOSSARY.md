> **Canine Crew - FTC Team #24549** | BIOBUZZ (2026-27) | Code for the Canine Crew robot ONLY. Den Defenders #24202 has separate code.

# Robot Code Glossary 📖

Stuck on a word in the code? Look it up here!

## Robot words

| Word | What it means |
|---|---|
| **Alliance** | Our team color for the match: RED or BLUE. |
| **Autonomous (Auto)** | The first 30 seconds. The robot drives itself, with no drivers. |
| **TeleOp** | The 2-minute part where drivers control the robot. |
| **Endgame** | The last part of TeleOp. The gamepads buzz to warn drivers. |
| **OpMode** | One program you can pick on the Driver Station, like "Red Near Auto". |
| **Driver Station** | The phone or tablet the drivers use. It shows telemetry. |
| **Telemetry** | Messages the robot sends to the Driver Station screen. |
| **Control Hub** | The robot's brain: a small computer with motor and sensor ports. |
| **Subsystem** | One part of the robot with its own job (drivetrain, turret, intake...). |
| **Mecanum wheel** | A wheel with angled rollers, so the robot can slide sideways ("strafe"). |
| **Strafe** | Slide sideways without turning. |
| **Encoder** | A sensor inside a motor that counts how far it has turned, in "ticks". |
| **Tick** | One tiny step counted by an encoder. Our drive motors count 537.7 ticks per turn. |
| **RPM** | Rotations Per Minute: how fast something spins. |
| **IMU** | A sensor inside the Control Hub that knows which way the robot is facing. |
| **Heading** | Which way the robot is facing, like a compass direction. |
| **Pose** | Where the robot is (x, y) plus its heading. |
| **Odometry** | Figuring out where you are by adding up how far the wheels moved. |
| **Drift** | When the robot's guess of its position slowly gets less accurate. |
| **Field-centric** | Stick forward = away from the driver, no matter which way the robot faces. |
| **Robot-centric** | Stick forward = the way the ROBOT faces. |
| **Turret** | The part that spins the launcher left and right to aim. |
| **Launcher / Flywheel** | The spinning wheel that throws POLLEN. |
| **Handoff** | Moves balls from the intake up into the launcher. |
| **Limelight** | A smart camera that finds AprilTags all by itself. |
| **AprilTag** | A black-and-white square (like a QR code) with an ID number that cameras can find. |
| **CELL / HIVE** | Where we score. Each CELL has a row of 4 AprilTags under it. |
| **POLLEN** | This season's yellow ball scoring element. |
| **Blob** | A group of same-colored pixels touching each other in a camera picture. |
| **Decimation** | Shrinking a picture before searching it. Faster, but small far-away things get missed. |
| **MJPEG** | A way to squeeze (compress) camera pictures so they use less of the USB wire. |
| **Calibration (camera)** | Facts about a camera's lens that help it measure distances accurately. |
| **Continuous rotation servo** | A servo that SPINS like a small motor (power -1 to +1) instead of moving to a position. Our sweeper wheels use these. |
| **Pixel** | One tiny dot in a camera picture. |
| **Routine** | Something the robot does BY ITSELF, step by step (like "Park"). |
| **State machine** | A routine split into steps ("states") that happen one after another. |
| **Rumble** | When the gamepad vibrates. |
| **Keep-out zone** | An area (a circle around each HIVE stand) the robot plans its path around. |
| **Detour point** | An extra stop beside an obstacle, so the robot drives around instead of through. |
| **Path planner** | Code that decides which points to drive through to reach a target. |
| **Stall** | When motors push but the robot doesn't move (something is blocking it). |
| **Perpendicular** | At a right angle (90°) to something. |

## Control words (how the robot hits its targets)

| Word | What it means |
|---|---|
| **Target** | The number we WANT (like 3600 RPM or 0 degrees). |
| **Error** | How far we are from the target. Target 90°, now at 80° = error of 10°. |
| **Tolerance** | How close counts as "close enough". |
| **P controller** | Push harder when the error is big, gently when it's small. |
| **kP, kS** | Tuning numbers. "k" just means "a number you tune". kP = how hard to push per unit of error. kS = a tiny push to beat friction. |
| **PIDF** | Four tuning numbers for holding an exact speed. P = push based on error, I = fix small errors that last a long time, D = ease off when changing fast, F = starting guess. |
| **Feedforward** | Our best guess of the power needed BEFORE checking the error. |
| **Smoothing (filter)** | Blending each new reading with the last ones, so small random wiggles cancel out. |
| **Ramping** | Changing power a little at a time, so the robot speeds up and slows down smoothly. |
| **Heading lock** | Code that keeps the robot facing the same way when the driver isn't turning. |
| **Cycle** | One full trip: collect balls, drive, aim, shoot. Faster cycles = more points. |
| **Deadband** | Ignore tiny stick wiggles near the middle. |
| **Soft stop (soft limit)** | A "do not go past here" angle written in code. Our turret stops at 90° each side to protect its wires. |
| **Interpolate** | Read between the lines of a table. If 50" needs 3300 and 70" needs 3650, then 60" needs about 3475. |
| **Clamp** | Keep a number between a low and high value. |
| **Radians** | Another unit for angles. 360° = 2 × PI radians ≈ 6.28. |

## Java words

| Word | What it means |
|---|---|
| **class** | A blueprint for a thing in code, like `Launcher`. |
| **object** | One real thing made from a class (`new Launcher(...)`). |
| **method** | An action a class can do, like `launcher.spinUp(3600)`. |
| **variable** | A named box that holds a value. |
| **double / int / boolean** | Kinds of values: decimal number / whole number / true-or-false. |
| **String** | Text, written in quotes: `"Hello"`. |
| **null** | "Nothing here." An empty box. |
| **static** | Belongs to the class itself, not one object. Static variables also stay alive between OpModes. |
| **final** | Can't be changed after it's set. |
| **enum** | A short list of choices, like `RED, BLUE`. |
| **abstract** | A template class. Other classes "extend" it and fill in the blanks. |
| **extends** | "Builds on top of." `RedNearAuto extends AutoBase` gets all of AutoBase's tools. |
| **@Override** | "I'm filling in (or replacing) a method from the class I extend." |
| **@param / @return** | Comment labels: @param describes an input, @return describes the answer given back. |
| **if / else** | Do something only when a condition is true. |
| **for / while** | Loops: repeat code. |
| **return** | Stop the method here (and give back an answer). |
| **a ? b : c** | Short "if": if `a` is true use `b`, otherwise use `c`. |
| **%** | Remainder after dividing. 7 % 2 = 1. |
| **//** and **/\* \*/** | Comments: notes for humans. The robot ignores them. |
| **interface** | A list of methods a class promises to have. Both turret cameras follow the `TurretCamera` interface, so either one can be plugged in. |
| **implements** | "Follows that interface." `LimelightVision implements TurretCamera`. |
| **@ExportToBlocks** | Makes a Java method show up as a block in the Blocks editor. |
