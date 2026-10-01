// ==============================================================================
// MEDILOCK — Complete Parametric 3D Custom Medical Pill Box Enclosure
// Designed for Team Alpha (Priyanshu Sinha, Raghwan Anwid, Rudrax Bhatt, Ankit Kumar)
// Features:
// - Upper electronics bay for ESP32, 0.96" OLED display, Piezo Buzzer & SG90 Servo
// - 4 Lower medicine compartments (2x2 grid) with wire channels for LEDs & Touch Foil
// - Hinged lid with OLED display aperture and acoustic sound grille
// ==============================================================================

$fn = 40;

box_length = 180.0;
box_width  = 120.0;
box_height = 36.0;
wall_t     = 2.2;
floor_t    = 2.4;
corner_r   = 4.0;

elec_bay_len = 55.0; // Length of top electronics section
comp_len     = (box_length - elec_bay_len - (wall_t * 3)) / 2;
comp_wid     = (box_width - (wall_t * 3)) / 2;

// Rounded cuboid module
module rounded_box(l, w, h, r) {
    translate([r, r, 0])
        minkowski() {
            cube([l - 2*r, w - 2*r, h/2]);
            cylinder(r = r, h = h/2);
        }
}

// 1. Lower Main Chassis
module main_chassis() {
    difference() {
        // Outer shell
        rounded_box(box_length, box_width, box_height, corner_r);
        
        // Electronics Bay Cavity
        translate([wall_t, wall_t, floor_t])
            cube([elec_bay_len, box_width - (2*wall_t), box_height]);
            
        // 4 Pill Compartments
        for (i = [0:1]) {
            for (j = [0:1]) {
                translate([elec_bay_len + (2*wall_t) + i*(comp_len + wall_t), wall_t + j*(comp_wid + wall_t), floor_t])
                    cube([comp_len, comp_wid, box_height]);
            }
        }
        
        // USB-C / Micro-USB port cutout on side of electronics bay
        translate([-1, (box_width/2) - 6, floor_t + 4])
            cube([wall_t + 2, 12, 7]);
            
        // Internal wire pass-through holes between electronics bay and pill compartments
        for (j = [0:1]) {
            translate([elec_bay_len + wall_t - 1, wall_t + 10 + j*(comp_wid + wall_t), floor_t + 2])
                cube([wall_t + 2, 8, 5]);
        }
    }
    
    // Internal ESP32 Mounting Standoffs (4x M2.5) in Electronics Bay
    translate([wall_t + 8, wall_t + 10, floor_t])
        cylinder(r = 3.0, h = 4.0);
    translate([wall_t + 48, wall_t + 10, floor_t])
        cylinder(r = 3.0, h = 4.0);
    translate([wall_t + 8, box_width - wall_t - 10, floor_t])
        cylinder(r = 3.0, h = 4.0);
    translate([wall_t + 48, box_width - wall_t - 10, floor_t])
        cylinder(r = 3.0, h = 4.0);
}

// 2. Top Snap-Fit / Hinged Lid
module top_lid() {
    lid_thick = 2.4;
    difference() {
        rounded_box(box_length, box_width, lid_thick, corner_r);
        
        // 0.96" OLED Display Bezel Window (27mm x 15mm)
        translate([wall_t + 14, (box_width/2) - 13.5, -1])
            cube([27, 15, lid_thick + 2]);
            
        // Buzzer Acoustic Grille Slots
        for (k = [-2:2]) {
            translate([wall_t + 36, (box_width/2) + (k * 4), -1])
                cube([10, 2.0, lid_thick + 2]);
        }
    }
    
    // Inner lip for secure snap-fit retention
    translate([wall_t + 0.3, wall_t + 0.3, -2.0])
    difference() {
        cube([box_length - (2*wall_t) - 0.6, box_width - (2*wall_t) - 0.6, 2.0]);
        translate([1.5, 1.5, -0.5])
            cube([box_length - (2*wall_t) - 3.6, box_width - (2*wall_t) - 3.6, 3.0]);
    }
}

// Render main chassis (or separate for printing)
main_chassis();

// Render lid shifted aside for slicing
translate([0, box_width + 15, 0])
    top_lid();
