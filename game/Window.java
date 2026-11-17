package game;

import java.awt.Graphics;

public class Window extends GameObject {
	// Header's bottom pixel line and Content's top pixel line are shared (so 3+3 nets a total Window height of 5)
	public int headerHeight = 15;
	public int headerPadding;
	public int contentHeight;
	public int contentPadding = 2;

	// For process request windows
	public Process parentProcess;
	public int segmentPanelWidth = 31;

	public boolean isHovered;
	public String title;
	public String content;
	
	public int dragOffsetX;
	public int dragOffsetY;
	public boolean isDragged;

	public Window() {
		this.title = "Window";
		this.content = "Hello, World!";
		this.width = 100;
		this.contentHeight = 50;
		init(false);
	}
	public Window(String title, String content) {
		this.title = title;
		this.content = content;
		init(true);
	}
	public Window(String title, String content, int width, int contentHeight) {
		this.title = title;
		this.content = content;
		this.width = width;
		this.contentHeight = contentHeight;
		init(false);
	}
	public Window(String title, String content, int width, int contentHeight, int headerHeight) {
		this.title = title;
		this.content = content;
		this.width = width;
		this.contentHeight = contentHeight;
		this.headerHeight = headerHeight;
		init(true);
	}

	public void init(boolean calculateSizes) {
		this.isHovered = false;
		this.isDragged = false;
		this.dragOffsetX = 0;
		this.dragOffsetY = 0;
		this.headerPadding = (this.headerHeight - Text.getHeight()) / 2;

		if (calculateSizes) {
			this.width = Math.max(Text.getWidth(this.title) + this.headerPadding * 2 + 2, Text.getWidth(this.content) + this.contentPadding * 2 + 4);
			this.contentHeight = Text.getHeight(this.content) + this.contentPadding * 2 + 2;
		}
		this.height = this.headerHeight + this.contentHeight - 1;

		// Randomly place window somewhere on the right
		this.x = Rand.randInt(OS.desk.x, (OS.desk.x + OS.desk.width) - this.width);
		this.y = Rand.randInt(Text.getHeight(), Math.max(Text.getHeight(), Game.gameDim.height - (this.headerHeight + this.contentHeight - 1)));
	}

	public void assignParentProcess(Process parentProcess) {
		this.parentProcess = parentProcess;
		this.parentProcess.setSizes(this.segmentPanelWidth / Math.max(this.parentProcess.segmentsWidth, this.parentProcess.segmentsHeight));
		this.parentProcess.initialSegmentSize = this.parentProcess.segmentSize;
	}

	public void drag(int mouseX, int mouseY) {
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
			this.x = OS.clampInt(OS.desk.x + 1, OS.mouseX - this.dragOffsetX, OS.desk.x + OS.desk.width - this.width);
			this.y = OS.clampInt(OS.desk.y + 1, OS.mouseY - this.dragOffsetY, OS.desk.y + OS.desk.height - this.height);
		}
	}

    @Override
    public void render(Graphics g) {
		// Draw header
		g.setColor(GameColor.WINDOW_HEADER_BG_COLOR);
		g.fillRect(this.x, this.y, this.width, this.headerHeight);
		g.setColor(GameColor.WINDOW_BORDER_COLOR);
		g.drawRect(this.x, this.y, this.width-1, this.headerHeight-1);
		Text.drawText(g, this.title, this.x+1 + this.headerPadding, this.y - Text.getHeight()/2 + this.headerHeight/2, GameColor.WINDOW_HEADER_TEXT_COLOR);

		// Draw body
		g.setColor(GameColor.WINDOW_CONTENT_BG_COLOR);
		g.fillRect(this.x, this.y-1 + this.headerHeight, this.width, this.contentHeight);
		g.setColor(GameColor.WINDOW_BORDER_COLOR);
		g.drawRect(this.x, this.y-1 + this.headerHeight, this.width-1, this.contentHeight-1);
		Text.drawText(g, this.content, this.x+2 + this.contentPadding, this.y + headerHeight + this.contentPadding, GameColor.WINDOW_CONTENT_TEXT_COLOR);

		// Draw outline
		if (this.isHovered) {
			g.setColor(GameColor.WHITE);
			g.drawRect(this.x-1, this.y-1, this.width+1, this.height+1);
		}

		if (this.parentProcess != null) {
			int left = this.x + this.width - this.segmentPanelWidth - 4;
			int top = this.y + this.headerHeight + 4 - 1;

			g.setColor(GameColor.BLACK);
			g.fillRect(left, top, this.segmentPanelWidth, this.segmentPanelWidth);

			this.parentProcess.render(g,
				left + (this.segmentPanelWidth - this.parentProcess.segmentsWidth * this.parentProcess.segmentSize) / 2 - (this.parentProcess.minX * this.parentProcess.segmentSize),
				top + (this.segmentPanelWidth - this.parentProcess.segmentsHeight * this.parentProcess.segmentSize) / 2 - (this.parentProcess.minY * this.parentProcess.segmentSize)
			);
		}
    }
}
