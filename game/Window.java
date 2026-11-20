package game;

import java.awt.Color;
import java.awt.Graphics2D;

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
	public boolean isDragging;

	public Color colorBorder;
	public Color colorHeaderBg;
	public Color colorHeaderText;
	public Color colorContentBg;
	public Color colorContentText;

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
		this.isDragging = false;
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

		this.setWindowTheme(1);
	}

	public void setWindowTheme(int theme) {
		if (theme == 0) {
			this.colorBorder = GameColor.WHITE;
			this.colorHeaderBg = GameColor.BLACK;
			this.colorHeaderText = GameColor.WHITE;
			this.colorContentBg = GameColor.BLACK;
			this.colorContentText = GameColor.WHITE;
		}
		else if (theme == 1) {
			this.colorBorder = GameColor.WINDOW_BORDER;
			this.colorHeaderBg = GameColor.WINDOW_HEADER_BG;
			this.colorHeaderText = GameColor.WINDOW_HEADER_TEXT;
			this.colorContentBg = GameColor.WINDOW_CONTENT_BG;
			this.colorContentText = GameColor.WINDOW_CONTENT_TEXT;
		}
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

		this.isDragging = true;
		this.dragOffsetX = mouseX - this.x;
		this.dragOffsetY = mouseY - this.y;
	}

    @Override
    public void update() {
		this.isHovered = false;
		if (this.isDragging) {
			this.x = OS.clampInt(OS.desk.x + 1, OS.mouseX - this.dragOffsetX, OS.desk.x + OS.desk.width - this.width);
			this.y = OS.clampInt(OS.desk.y + 1, OS.mouseY - this.dragOffsetY, OS.desk.y + OS.desk.height - this.height);
		}
	}

    @Override
    public void render(Graphics2D g) {
		// Draw header
		g.setColor(colorHeaderBg);
		g.fillRect(this.x, this.y, this.width, this.headerHeight);
		g.setColor(colorBorder);
		g.drawRect(this.x, this.y, this.width-1, this.headerHeight-1);
		Text.drawText(g, this.title, this.x+1 + this.headerPadding, this.y - Text.getHeight()/2 + this.headerHeight/2, colorHeaderText);

		// Draw body
		g.setColor(colorContentBg);
		g.fillRect(this.x, this.y-1 + this.headerHeight, this.width, this.contentHeight);
		g.setColor(colorBorder);
		g.drawRect(this.x, this.y-1 + this.headerHeight, this.width-1, this.contentHeight-1);
		Text.drawText(g, this.content, this.x+2 + this.contentPadding, this.y + headerHeight + this.contentPadding, colorContentText);

		// Draw outline
		if (this.isHovered && !this.isDragging) {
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
