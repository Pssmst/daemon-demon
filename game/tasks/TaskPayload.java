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

	public TaskPayload(String description) {
		super("payload", description);
		this.payloadString = generatePayload(7);
	}

	public static String generatePayload(int wordCount) {
		// AI-written placeholder. Will make good later
		StringBuilder sb = new StringBuilder();
		boolean capitalizeNext = true;

		for (int i = 0; i < wordCount; i++) {
			String word = WORD_BANK[Rand.randInt(0, WORD_BANK.length - 1)];
			if (capitalizeNext) {
				word = Character.toUpperCase(word.charAt(0)) + word.substring(1);
				capitalizeNext = false;
			} else if (Rand.randInt(0, 7) == 0) {
				String[] acronyms = { "TCP", "UDP", "RAM", "CPU", "SSH", "DNS", "PID", "EOF" };
				word = acronyms[Rand.randInt(0, acronyms.length - 1)];
			}
			sb.append(word);
			if (i == wordCount - 1) { sb.append(".");
			} else if (i > 1 && i < wordCount - 2 && Rand.randInt(0, 4) == 0) {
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
	}

	public void registerKeyEvent(KeyEvent e) {
		char c = e.getKeyChar();
		if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE && !this.typedString.isEmpty()) {
			this.typedString = this.typedString.substring(0, this.typedString.length() - 1);
		} else if (c >= 32 && c <= 126) {
			this.typedString += c;
		}
	}

	@Override
	public void update() {
		if (this.payloadString.isEmpty()) {
			this.completion = 0.0;
			return;
		}

		int correctCount = 0;
		int limit = Math.min(this.typedString.length(), this.payloadString.length());
		for (int i = 0; i < limit; i++) {
			if (this.typedString.charAt(i) == this.payloadString.charAt(i)) {
				correctCount++;
			}
		}
		this.completion = (double) correctCount / this.payloadString.length();

		if (this.typedString.equals(this.payloadString)) {
			this.end();
		}
	}

	@Override
	public void render(Graphics2D g) {
		int startX = 200;
		int y = 40;
		int charWidth = Text.getWidth();
		char c;
		Color color;

		int typedLen = this.typedString.length();
		int totalLen = Math.max(this.payloadString.length(), typedLen); // overtyping runs past the end

		for (int i = 0; i < totalLen; i++) {
			if (i < typedLen) {
				// Typed character takes this slot
				char typed = this.typedString.charAt(i);
				boolean isMatch = i < this.payloadString.length() && typed == this.payloadString.charAt(i);
				c = (!isMatch && typed == ' ') ? '▁' : typed; // a wrong space would be invisible, so mark it
				color = isMatch ? GameColor.WHITE : GameColor.RED;
			} else {
				// Not typed yet: show the payload's own character
				c = this.payloadString.charAt(i);
				color = GameColor.DGRAY;
			}

			Text.drawText(g, String.valueOf(c), startX + i * charWidth, y, color, GameColor.BLACK);
		}

		// Blinking cursor: an underline beneath the next character
		if ((Time.elapsed / 500L) % 2 == 0) {
			g.setColor(GameColor.WHITE);
			g.fillRect(startX + typedLen * charWidth, y + Text.getHeight() - 1, charWidth - 1, 1);
		}
	}

	@Override
	public void end() {
		super.end();
		OS.isTypingPayload = false;
	}
}
