# MEDILOCK — 100% Screw-less 3D Printing & Assembly Guide: Motorized SG90 Servo Latch

This design has been engineered to be **100% tool-less and screw-less**. It uses **press-fit sockets**, **snap-fit retention clips**, and **double-sided tape**. No screws or fasteners are needed.

---

## 1. 3D Print Bill of Materials (STL Files)

All printable parts are located in the `cad/` directory:

| Component | File | Fastening Method | Print Time |
| :--- | :--- | :--- | :--- |
| **Servo Latch Arm** | `cad/medilock_servo_latch_arm.stl` | **Press-fit keyway** over standard white SG90 horn | ~12 mins |
| **Lid Catch Strike Plate** | `cad/medilock_lid_catch_plate.stl` | **Double-sided tape / glue** on lid underside | ~8 mins |
| **SG90 Divider Mount** | `cad/medilock_sg90_divider_mount.stl` | **Snap-fit clips** over motor ears + **U-clip** on wall | ~22 mins |

---

## 2. How the 100% Screw-less Assembly Works

```
              ┌─────────────────────────────────────────────────┐
              │           ACRYLIC BOX LID (Clear Top)           │
              └────────────────────────┬────────────────────────┘
                                       │ (Double-sided tape or drop of glue)
              ┌────────────────────────▼────────────────────────┐
              │   Part 2: LID CATCH STRIKE PLATE                │
              └────────────────────────▲────────────────────────┘
                                       │ 
                              [ LOCKS / UNLOCKS ]
                                       │
              ┌────────────────────────▼────────────────────────┐
              │   Part 1: SERVO LATCH HOOK ARM                  │
              │   (Press-fits tightly over white plastic horn)  │
              └────────────────────────┬────────────────────────┘
                                       │ (Spline friction press-fit onto motor shaft)
              ┌────────────────────────▼────────────────────────┐
              │        SG90 MICRO SERVO MOTOR (9g)              │
              └────────────────────────┬────────────────────────┘
                                       │ (Snaps into place past spring retaining clips)
              ┌────────────────────────▼────────────────────────┐
              │   Part 3: SG90 DIVIDER MOUNT BRACKET            │
              └────────────────────────┬────────────────────────┘
                                       │ (Pushes directly onto acrylic wall divider)
              ┌────────────────────────▼────────────────────────┐
              │      ACRYLIC PILL BOX INTERNAL DIVIDER WALL     │
              └─────────────────────────────────────────────────┘
```

---

## 3. Step-by-Step Screw-less Assembly Instructions

### Step 1: Pre-Center the Servo to 0° (Locked)
- Plug the servo's brown/red/orange wires into your microcontroller (or a 5V supply and PWM pin).
- Send the `0°` position command so the servo rotates to its locked baseline.

### Step 2: Assemble the Latch Arm (Zero Screws)
1. Take the standard single-arm white plastic horn that came inside the SG90 bag.
2. Press the white horn directly into the molded bottom pocket of **`cad/medilock_servo_latch_arm.stl`**. 
   - The printed part has an internal keyway slot that locks around the horn arm.
   - When the horn turns, the latch arm turns with zero play.
3. Push the assembled horn + arm onto the servo's toothed brass/nylon output shaft until fully seated.

### Step 3: Snap the SG90 Motor into the Bracket (Zero Screws)
1. Push the SG90 servo body down into **`cad/medilock_sg90_divider_mount.stl`**.
2. The top retention lips on the bracket will spring slightly outward and **click/snap over the mounting ears** of the servo, locking it securely in place.
3. Feed the servo cable through the bottom wire opening.

### Step 4: Mount to the Box Divider Wall
1. Push the U-channel on the back of the bracket down over the **2.0mm acrylic divider wall** of the pill box.
2. It holds itself tightly with friction.

### Step 5: Mount the Lid Strike Plate
1. Place a piece of double-sided tape (or a drop of glue) on the back of **`cad/medilock_lid_catch_plate.stl`**.
2. With the servo at 0° (locked), close the lid and press the plate against the underside of the lid so it hooks firmly onto the latch tooth.

---

## 4. Recommended Slicer Settings

- **Layer Height**: `0.16 mm` (Recommended for smooth press-fit tolerances)
- **Walls / Perimeters**: `4`
- **Infill**: `45% – 50%` (Gyroid or Grid)
- **Supports**: None needed when printed flat
- **Material**: PLA, PLA+, or PETG
