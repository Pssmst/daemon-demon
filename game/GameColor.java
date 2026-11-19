package game;

import java.awt.Color;

public class GameColor {
	public static int themeIndex = 0;
	public static String currentThemeName;

	public static Color WINDOW_BORDER = new Color(95, 152, 255);
	public static Color WINDOW_HEADER_BG = new Color(6, 74, 217);
	public static Color WINDOW_HEADER_TEXT = new Color(255,255,255);
	public static Color WINDOW_CONTENT_BG = new Color(231, 224, 198);
	public static Color WINDOW_CONTENT_TEXT = new Color(66, 57, 46);

	public static Color BLACK, DRED, DGREEN, DYELLOW, DBLUE, DMAGENTA, DCYAN, GRAY,
						DGRAY, RED,  GREEN,  YELLOW,  BLUE,  MAGENTA,  CYAN,  WHITE;
	
	public static Color transparentize(Color color, int alpha) {
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
	}

	public static Theme[] THEMES = new Theme[] {
		new Theme("DOS", 
			0x000000, 0x800000, 0x008000, 0x808000, 0x000080, 0x800080, 0x008080, 0xAAAAAA,
			0x555555, 0xFF0000, 0x00FF00, 0xFFFF00, 0x0000FF, 0xFF00FF, 0x00FFFF, 0xFFFFFF
		),
		new Theme("VSCODE",
			0x171717, 0x962424, 0x098254, 0xA3A30B, 0x1B5291, 0x852C85, 0x0C748E, 0xCCCCCC,
			0x666666, 0xF14C4C, 0x23D18B, 0xF5F543, 0x3B8EEA, 0xD670D6, 0x29B8DB, 0xF1F1F1
		),
		new Theme("SOLARIZED",
			0x001f26, 0xA82422, 0x627000, 0x8C6900, 0x1B6499, 0x9E2661, 0x1E756F, 0x93A1A1,
			0x586E75, 0xFF5A57, 0xB5D100, 0xF5BA00, 0x4DA6FF, 0xFF66B2, 0x40E0D0, 0xFDF6E3
		),
		new Theme("GRUVBOX",
			0x212121, 0x9D0006, 0x79740E, 0xB57614, 0x076678, 0x8F3F71, 0x427B58, 0xA89984,
			0x7C6F64, 0xFB4934, 0xB8BB26, 0xFABD2F, 0x83A598, 0xD3869B, 0x8EC07C, 0xEBDBB2
		),
	};

	public static void setTheme() {
		setTheme(GameColor.THEMES[themeIndex]);
	}
	public static void setTheme(String name) {
		for (Theme theme : GameColor.THEMES) {
			if (theme.name.equals(name)) {
				setTheme(theme);
			}
		}
	}
	public static void setTheme(Theme theme) {
		GameColor.currentThemeName = theme.name;

		BLACK = theme.BLACK;
		DRED = theme.DRED;
		DGREEN = theme.DGREEN;
		DYELLOW = theme.DYELLOW;
		DBLUE = theme.DBLUE;
		DMAGENTA = theme.DMAGENTA;
		DCYAN = theme.DCYAN;
		GRAY = theme.GRAY;
		
		DGRAY = theme.DGRAY;
		RED = theme.RED;
		GREEN = theme.GREEN;
		YELLOW = theme.YELLOW;
		BLUE = theme.BLUE;
		MAGENTA = theme.MAGENTA;
		CYAN = theme.CYAN;
		WHITE = theme.WHITE;
	}
}