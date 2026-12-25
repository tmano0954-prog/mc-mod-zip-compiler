package com.prsigns;

/** 5x7 dot-matrix letters. Each character is 7 rows of 5 bits, two hex digits per row. */
public final class LedFont {
    private static final String CHARS = "0123456789$.:-ABCDEFGHIJKLMNOPQRSTUVWXYZ/!+?%";
    private static final String[] ROWS = {
        "0E11131519110E", "040C040404040E", "0E11010204081F", "1F02040201110E", "02060A121F0202",
        "1F101E0101110E", "0608101E11110E", "1F010204080808", "0E11110E11110E", "0E11110F01020C",
        "040F140E051E04", "00000000000C0C", "000C0C000C0C00", "0000001F000000",
        "0E11111F111111", "1E11111E11111E", "0E11101010110E", "1C12111111121C", "1F10101E10101F",
        "1F10101E101010", "0E11101713110F", "1111111F111111", "0E04040404040E", "0702020202120C",
        "11121418141211", "1010101010101F", "111B1515111111", "11111915131111", "0E11111111110E",
        "1E11111E101010", "0E11111115120D", "1E11111E141211", "0F10100E01011E", "1F040404040404",
        "1111111111110E", "11111111110A04", "1111111515150A", "11110A040A1111", "1111110A040404",
        "1F01020408101F",
        "01020204080810", "04040404040004", "0004041F040400", "0E110102040004", "19190204081313"};

    public static boolean lit(char c, int col, int row) {
        char up = Character.toUpperCase(c);
        int accent = "ÁÉÍÓÚÜÑ".indexOf(up);
        if (accent >= 0) up = "AEIOUUN".charAt(accent);
        int i = CHARS.indexOf(up);
        if (i < 0) return false;
        return (Integer.parseInt(ROWS[i].substring(row * 2, row * 2 + 2), 16) >> (4 - col) & 1) != 0;
    }
}
