package com.reiko.cars.wheels;

/** The letters that go round the side of a tire, or are cut into metal, seven squares high: the same ones as on the signs that come with the mod. */
public final class WheelLetters {
    public static final int HEIGHT = 7;
    private static final String HAVE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-!.&'/";
    /** How many squares wide each is. */
    private static final String WIDE = "555555553555555555555555555355555555311515";
    /** Each one's rows from the top, a figure in base 32 for each: its squares from the left are the bits from the highest. */
    private static final String[] ROWS = {
        "ehhvhhh", "uhhuhhu", "fgggggf", "uhhhhhu", "vgguggv", "vgguggg", "fggjhhf", "hhhvhhh", "7222227", "72222ic", "hikokih", "ggggggv", "hrllhhh",
        "hplljhh", "ehhhhhe", "uhhuggg", "ehhhlid", "uhhukih", "fgge11u", "v444444", "hhhhhhe", "hhhhha4", "hhhllrh", "hha4ahh", "hha4444", "v1248gv",
        "ehjlphe", "2622227", "eh168gv", "u11e11u", "iiiv222", "vgu11he", "egguhhe", "v124444", "ehhehhe", "ehhf11e", "0007000", "1111101", "0000001",
        "cik8lid", "1100000", "11248gg"};
    /** Room for a space. */
    private static final int SPACE = 3;

    private WheelLetters() {
    }

    public static boolean has(char letter) {
        return letter == ' ' || HAVE.indexOf(letter) >= 0;
    }

    private static int width(char letter) {
        int at = HAVE.indexOf(letter);
        return at < 0 ? SPACE : WIDE.charAt(at) - '0';
    }

    /** How many squares {@code text} takes, with one between each letter and the next. */
    public static int width(String text) {
        int width = Math.max(0, text.length() - 1);
        for (int i = 0; i < text.length(); i++) {
            width += width(text.charAt(i));
        }
        return width;
    }

    /** Whether the square {@code x} across and {@code y} down is part of {@code text}. */
    public static boolean is(String text, int x, int y) {
        if (x < 0 || y < 0 || y >= HEIGHT) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            int width = width(text.charAt(i));
            if (x < width) {
                int at = HAVE.indexOf(text.charAt(i));
                return at >= 0 && (Character.digit(ROWS[at].charAt(y), 32) >> width - 1 - x & 1) != 0;
            }
            x -= width + 1;
            if (x < 0) {
                return false;
            }
        }
        return false;
    }
}
