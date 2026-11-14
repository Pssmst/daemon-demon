package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.io.InputStream;

public class Text {
	private static final String FONT_PATH = "/fonts/5x7.ttf";

	// Width (including space on the right)
	private static final int FONT_WIDTH = 5 + 1;

	// Font height
	private static final int FONT_DESCENT = 1;
	private static final int FONT_SIZE = 7;
	private static final int FONT_ASCENT = 1;
	private static final int FONT_HEIGHT = FONT_DESCENT + FONT_SIZE + FONT_ASCENT;

	public static Font font = loadFont(FONT_PATH, FONT_HEIGHT);

	private static Font loadFont(String path, float height) {
		try (InputStream in = Text.class.getResourceAsStream(path)) {
			return Font.createFont(Font.TRUETYPE_FONT, in).deriveFont(height);
		} catch (Exception e) {
			return new Font(Font.MONOSPACED, Font.PLAIN, (int) height);
		}
	}

	// Getters for height and width
	public static int getSize() {
		return FONT_SIZE;
	}
	public static int getHeight() {
		return FONT_HEIGHT;
	}
	public static int getHeight(String str) {   // number of lines
		int lines = 1;
		for (int i = 0; i < str.length(); i++) {
			if (str.charAt(i) == '\n') lines++;
		}
		return FONT_HEIGHT * lines;
	}

	public static int getWidth() {
		return FONT_WIDTH;
	}
	public static int getWidth(String str) {
		int longest = 0;
		for (String line : str.split("\n")) {
			longest = Math.max(longest, line.length());
		}
		return FONT_WIDTH * longest;
	}

	// Text origin is at top left
	public static int drawText(Graphics g, String str, int x, int y) {
		return drawText(g, str, x, y, g.getColor(), null);
	}
	public static int drawText(Graphics g, String str, int x, int y, Color color) {
		return drawText(g, str, x, y, color, null);
	}
	public static int drawText(Graphics g, String str, int x, int y, Color color, Color bgColor) {
		String[] lines = str.split("\n");
		int index;
		for (index = 0; index < lines.length; index++) {
			drawLine(g, lines[index], x, y, color, bgColor);
			y += FONT_HEIGHT;
		}
		// Push next Y out to be reused if chaining drawText commands
		return y;
	}

	private static void drawLine(Graphics g, String str, int x, int y, Color color, Color bgColor) {
		if (bgColor != null) {
			g.setColor(bgColor);
			g.fillRect(x, y, getWidth(str), FONT_HEIGHT);
		}
		g.setColor(color);
		g.drawString(str, x, y + FONT_HEIGHT-1);
	}
}