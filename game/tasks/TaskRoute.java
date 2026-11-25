package game.tasks;

import game.GameColor;
import game.OS;
import game.Rand;
import game.Time;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

public class TaskRoute extends Task {
	private int COLS = Rand.randInt(7,8);
	private int ROWS = 6;
	private int NODE_SIZE = 15;
	private int NODE_HALF_SIZE = NODE_SIZE / 2;
	private double DEAD_CHANCE = Rand.randDouble(0.65, 0.75);
	private int MAX_TANGLE_SPAN = 2; // Max vertical row offset for diagonal routes
	private int TANGLES_PER_COL = 3; // Swap attempts per column gap

	private boolean[][] dead = new boolean[this.ROWS][this.COLS];
	private int[][] rightTarget = new int[this.ROWS][this.COLS - 1];
	private int[][] leftTarget = new int[this.ROWS][this.COLS];

	private int startRow;
	private int endRow;

	private int packetCol;
	private int packetRow;

	private int dropCol;
	private int dropRow;
	private double dropFlash;

	public TaskRoute(String description) {
		super("route", description);
		generate();
		this.packetCol = 0;
		this.packetRow = this.startRow;
	}

	// Generates node connections and a correct path
	private void generate() {
		boolean[][] onRoute = new boolean[this.ROWS][this.COLS];
		int row;
		int col;
		int target;
		int step;
		int index;

		int row1;
		int row2;
		int target1;
		int target2;

		// Tangle connections
		for (col = 0; col < this.COLS - 1; col++) {
			for (row = 0; row < this.ROWS; row++) {
				this.rightTarget[row][col] = row;
			}

			for (index = 0; index < this.TANGLES_PER_COL; index++) {
				row1 = Rand.randInt(0, this.ROWS - 1);
				row2 = OS.clampInt(0, row1 + Rand.randInt(-this.MAX_TANGLE_SPAN, this.MAX_TANGLE_SPAN), this.ROWS - 1);

				if (row1 != row2) {
					target1 = this.rightTarget[row1][col];
					target2 = this.rightTarget[row2][col];

					// Keep diagonal spans bounded so lines stay readable
					if (Math.abs(target2 - row1) <= this.MAX_TANGLE_SPAN && Math.abs(target1 - row2) <= this.MAX_TANGLE_SPAN) {
						this.rightTarget[row1][col] = target2;
						this.rightTarget[row2][col] = target1;
					}
				}
			}

			for (row = 0; row < this.ROWS; row++) {
				this.leftTarget[this.rightTarget[row][col]][col + 1] = row;
			}
		}

		row = Rand.randInt(0, this.ROWS - 1);
		this.startRow = row;

		// For each column, move up or down, then follow the node's right route
		for (col = 0; col < this.COLS - 1; col++) {
			target = OS.clampInt(0, row + Rand.randInt(-2, 2), this.ROWS - 1);
			step = (target - row < 1 ? (target - row == 0 ? 0 : -1) : 1);
			while (row != target) {
				onRoute[row][col] = true;
				row += step;
			}
			onRoute[row][col] = true;
			row = this.rightTarget[row][col];
		}
		onRoute[row][this.COLS - 1] = true;
		this.endRow = row;

		for (row = 0; row < this.ROWS; row++) {
			for (col = 0; col < this.COLS; col++) {
				this.dead[row][col] = !onRoute[row][col] && Rand.randDouble(0.0, 0.99) < this.DEAD_CHANCE;
			}
			// The last column is a firewall, so that's the only place the packet can arrive
			this.dead[row][this.COLS - 1] = (row != this.endRow);
		}
	}

	@Override
	public void keyPressed(KeyEvent e) {
		switch (e.getKeyCode()) {
			case KeyEvent.VK_UP: case KeyEvent.VK_W:
				move(0, -1);
				break;
			case KeyEvent.VK_DOWN: case KeyEvent.VK_S:
				move(0, 1);
				break;
			case KeyEvent.VK_LEFT: case KeyEvent.VK_A:
				move(-1, 0);
				break;
			case KeyEvent.VK_RIGHT: case KeyEvent.VK_D:
				move(1, 0);
				break;
		}
	}

	private void move(int dx, int dy) {
		int col = this.packetCol;
		int row = this.packetRow;

		if (dx == 1) {
			if (this.packetCol + 1 >= this.COLS) return;
			col = this.packetCol + 1;
			row = this.rightTarget[this.packetRow][this.packetCol];
		}
		else if (dx == -1) {
			if (this.packetCol - 1 < 0) return;
			col = this.packetCol - 1;
			row = this.leftTarget[this.packetRow][this.packetCol];
		}
		else if (dy != 0) {
			row = this.packetRow + dy;
			if (row < 0 || row >= this.ROWS) return;
		}
		else {
			return;
		}

		this.packetCol = col;
		this.packetRow = row;

		// If moved onto dead node, reset minigame
		if (this.dead[row][col]) {
			this.dropCol = col;
			this.dropRow = row;
			this.dropFlash = 1.0;
			this.packetCol = 0;
			this.packetRow = this.startRow;
		}
	}

	@Override
	public void update() {
		this.dropFlash = Math.max(0.0, this.dropFlash - Time.dt() * 3.0);
		this.completion = (double)this.packetCol / (this.COLS - 1);

		if (this.packetCol == this.COLS - 1) {
			this.end();
		}
	}

	@Override
	public void render(Graphics2D g, int x, int y) {
		if (this.parentWindow == null) return;

		int areaWidth = this.parentWindow.width - this.parentWindow.contentPadding * 2 - 3;
		int gridX = x + (areaWidth - this.COLS * this.NODE_SIZE) / 2;
		int row;
		int col;
		int centerX;
		int centerY;

		int nodeX;
		int nodeY;
		int nodeSize = 6;

		int nextRow;
		int nextY;

		// Draw lines between live nodes
		g.setColor(GameColor.DGRAY);
		for (row = 0; row < this.ROWS; row++) {
			for (col = 0; col < this.COLS; col++) {
				// If node isn't a dead node
				if (!this.dead[row][col]) {
					centerX = gridX + (col * this.NODE_SIZE) + NODE_HALF_SIZE;
					centerY = y + (row * this.NODE_SIZE) + NODE_HALF_SIZE;

					if (col + 1 < this.COLS) {
						nextRow = this.rightTarget[row][col];
						if (!this.dead[nextRow][col + 1]) {
							nextY = y + (nextRow * this.NODE_SIZE) + NODE_HALF_SIZE;
							g.drawLine(centerX, centerY, centerX + this.NODE_SIZE, nextY);
						}
					}
					if (row + 1 < this.ROWS && !this.dead[row + 1][col]) {
						g.drawLine(centerX, centerY, centerX, centerY + this.NODE_SIZE);
					}
				}
			}
		}


		// Highlight active node's live connections for clarity
		centerX = gridX + (this.packetCol * this.NODE_SIZE) + NODE_HALF_SIZE;
		centerY = y + (this.packetRow * this.NODE_SIZE) + NODE_HALF_SIZE;
		g.setColor(GameColor.GRAY);

		// Right node connection
		if (this.packetCol + 1 < this.COLS) {
			nextRow = this.rightTarget[this.packetRow][this.packetCol];
			if (!this.dead[nextRow][this.packetCol + 1]) {
				nextY = y + (nextRow * this.NODE_SIZE) + NODE_HALF_SIZE;
				g.drawLine(centerX, centerY, centerX + this.NODE_SIZE, nextY);
			}
		}
		// Left node connection (evil)
		if (this.packetCol - 1 >= 0) {
			int prevRow = this.leftTarget[this.packetRow][this.packetCol];
			if (!this.dead[prevRow][this.packetCol - 1]) {
				int prevY = y + prevRow * this.NODE_SIZE + NODE_HALF_SIZE;
				g.drawLine(centerX - this.NODE_SIZE, prevY, centerX, centerY);
			}
		}
		// Up node connection
		if (this.packetRow - 1 >= 0 && !this.dead[this.packetRow - 1][this.packetCol]) {
			g.drawLine(centerX, centerY, centerX, centerY - this.NODE_SIZE);
		}
		// Down node connection
		if (this.packetRow + 1 < this.ROWS && !this.dead[this.packetRow + 1][this.packetCol]) {
			g.drawLine(centerX, centerY, centerX, centerY + this.NODE_SIZE);
		}


		// Draw nodes
		for (row = 0; row < this.ROWS; row++) {
			for (col = 0; col < this.COLS; col++) {
				centerX = gridX + col * this.NODE_SIZE + NODE_HALF_SIZE;
				centerY = y + row * this.NODE_SIZE + NODE_HALF_SIZE;
				nodeX = centerX - 3;
				nodeY = centerY - 3;

				if (this.dead[row][col]) {
					boolean justHit = (this.dropFlash > 0.0 && row == this.dropRow && col == this.dropCol);
					g.setColor(justHit ? GameColor.RED : GameColor.DRED);
					g.drawLine(centerX - 2, centerY - 2, centerX + 2, centerY + 2);
					g.drawLine(centerX - 2, centerY + 2, centerX + 2, centerY - 2);
				}
				else {
					// Draw node background (doesn't erase lines)
					g.setColor(GameColor.BLACK);
					if (col == this.COLS - 1 || (row == this.startRow && col == 0)) {
						g.fillRect(centerX - 3, centerY - 3, 7, 7);
					} else {
						g.fillOval(nodeX, nodeY, nodeSize, nodeSize);
					}

					// Server
					if (col == this.COLS - 1) {
						g.setColor(GameColor.YELLOW);
						g.drawRect(nodeX, nodeY, nodeSize, nodeSize);
					}
					// Source
					else if (row == this.startRow && col == 0) {
						g.setColor(GameColor.GREEN);
						g.drawRect(nodeX, nodeY, nodeSize, nodeSize);
					}
					// Node
					else {
						g.setColor(GameColor.GRAY);
						g.drawOval(nodeX, nodeY, nodeSize, nodeSize);
					}
				}
			}
		}

		// Draw packet
		centerX = gridX + this.packetCol * this.NODE_SIZE + NODE_HALF_SIZE;
		centerY = y + this.packetRow * this.NODE_SIZE + NODE_HALF_SIZE;
		g.setColor(GameColor.WHITE);
		g.fillRect(centerX - 2, centerY - 2, 5, 5);
	}
}