package game;

import java.awt.Color;
import java.awt.Graphics2D;

public class Button extends GameObject {
	public String label;
	private final Runnable onClick;
	public boolean isUI;

	public Color bgColor;
	public Color bgHoverColor;
	public Color bgPressedColor;
	public Color activeBgColor;

	public Color fgColor;

	public Button(String label, int x, int y, int width, int height, boolean isUI, Runnable onClick) {
		this.label = label;
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.isUI = isUI;
		this.onClick = onClick;
		this.bgColor = GameColor.BLACK;
		this.bgHoverColor = GameColor.DGRAY;
		this.bgPressedColor = GameColor.GRAY;
		this.fgColor = GameColor.WHITE;
	}
	public Button(String label, int x, int y, int width, int height, boolean isUI, Runnable onClick, Color bgColor, Color bgHoverColor, Color bgPressedColor, Color fgColor) {
		this.label = label;
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.isUI = isUI;
		this.onClick = onClick;
		this.bgColor = bgColor;
		this.bgHoverColor = bgHoverColor;
		this.bgPressedColor = bgPressedColor;
		this.fgColor = fgColor;
	}

	@Override
	public void update() {
		this.isHovered = OS.mouseCollides(this.x, this.y, this.width, this.height, isUI);

		if (this.isHovered) {
			this.activeBgColor = this.bgHoverColor;
		} else {
			this.activeBgColor = this.bgColor;
		}
	}

	@Override
	public void render(Graphics2D g) {
		g.setColor(this.activeBgColor);
		g.fillRect(this.x, this.y, this.width, this.height);
		g.setColor(this.fgColor);
		g.drawRect(this.x, this.y, this.width, this.height);

		Text.drawText(g, label, this.x + this.width/2 - Text.getWidth(label)/2, this.y + this.height/2 - Text.getHeight(label)/2, this.fgColor);
	}

	public void run() {
		this.onClick.run();
	}
}