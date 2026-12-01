package game;

import game.processes.Process;
import game.tasks.Task;
import java.awt.Color;
import java.awt.Graphics2D;

public class Window extends GameObject {
	// Header's bottom pixel line and Content's top pixel line are shared (so 3+3 nets a total Window height of 5)
	public int headerHeight = 15;
	public int headerPadding;
	public int contentHeight;
	public int contentPadding = 2;
	public int boxShadowThickness = 6;

	public int personalTheme = 2;
	public int wrap = Integer.MAX_VALUE;

	// Children
	public Process childProcess;
	public Task childTask;
	public int processPanelWidth = 31;
	public boolean expires;
	public double expiration;

	public String title;
	public String content;
	
	public boolean isDragging;
	public int dragOffsetX;
	public int dragOffsetY;
	public boolean isActive;
	public boolean isHeaderHovered;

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
		this.dragOffsetX = 0;
		this.dragOffsetY = 0;
		this.headerPadding = (this.headerHeight - Text.getHeight()) / 2;

		this.expires = false;
		this.expiration = 0.0;

		if (calculateSizes) {
			this.width = Math.max(Text.getWidth(this.title) + this.headerPadding * 2 + 2, Text.getWidth(this.content) + this.contentPadding * 2 + 4);
			this.contentHeight = Text.getHeight(this.content) + this.contentPadding * 2 + 2;
		}
		this.height = this.headerHeight + this.contentHeight - 1;
		place();
		applyWindowTheme();
	}

	public void place() {
		this.x = Rand.randInt(OS.desk.x, (OS.desk.x + OS.desk.width) - this.width);
		this.y = Rand.randInt(Text.getHeight(), Math.max(Text.getHeight(), Game.gameDim.height - (this.headerHeight + this.contentHeight - 1)));
	}
	public void place(int x, int y) {
		this.x = x;
		this.y = y;
	}

	// Scans the desk for the spot where this window overlaps the fewest existing windows (zero overlap if there's room)
	public void placeInOpenSpace() {
		int step = 4;
		int minX = OS.desk.x + 1;
		int maxX = OS.desk.x + OS.desk.width - this.width;
		int minY = OS.desk.y + 1;
		int maxY = OS.desk.y + OS.desk.height - this.height;

		int bestX = this.x;
		int bestY = this.y;
		int bestOverlap = Integer.MAX_VALUE;
		int ties = 0;

		int candidateX;
		int candidateY;
		int overlap;

		for (candidateY = minY; candidateY <= maxY; candidateY += step) {
			for (candidateX = minX; candidateX <= maxX; candidateX += step) {
				overlap = overlapAt(candidateX, candidateY);

				if (overlap < bestOverlap) {
					bestOverlap = overlap;
					bestX = candidateX;
					bestY = candidateY;
					ties = 1;
				}
				// Reservoir sampling: every equally good spot ends up with the same chance of being picked
				else if (overlap == bestOverlap) {
					ties++;
					if (Rand.randInt(1, ties) == 1) {
						bestX = candidateX;
						bestY = candidateY;
					}
				}
			}
		}
		place(bestX, bestY);
	}

	// Total area this window would share with every other window if it sat at (x, y)
	private int overlapAt(int x, int y) {
		int total = 0;
		int overlapWidth;
		int overlapHeight;

		for (Window other : OS.desk.windows) {
			if (other == this) continue;

			overlapWidth = Math.min(x + this.width, other.x + other.width) - Math.max(x, other.x);
			overlapHeight = Math.min(y + this.height, other.y + other.height) - Math.max(y, other.y);

			if (overlapWidth > 0 && overlapHeight > 0) {
				total += overlapWidth * overlapHeight;
			}
		}
		return total;
	}

	public void applyWindowTheme() {
		switch (this.personalTheme) {
			case 0: // Windows XP
				this.colorBorder = GameColor.WINDOW_BORDER;
				this.colorHeaderBg = GameColor.WINDOW_HEADER_BG;
				this.colorHeaderText = GameColor.WINDOW_HEADER_TEXT;
				this.colorContentBg = GameColor.WINDOW_CONTENT_BG;
				this.colorContentText = GameColor.WINDOW_CONTENT_TEXT;
				break;
			case 1: // Black and white
				this.colorBorder = GameColor.GRAY;
				this.colorHeaderBg = GameColor.BLACK;
				this.colorHeaderText = GameColor.WHITE;
				this.colorContentBg = GameColor.BLACK;
				this.colorContentText = GameColor.WHITE;
				break;
			case 2: // Windows 98
				this.colorBorder = GameColor.DGRAY;
				this.colorHeaderBg = (GameColor.themeIndex == 0 ? GameColor.BLUE : GameColor.DBLUE);
				this.colorHeaderText = GameColor.WHITE;
				this.colorContentBg = GameColor.GRAY;
				this.colorContentText = GameColor.BLACK;
				break;
		}
	}

	public void assignChildProcess(Process childProcess) {
		this.childProcess = childProcess;
		this.childProcess.setSizes(this.processPanelWidth / Math.max(this.childProcess.segmentsWidth, this.childProcess.segmentsHeight));
		this.childProcess.initialSegmentSize = this.childProcess.segmentSize;
	}

	public void bringToFront() {
		if (OS.desk.windows.remove(this)) {
			OS.desk.windows.add(this);
		}
	}

	public void drag(int mouseX, int mouseY) {
		bringToFront();
		this.isDragging = true;
		this.dragOffsetX = mouseX - this.x;
		this.dragOffsetY = mouseY - this.y;
	}

	@Override
	public void update() {
		if (this.isDragging) {
			this.x = OS.clampInt(OS.desk.x + 1, OS.mouseX - this.dragOffsetX, OS.desk.x + OS.desk.width - this.width);
			this.y = OS.clampInt(OS.desk.y + 1, OS.mouseY - this.dragOffsetY, OS.desk.y + OS.desk.height - this.height);
		}
		if (this.expires && !OS.isPaused) {
			this.expiration += OS.expirationSpeed * Time.dt();
			if (this.expiration >= 1.0) {
				this.destroy();
				OS.crashes++;
			}
		}
		if (this.childTask != null) {
			this.childTask.update();
		}
	}

	@Override
	public void render(Graphics2D g) {
		// Draw box shadow
		g.setColor(GameColor.transparentize(GameColor.BLACK, 0.5));
		g.fillRect(this.x + this.boxShadowThickness, this.y + this.boxShadowThickness, this.width, this.height);

		// Draw header + expiration
		g.setColor(colorHeaderBg);
		g.fillRect(this.x, this.y, this.width, this.headerHeight);
		if (this.expires) {
			g.setColor(GameColor.DMAGENTA);
			g.fillRect(this.x, this.y, (int)(this.width * this.expiration), this.headerHeight);
		}
		g.setColor(colorBorder);
		g.drawRect(this.x, this.y, this.width-1, this.headerHeight-1);
		Text.drawText(g, this.title, this.x+1 + this.headerPadding, this.y - Text.getHeight()/2 + this.headerHeight/2, colorHeaderText);

		// Draw body
		g.setColor(colorContentBg);
		g.fillRect(this.x, this.y-1 + this.headerHeight, this.width, this.contentHeight);
		g.setColor(colorBorder);
		g.drawRect(this.x, this.y-1 + this.headerHeight, this.width-1, this.contentHeight-1);
		Text.drawText(g, this.content, this.x+2 + this.contentPadding, this.y + headerHeight + this.contentPadding, colorContentText, this.wrap);

		// Draw outline
		if (OS.stackAtCursor == null) {
			g.setColor(GameColor.TRANSPARENT);
			if (this.isHeaderHovered) {
				g.setColor(GameColor.WHITE);
			}
			if (this.isActive) {
				g.setColor(GameColor.YELLOW);
			}
			g.drawRect(this.x-1, this.y-1, this.width+1, this.height+1);
		}

		// Draw process
		if (this.childProcess != null) {
			int left = this.x + this.width - this.processPanelWidth - 4;
			int top = this.y + this.headerHeight + 4 - 1;

			g.setColor(GameColor.BLACK);
			g.fillRect(left, top, this.processPanelWidth, this.processPanelWidth);

			this.childProcess.render(g,
				left + (this.processPanelWidth - this.childProcess.segmentsWidth * this.childProcess.segmentSize) / 2 - (this.childProcess.minX * this.childProcess.segmentSize),
				top + (this.processPanelWidth - this.childProcess.segmentsHeight * this.childProcess.segmentSize) / 2 - (this.childProcess.minY * this.childProcess.segmentSize)
			);
		}
		
		// Draw task
		if (this.childTask != null) {
			this.childTask.render(g, taskX(), taskY());

			// Draw help icon
			int diameter = this.headerHeight - 5;
			int left = this.x + this.width - this.headerHeight + 2;
			int top = this.y + 2;
			int wrap = 15;

			// If mouse hovering over this guy
			if (OS.mouseCollides(left, top, diameter, diameter)) {
				g.setColor(GameColor.transparentize(GameColor.BLACK, 0.666666));
				g.fillRect(this.x + this.width + 1, this.y, Text.getWidth(this.childTask.guide, wrap) + 2, Text.getHeight(this.childTask.guide, wrap) + 2);
				Text.drawText(g, this.childTask.guide, this.x + this.width + 3, this.y + 1, GameColor.WHITE, wrap);
				g.setColor(GameColor.DCYAN);
				OS.cursorMode = 0;
			}
			else {
				g.setColor(GameColor.BLUE);
			}
			g.drawOval(left, top, diameter, diameter);
			g.fillOval(left, top, diameter, diameter);
			g.setColor(GameColor.WHITE);
			Text.drawText(g, "?", left + diameter/2 - Text.getWidth()/2 + 1, top + diameter/2 - Text.getHeight()/2);
		}
	}
	public int taskX() {
		return this.x + this.contentPadding + 2;
	}
	public int taskY() {
		return this.y + this.headerHeight + this.contentPadding + Text.getHeight() * 2;
	}

	public void destroy() {
		if (OS.activeWindow == this) {
			OS.activeWindow = null;
		}
		int windowIndex;
		for (windowIndex = 0; windowIndex < OS.desk.windows.size(); windowIndex++) {
			if (OS.desk.windows.get(windowIndex) == this) {
				OS.desk.windows.remove(windowIndex);
				break;
			}
		}
	}
}