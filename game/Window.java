package game;

import java.awt.Color;
import java.awt.Graphics;

public class Window extends GameObject {
	public int dragOffsetX;
	public int dragOffsetY;
	public boolean isDragged;
	
	// Header's bottom pixel line and Content's top pixel line are shared (so 3+3 nets a total Window height of 5)
	public int headerHeight = 15;
	public int contentHeight;

	public int headerPadding;
	public int contentPadding = 2;

	public boolean isHovered;
	public String title;
	public String content;
	public int assignedPID; // Specifically for "New Process Request" windows

	public Window() {
		this.title = "/Window/";
		this.content = "Hello, World!";
		this.width = 100;
		this.contentHeight = 50;
		init();
	}
	public Window(String title, String content) {
		this.title = title;
		this.content = content;
		this.headerPadding = (this.headerHeight - Text.getHeight()) / 2;
		autoSize();
		init();
	}
	public Window(String title, String content, int width, int contentHeight) {
		this.title = title;
		this.content = content;
		this.width = width;
		this.contentHeight = contentHeight;
		init();
	}
	public Window(String title, String content, int width, int contentHeight, int headerHeight) {
		this.title = title;
		this.content = content;
		this.width = width;
		this.contentHeight = contentHeight;
		this.headerHeight = headerHeight;
		init();
	}

	private void autoSize() {
		int titleW = Text.getWidth(this.title) + this.headerPadding * 2 + 2; // +2 accounts for 1px left/right borders
		int contentW = Text.getWidth(this.content) + this.contentPadding * 2 + 4; // +4 accounts for 1px borders + 1px inner buffer
		this.width = Math.max(titleW, contentW);
		this.contentHeight = Text.getHeight(this.content) + this.contentPadding * 2 + 2;
	}

	public void init() {
		this.assignedPID = -1;
		this.isHovered = false;
		this.isDragged = false;
		this.isDragged = false;
		this.dragOffsetX = 0;
		this.dragOffsetY = 0;
		this.headerPadding = (this.headerHeight - Text.getHeight()) / 2;
		this.height = this.headerHeight + this.contentHeight - 1;

		// Randomly place window somewhere on the right
		this.x = Rand.randInt(200, Math.max(200, Game.gameDim.width - this.width));
		this.y = Rand.randInt(Text.getHeight(), Math.max(Text.getHeight(), Game.gameDim.height - (this.headerHeight + this.contentHeight - 1)));
	}

	public void assignPID(int assignedPID) {
		this.assignedPID = assignedPID;
	}

	public void startDrag(int mouseX, int mouseY) {
		// Move window to the end of the list so it renders last (on top)
		if (OS.desk.windows.remove(this)) {
			OS.desk.windows.add(this);
		}

		this.isDragged = true;
		this.dragOffsetX = mouseX - this.x;
		this.dragOffsetY = mouseY - this.y;
	}

    @Override
    public void update() {
		this.isHovered = false;
		if (this.isDragged) {
			this.x = OS.mouseX - this.dragOffsetX;
			this.y = OS.mouseY - this.dragOffsetY;
		}
	}

	public static Color borderColor = new Color(95, 152, 255);
	public static Color headerBgColor = new Color(6, 74, 217);
	public static Color headerTextColor = new Color(255,255,255);
	public static Color contentBgColor = new Color(231, 224, 198);
	public static Color contentTextColor = new Color(66, 57, 46);

    @Override
    public void render(Graphics g) {
		// Draw header
		g.setColor(Window.headerBgColor);
		g.fillRect(this.x, this.y, this.width, this.headerHeight);
		g.setColor(Window.borderColor);
		g.drawRect(this.x, this.y, this.width-1, this.headerHeight-1);
		Text.drawText(g, this.title, this.x+1 + this.headerPadding, this.y - Text.getHeight()/2 + this.headerHeight/2, Window.headerTextColor);

		// Draw body
		g.setColor(Window.contentBgColor);
		g.fillRect(this.x, this.y-1 + this.headerHeight, this.width, this.contentHeight);
		g.setColor(Window.borderColor);
		g.drawRect(this.x, this.y-1 + this.headerHeight, this.width-1, this.contentHeight-1);
		Text.drawText(g, this.content, this.x+2 + this.contentPadding, this.y + headerHeight + this.contentPadding, Window.contentTextColor);

		// Draw outline
		if (this.isHovered) {
			g.setColor(GameColor.WHITE);
			g.drawRect(this.x-1, this.y-1, this.width+1, this.height+1);
		}
    }
}
