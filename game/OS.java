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
	public boolean shouldDrawMouse;
	public static boolean isMouseDown = false;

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
		OS.processes.clear();

		this.setDelayUntilNextProcessRequest();
	}

	public static void setDelayUntilNextProcessRequest() {
		OS.delayUntilNextProcessRequest = Rand.randDouble(15,35);
	}

	@Override
	public void update() {
		Time.update();

		OS.mouseX = getMouseX();
		OS.mouseY = getMouseY();

		// Tick down timer to generate new process request
		OS.delayUntilNextProcessRequest -= Time.dt();
		if (OS.delayUntilNextProcessRequest <= 0) {
			OS.desk.newProcessRequest();
		}

		OS.ramTray.update();
		OS.cpuTray.update();
		OS.desk.update();
	}

	@Override
	public void render(Graphics g) {
		g.setFont(Text.font);
		OS.ramTray.render(g);
		OS.cpuTray.render(g);
		OS.desk.render(g);

		// Draw system details
		String str = "";
		for (Process process : OS.processes) {
			str += String.format("%s\n", process.pid);
		}

		g.setColor(GameColor.WHITE);
		g.drawLine(0, Text.getHeight(), Game.gameDim.width, Text.getHeight());
		Text.drawText(g, String.format("Day %d │ %.2fs │ %d₿ │ PID:%d, LAST:%d\nProcesses:\n%s", OS.day, Time.elapsed / 1000.0, OS.points, OS.id, OS.lastValidId, str), 0, 0);

		// Draw mouse last
		drawMouse(g);
	}

	// Mouse
	public void drawMouse(Graphics g) {
		if (this.shouldDrawMouse) {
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
		for (Window window : OS.desk.windows) {
			if (window.isHovered) {
				window.startDrag(OS.mouseX, OS.mouseY);
				break;
			}
		}
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		for (Window window : OS.desk.windows) {
			window.isDragged = false;
		}
		OS.isMouseDown = false;
		Segment segment;
		int index;
		int threadIndex;

		for (Process process : OS.processes) {
			for (index = 1; index < process.segments.length; index++) { // Starting at 1 removes the heap
				segment = process.segments[index];

				if (segment != null && segment.isHovered && !((Stack)segment).isActive) {
					// Try to populate the first available logical processor across all cores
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
	@Override
	public void mouseClicked(MouseEvent e) {
		//System.out.printf("Mouse Clicked: %s %s\n", OS.mouseX, OS.mouseY);
	}
	@Override
	public void mouseEntered(MouseEvent e) {
		this.shouldDrawMouse = true;
	}
	@Override
	public void mouseExited(MouseEvent e) {
		this.shouldDrawMouse = false;
	}

	// Keys
	@Override
	public void keyPressed(KeyEvent e) {
		// Press escape to close game
		if (Game.fullscreen && e.getKeyCode() == KeyEvent.VK_ESCAPE) {
			System.exit(0);
		}
		if (e.getKeyCode() == KeyEvent.VK_Q) {
			OS.ramTray.maxSize--;
			OS.ramTray.setSizes();
		}
		if (e.getKeyCode() == KeyEvent.VK_E) {
			OS.ramTray.maxSize++;
			OS.ramTray.setSizes();
		}
		// Press enter to accept the top-most process request
		if (!OS.desk.requestedProcesses.isEmpty() && e.getKeyCode() == KeyEvent.VK_ENTER) {
			Process targetProcess = null;
			int windowIndex = -1;

			// Find the least-recent window that belongs to a requested process
			for (int i = 0; i < OS.desk.windows.size(); i++) {
				int winPID = OS.desk.windows.get(i).assignedPID;
				for (Process p : OS.desk.requestedProcesses) {
					if (p.pid == winPID) {
						targetProcess = p;
						windowIndex = i;
						break;
					}
				}
				if (targetProcess != null) {
					break;
				}
			}

			if (targetProcess != null) {
				boolean placed = false;

				// Search RAMTray grid for the first available spot
				for (int row = 0; row < OS.ramTray.segmentsHeight && !placed; row++) {
					for (int col = 0; col < OS.ramTray.segmentsWidth && !placed; col++) {
						if (OS.ramTray.tryPlaceProcess(targetProcess, col, row)) {
							placed = true;
						}
					}
				}

				if (placed) {
					OS.processes.add(targetProcess);
					OS.desk.requestedProcesses.remove(targetProcess);
					OS.desk.windows.remove(windowIndex);
				}
			}
			/*
			int index;
			OS.processes.add(OS.desk.requestedProcess);
			OS.ramTray.tryPlaceProcess(OS.desk.requestedProcess, 4, 4);

			// Delete window with correct PID
			for (index = 0; index < OS.desk.windows.size(); index++) {
				if (OS.desk.windows.get(index).assignedPID == OS.desk.requestedProcess.pid) {
					OS.desk.windows.remove(index);
				}
			}
			OS.desk.requestedProcess = null;
			OS.desk.waitingOnRequestedProcessResponse = false;
			*/
		}
	}
    @Override public void keyReleased(KeyEvent e) {}
	@Override public void keyTyped(KeyEvent e) {}

	public static void main(String[] args) {
		OS game = new OS("Daemon Demon", 640, 360, 2);
		game.start();
	}
}