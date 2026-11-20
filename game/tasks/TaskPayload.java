package game.tasks;

import game.GameColor;
import game.OS;
import game.Rand;
import game.Text;
import game.Time;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

public class TaskPayload extends Task {
	private static final String[] WORD_BANK = {
		"system", "kernel", "memory", "buffer", "packet", "socket", "thread",
		"daemon", "stream", "signal", "binary", "access", "module", "server",
		"client", "driver", "sector", "cache", "vector", "matrix", "string",
		"syntax", "output", "status", "target", "config", "device", "network",
		"tunnel", "proxy", "router", "header", "cipher", "token", "block"
	};
	
	public String payloadString;
	public String typedString = "";

	private int[] colOf;
	private int[] rowOf;
	private int textRows;
	private int byteCols;

	public TaskPayload(String description) {
		super("payload", description);
		this.payloadString = generatePayload(Rand.randInt(5, 9));
	}

	public static String generatePayload(int wordCount) {
		// AI-written placeholder. Will make good later
		StringBuilder sb = new StringBuilder();
		boolean capitalizeNext = true;
		int index;

		for (index = 0; index < wordCount; index++) {
			String word = WORD_BANK[Rand.randInt(0, WORD_BANK.length - 1)];
			if (capitalizeNext) {
				word = Character.toUpperCase(word.charAt(0)) + word.substring(1);
				capitalizeNext = false;
			} else if (Rand.randInt(0, 7) == 0) {
				String[] acronyms = { "TCP", "UDP", "RAM", "CPU", "SSH", "DNS", "PID", "EOF" };
				word = acronyms[Rand.randInt(0, acronyms.length - 1)];
			}
			sb.append(word);
			if (index == wordCount - 1) { sb.append(".");
			} else if (index > 1 && index < wordCount - 2 && Rand.randInt(0, 4) == 0) {
				sb.append(". ");
				capitalizeNext = true;
			} else { sb.append(" "); }
		}
		return sb.toString();
	}

	@Override
	public void init() {
		super.init();
		OS.isTypingPayload = true;

		// Characters that fit between the window's left and right content padding (+2 and -3 are the border/offset pixels)
		layoutText((this.window.width - this.window.contentPadding * 2 - 3) / Text.getWidth());
	}

	// Word-wraps the payload ONCE and remembers where each character goes.
	// The typed text, the cursor and the colored overlay all read from this same table, so they can never disagree
	private void layoutText(int cols) {
		int length = this.payloadString.length();
		this.colOf = new int[length + 1];
		this.rowOf = new int[length + 1];
		this.byteCols = cols;

		int col = 0;
		int row = 0;
		int index;
		int wordEnd;

		for (index = 0; index < length; index++) {
			// At the start of a word, drop to the next line if the whole word won't fit on this one
			if (index > 0 && this.payloadString.charAt(index - 1) == ' ') {
				wordEnd = this.payloadString.indexOf(' ', index);
				if (wordEnd == -1) wordEnd = length;

				if (col > 0 && col + (wordEnd - index) > cols) {
					col = 0;
					row++;
				}
			}
			this.colOf[index] = col;
			this.rowOf[index] = row;
			col++;
		}
		this.colOf[length] = col;
		this.rowOf[length] = row;
		this.textRows = row + 1;
	}

	public void registerKeyEvent(KeyEvent e) {
		char c = e.getKeyChar();
		if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE && !this.typedString.isEmpty()) {
			this.typedString = this.typedString.substring(0, this.typedString.length() - 1);
		// Can't type past the end of the payload (keeps every typed character on a laid-out slot)
		} else if (c >= 32 && c <= 126 && this.typedString.length() < this.payloadString.length()) {
			this.typedString += c;
		}
	}

	@Override
	public void update() {
		int correctCount = 0;
		int limit = Math.min(this.typedString.length(), this.payloadString.length());
		int index;
		for (index = 0; index < limit; index++) {
			if (this.typedString.charAt(index) == this.payloadString.charAt(index)) {
				correctCount++;
			}
		}
		this.completion = (double)correctCount / this.payloadString.length();

		if (this.typedString.equals(this.payloadString)) {
			this.end();
		}
	}

	@Override
	public void render(Graphics2D g) {
		int lineHeight = Text.getHeight();
		int charWidth = Text.getWidth();
		int x = this.window.x + this.window.contentPadding + 2;
		int y = this.window.y + this.window.headerHeight + this.window.contentPadding + lineHeight * 2;

		char ch;
		Color color;
		char typed;
		boolean isMatch;

		// Payload text, with each typed character drawn over its slot
		int index;
		for (index = 0; index < this.payloadString.length(); index++) {
			ch = this.payloadString.charAt(index);
			color = GameColor.DGRAY;

			if (index < this.typedString.length()) {
				typed = this.typedString.charAt(index);
				isMatch = (typed == ch);
				ch = ((!isMatch && typed == ' ') ? '▁' : typed);
				color = (isMatch ? GameColor.GREEN : GameColor.RED);
			}
			Text.drawText(g, String.valueOf(ch), x + this.colOf[index] * charWidth, y + this.rowOf[index] * lineHeight, color);
		}

		// Blinking cursor
		if ((Time.elapsed / 500L) % 2 == 0) {
			index = this.typedString.length();
			g.setColor(GameColor.WHITE);
			g.fillRect(x + this.colOf[index] * charWidth, y + this.rowOf[index] * lineHeight + lineHeight - 1, charWidth - 1, 1);
		}

		// Hex dump of the typed text, starting one blank line below however many lines the payload used
		y += (this.textRows + 1) * lineHeight;
		Text.drawText(g, OS.stringToByteString(this.typedString), x, y, GameColor.GRAY, this.byteCols);
	}

	@Override
	public void end() {
		super.end();
		OS.isTypingPayload = false;
	}
}