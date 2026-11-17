package game;

import java.awt.Graphics;

public class RAMTray extends GameObject {
	public int maxSize = 148;

	public boolean drawSegmentOutline;
	public boolean drawSegmentDeco;
	public int segmentSize;
	public int segmentMargin;
	public int segmentPadding;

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
		int desiredSegmentSize = this.maxSize / Math.max(this.gridWidth, this.gridHeight);
		this.segmentSize = desiredSegmentSize;

		this.drawSegmentOutline = true;
		this.drawSegmentDeco = true;
		
		if (desiredSegmentSize <= 5) {
			this.drawSegmentOutline = false;
			this.drawSegmentDeco = false;
			this.segmentMargin = 0;
			this.segmentPadding = 1;
		}
		else if (desiredSegmentSize <= 7) {
			this.drawSegmentDeco = false;
			this.segmentMargin = 0;
			this.segmentPadding = 1;
		}
		else if (desiredSegmentSize <= 10) {
			this.drawSegmentDeco = false;
			this.segmentMargin = 1;
			this.segmentPadding = 1;
		}
		else if (desiredSegmentSize <= 13) {
			this.segmentMargin = 1;
			this.segmentPadding = 1;
		}
		else if (desiredSegmentSize <= 16) {
			this.segmentMargin = 2;
			this.segmentPadding = 1;
		}
		else if (desiredSegmentSize <= 24) {
			this.segmentMargin = 2;
			this.segmentPadding = 2;
		}
		else if (desiredSegmentSize <= 33) {
			this.segmentMargin = 3;
			this.segmentPadding = 3;
		}
		else {
			this.segmentMargin = 4;
			this.segmentPadding = 4;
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
					segment.isHovered = (OS.mouseX > tileX) && (OS.mouseX <= tileX + this.segmentSize) && (OS.mouseY > tileY) && (OS.mouseY <= tileY + this.segmentSize);
				}
			}
		}
	}

	@Override
	public void render(Graphics g) {
		int row;
		int col;
		String processInfoStr;
		Segment segment;
		int x;
		int y;

		// Draw grid + segments
		for (row = 0; row < this.grid.length; row++) {
			for (col = 0; col < this.grid[0].length; col++) {
				segment = this.grid[row][col];
				x = this.x + this.segmentSize * col;
				y = this.y + this.segmentSize * row;

				// Draw grid outline
				g.setColor(GameColor.DGRAY);
				g.drawRect(x, y, this.segmentSize, this.segmentSize);

				// Draw process if currently on heap
				if (segment != null && segment.isHeap) {
					segment.parentProcess.render(g, x, y);
				}
			}
		}
		
		// Draw outlines
		for (row = 0; row < this.grid.length; row++) {
			for (col = 0; col < this.grid[0].length; col++) {
				segment = this.grid[row][col];
				if (segment == null || !segment.isHovered) continue;

				if (segment.isHeap) {
					g.setColor(GameColor.WHITE);
					drawProcessOutline(g, segment.parentProcess, 2);
					
					processInfoStr = "HEAP\n" + segment.parentProcess.toString();
				}
				else {
					g.setColor(GameColor.GRAY);
					drawProcessOutline(g, segment.parentProcess, 1);

					// Draw thick outline for currently selected item
					g.setColor(GameColor.WHITE);
					g.drawRect(this.x + this.segmentSize * col, this.y + this.segmentSize * row, this.segmentSize, this.segmentSize);
					g.drawRect(this.x + this.segmentSize * col - 1, this.y + this.segmentSize * row - 1, this.segmentSize + 2, this.segmentSize + 2);

					processInfoStr = "STACK\nTID: " + ((Stack)segment).tid + '\n' + segment.parentProcess.toString();
				}

				// Draw processInfo near the mouse
				Text.drawText(g, processInfoStr, OS.mouseX + 25, OS.mouseY - Text.getHeight()/2, segment.parentProcess.color, GameColor.transparentize(GameColor.BLACK, 160));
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
	// 																 Thickness expands OUT, not IN
	private void drawProcessOutline(Graphics g, Process process, int thickness) {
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

	/*
		When deleting a stack in a process chain, the chopped off head has to move back towards the heap to rechain itself
		The way it does this is like the game "Snake" (Every stack follows its buddy's path to "slither" back into place)
	*/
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