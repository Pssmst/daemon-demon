package game;

import game.tasks.Task;
import game.tasks.TaskPayload;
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
	public static final int padding = 12;

	public static final QuadCurve2D.Float curve = new QuadCurve2D.Float();

	// Cursor (These are polygon coordinates)
	private static final int[] CURSOR_OUTER_X = { 0, 10, 5, 4, 0 };
	private static final int[] CURSOR_OUTER_Y = { -1, 9, 9, 8, 12 };
	private static final int[] CURSOR_INNER_X = { 1, 8, 5, 4, 1 };
	private static final int[] CURSOR_INNER_Y = { 1, 8, 8, 7, 10 };

	// Input
	public static int mouseX;
	public static int mouseY;
	public boolean shouldDrawCursor;
	public static boolean isTypingPayload;

	// Game
	public static int day;
	public static int points;
	public static int lastValidId;
	public static int id;
	public static double delayUntilNextProcessRequest;

	public static ArrayList<Process> processes;
	public static Process processAtCursor;
	public static Stack stackAtCursor;
	public static Task activeTask;

	public static RAMTray ramTray;
	public static CPUTray cpuTray;
	public static Desk desk;

	public OS(String name, int width, int height, int scale) {
		super(name, width, height, scale);
		OS.day = 0;
		OS.points = 0;
		OS.id = 400;
		OS.lastValidId = 400;

		OS.processes = new ArrayList<>();
		OS.ramTray = new RAMTray(OS.padding, Text.getHeight()+1 + OS.padding);
		OS.cpuTray = new CPUTray(OS.padding, Text.getHeight()+1 + OS.padding + OS.ramTray.maxSize + OS.padding);
		OS.desk = new Desk();

		Time.reset();
	}

	@Override
	public void init() {
		GameColor.setTheme();

		OS.ramTray.init();
		OS.cpuTray.init();
		OS.desk.init();

		OS.setDelayUntilNextProcessRequest();
	}

	public static void setDelayUntilNextProcessRequest() {
		OS.delayUntilNextProcessRequest = Rand.randDouble(2,2);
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
		Time.update();

		OS.mouseX = getMouseX();
		OS.mouseY = getMouseY();

		// Tick down timer to generate new process request
		OS.delayUntilNextProcessRequest -= Time.dt();
		if (OS.delayUntilNextProcessRequest <= 0 && OS.desk.requestedProcesses.isEmpty()) {
			OS.setDelayUntilNextProcessRequest();
			OS.desk.newProcessRequest();
		}

		// Scale the process at the cursor in relation to how close it is to the RAM tray
		if (OS.processAtCursor != null) {
			int ramTrayRightX = OS.ramTray.x + OS.ramTray.width;
			double closenessToRamTray = OS.clampDouble(0.0, 1 - ((double)OS.mouseX - ramTrayRightX) / (OS.processAtCursor.initialClickX - ramTrayRightX), 1.0);
			OS.processAtCursor.setSizes((int)(OS.processAtCursor.initialSegmentSize + (OS.ramTray.segmentSize - OS.processAtCursor.initialSegmentSize) * closenessToRamTray));
		}

		OS.ramTray.update();
		OS.cpuTray.update();
		OS.desk.update();

		if (OS.activeTask != null && OS.activeTask.isActive) {
			OS.activeTask.update();
		}
	}

	@Override
	public void render(Graphics2D g) {
		g.setFont(Text.font);
		
		// Draw GameObjects
		OS.ramTray.render(g);
		OS.cpuTray.render(g);
		OS.desk.render(g);

		// Draw active task
		if (OS.activeTask != null && OS.activeTask.isActive) {
			OS.activeTask.render(g);
		}

		// Draw process at cursor
		if (OS.processAtCursor != null) {
			OS.processAtCursor.render(g, OS.mouseX - OS.processAtCursor.segmentSize/2, OS.mouseY - OS.processAtCursor.segmentSize/2);
		}

		// Draw stack at cursor (curve)
		int index;
		Stack stack;
		float x1;
		float y1;
		float x2;
		float y2;
		if (OS.stackAtCursor != null) {
			for (Process process : OS.processes) {
				for (index = 1; index < process.segments.size(); index++) {
					stack = (Stack)process.segments.get(index);
					if (stack.tid == OS.stackAtCursor.tid) {
						x1 = OS.ramTray.x + stack.ramX * OS.ramTray.segmentSize + OS.ramTray.segmentSize / 2.0f;
						y1 = OS.ramTray.y + stack.ramY * OS.ramTray.segmentSize + OS.ramTray.segmentSize / 2.0f;
						x2 = OS.mouseX;
						y2 = OS.mouseY;

						g.setColor(GameColor.WHITE);
						curve.setCurve(x1, y1, Math.max(x1, x2) + 30.0f, (y1 + y2) / 2.0f, x2, y2);
						g.draw(curve);
					}
				}
			}
		}

		// Draw system details
		g.setColor(GameColor.BLACK);
		g.fillRect(0, 0, Game.gameDim.width, Text.getHeight());
		g.setColor(GameColor.WHITE);
		g.drawLine(0, Text.getHeight(), Game.gameDim.width, Text.getHeight());
		Text.drawText(g, String.format(
			"Day %d │ %.2fs │ %d₿ │ %s",
			OS.day, Time.elapsed / 1000.0, OS.points, GameColor.currentThemeName
		), 0, 0);

		// Draw process info
		String processInfoStr;
		String fullProcessInfoStr;
		for (Process process : OS.processes) {
			for (Segment segment : process.segments) {
				if (!segment.drawOutline) continue;

				processInfoStr = (segment.isHeap
					? "HEAP\n" + segment.parentProcess.toString1()
					: String.format("STACK (%s)\n%s\nTID: %s", ((Stack)segment).task.name.toUpperCase(), segment.parentProcess.toString1(), ((Stack)segment).tid)
				);
				fullProcessInfoStr = processInfoStr + "\n" + segment.parentProcess.toString2();

				g.setColor(GameColor.transparentize(GameColor.BLACK, 0.5));
				g.fillRect(OS.mouseX + 15, OS.mouseY + 15, Text.getWidth(fullProcessInfoStr), Text.getHeight(fullProcessInfoStr));
				Text.drawText(g,
					segment.parentProcess.toString2(), OS.mouseX + 15,
						Text.drawText(g, processInfoStr, OS.mouseX + 15, OS.mouseY + 15, segment.parentProcess.color),
					segment.parentProcess.dColor
				);
			}
		}


		// Draw cursor
		if (this.shouldDrawCursor) {
			g.translate(OS.mouseX, OS.mouseY);
			g.setColor(GameColor.WHITE);
			g.fillPolygon(CURSOR_OUTER_X, CURSOR_OUTER_Y, 5);
			g.setColor(GameColor.BLACK);
			g.fillPolygon(CURSOR_INNER_X, CURSOR_INNER_Y, 5);
			g.translate(-OS.mouseX, -OS.mouseY);
		}
	}

	@Override
	public void mousePressed(MouseEvent e) {
		Stack stack;
		int index;
		int mouseRamX;
		int mouseRamY;

		// Left click
		if (e.getButton() == MouseEvent.BUTTON1) {

			// Do window dragging
			for (Window window : OS.desk.windows) {
				if (window.isHovered) {
					window.drag(OS.mouseX, OS.mouseY);
					break;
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
					if (window.isHovered && window.parentProcess != null) {
						if (OS.desk.requestedProcesses.remove(window.parentProcess)) {
							OS.processAtCursor = window.parentProcess;
							OS.processAtCursor.initialClickX = OS.mouseX;
							OS.desk.windows.remove(windowIndex);
						}
					}
				}
			}
		}
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		Stack stack;
		int index;
		int threadIndex;
		
		// Left click
		if (e.getButton() == MouseEvent.BUTTON1) {

			// Stop window dragging
			for (Window window : OS.desk.windows) {
				window.isDragging = false;
			}

			// Place stack into logical processor
			if (OS.stackAtCursor != null) {
				for (Core core : OS.cpuTray.cores) {
					for (threadIndex = 0; threadIndex < Core.numLogicalProcessors; threadIndex++) {
						if (core.logicalProcessors[threadIndex].isHovered && core.tryLoadStack(OS.stackAtCursor, threadIndex)) {
							return;
						}
					}
				}
				OS.stackAtCursor = null;
				return;
			}

			// If clicked in CPU, begin task
			for (Core core : OS.cpuTray.cores) {
				for (index = 0; index < core.logicalProcessors.length; index++) {
					stack = (Stack)core.logicalProcessors[index].childStack;
					if (stack != null && stack.parentLogicalProcessor.isHovered && !stack.task.isActive) {
						OS.activeTask = stack.task;
						OS.activeTask.init();
					}
				}
			}
		}
	}
	@Override
	public void mouseClicked(MouseEvent e) {
		//System.out.printf("Mouse Clicked: %s %s\n", OS.mouseX, OS.mouseY);
	}
	@Override
	public void mouseEntered(MouseEvent e) {
		this.shouldDrawCursor = true;
	}
	@Override
	public void mouseExited(MouseEvent e) {
		this.shouldDrawCursor = false;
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
	}

	// Keys
	@Override
	public void keyPressed(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_ESCAPE && Game.isFullscreen) {
			System.exit(0);
		}

		// For typing payload
		if (OS.isTypingPayload) {
			if (OS.activeTask.isActive && OS.activeTask.name.equals("payload")) {
				((TaskPayload)OS.activeTask).registerKeyEvent(e);
			}
		}
		// For not typing payload
		else {
			if (e.getKeyCode() == KeyEvent.VK_Q) {
				OS.ramTray.maxSize--;
				OS.ramTray.setSegmentSize();
			}
			if (e.getKeyCode() == KeyEvent.VK_E) {
				OS.ramTray.maxSize++;
				OS.ramTray.setSegmentSize();
			}
			if (OS.processAtCursor != null) {
				if (e.getKeyCode() == KeyEvent.VK_A) {
					OS.processAtCursor.rotate(false);
				}
				if (e.getKeyCode() == KeyEvent.VK_D) {
					OS.processAtCursor.rotate(true);
				}
			}
			if (e.getKeyCode() == KeyEvent.VK_Z) {
				OS.changeTheme(-1);
			}
			if (e.getKeyCode() == KeyEvent.VK_C) {
				OS.changeTheme(1);
			}
			if (e.getKeyCode() == KeyEvent.VK_B) {
				OS.desk.showBackground = !OS.desk.showBackground;
			}
		}
	}
	@Override public void keyReleased(KeyEvent e) {}
	@Override public void keyTyped(KeyEvent e) {}

	public static boolean mouseCollides(int x, int y, int width, int height) {
		return ((OS.mouseX > x) && (OS.mouseX < x + width) && (OS.mouseY > y) && (OS.mouseY < y + height));
	}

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
		OS game = new OS("Daemon Demon", 640, 360, 2);
		game.start();
	}
}