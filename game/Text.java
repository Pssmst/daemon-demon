package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.io.InputStream;
import java.util.ArrayList;

public class Text {
	private static final String FONT_PATH = "/assets/fonts/DaemonDemon.ttf";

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
			return new Font(Font.MONOSPACED, Font.PLAIN, (int)height);
		}
	}

	// Size
	public static int getSize() {
		return FONT_SIZE;
	}

	// Height
	public static int getHeight() {
		return FONT_HEIGHT;
	}
	public static int getHeight(int numLines) {
		return FONT_HEIGHT * numLines;
	}
	public static int getHeight(String str) {
		return getHeight(str, Integer.MAX_VALUE);
	}
	public static int getHeight(String str, int wrap) {
		if (str == null || str.isEmpty()) return FONT_HEIGHT;
		return FONT_HEIGHT * wrapText(str, wrap).size();
	}

	// Width
	public static int getWidth() {
		return FONT_WIDTH;
	}
	public static int getWidth(int numLines) {
		return FONT_WIDTH * numLines;
	}
	public static int getWidth(String str) {
		return getWidth(str, Integer.MAX_VALUE);
	}
	public static int getWidth(String str, int wrap) {
		if (str == null || str.isEmpty()) return 0;
		int longest = 0;
		for (String line : wrapText(str, wrap)) {
			longest = Math.max(longest, line.length());
		}
		return FONT_WIDTH * longest;
	}

	// Text origin is at top left
	public static int drawText(Graphics2D g, String str, int x, int y) {
		return drawText(g, str, x, y, g.getColor(), null, Integer.MAX_VALUE);
	}
	public static int drawText(Graphics2D g, String str, int x, int y, int wrap) {
		return drawText(g, str, x, y, g.getColor(), null, wrap);
	}
	public static int drawText(Graphics2D g, String str, int x, int y, Color color) {
		return drawText(g, str, x, y, color, null, Integer.MAX_VALUE);
	}
	public static int drawText(Graphics2D g, String str, int x, int y, Color color, int wrap) {
		return drawText(g, str, x, y, color, null, wrap);
	}
	public static int drawText(Graphics2D g, String str, int x, int y, Color color, Color bgColor) {
		return drawText(g, str, x, y, color, null, Integer.MAX_VALUE);
	}
	public static int drawText(Graphics2D g, String str, int x, int y, Color color, Color bgColor, int wrap) {
		ArrayList<String> lines = wrapText(str, wrap);
		int index;

		for (index = 0; index < lines.size(); index++) {
			drawTextLine(g, lines.get(index), x, y, color, bgColor);
			y += FONT_HEIGHT;
		}
		// Push next Y out to be reused if chaining drawText commands
		return y;
	}

	private static void drawTextLine(Graphics2D g, String str, int x, int y, Color color, Color bgColor) {
		if (bgColor != null && !str.isEmpty()) {
			g.setColor(bgColor);
			g.fillRect(x, y, str.length() * FONT_WIDTH, FONT_HEIGHT);
		}
		g.setColor(color);
		g.drawString(str, x, y + FONT_HEIGHT - 1);
	}

	private static ArrayList<String> wrapText(String text, int maxLen) {
		int len = text.length();
		int initialCap = (maxLen == Integer.MAX_VALUE) ? 4 : (len / maxLen) + 4;
		ArrayList<String> lines = new ArrayList<>(initialCap);
		char ch;

		int lineStart = 0;
		int lastSpace = -1;
		int index;

		for (index = 0; index < len; index++) {
			ch = text.charAt(index);

			if (ch == '\n') {
				lines.add(text.substring(lineStart, index));
				lineStart = index + 1;
				lastSpace = -1;
				continue;
			}

			if (ch == ' ') {
				lastSpace = index;
			}

			if (index - lineStart >= maxLen) {
				if (lastSpace > lineStart) {
					lines.add(text.substring(lineStart, lastSpace));
					lineStart = lastSpace + 1;
				} else {
					lines.add(text.substring(lineStart, index));
					lineStart = index;
				}
				lastSpace = -1;
			}
		}

		if (lineStart <= len) {
			lines.add(text.substring(lineStart));
		}

		return lines;
	}
}