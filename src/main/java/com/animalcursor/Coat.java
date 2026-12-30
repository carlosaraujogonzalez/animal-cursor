package com.animalcursor;

// Recolor fur by its original warm hues, keeping highlights, cheeks and white patches.
enum Coat {
    GINGER("Naranja", 0xffb56e, 0xee7737),
    BLUE("Azul ruso", 0x889eba, 0x6a7d97),
    CREAM("Británico crema", 0xffe6bc, 0xe7ba82),
    SILVER("Atigrado plata", 0xd5d6db, 0x7d7e8b),
    SMOKE("Esmoquin", 0x575361, 0x474350);

    final String label;
    final int base, stripe;

    Coat(String label, int base, int stripe) {
        this.label = label;
        this.base = base;
        this.stripe = stripe;
    }

    static Coat from(String value) {
        for (Coat coat : values()) if (coat.name().equals(value)) return coat;
        return GINGER;
    }

    int tint(int pixel) {
        if (this == GINGER || pixel >>> 24 == 0) return pixel;
        int r = pixel >> 16 & 255, g = pixel >> 8 & 255, b = pixel & 255;
        if (r < 130 || r <= g || g-b < 12 || r-b < 38) return pixel;
        double mix = Math.clamp((g-116)/61.0, 0, 1);
        double light = Math.clamp((r-125)/125.0, .12, 1);
        int color = pixel & 0xff000000;
        for (int bit=0; bit<=16; bit+=8) {
            double channel = (stripe >> bit & 255)*(1-mix) + (base >> bit & 255)*mix;
            color |= (int)Math.round(channel*light) << bit;
        }
        return color;
    }
}
