// ==============================================================================
// MEDILOCK — 3D Printable SG90 Micro Servo Mount & Lid Pushrod Linkage
// Designed for Team Alpha (Priyanshu Sinha, Raghwan Anwid, Rudrax Bhatt, Ankit Kumar)
// Compatible with: Standard 9g SG90 / MG90S Micro Servo
// Mounts onto the divider wall of the existing transparent plastic pill box.
// ==============================================================================

$fn = 60;

// Dimensions for standard SG90 9g Servo
servo_width = 12.5;
servo_length = 23.0;
servo_depth = 22.5;
wall_thick = 2.5;
box_divider_thick = 2.0;

module servo_mount_bracket() {
    difference() {
        // Outer housing block
        cube([servo_length + (wall_thick * 2), servo_width + (wall_thick * 2), servo_depth + wall_thick], center = false);
        
        // Inner cavity for SG90 servo body
        translate([wall_thick, wall_thick, wall_thick])
            cube([servo_length + 0.4, servo_width + 0.4, servo_depth + 5]);
            
        // Wire exit slot at the bottom
        translate([wall_thick + 4, -1, wall_thick])
            cube([6, wall_thick + 2, 8]);
            
        // M2 mounting screw holes
        translate([wall_thick - 1.5, (servo_width + wall_thick*2)/2, servo_depth - 4])
            rotate([0, 90, 0])
                cylinder(r = 1.0, h = servo_length + wall_thick*3);
    }
    
    // Clip to clamp onto the existing plastic box divider wall
    translate([0, -(box_divider_thick + wall_thick), 0])
    difference() {
        cube([servo_length + (wall_thick * 2), box_divider_thick + wall_thick, servo_depth + wall_thick]);
        translate([-1, wall_thick, -1])
            cube([servo_length + (wall_thick * 2) + 2, box_divider_thick, servo_depth + wall_thick + 2]);
    }
}

// 3D Printable Curved Pushrod Cam Arm (Attaches to Servo Horn to lift the lid)
module lid_pushrod_arm() {
    arm_length = 45.0; // Distance to push lid open ~50 degrees
    arm_width = 7.0;
    arm_thick = 3.0;
    
    difference() {
        union() {
            // Main lifting lever
            cube([arm_length, arm_width, arm_thick]);
            // Rounded contact pad for smooth sliding against transparent lid
            translate([arm_length, arm_width/2, 0])
                cylinder(r = arm_width/2, h = arm_thick);
            // Servo horn mounting hub
            cylinder(r = 6.0, h = arm_thick + 2.0);
        }
        
        // Center screw hole for servo gear spline (M2)
        translate([0, 0, -1])
            cylinder(r = 1.2, h = arm_thick + 4);
            
        // Horn alignment pin holes (spaced 4mm from center)
        translate([4, 0, -1])
            cylinder(r = 0.8, h = arm_thick + 4);
        translate([-4, 0, -1])
            cylinder(r = 0.8, h = arm_thick + 4);
    }
}

// Render both parts side by side for simultaneous 3D printing
translate([0, 0, 0])
    servo_mount_bracket();

translate([40, 15, 0])
    lid_pushrod_arm();
