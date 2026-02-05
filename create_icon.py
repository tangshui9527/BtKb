# Create a simple modern icon
from PIL import Image, ImageDraw
import os

# Create a new 512x512 icon
size = 512
img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
draw = ImageDraw.Draw(img)

# Draw a circular background with gradient
center = size // 2
radius = size // 2 - 20

# Create gradient
for i in range(radius):
    color_val = int(66 + (100 * i / radius))  # Blue gradient
    draw.ellipse([center - radius + i, center - radius + i,
                 center + radius - i, center + radius - i],
                fill=(0, int(133 * (i / radius)), color_val, 255))

# Draw keyboard shape
keyboard_width = 320
keyboard_height = 200
keyboard_x = (size - keyboard_width) // 2
keyboard_y = (size - keyboard_height) // 2 + 20

# Draw keyboard base
draw.rounded_rectangle([keyboard_x, keyboard_y,
                       keyboard_x + keyboard_width, keyboard_y + keyboard_height],
                      radius=20, fill=(255, 255, 255, 240))

# Draw keys
key_size = 25
key_margin = 8
keys_per_row = 12
start_key_x = keyboard_x + 30
start_key_y = keyboard_y + 30

# Draw first row of keys (QWERTY row)
for i in range(keys_per_row):
    key_x = start_key_x + i * (key_size + key_margin)
    draw.rounded_rectangle([key_x, start_key_y,
                           key_x + key_size, start_key_y + key_size],
                          radius=5, fill=(200, 200, 200))

# Draw second row
for i in range(keys_per_row):
    key_x = start_key_x + i * (key_size + key_margin)
    key_y = start_key_y + key_size + key_margin + 5
    draw.rounded_rectangle([key_x, key_y,
                           key_x + key_size, key_y + key_size],
                          radius=5, fill=(200, 200, 200))

# Draw spacebar at bottom
spacebar_width = 150
spacebar_x = (size - spacebar_width) // 2
spacebar_y = start_key_y + 2 * (key_size + key_margin) + 10
draw.rounded_rectangle([spacebar_x, spacebar_y,
                       spacebar_x + spacebar_width, spacebar_y + key_size],
                      radius=8, fill=(180, 180, 180))

# Save to xxxhdpi (highest density)
os.makedirs('/Users/tangshui/Desktop/p2pBoard/app/src/main/res/mipmap-xxxhdpi', exist_ok=True)
img.save('/Users/tangshui/Desktop/p2pBoard/app/src/main/res/mipmap-xxxhdpi/ic_launcher.png', 'PNG')
print("Created xxxhdpi icon")

# Create smaller versions
sizes = {
    'mipmap-mdpi': 48,
    'mipmap-hdpi': 72,
    'mipmap-xhdpi': 96,
    'mipmap-xxhdpi': 144,
}

for folder, icon_size in sizes.items():
    small_img = img.resize((icon_size, icon_size), Image.LANCZOS)
    os.makedirs(f'/Users/tangshui/Desktop/p2pBoard/app/src/main/res/{folder}', exist_ok=True)
    small_img.save(f'/Users/tangshui/Desktop/p2pBoard/app/src/main/res/{folder}/ic_launcher.png', 'PNG')
    print(f"Created {folder} icon ({icon_size}x{icon_size})")
