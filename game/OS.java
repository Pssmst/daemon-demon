package game;

import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class OS extends Game {
	private static final long serialVersionUID = -7523847267503799375L;

	// Cursor (These are polygon coordinates)
	private static final int[] CURSOR_OUTER_X = { 0, 10, 5, 4, 0 };
	private static final int[] CURSOR_OUTER_Y = { -1, 9, 9, 8, 12 };
	private static final int[] CURSOR_INNER_X = { 1, 8, 5, 4, 1 };
	private static final int[] CURSOR_INNER_Y = { 1, 8, 8, 7, 10 };

	// Mouse
	public static int mouseX;
	public static int mouseY;
	public boolean shouldDrawCursor;

	// Game
	public static int day;
	public static int points;
	public static int lastValidId;
	public static int id;
	public static double delayUntilNextProcessRequest;

	// Game
	public static RAMTray ramTray;
	public static CPUTray cpuTray;
	public static Desk desk;
	public static ArrayList<Process> processes;
	public static Process processAtCursor;

	public OS(String name, int width, int height, int scale) {
		super(name, width, height, scale);
		OS.day = 0;
		OS.points = 0;
		OS.id = 400;
		OS.lastValidId = 400;

		OS.ramTray = new RAMTray(20, 20);
		OS.cpuTray = new CPUTray(20, 180);
		OS.desk = new Desk();
		OS.processes = new ArrayList<>();
		Time.reset();
	}

	@Override
	public void init() {
		GameColor.setTheme(GameColor.DOS);

		OS.ramTray.init();
		OS.cpuTray.init();
		OS.desk.init();

		OS.setDelayUntilNextProcessRequest();
	}

	public static void setDelayUntilNextProcessRequest() {
		OS.delayUntilNextProcessRequest = Rand.randDouble(3,6);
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
			int ramTrayRightX = OS.ramTray.x + (OS.ramTray.gridWidth * OS.ramTray.segmentSize);
			double closenessToRamTray = OS.clampDouble(0.0, 1 - ((double)OS.mouseX - ramTrayRightX) / (OS.processAtCursor.initialClickX - ramTrayRightX), 1.0);
			OS.processAtCursor.setSizes((int)(OS.processAtCursor.initialSegmentSize + (OS.ramTray.segmentSize - OS.processAtCursor.initialSegmentSize) * closenessToRamTray));
		}

		OS.ramTray.update();
		OS.cpuTray.update();
		OS.desk.update();
	}

	@Override
	public void render(Graphics g) {
		g.setFont(Text.font);
		
		// Draw GameObjects
		OS.ramTray.render(g);
		OS.cpuTray.render(g);
		OS.desk.render(g);

		// Draw process at cursor
		if (OS.processAtCursor != null) {
			OS.processAtCursor.render(g, OS.mouseX - OS.processAtCursor.segmentSize/2, OS.mouseY - OS.processAtCursor.segmentSize/2);
		}

		// Draw system details
		g.setColor(GameColor.BLACK);
		g.fillRect(0, 0, Game.gameDim.width, Text.getHeight());
		g.setColor(GameColor.WHITE);
		g.drawLine(0, Text.getHeight(), Game.gameDim.width, Text.getHeight());
		Text.drawText(g, String.format("Day %d │ %.2fs │ %d₿", OS.day, Time.elapsed / 1000.0, OS.points), 0, 0);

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
		// Left click
		if (e.getButton() == MouseEvent.BUTTON1) {
			if (OS.processAtCursor == null) {
				for (Window window : OS.desk.windows) {
					if (window.isHovered) {
						window.drag(OS.mouseX, OS.mouseY);
						break;
					}
				}
			}
			else {
				int mouseRamX = OS.mouseX - OS.ramTray.x;
				int mouseRamY = OS.mouseY - OS.ramTray.y;

				// Load process at cursor into RAM tray
				if (OS.processAtCursor != null) {
					if (mouseRamX >= 0 && mouseRamY >= 0) {
						if (OS.ramTray.tryPlaceProcess(OS.processAtCursor, mouseRamX / OS.ramTray.segmentSize, mouseRamY / OS.ramTray.segmentSize)) {
							OS.processes.add(OS.processAtCursor);
							OS.processAtCursor = null;
						}
					}
				}
			}
		}
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		// Left click
		if (e.getButton() == MouseEvent.BUTTON1) {
			Segment segment;
			int threadIndex;
			int index;

			// Stop window dragging
			for (Window window : OS.desk.windows) {
				window.isDragged = false;
			}

			// Load clicked stack into CPU
			for (Process process : OS.processes) {
				for (index = 1; index < process.segments.size(); index++) {
					segment = process.segments.get(index);

					if (segment != null && segment.isHovered && !((Stack)segment).isActive) {
						for (threadIndex = 0; threadIndex < Core.numLogicalProcessors; threadIndex++) {
							for (Core core : OS.cpuTray.cores) {
								if (core.tryLoadStack((Stack) segment, threadIndex)) {
									return;
								}
							}
						}
					}
				}
			}
		}

		// Right click
		if (e.getButton() == MouseEvent.BUTTON3) {
			int windowIndex;
			Window window;

			if (OS.processAtCursor == null) {
				// Find the least-recent window that belongs to a requested process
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

	// Keys
	@Override
	public void keyPressed(KeyEvent e) {
		// Escape
		if (e.getKeyCode() == KeyEvent.VK_ESCAPE && Game.fullscreen) {
			System.exit(0);
		}
		// Q
		if (e.getKeyCode() == KeyEvent.VK_Q) {
			OS.ramTray.maxSize--;
			OS.ramTray.setSegmentSize();
		}
		// E
		if (e.getKeyCode() == KeyEvent.VK_E) {
			OS.ramTray.maxSize++;
			OS.ramTray.setSegmentSize();
		}
	}
    @Override public void keyReleased(KeyEvent e) {}
	@Override public void keyTyped(KeyEvent e) {}

	public static void main(String[] args) {
		OS game = new OS("Daemon Demon", 640, 360, 2);
		game.start();
	}

	public static int clampInt(int min, int var, int max) {
		return Math.max(min, Math.min(var, max));
	}
	public static double clampDouble(double min, double var, double max) {
		return Math.max(min, Math.min(var, max));
	}
}