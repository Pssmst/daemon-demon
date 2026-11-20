package game;

import java.awt.Graphics2D;

public class RAMTray extends GameObject {
	public int maxSize = 148;
	public int segmentSize;

	public int gridWidth;
	public int gridHeight;
	public Segment[][] grid;
	
	public RAMTray(int x, int y) {
		super(x,y);
		this.gridWidth = 4;
		this.gridHeight = 4;
		setSegmentSize();
		init();
	}
	public void init() {
		this.grid = new Segment[this.gridHeight][this.gridWidth];
	}

	public void setSegmentSize() {
		this.segmentSize = this.maxSize / Math.max(this.gridWidth, this.gridHeight);
		this.width = this.gridWidth * this.segmentSize;
		this.height = this.gridHeight * this.segmentSize;
		for (Process process : OS.processes) {
			process.setSizes(this.segmentSize);
		}
	}

	@Override
	public void update() {
		Segment segment;
		int tileX;
		int tileY;
		int row;
		int col;
		
		for (row = 0; row < this.grid.length; row++) {
			for (col = 0; col < this.grid[0].length; col++) {
				segment = this.grid[row][col];
				if (segment != null) {
					tileX = this.x + this.segmentSize * col;
					tileY = this.y + this.segmentSize * row;
					segment.isHoveredRAM = OS.mouseCollides(tileX, tileY, this.segmentSize, this.segmentSize);
				}
			}
		}
	}

	@Override
	public void render(Graphics2D g) {
		int row;
		int col;
		int index;
		Segment segment;
		int x;
		int y;
		String processInfoStr;

		// Draw grid
		for (row = 0; row < this.grid.length; row++) {
			for (col = 0; col < this.grid[0].length; col++) {
				segment = this.grid[row][col];
				x = this.x + this.segmentSize * col;
				y = this.y + this.segmentSize * row;

				// Draw grid outline
				g.setColor(GameColor.DGRAY);
				g.drawRect(x, y, this.segmentSize, this.segmentSize);
			}
		}

		// Draw processes on grid
		for (Process process : OS.processes) {
			for (index = 0; index < process.segments.size(); index++) {
				segment = process.segments.get(index);
				x = this.x + this.segmentSize * segment.ramX;
				y = this.y + this.segmentSize * segment.ramY;
				if (segment.isHeap) {
					segment.parentProcess.render(g, x, y);
				}
			}
		}
		
		// Draw outlines of processes
		for (row = 0; row < this.grid.length; row++) {
			for (col = 0; col < this.grid[0].length; col++) {
				segment = this.grid[row][col];
				if (segment == null || !(segment.isHoveredRAM || segment.isHoveredCPU)) continue;

				if (segment.isHeap) {
					g.setColor(GameColor.WHITE);
					drawProcessOutline(g, segment.parentProcess, 2);
					
					processInfoStr = "HEAP\n" + segment.parentProcess.toString1();
				}
				else {
					g.setColor(GameColor.GRAY);
					drawProcessOutline(g, segment.parentProcess, 1);

					// Draw thick outline for currently selected item
					g.setColor(GameColor.WHITE);
					g.drawRect(this.x + this.segmentSize * col, this.y + this.segmentSize * row, this.segmentSize, this.segmentSize);
					g.drawRect(this.x + this.segmentSize * col - 1, this.y + this.segmentSize * row - 1, this.segmentSize + 2, this.segmentSize + 2);

					processInfoStr = String.format("STACK (%s)\n%s\nTID: %s", ((Stack)segment).task.name.toUpperCase(), segment.parentProcess.toString1(), ((Stack)segment).tid);
				}

				// Draw processInfo
				int strHeight = Text.drawText(g, processInfoStr, this.x + this.width + 4, this.y, segment.parentProcess.color);
				Text.drawText(g, segment.parentProcess.toString2(), this.x + this.width + 4, strHeight, segment.parentProcess.dColor);
			}
		}
	}

	public boolean tryPlaceProcess(Process process, int x, int y) {
		for (int index = 0; index < process.segments.size(); index++) {
			Segment segment = process.segments.get(index);
			int ramX = x + segment.relativeX;
			int ramY = y + segment.relativeY;

			if (ramX < 0 || ramX >= this.grid[0].length || ramY < 0 || ramY >= this.grid.length || this.grid[ramY][ramX] != null) {
				return false;
			}
		}

		process.setSizes(this.maxSize / Math.max(this.gridWidth, this.gridHeight));

		for (int index = 0; index < process.segments.size(); index++) {
			Segment segment = process.segments.get(index);
			int ramX = x + segment.relativeX;
			int ramY = y + segment.relativeY;

			segment.ramX = ramX;
			segment.ramY = ramY;
			this.grid[ramY][ramX] = segment;
		}
		return true;
	}

	private boolean isSameProcess(int col, int row, Process process) {
		return col >= 0 && col < this.grid[0].length
			&& row >= 0 && row < this.grid.length
			&& this.grid[row][col] != null
			&& this.grid[row][col].parentProcess == process;
	}
	// 																   Thickness expands OUT, not IN
	private void drawProcessOutline(Graphics2D g, Process process, int thickness) {
		int tileX;
		int tileY;
		int row;
		int col;
		int thickIndex;

		for (row = 0; row < this.grid.length; row++) {
			for (col = 0; col < this.grid[0].length; col++) {
				Segment segment = this.grid[row][col];
				if (segment != null && segment.parentProcess == process) {
					tileX = this.x + this.segmentSize * col;
					tileY = this.y + this.segmentSize * row;

					// Check cardinal neighbors once per tile
					boolean hasTop = isSameProcess(col, row - 1, process);
					boolean hasBottom = isSameProcess(col, row + 1, process);
					boolean hasLeft = isSameProcess(col - 1, row, process);
					boolean hasRight = isSameProcess(col + 1, row, process);

					for (thickIndex = 0; thickIndex < thickness; thickIndex++) {
						// Only extend outline outward if there is NO adjacent tile on that side
						int leftExt = (hasLeft ? 0 : thickIndex);
						int rightExt = (hasRight ? 0 : thickIndex);
						int topExt = (hasTop ? 0 : thickIndex);
						int bottomExt = (hasBottom ? 0 : thickIndex);

						// Top edge
						if (!hasTop) {
							g.drawLine(tileX - leftExt, tileY - thickIndex, tileX + this.segmentSize + rightExt, tileY - thickIndex);
						}
						// Bottom edge
						if (!hasBottom) {
							g.drawLine(tileX - leftExt, tileY + this.segmentSize + thickIndex, tileX + this.segmentSize + rightExt, tileY + this.segmentSize + thickIndex);
						}
						// Left edge
						if (!hasLeft) {
							g.drawLine(tileX - thickIndex, tileY - topExt, tileX - thickIndex, tileY + this.segmentSize + bottomExt);
						}
						// Right edge
						if (!hasRight) {
							g.drawLine(tileX + this.segmentSize + thickIndex, tileY - topExt, tileX + this.segmentSize + thickIndex, tileY + this.segmentSize + bottomExt);
						}
					}
				}
			}
		}
	}

	// When deleting a stack in a process chain, the chopped off head has to move back towards the heap to rechain itself
	// The way it does this is like the game "Snake" (Every stack follows its buddy's path to "slither" back into place)
	public void removeSegment(Segment targetSegment) {
		int deletedIndex = -1;
		int index;

		int emptyRamX = targetSegment.ramX;
		int emptyRamY = targetSegment.ramY;
		int nextEmptyRamX;
		int nextEmptyRamY;

		// Find where this segment is in the process's chain
		for (index = 0; index < targetSegment.parentProcess.segments.size(); index++) {
			if (targetSegment.parentProcess.segments.get(index) == targetSegment) {
				deletedIndex = index;
				break;
			}
		}
		if (deletedIndex <= 0) {
			return;
		}

		this.grid[emptyRamY][emptyRamX] = null; // Remove from RAM Tray
		targetSegment.parentProcess.segments.remove(deletedIndex); // Remove from parent process
		OS.points += 8;

		// Grab the Heap to calculate new relative offsets
		Heap heap = (Heap)targetSegment.parentProcess.segments.get(0);

		// Slide all subsequent connected segments forward like a snake
		for (index = deletedIndex; index < targetSegment.parentProcess.segments.size(); index++) {
			Segment currentSegment = targetSegment.parentProcess.segments.get(index);

			if (currentSegment != null) {
				nextEmptyRamX = currentSegment.ramX;
				nextEmptyRamY = currentSegment.ramY;
				this.grid[nextEmptyRamY][nextEmptyRamX] = null;
				this.grid[emptyRamY][emptyRamX] = currentSegment;

				currentSegment.ramX = emptyRamX;
				currentSegment.ramY = emptyRamY;

				// Update relative offsets so Process.render() draws them in the new spots
				currentSegment.relativeX = emptyRamX - heap.ramX;
				currentSegment.relativeY = emptyRamY - heap.ramY;

				emptyRamX = nextEmptyRamX;
				emptyRamY = nextEmptyRamY;
			}
		}

		// If there's literally just the heap left, remove the heap and its parent process
		int aliveSegments = 0;
		for (index = 0; index < targetSegment.parentProcess.segments.size(); index++) {
			if (targetSegment.parentProcess.segments.get(index) != null) {
				aliveSegments++;
			}
		}
		if (aliveSegments == 1) {
			this.grid[heap.ramY][heap.ramX] = null; // Remove from RAM Tray

			// Remove from OS.processes using the heap's PID
			for (index = 0; index < OS.processes.size(); index++) {
				if (heap.parentProcess.pid == OS.processes.get(index).pid) {
					OS.processes.remove(index);
					OS.points += 8;
					return;
				}
			}
		}
	}
}