package game.tasks;

import game.GameColor;
import game.OS;
import game.Rand;
import game.Text;
import game.Time;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/*
UPGRADES
	Autotyper: Gradually autocompletes the string from the right to the left
*/
public class TaskPayload extends Task {
	private static final String[] BUILD_WORDS = {
		"stdout", "echo", "print", "line", "text", "string", "buffer", "stream", "output", "format", "char", "byte", "quote", "label", "value", "status", "index", "count", "title", "debug", "trace", "log", "flush", "pipe", "ansi", "utf8", "tab", "null", "void", "done"
	};
	private static final String[] BUILD_ACRONYMS = {
		"EOF", "TTY", "UTF", "LOG", "STD", "PID", "EOL", "HEX"
	};
	private static final String[] PING_WORDS = {
		"packet", "server", "client", "socket", "router", "gateway", "proxy", "tunnel", "header", "payload", "port", "host", "node", "frame", "route", "pulse", "latency", "hop", "beacon", "signal", "subnet", "domain", "bridge", "relay", "checksum", "duplex", "stream", "target", "link"
	};
	private static final String[] PING_ACRONYMS = {
		"TCP", "UDP", "ICMP", "DNS", "SSH", "TTL", "IP", "ACK"
	};

	public String payloadString;
	public String typedString = "";
	public int mode;

	private int[] colOf;
	private int[] rowOf;
	private int textRows;
	private int byteCols;

	public TaskPayload(int mode, int numWords) {
		super("payload", switch (mode) { // I didn't know you could embed a switch case like this
			case 0 -> "Dev payload";
			case 1 -> "Compile the program into raw data";
			case 2 -> "Encrypt the payload";
			default -> "error";
		});
		this.guide = "Type the string to encrypt data. \"|\" is a vertical bar";
		
		this.mode = mode;
		this.payloadString = generatePayload(numWords + Rand.randInt(-1, 2));
	}

	@Override
	public void init() {
		super.init();
		// Characters that fit between the window's left and right content padding (+2 and -3 are the border/offset pixels)
		layoutText((this.parentWindow.width - this.parentWindow.contentPadding * 2 - 3) / Text.getWidth());
	}

	public String generatePayload(int wordCount) {
		boolean isPing = (this.mode == 2);
		String[] wordBank = (isPing ? PING_WORDS : BUILD_WORDS);
		String[] acronyms = (isPing ? PING_ACRONYMS : BUILD_ACRONYMS);

		String string = "";
		int index;

		for (index = 0; index < wordCount; index++) {
			String word = wordBank[Rand.randInt(0, wordBank.length - 1)];
			if (Rand.randInt(0, 7) == 0) {
				word = acronyms[Rand.randInt(0, acronyms.length - 1)];
			}

			// Randomly decorate some words with special characters
			if (Rand.randInt(0, 2) == 0) {
				word = decorateWord(word);
			}

			string += word;
			if (index == wordCount - 1) {
				string += ";";
			}
			else if (index > 1 && index < wordCount - 2 && Rand.randInt(0, 4) == 0) {
				string += ". ";
			}
			else if (Rand.randInt(0, 5) == 0) {
				String[] connectors = { " -> ", " :: ", " = ", " | ", " / " };
				string += connectors[Rand.randInt(0, connectors.length - 1)];
			}
			else {
				string += " ";
			}
		}
		return string;
	}

	private static String decorateWord(String word) {
		switch (Rand.randInt(0, 11)) {
			case 0: return "<" + word + ">";
			case 1: return "[" + word + "]";
			case 2: return "(" + word + ")";
			case 3: return "\"" + word + "\"";
			case 4: return "@" + word;
			case 5: return "#" + word;
			case 6: return "$" + word;
			case 7: return "&" + word;
			case 8: return "--" + word;
			case 9: return word + "()";
			case 10: return word + "[]";
			default: return word + "*";
		}
	}

	// Word-wraps the payload ONCE and remembers where each character goes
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

	@Override
	public void keyPressed(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE && !this.typedString.isEmpty()) {
			this.typedString = this.typedString.substring(0, this.typedString.length() - 1);
		// Can't type past the end of the payload (keeps every typed character on a laid-out slot)
		} else if (e.getKeyChar() >= 32 && e.getKeyChar() <= 126 && this.typedString.length() < this.payloadString.length()) {
			this.typedString += e.getKeyChar();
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
		super.update();
	}

	@Override
	public void render(Graphics2D g, int x, int y) {
		int lineHeight = Text.getHeight();
		int charWidth = Text.getWidth();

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
		if (this.parentWindow.isActive && (Time.elapsed / 500L) % 2 == 0) {
			index = this.typedString.length();
			g.setColor(GameColor.WHITE);
			g.fillRect(x + this.colOf[index] * charWidth, y + this.rowOf[index] * lineHeight + lineHeight - 1, charWidth - 1, 1);
		}

		// Hex dump of the typed text, starting one blank line below however many lines the payload used
		y += (this.textRows + 1) * lineHeight;
		Text.drawText(g, OS.stringToByteString(this.typedString), x, y, GameColor.GRAY, this.byteCols);
	}
}