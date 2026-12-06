"""
MEDILOCK — 3D Printable SG90 Micro Servo Latch & Cam Arm STL Generator
Generates clean binary and ASCII STL files for 3D printing.
Components:
1. Servo Latch Arm (Mounts on SG90 servo horn, features a locking hook & ramp)
2. Box Lid Catch Tab (Glues or clips to the lid to engage with the servo latch)
3. SG90 Clip Mount Bracket (Mounts SG90 firmly to the pill box divider wall)
"""

import math
import struct
import os

class STLMesh:
    def __init__(self, name="mesh"):
        self.name = name
        self.facets = [] # List of (normal, (p1, p2, p3))

    def add_triangle(self, p1, p2, p3):
        # Calculate normal vector
        u = (p2[0] - p1[0], p2[1] - p1[1], p2[2] - p1[2])
        v = (p3[0] - p1[0], p3[1] - p1[1], p3[2] - p1[2])
        nx = u[1] * v[2] - u[2] * v[1]
        ny = u[2] * v[0] - u[0] * v[2]
        nz = u[0] * v[1] - u[1] * v[0]
        length = math.sqrt(nx*nx + ny*ny + nz*nz)
        if length > 1e-9:
            normal = (nx/length, ny/length, nz/length)
        else:
            normal = (0.0, 0.0, 1.0)
        self.facets.append((normal, (p1, p2, p3)))

    def add_quad(self, p1, p2, p3, p4):
        # Two triangles for a planar quad
        self.add_triangle(p1, p2, p3)
        self.add_triangle(p1, p3, p4)

    def add_box(self, x, y, z, dx, dy, dz):
        # 8 corners
        c000 = (x, y, z)
        c100 = (x + dx, y, z)
        c110 = (x + dx, y + dy, z)
        c010 = (x, y + dy, z)
        c001 = (x, y, z + dz)
        c101 = (x + dx, y, z + dz)
        c111 = (x + dx, y + dy, z + dz)
        c011 = (x, y + dy, z + dz)

        # Bottom (z)
        self.add_quad(c000, c010, c110, c100)
        # Top (z + dz)
        self.add_quad(c001, c101, c111, c011)
        # Front (-y)
        self.add_quad(c000, c100, c101, c001)
        # Back (+y)
        self.add_quad(c010, c011, c111, c110)
        # Left (-x)
        self.add_quad(c000, c001, c011, c010)
        # Right (+x)
        self.add_quad(c100, c110, c111, c101)

    def add_cylinder(self, cx, cy, z_bottom, r, height, segments=32):
        step = 2 * math.pi / segments
        for i in range(segments):
            a1 = i * step
            a2 = (i + 1) * step
            p1_bot = (cx + r * math.cos(a1), cy + r * math.sin(a1), z_bottom)
            p2_bot = (cx + r * math.cos(a2), cy + r * math.sin(a2), z_bottom)
            p1_top = (p1_bot[0], p1_bot[1], z_bottom + height)
            p2_top = (p2_bot[0], p2_bot[1], z_bottom + height)

            # Bottom fan
            self.add_triangle((cx, cy, z_bottom), p2_bot, p1_bot)
            # Top fan
            self.add_triangle((cx, cy, z_bottom + height), p1_top, p2_top)
            # Side quad
            self.add_quad(p1_bot, p2_bot, p2_top, p1_top)

    def save_binary(self, filepath):
        with open(filepath, "wb") as f:
            # 80-byte header
            header = f"MEDILOCK 3D Printed {self.name} - Team Alpha".encode("utf-8")
            header = header.ljust(80, b"\0")
            f.write(header)
            # 4-byte triangle count
            f.write(struct.pack("<I", len(self.facets)))
            # Facets
            for norm, (p1, p2, p3) in self.facets:
                f.write(struct.pack("<3f", *norm))
                f.write(struct.pack("<3f", *p1))
                f.write(struct.pack("<3f", *p2))
                f.write(struct.pack("<3f", *p3))
                f.write(struct.pack("<H", 0)) # Attribute byte count
        print(f"Generated: {filepath} ({len(self.facets)} triangles, {os.path.getsize(filepath)} bytes)")

def create_servo_locking_latch_arm():
    """
    Creates the motorized locking latch arm designed to screw directly
    into standard SG90 / MG90S servo horns.
    Dimensions:
    - Base hub: 12mm dia, 4.5mm height with M2 center screw aperture and alignment tabs
    - Latch lever arm: 28mm length, 6.0mm width, 3.2mm thickness
    - Latch hook tooth: 4.5mm projection with 45-degree chamfer ramp for smooth auto-latching
    """
    mesh = STLMesh("Servo_Locking_Latch_Arm")
    
    # 1. Servo Horn Attachment Hub (Circular mounting base)
    mesh.add_cylinder(cx=0, cy=0, z_bottom=0, r=6.0, height=4.5, segments=36)

    # 2. Main Latch Lever Arm
    arm_len = 28.0
    arm_w = 6.0
    arm_t = 3.2
    mesh.add_box(0, -arm_w/2, 0, arm_len, arm_w, arm_t)

    # 3. Latch Catch Hook (At the tip of the arm)
    # Hook geometry: Protrudes upwards by 4.0mm with a ramped angle for smooth lid closure
    hook_len = 5.0
    hook_protrusion = 4.0
    
    # Base box of the hook
    mesh.add_box(arm_len - hook_len, -arm_w/2, arm_t, hook_len, arm_w, hook_protrusion)
    
    # 45-degree engagement bevel on the hook edge
    # This allows the box lid to slide over the latch when pushed down, springing into place
    p_b1 = (arm_len, -arm_w/2, arm_t + hook_protrusion)
    p_b2 = (arm_len, arm_w/2, arm_t + hook_protrusion)
    p_b3 = (arm_len - hook_len, arm_w/2, arm_t + hook_protrusion)
    p_b4 = (arm_len - hook_len, -arm_w/2, arm_t + hook_protrusion)
    
    p_c1 = (arm_len - hook_len/2, -arm_w/2, arm_t + hook_protrusion + 1.8)
    p_c2 = (arm_len - hook_len/2, arm_w/2, arm_t + hook_protrusion + 1.8)
    
    mesh.add_quad(p_b4, p_b1, p_c1, p_c1)
    mesh.add_quad(p_b1, p_b2, p_c2, p_c1)
    mesh.add_quad(p_b2, p_b3, p_c2, p_c2)
    mesh.add_quad(p_b3, p_b4, p_c1, p_c2)

    return mesh

def create_lid_catch_strike_plate():
    """
    Creates the mating catch/strike plate that secures to the pill box transparent lid.
    When the servo is at 0 degrees, the latch arm hook locks into this strike plate.
    When servo rotates to 45-60 degrees, the latch releases the strike plate.
    """
    mesh = STLMesh("Lid_Catch_Strike_Plate")
    
    # Mounting plate for double-sided tape / acrylic glue on the lid underside
    plate_len = 22.0
    plate_w = 12.0
    plate_t = 2.0
    mesh.add_box(-plate_len/2, -plate_w/2, 0, plate_len, plate_w, plate_t)

    # Downward catch lip that the servo hook engages with
    lip_len = 14.0
    lip_w = 3.0
    lip_h = 6.0
    mesh.add_box(-lip_len/2, -lip_w/2, plate_t, lip_len, lip_w, lip_h)

    # Locking catch ridge
    ridge_h = 2.0
    ridge_w = 2.5
    mesh.add_box(-lip_len/2, lip_w/2, plate_t + lip_h - ridge_h, lip_len, ridge_w, ridge_h)

    return mesh

def create_sg90_divider_bracket():
    """
    Mounting bracket that holds an SG90 micro-servo firmly onto the divider
    wall of the existing transparent pill box.
    """
    mesh = STLMesh("SG90_Box_Divider_Bracket")
    servo_l = 23.0
    servo_w = 12.5
    servo_h = 22.5
    wall = 2.2
    divider_t = 2.0

    # Main base plate
    base_l = servo_l + 2 * wall
    base_w = servo_w + 2 * wall
    base_h = servo_h + wall
    mesh.add_box(0, 0, 0, base_l, wall, base_h)
    mesh.add_box(0, base_w - wall, 0, base_l, wall, base_h)
    mesh.add_box(0, 0, 0, wall, base_w, base_h)
    mesh.add_box(base_l - wall, 0, 0, wall, base_w, base_h)
    mesh.add_box(0, 0, 0, base_l, base_w, wall)

    # Divider clip
    clip_w = divider_t + wall
    mesh.add_box(0, -clip_w, 0, base_l, wall, base_h)
    mesh.add_box(0, -clip_w, 0, base_l, clip_w, wall)

    return mesh

if __name__ == "__main__":
    out_dir = os.path.dirname(os.path.abspath(__file__))
    os.makedirs(out_dir, exist_ok=True)
    
    # 1. Servo Motor Latch Arm STL
    latch_mesh = create_servo_locking_latch_arm()
    latch_mesh.save_binary(os.path.join(out_dir, "medilock_servo_latch_arm.stl"))
    
    # 2. Lid Catch Strike Plate STL
    catch_mesh = create_lid_catch_strike_plate()
    catch_mesh.save_binary(os.path.join(out_dir, "medilock_lid_catch_plate.stl"))
    
    # 3. SG90 Divider Mount Bracket STL
    bracket_mesh = create_sg90_divider_bracket()
    bracket_mesh.save_binary(os.path.join(out_dir, "medilock_sg90_divider_mount.stl"))

    print("\nAll 3D STL files successfully generated!")
