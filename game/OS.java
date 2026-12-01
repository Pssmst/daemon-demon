package game;

import game.menus.GameOverMenu;
import game.menus.PauseMenu;
import game.menus.StartMenu;
import game.processes.Process;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.QuadCurve2D;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HexFormat;

public class OS extends Game {
	private static final long serialVersionUID = -7523847267503799375L;
	public static final QuadCurve2D.Float curve = new QuadCurve2D.Float();

	public static final int PADDING = 12;

	// Cursor
	public static int mouseX;
	public static int mouseY;

	public static int cursorMode;
	public boolean shouldDrawCursor;

	public static Process processAtCursor;
	public static Stack stackAtCursor;

	private final int[][] POLY_CURSOR = { {0,10,5,4,0}, {-1,9,9,8,12}, {1,8,5,4,1}, {1,8,8,7,10} };
	private final int[][] POLY_MOVE = { {-1,2,2,7,7,2,2,-1,-1,-6,-6,-1}, {-6,-6,-1,-1,2,2,7,7,2,2,-1,-1}, {0,1,1,6,6,1,1,0,0,-5,-5,0}, {-5,-5,0,0,1,1,6,6,1,1,0,0} };

	// Meta
	public static boolean canInit;
	public static boolean isInStart;
	public static boolean isPaused;
	public static boolean isGameOver;

	// Game
	public static int id;
	public static int points;
	public static int crashes;

	// Top level game
	public static Window activeWindow;
	public static ArrayList<Process> processes;

	// New process requests
	public static double delayUntilNextProcessRequest;
	public static double delayTimerMultiplier;
	public static double delayTimerMin;
	public static double delayTimerMax;
	public static double expirationSpeed;
	
	// UI objects
	public static StartMenu startMenu;
	public static PauseMenu pauseMenu;
	public static GameOverMenu gameOverMenu;

	// Game objects
	public static RAMTray ramTray;
	public static CPUTray cpuTray;
	public static Desk desk;

	public OS(String name, int width, int height, int scale) {
		super(name, width, height, scale);
		State.load();
		GameColor.setTheme();

		OS.canInit = false;
		OS.isInStart = true;
		OS.isPaused = true;
		OS.isGameOver = false;

		OS.startMenu = new StartMenu();
		OS.pauseMenu = new PauseMenu();
		OS.gameOverMenu = new GameOverMenu();

		OS.processes = new ArrayList<>();
		
		OS.ramTray = new RAMTray();
		OS.cpuTray = new CPUTray();
		OS.desk = new Desk();
	}

	@Override
	public void init() {
		Time.reset();

		OS.isPaused = false;
		OS.isGameOver = false;

		OS.id = 400;
		OS.points = 0;
		OS.crashes = 0;

		OS.delayTimerMultiplier = 0.96;
		OS.delayTimerMin = 15.0;
		OS.delayTimerMax = 19.0;
		OS.expirationSpeed = 0.055;

		OS.processes.clear();
		
		OS.ramTray.init();
		OS.cpuTray.init();
		OS.desk.init();

		OS.setDelayUntilNextProcessRequest();
	}

	public static void setDelayUntilNextProcessRequest() {
		OS.delayUntilNextProcessRequest = Rand.randDouble(OS.delayTimerMin, OS.delayTimerMax);
		OS.delayTimerMin = Math.max(.5, OS.delayTimerMin * OS.delayTimerMultiplier);
		OS.delayTimerMax = Math.max(.5, OS.delayTimerMax * OS.delayTimerMultiplier);
	}

	public static void changeTheme(int step) {
		GameColor.themeIndex = Math.floorMod(GameColor.themeIndex + step, GameColor.THEMES.length);
		GameColor.setTheme();

		OS.desk.rebuildBackground();
		for (Window window : OS.desk.windows) {
			window.applyWindowTheme();
		}
		for (Process process : OS.processes) {
			process.applyColors();
		} 
		for (Process process : OS.desk.requestedProcesses) {
			process.applyColors();
		}
		if (OS.processAtCursor != null) {
			OS.processAtCursor.applyColors();
		}
	}

	@Override
	public void update() {
		if (OS.canInit) {
			OS.canInit = false;
			OS.isInStart = false;
			init();
		}

		Time.update();

		OS.cursorMode = 0;
		OS.mouseX = getMouseX();
		OS.mouseY = getMouseY();

		// Tick down timer to generate new process request
		if (!OS.isInStart && !OS.isPaused) {
			OS.delayUntilNextProcessRequest -= Time.dt();
			if (OS.delayUntilNextProcessRequest <= 0) {
				OS.setDelayUntilNextProcessRequest();
				OS.desk.newProcessRequest();
			}
		}
		
		// Scale the process at the cursor in relation to how close it is to the RAM tray
		if (OS.processAtCursor != null) {
			int ramTrayRightX = OS.ramTray.x + OS.ramTray.width;
			double closenessToRamTray = OS.clampDouble(0.0,
				1 - ((double)OS.mouseX - ramTrayRightX) / Math.max(OS.processAtCursor.initialClickX - ramTrayRightX, 1),
			1.0);
			OS.processAtCursor.setSizes((int)(OS.processAtCursor.initialSegmentSize + (OS.ramTray.segmentSize - OS.processAtCursor.initialSegmentSize) * closenessToRamTray));
		}

		OS.startMenu.update();
		OS.pauseMenu.update();
		OS.gameOverMenu.update();

		if (!OS.isInStart && !OS.isGameOver) {
			OS.ramTray.update();
			OS.cpuTray.update();
			OS.desk.update();
		}

		// Game over if a process request crashes 10 times
		if (OS.crashes > 9 && !OS.isGameOver) {
			OS.isGameOver = true;
			OS.isPaused = true;
		}
	}

	public void renderGameObjects(Graphics2D g) {
		OS.ramTray.render(g);
		OS.cpuTray.render(g);
		OS.desk.render(g);
	}

	public void renderSystemDetails(Graphics2D g) {
		g.setColor(GameColor.BLACK);
		g.fillRect(0, 0, Game.gameDim.width, Text.getHeight());

		// Render top text
		Text.drawText(g, String.format(
			"Day %d │ %.2fs │ ₿%d │ ☼%s",
			State.day, Time.elapsed / 1000.0, OS.points, OS.crashes
		), 0, 0, GameColor.WHITE);

		// Render color palette
		int colorIndex = 0;
		int a;
		int b;
		int colorRectWidth = 8;
		int colorRectHeight = Math.ceilDiv(Text.getHeight(), 2);
		int paletteX = Game.gameDim.width - colorRectWidth * 8;
		Color[] palette = GameColor.currentPalette();

		for (a = 0; a < 2; a++) {
			for (b = 0; b < 8; b++) {
				g.setColor(palette[colorIndex]);
				g.fillRect(paletteX + b * colorRectWidth, a * colorRectHeight, colorRectWidth, colorRectHeight);
				colorIndex++;
			}
		}
		Text.drawText(g, GameColor.currentThemeName, paletteX - Text.getWidth(GameColor.currentThemeName) - Text.getWidth()/2, 0);

		g.setColor(GameColor.WHITE);
		g.drawLine(0, Text.getHeight(), Game.gameDim.width, Text.getHeight());
	}

	public void renderProcessInfo(Graphics2D g) {
		String processInfoStr;
		String fullProcessInfoStr;
		for (Process process : OS.processes) {
			for (Segment segment : process.segments) {
				if (!segment.drawOutline) continue;

				processInfoStr = (segment.isHeap
					? "HEAP\n" + segment.parentProcess.toString1()
					: String.format("STACK (%s)\n%s\nTID: %s", ((Stack)segment).task.name, segment.parentProcess.toString1(), ((Stack)segment).tid)
				);
				fullProcessInfoStr = processInfoStr + "\n" + segment.parentProcess.toString2();

				g.setColor(GameColor.transparentize(GameColor.BLACK, 0.5));
				g.fillRect(OS.mouseX + 15, OS.mouseY + 15, Text.getWidth(fullProcessInfoStr), Text.getHeight(fullProcessInfoStr));
				Text.drawText(g, segment.parentProcess.toString2(), OS.mouseX + 15,
					Text.drawText(g, processInfoStr, OS.mouseX + 15, OS.mouseY + 15, segment.parentProcess.color),
				segment.parentProcess.dColor);
			}
		}
	}

	public void renderUIObjects(Graphics2D g) {
		OS.startMenu.render(g);
		OS.pauseMenu.render(g);
		OS.gameOverMenu.render(g);
	}

	public void renderCursor(Graphics2D g) {
		if (!this.shouldDrawCursor) return;

		// Render process at cursor
		if (OS.processAtCursor != null) {
			OS.processAtCursor.render(g, OS.mouseX - OS.processAtCursor.segmentSize / 2, OS.mouseY - OS.processAtCursor.segmentSize / 2);
		}

		// Render stack at cursor
		float x1;
		float y1;
		float x2;
		float y2;
		if (OS.stackAtCursor != null) {
			if (OS.stackAtCursor != null) {
				x1 = OS.ramTray.x + OS.stackAtCursor.ramX * OS.ramTray.segmentSize + OS.ramTray.segmentSize / 2.0f;
				y1 = OS.ramTray.y + OS.stackAtCursor.ramY * OS.ramTray.segmentSize + OS.ramTray.segmentSize / 2.0f;
				x2 = OS.mouseX;
				y2 = OS.mouseY;

				g.setColor(GameColor.WHITE);
				curve.setCurve(x1, y1, Math.max(x1, x2) + 30.0f, (y1 + y2) / 2.0f, x2, y2);
				g.draw(curve);
			}
		}

		// Render cursor
		g.translate(OS.mouseX, OS.mouseY);
		switch (OS.cursorMode) {
			case 0:
				g.setColor(GameColor.WHITE);
				g.fillPolygon(POLY_CURSOR[0], POLY_CURSOR[1], 5);
				g.setColor(GameColor.BLACK);
				g.fillPolygon(POLY_CURSOR[2], POLY_CURSOR[3], 5);
				break;
			case 1:
				g.setColor(GameColor.WHITE);
				g.fillPolygon(POLY_MOVE[0], POLY_MOVE[1], POLY_MOVE[0].length);
				g.setColor(GameColor.BLACK);
				g.fillPolygon(POLY_MOVE[2], POLY_MOVE[3], POLY_MOVE[2].length);
				break;
		}
		g.translate(-OS.mouseX, -OS.mouseY);
	}

	@Override
	public void render(Graphics2D g) {
		g.setFont(Text.font);

		if (!OS.isInStart && !OS.isGameOver) {
			renderGameObjects(g);
			renderSystemDetails(g);
			renderProcessInfo(g);
		}
		renderUIObjects(g);
		renderCursor(g);
	}

	@Override
	public void mousePressed(MouseEvent e) {
		Stack stack;
		int index;
		int mouseRamX;
		int mouseRamY;
		
		// Left click
		if (e.getButton() == MouseEvent.BUTTON1) {

			Window clicked = null;
			for (index = OS.desk.windows.size() - 1; index >= 0; index--) {
				if (OS.desk.windows.get(index).isHovered) {
					clicked = OS.desk.windows.get(index);
					break;
				}
			}
			OS.setActiveWindow(clicked);
			if (clicked != null) {
				clicked.bringToFront();
				if (clicked.isHeaderHovered) {
					clicked.drag(OS.mouseX, OS.mouseY);
				}
			}

			// Place process into RAM
			if (OS.processAtCursor != null) {
				mouseRamX = OS.mouseX - OS.ramTray.x;
				mouseRamY = OS.mouseY - OS.ramTray.y;

				// Load process at cursor into RAM tray
				if (OS.processAtCursor != null) {
					if (mouseRamX >= 0 && mouseRamY >= 0 && OS.ramTray.tryPlaceProcess(OS.processAtCursor, mouseRamX / OS.ramTray.segmentSize, mouseRamY / OS.ramTray.segmentSize)) {
						OS.processes.add(OS.processAtCursor);
						OS.processAtCursor = null;
					}
				}
			}

			// Place stack at cursor
			for (Process process : OS.processes) {
				for (index = 1; index < process.segments.size(); index++) {
					stack = (Stack)process.segments.get(index);

					if (stack.isHoveredRAM && !stack.isInCPU) {
						OS.stackAtCursor = stack;
					}
				}
			}
		}
		
		// Right click
		if (e.getButton() == MouseEvent.BUTTON3) {
			int windowIndex;
			Window window;

			// Find the least-recent window that belongs to a requested process
			if (OS.processAtCursor == null && OS.stackAtCursor == null) {
				for (windowIndex = 0; windowIndex < OS.desk.windows.size(); windowIndex++) {
					window = OS.desk.windows.get(windowIndex);
					if (window.isHovered && window.childProcess != null) {
						if (OS.desk.requestedProcesses.remove(window.childProcess)) {
							OS.processAtCursor = window.childProcess;
							OS.processAtCursor.initialClickX = OS.mouseX;
							window.destroy();
						}
					}
				}
			}
		}
		// Forward the click to the task at cursor
		if (OS.activeWindow != null && OS.activeWindow.childTask != null && OS.activeWindow.isHovered && !OS.activeWindow.isHeaderHovered) {
			OS.activeWindow.childTask.mousePressed(e);
		}
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		Stack stack;
		int index;
		int threadIndex;
		
		// Left click
		if (e.getButton() == MouseEvent.BUTTON1) {
			// Click UI buttons
			if (OS.isInStart || OS.isPaused || OS.isGameOver) {
				OS.pauseMenu.click();
				OS.startMenu.click();
				OS.gameOverMenu.click();
				return;
			}
			
			// Stop window dragging
			for (Window window : OS.desk.windows) {
				window.isDragging = false;
			}

			// Release mouse in task
			if (OS.activeWindow != null && OS.activeWindow.childTask != null) {
				OS.activeWindow.childTask.mouseReleased(e);
			}

			// Place stack into logical processor
			if (OS.stackAtCursor != null) {
				for (Core core : OS.cpuTray.cores) {
					for (threadIndex = 0; threadIndex < State.numLogicalProcessors; threadIndex++) {
						if (core.logicalProcessors[threadIndex].isHovered && core.tryLoadStack(OS.stackAtCursor, threadIndex)) {
							return;
						}
					}
				}
				OS.stackAtCursor = null;
				return;
			}

			if (OS.isInStart) return;

			// If clicked in CPU, begin task
			for (Core core : OS.cpuTray.cores) {
				for (index = 0; index < core.logicalProcessors.length; index++) {
					stack = (Stack)core.logicalProcessors[index].childStack;
					if (stack != null && stack.parentLogicalProcessor.isHovered && !stack.task.isActive) {
						stack.task.init();
					}
				}
			}
		}
	}
	@Override
	public void mouseClicked(MouseEvent e) {
		// Do nothing because this method sucks
	}
	@Override
	public void mouseEntered(MouseEvent e) {
		this.shouldDrawCursor = true;
	}
	@Override
	public void mouseExited(MouseEvent e) {
		this.shouldDrawCursor = false;
	}

	// Just in case the window initializes weird and the mouse isn't considered "entered"
	@Override
	public void mouseMoved(MouseEvent e) {
		super.mouseMoved(e);
		this.shouldDrawCursor = true;
	}

	@Override
	public void mouseWheelMoved(MouseWheelEvent e) {
		int notches = e.getWheelRotation();

		// Rotate the held process with the scroll wheel
		if (OS.processAtCursor != null) {
			if (notches < 0) {
				OS.processAtCursor.rotate(true);
			} else if (notches > 0) {
				OS.processAtCursor.rotate(false);
			}
		}
		else if (OS.activeWindow != null && OS.activeWindow.childTask != null && OS.activeWindow.isHovered) {
			OS.activeWindow.childTask.mouseWheelMoved(e);
		}
	}

	// Keys
	@Override
	public void keyPressed(KeyEvent e) {
		int keyCode = e.getKeyCode();

		// Toggle fullscreen
		if (keyCode == KeyEvent.VK_F || keyCode == KeyEvent.VK_F11) {
			toggleFullscreen();
		}
		// Pause
		if (keyCode == KeyEvent.VK_ESCAPE && !OS.isInStart && !OS.isGameOver) {
			OS.isPaused = !OS.isPaused;
		}

		// If in task
		if (OS.activeWindow != null && OS.activeWindow.childTask != null) {
			OS.activeWindow.childTask.keyPressed(e);
		}
		// If not in task
		else {
			// Change ram tray size
			if (keyCode == KeyEvent.VK_I) {
				OS.ramTray.resize(State.ramTrayCols, State.ramTrayRows - 1);
			}
			if (keyCode == KeyEvent.VK_J) {
				OS.ramTray.resize(State.ramTrayCols - 1, State.ramTrayRows);
			}
			if (keyCode == KeyEvent.VK_K) {
				OS.ramTray.resize(State.ramTrayCols, State.ramTrayRows + 1);
			}
			if (keyCode == KeyEvent.VK_L) {
				OS.ramTray.resize(State.ramTrayCols + 1, State.ramTrayRows);
			}

			// Rotate process at cursor
			if (OS.processAtCursor != null) {
				if (keyCode == KeyEvent.VK_Q) {
					OS.processAtCursor.rotate(false);
				}
				if (keyCode == KeyEvent.VK_E) {
					OS.processAtCursor.rotate(true);
				}
			}

			// Change color theme
			if (keyCode == KeyEvent.VK_Z) {
				OS.changeTheme(-1);
			}
			if (keyCode == KeyEvent.VK_C) {
				OS.changeTheme(1);
			}

			// Toggle background
			if (keyCode == KeyEvent.VK_B) {
				OS.desk.showBackground = !OS.desk.showBackground;
			}

			// Save state
			if (keyCode == KeyEvent.VK_S) {
				System.out.println("Saved state");
				State.save();
			}
		}
	}
	@Override
	public void keyReleased(KeyEvent e) {
		if (OS.activeWindow != null && OS.activeWindow.childTask != null) {
			OS.activeWindow.childTask.keyReleased(e);
		}
	}
	@Override public void keyTyped(KeyEvent e) {}

	// Mouse hitbox
	public static boolean mouseCollides(int x, int y, int width, int height) {
		return mouseCollides(x, y, width, height, false);
	}
	public static boolean mouseCollides(int x, int y, int width, int height, boolean overridePause) {
		if (OS.isPaused && !overridePause) return false;
		return ((OS.mouseX > x) && (OS.mouseX < x + width) && (OS.mouseY > y) && (OS.mouseY < y + height));
	}

	public static void setActiveWindow(Window activeWindow) {
		for (Window window : OS.desk.windows) {
			window.isActive = false;
		}
		OS.activeWindow = activeWindow;
		if (activeWindow != null) {
			activeWindow.isActive = true;
		}
	}

	// Helpers
	public static int clampInt(int min, int var, int max) {
		return Math.max(min, Math.min(var, max));
	}
	public static double clampDouble(double min, double var, double max) {
		return Math.max(min, Math.min(var, max));
	}
	public static String stringToByteString(String str) {
		return HexFormat.ofDelimiter(" ").withUpperCase().formatHex(str.getBytes(StandardCharsets.UTF_8));
	}

	public static void main(String[] args) {
		OS game = new OS("Daemon Demon", 640, 360, 3);
		game.start();
	}
}