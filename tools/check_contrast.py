import math

def srgb_to_linear(c):
    c = c / 255.0
    if c <= 0.04045:
        return c / 12.92
    else:
        return math.pow((c + 0.055) / 1.055, 2.4)

def luminance(r, g, b):
    return 0.2126 * srgb_to_linear(r) + 0.7152 * srgb_to_linear(g) + 0.0722 * srgb_to_linear(b)

def contrast_ratio(rgb1, rgb2):
    l1 = luminance(*rgb1)
    l2 = luminance(*rgb2)
    bright = max(l1, l2)
    dark = min(l1, l2)
    return (bright + 0.05) / (dark + 0.05)

themes = {
    "Obsidian Dark (bg #05070B)": (5, 7, 11),
    "Obsidian Surface (surface #0D111A)": (13, 17, 26),
    "Frost Light (bg #F4F6F9)": (244, 246, 249),
    "Frost Surface (surface #FFFFFF)": (255, 255, 255)
}

texts = {
    "Primary Text Dark (#FFFFFF)": (255, 255, 255),
    "Secondary Text Dark (#DBE6FF)": (219, 230, 255),
    "Muted Text Dark (#94A3B8)": (148, 163, 184),
    "Primary Text Light (#0F172A)": (15, 23, 42),
    "Volt Accent (#00F0FF)": (0, 240, 255),
    "Copper Accent (#F59E0B)": (245, 158, 11),
    "Danger Red (#EF4444)": (239, 68, 68),
    "Ok Green (#10B981)": (16, 185, 129),
}

print("=== WCAG AA CONTRAST RATIO AUDIT (Target >= 4.5:1 for body text) ===")
for t_name, t_rgb in themes.items():
    print(f"\nTheme: {t_name}")
    for tx_name, tx_rgb in texts.items():
        ratio = contrast_ratio(t_rgb, tx_rgb)
        status = "PASS (AA)" if ratio >= 4.5 else ("PASS (Large)" if ratio >= 3.0 else "FAIL")
        print(f"  {tx_name}: {ratio:.2f}:1 -> {status}")
