package game;

import java.awt.Color;


public class GameColor {
	public static Color BLACK;
	public static Color DRED;
	public static Color DGREEN;
	public static Color DYELLOW;
	public static Color DBLUE;
	public static Color DMAGENTA;
	public static Color DCYAN;
	public static Color GRAY;

	public static Color DGRAY;
	public static Color RED;
	public static Color GREEN;
	public static Color YELLOW;
	public static Color BLUE;
	public static Color MAGENTA;
	public static Color CYAN;
	public static Color WHITE;

	public static Color WINDOW_BORDER_COLOR = new Color(95, 152, 255);
	public static Color WINDOW_HEADER_BG_COLOR = new Color(6, 74, 217);
	public static Color WINDOW_HEADER_TEXT_COLOR = new Color(255,255,255);
	public static Color WINDOW_CONTENT_BG_COLOR = new Color(231, 224, 198);
	public static Color WINDOW_CONTENT_TEXT_COLOR = new Color(66, 57, 46);

	public static Color transparentize(Color color, int alpha) {
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
	}

	public static final int[] DOS = {
		0x000000, 0x800000, 0x008000, 0x808000, 0x000080, 0x800080, 0x008080, 0xAAAAAA,
		0x555555, 0xFF0000, 0x00FF00, 0xFFFF00, 0x0000FF, 0xFF00FF, 0x00FFFF, 0xFFFFFF
	};
	public static final int[] VGA = {
		0x000000, 0xAA0000, 0x00AA00, 0xAA5500, 0x0000AA, 0xAA00AA, 0x00AAAA, 0xAAAAAA,
		0x555555, 0xFF5555, 0x55FF55, 0xFFFF55, 0x5555FF, 0xFF55FF, 0x55FFFF, 0xFFFFFF
	};
	public static final int[] QBASIC = {
		0x000000, 0xA80000, 0x00A800, 0xA85400, 0x0000A8, 0xA800A8, 0x00A8A8, 0xA8A8A8,
		0x545454, 0xFC5454, 0x54FC54, 0xFCFC54, 0x5454FC, 0xFC54FC, 0x54FCFC, 0xFCFCFC
	};
	public static final int[] CAMPBELL = {
		0x0C0C0C, 0xC50F1F, 0x13A10E, 0xC19C00, 0x0037DA, 0x881798, 0x3A96DD, 0xCCCCCC,
		0x767676, 0xE74856, 0x16C60C, 0xF9F1A5, 0x3B78FF, 0xB4009E, 0x61D6D6, 0xF2F2F2
	};
	public static final int[] XTERM = {
		0x000000, 0xCD0000, 0x00CD00, 0xCDCD00, 0x0000EE, 0xCD00CD, 0x00CDCD, 0xE5E5E5,
		0x7F7F7F, 0xFF0000, 0x00FF00, 0xFFFF00, 0x5C5CFF, 0xFF00FF, 0x00FFFF, 0xFFFFFF
	};
	public static final int[] VSCODE_DARK = {
		0x000000, 0xCD3131, 0x0DBC79, 0xE5E510, 0x2472C8, 0xBC3FBC, 0x11A8CD, 0xE5E5E5,
		0x666666, 0xF14C4C, 0x23D18B, 0xF5F543, 0x3B8EEA, 0xD670D6, 0x29B8DB, 0xE5E5E5
	};
	public static final int[] TANGO = {
		0x2E3436, 0xCC0000, 0x4E9A06, 0xC4A000, 0x3465A4, 0x75507B, 0x06989A, 0xD3D7CF,
		0x555753, 0xEF2929, 0x8AE234, 0xFCE94F, 0x729FCF, 0xAD7FA8, 0x34E2E2, 0xEEEEEC
	};
	public static final int[] SOLARIZED_DARK = {
		0x073642, 0xDC322F, 0x859900, 0xB58900, 0x268BD2, 0xD33682, 0x2AA198, 0xEEE8D5,
		0x002B36, 0xCB4B16, 0x586E75, 0x657B83, 0x839496, 0x6C71C4, 0x93A1A1, 0xFDF6E3
	};
	public static final int[] DRACULA = {
		0x21222C, 0xFF5555, 0x50FA7B, 0xF1FA8C, 0xBD93F9, 0xFF79C6, 0x8BE9FD, 0xF8F8F2,
		0x6272A4, 0xFF6E6E, 0x69FF94, 0xFFFFA5, 0xD6ACFF, 0xFF92DF, 0xA4FFFF, 0xFFFFFF
	};
	public static final int[] GRUVBOX_DARK = {
		0x282828, 0xCC241D, 0x98971A, 0xD79921, 0x458588, 0xB16286, 0x689D6A, 0xA89984,
		0x928374, 0xFB4934, 0xB8BB26, 0xFABD2F, 0x83A598, 0xD3869B, 0x8EC07C, 0xEBDBB2
	};

	// Apply a palette: GameColor.set(GameColor.DRACULA)
	public static void setTheme(int[] palette) {
		BLACK	= new Color(palette[0]);
		DRED	= new Color(palette[1]);
		DGREEN	= new Color(palette[2]);
		DYELLOW	= new Color(palette[3]);
		DBLUE	= new Color(palette[4]);
		DMAGENTA= new Color(palette[5]);
		DCYAN	= new Color(palette[6]);
		GRAY	= new Color(palette[7]);
		
		DGRAY	= new Color(palette[8]);
		RED		= new Color(palette[9]);
		GREEN	= new Color(palette[10]);
		YELLOW	= new Color(palette[11]);
		BLUE	= new Color(palette[12]);
		MAGENTA	= new Color(palette[13]);
		CYAN	= new Color(palette[14]);
		WHITE	= new Color(palette[15]);
	}
}