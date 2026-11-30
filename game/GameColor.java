package game;

import java.awt.Color;

public class GameColor {
	public static int themeIndex = 0;
	public static String currentThemeName;

	public static Color TRANSPARENT = new Color(0,0,0,0);

	public static Color WINDOW_BORDER = new Color(95, 152, 255);
	public static Color WINDOW_HEADER_BG = new Color(6, 74, 217);
	public static Color WINDOW_HEADER_TEXT = new Color(255,255,255);
	public static Color WINDOW_CONTENT_BG = new Color(231, 224, 198);
	public static Color WINDOW_CONTENT_TEXT = new Color(66, 57, 46);

	public static Color BLACK, DRED, DGREEN, DYELLOW, DBLUE, DMAGENTA, DCYAN, GRAY,
						DGRAY, RED,  GREEN,  YELLOW,  BLUE,  MAGENTA,  CYAN,  WHITE;

	public static Theme[] THEMES = new Theme[] {
		new Theme("DOS", 
			0x000000, 0x800000, 0x008000, 0x808000, 0x000080, 0x800080, 0x008080, 0xAAAAAA,
			0x555555, 0xFF0000, 0x00FF00, 0xFFFF00, 0x0000FF, 0xFF00FF, 0x00FFFF, 0xFFFFFF
		),
		new Theme("CGA", 
			0x000000, 0xaa0000, 0x00aa00, 0xaa5500, 0x0000aa, 0xaa00aa, 0x00aaaa, 0xaaaaaa,
			0x555555, 0xff5555, 0x55ff55, 0xffff55, 0x5555ff, 0xff55ff, 0x55ffff, 0xFFFFFF
		),
		new Theme("XTERM",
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
		new Theme("COFFEE",
			0x1B1410, 0x8C3227, 0x4F6D45, 0x9E6B24, 0x3B5E73, 0x7A445D, 0x3D6E6B, 0xB8A695,
			0x5C4B3E, 0xE06C53, 0x8FB573, 0xE6B450, 0x7AA6C2, 0xC97B9B, 0x76B5AE, 0xF4ECE1
		),
		new Theme("MONOKAI",
			0x272822, 0x9E1947, 0x5E8C14, 0x9E8E36, 0x39589E, 0x6B489E, 0x2F7E8E, 0xCFCFC2,
			0x75715E, 0xF92672, 0xA6E22E, 0xE6DB74, 0x6AA2FF, 0xAE81FF, 0x66D9EF, 0xF8F8F2
		),
		new Theme("ROSEPINE",
			0x191724, 0x9A3A55, 0x4B7566, 0xA37336, 0x214F63, 0x7A609E, 0x5A838A, 0x908CAA,
			0x6E6A86, 0xEB6F92, 0x85B8A5, 0xF6C177, 0x3E8FB0, 0xC4A7E7, 0x9CCFD8, 0xE0DEF4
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

		GameColor.BLACK = theme.BLACK;
		GameColor.DRED = theme.DRED;
		GameColor.DGREEN = theme.DGREEN;
		GameColor.DYELLOW = theme.DYELLOW;
		GameColor.DBLUE = theme.DBLUE;
		GameColor.DMAGENTA = theme.DMAGENTA;
		GameColor.DCYAN = theme.DCYAN;
		GameColor.GRAY = theme.GRAY;
		
		GameColor.DGRAY = theme.DGRAY;
		GameColor.RED = theme.RED;
		GameColor.GREEN = theme.GREEN;
		GameColor.YELLOW = theme.YELLOW;
		GameColor.BLUE = theme.BLUE;
		GameColor.MAGENTA = theme.MAGENTA;
		GameColor.CYAN = theme.CYAN;
		GameColor.WHITE = theme.WHITE;
	}

	public static Color[] currentPalette() {
		return new Color[] {
			GameColor.BLACK, GameColor.DRED, GameColor.DGREEN, GameColor.DYELLOW,
			GameColor.DBLUE, GameColor.DMAGENTA, GameColor.DCYAN, GameColor.GRAY,
			GameColor.DGRAY, GameColor.RED, GameColor.GREEN, GameColor.YELLOW,
			GameColor.BLUE, GameColor.MAGENTA, GameColor.CYAN, GameColor.WHITE
		};
	}

	public static Color transparentize(Color color, double percent) {
		percent = OS.clampDouble(0.0, percent, 1.0);
		return new Color(
			color.getRed(),
			color.getGreen(),
			color.getBlue(),
			(int)(percent * 255)
		);
	}

	public static Color whitenize(Color color, double percent) {
		percent = OS.clampDouble(0.0, percent, 1.0);
		return new Color(
			(int)(color.getRed() + (GameColor.WHITE.getRed() - color.getRed()) * percent),
			(int)(color.getGreen() + (GameColor.WHITE.getGreen() - color.getGreen()) * percent),
			(int)(color.getBlue() + (GameColor.WHITE.getBlue() - color.getBlue()) * percent)
		);
	}

	public static Color blackenize(Color color, double percent) {
		percent = OS.clampDouble(0.0, percent, 1.0);
		return new Color(
			(int)(color.getRed() * (1.0 - percent)),
			(int)(color.getGreen() * (1.0 - percent)),
			(int)(color.getBlue() * (1.0 - percent))
		);
	}
}