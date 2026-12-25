package com.prsigns;

/** Puerto Rico banner presets. "|" leaves a gap for an arrow or, on SOLO, the toll logo. */
public final class Banners {
    public static final String[] TEXT = {"PEAJE", "IZQUIERDA", "DERECHA", "SOLO|SALIDA", "PRÓXIMA SALIDA",
            "VIOLADORES SERÁN MULTADOS", "CARRIL EXPRESO", "SOLO|", "INCLUYE PEAJE TDA BAJA", "SALIDA", "DESVÍO",
            "CERRADO"};
    /** Background colour of each, as RGB. */
    public static final int[] FILL = {0xFFCD00, 0xFFCD00, 0xFFCD00, 0xFFCD00, 0x007852, 0xFFFFFF, 0x007852,
            0x8E2B72, 0xFFFFFF, 0x007852, 0xFF8200, 0xBF0A30};
    /** Index of the text colour in SignColors. */
    public static final int[] INK = {0, 0, 0, 0, 1, 0, 1, 1, 0, 1, 0, 1};
}
