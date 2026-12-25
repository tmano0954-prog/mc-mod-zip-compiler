package com.prsigns;

/** Which signs accept text, where it goes (on the 256x256 texture), and the default colour. */
public final class Editable {
    /** Word plaques: name, x, y, width, height, text colour, background to paint over the old word. */
    private static final Object[][] WORDS = {
        {"alterna_white", 16, 13, 224, 100, 0, 0xFFFFFF},
        {"alterna_blue", 16, 13, 224, 100, 1, 0x003F87},
        {"alterna_yellow", 16, 13, 224, 99, 4, 0x002F6C},
        {"comercial_white", 16, 13, 224, 100, 0, 0xFFFFFF},
        {"comercial_blue", 16, 13, 224, 100, 1, 0x003F87},
        {"comercial_yellow", 16, 13, 224, 99, 4, 0x002F6C},
        {"derivacion_white", 16, 13, 224, 100, 0, 0xFFFFFF},
        {"derivacion_blue", 16, 13, 224, 100, 1, 0x003F87},
        {"derivacion_yellow", 16, 13, 224, 99, 4, 0x002F6C},
        {"conector_white", 16, 13, 224, 100, 0, 0xFFFFFF},
        {"conector_blue", 16, 13, 224, 100, 1, 0x003F87},
        {"conector_yellow", 16, 13, 224, 99, 4, 0x002F6C},
        {"futura_white", 16, 13, 224, 100, 0, 0xFFFFFF},
        {"futura_blue", 16, 13, 224, 100, 1, 0x003F87},
        {"futura_yellow", 16, 13, 224, 99, 4, 0x002F6C},
        {"historico_white", 16, 13, 224, 100, 0, 0xFFFFFF},
        {"historico_blue", 16, 13, 224, 100, 1, 0x003F87},
        {"historico_yellow", 16, 13, 224, 99, 4, 0x002F6C},
        {"circular_white", 16, 13, 224, 100, 0, 0xDDDDDD},
        {"circular_blue", 16, 13, 224, 100, 1, 0x003F87},
        {"circular_yellow", 16, 13, 224, 99, 4, 0x586547},
        {"vieja_white", 16, 13, 224, 100, 0, 0xFFFFFF},
        {"vieja_blue", 16, 13, 224, 100, 1, 0x003F87},
        {"vieja_yellow", 16, 13, 224, 99, 4, 0x002F6C},
        {"circular_panoramica_white", 16, 13, 224, 162, 0, 0xFFFFFF},
        {"circular_panoramica_blue", 16, 13, 224, 162, 1, 0x003882},
        {"circular_panoramica_yellow", 16, 13, 224, 162, 4, 0x002F6C},
        {"norte_white", 16, 143, 224, 100, 0, 0xFFFFFF},
        {"norte_blue", 16, 143, 224, 100, 1, 0x003F87},
        {"norte_yellow", 16, 144, 224, 99, 4, 0x002F6C},
        {"sur_white", 16, 143, 224, 100, 0, 0xFFFFFF},
        {"sur_blue", 16, 143, 224, 100, 1, 0x003F87},
        {"sur_yellow", 16, 144, 224, 99, 4, 0x002F6C},
        {"este_white", 16, 143, 224, 100, 0, 0xFFFFFF},
        {"este_blue", 16, 143, 224, 100, 1, 0x003F87},
        {"este_yellow", 16, 144, 224, 99, 4, 0x002F6C},
        {"oeste_white", 16, 143, 224, 100, 0, 0xFFFFFF},
        {"oeste_blue", 16, 143, 224, 100, 1, 0x003F87},
        {"oeste_yellow", 16, 144, 224, 99, 4, 0x002F6C},
        {"izquierda", 16, 13, 224, 79, 0, 0xFFCD00},
        {"desvio", 16, 13, 224, 99, 0, 0xDD7500},
    };

    private static Object[] word(String name) {
        for (Object[] row : WORDS) {
            if (row[0].equals(name)) return row;
        }
        return null;
    }

    /** Colour painted behind typed text so it replaces what was there, or -1 for blank signs. */
    private static int cover(String name) {
        Object[] row = word(name);
        if (row != null) return (Integer) row[6];
        return band(name) ? 0xFFFFFF : -1;
    }

    /** Picture signs have no blank space: typed text goes on a white strip along the bottom. */
    private static boolean band(String name) {
        for (String other : new String[] {"autopistas", "ruta_panoramica", "solo_peaje", "vehiculos_peaje",
                "carril_exclusivo", "tsunami_ruta", "tsunami_peligro", "salida_izquierda", "salida_derecha",
                "ruta_hm", "prohibido_hm", "hospital"}) {
            if (other.equals(name)) return true;
        }
        return false;
    }

    public static int[] area(String name) {
        int white = 1, black = 0, yellow = 4;
        if (name.equals("shield_blue")) return new int[] {40, 55, 176, 100, white};
        if (name.equals("shield_white_black")) return new int[] {45, 60, 166, 95, black};
        if (name.equals("county_pentagon")) return new int[] {45, 70, 166, 110, yellow};
        if (name.equals("circle")) return new int[] {48, 70, 160, 116, black};
        if (name.equals("shield_puerto_rico")) return new int[] {45, 108, 166, 90, black};
        if (name.equals("shield_white_wide")) return new int[] {40, 68, 176, 95, black};
        if (name.startsWith("shield_blue_wide")) return new int[] {40, 68, 176, 95, white};
        if (name.equals("bosque_nacional")) return new int[] {45, 30, 166, 95, white};
        if (name.equals("velocidad_maxima")) return new int[] {60, 186, 136, 56, black};
        // kilometre posts: the area for the stacked whole number
        if (name.equals("km_3_decimal")) return new int[] {108, 42, 40, 138, white};
        if (name.equals("km_2_decimal")) return new int[] {102, 58, 53, 114, white};
        if (name.equals("km_2")) return new int[] {100, 80, 60, 154, white};
        if (name.equals("km_1_decimal")) return new int[] {95, 77, 67, 65, white};
        if (name.equals("km_1")) return new int[] {85, 120, 86, 102, white};
        if (name.equals("autopista_circle")) return new int[] {52, 134, 152, 90, black};
        if (name.equals("county_pentagon_wide")) return new int[] {55, 80, 146, 96, yellow};
        Object[] row = word(name);
        if (row != null) {
            return new int[] {(Integer) row[1], (Integer) row[2], (Integer) row[3], (Integer) row[4], (Integer) row[5]};
        }
        if (band(name)) return new int[] {24, 188, 208, 52, black};
        return null;
    }

    /** Where the player's toll logo goes, as {x, y, width, height}, or null. */
    public static int[] logo(String name) {
        if (name.equals("solo_peaje")) return new int[] {22, 128, 213, 96};
        if (name.equals("vehiculos_peaje")) return new int[] {78, 71, 101, 38};
        if (name.equals("velocidad_maxima")) return new int[] {51, 21, 154, 50};
        return null;
    }

    /** Draws typed text on a sign; kilometre posts stack one digit per line, with any decimal below. */
    public static void draw(String name, String text, int font, int color, float stretch, float spacing,
            int weight) {
        int[] a = area(name);
        if (a == null || text.isEmpty()) return;
        int cover = cover(name);
        if (cover >= 0) GuideDraw.cover(cover, a);
        if (!name.startsWith("km_")) {
            SignText.draw(text, font, color, a, stretch, spacing, weight);
            return;
        }
        String[] part = text.split("\\.", 2);
        int designed = name.startsWith("km_3") ? 3 : name.startsWith("km_2") ? 2 : 1;
        int slots = Math.max(designed, part[0].length());
        int slot = a[3] / slots;
        int start = a[1] + (slots - part[0].length()) * slot / 2;
        for (int i = 0; i < part[0].length(); i++) {
            SignText.draw(part[0].substring(i, i + 1), font, color,
                    new int[] {a[0], start + i * slot, a[2], slot, a[4]}, stretch, spacing, weight);
        }
        if (part.length > 1 && name.endsWith("decimal")) {
            int y = name.startsWith("km_3") ? 204 : name.startsWith("km_2") ? 190 : 172;
            int h = name.startsWith("km_3") ? 44 : name.startsWith("km_2") ? 55 : 65;
            SignText.draw("." + part[1], font, color, new int[] {a[0], y, a[2], h, a[4]}, stretch, spacing,
                    weight);
        }
    }
}
