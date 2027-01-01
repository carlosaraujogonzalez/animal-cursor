package com.animalcursor;

// Body and stripe colors shared by the desktop pet and the coat selector.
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
}
