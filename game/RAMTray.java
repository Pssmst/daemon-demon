package game;

import java.awt.Color;
import java.awt.Graphics;

public class RAMTray extends GameObject {
	public int segmentsWidth;
	public int segmentsHeight;
	public Segment[][] segments;
	
	public RAMTray(int x, int y) {
		super(x,y);
		this.segmentsWidth = 4;
		this.segmentsHeight = 4;
		init();
	}
	public void init() {
		this.segments = new Segment[this.segmentsHeight][this.segmentsWidth];
	}

	public boolean isSegmentEmpty(int x, int y) {
		return (x >= 0) && (x < this.segments[0].length) && (y >= 0) && (y < this.segments.length) && (this.segments[y][x] == null);
	}

	public boolean tryPlaceProcess(Process process, int x, int y) {
		int[] shape;
		int index;
		for (index = 0; index < process.shape.length; index++) {
			shape = process.shape[index];
			if (!isSegmentEmpty(x + shape[0], y + shape[1])) {
				return false;
			}
		}
		// At this point, every segment is valid, so add it to the board
		for (index = 0; index < process.shape.length; index++) {
			shape = process.shape[index];
			int targetX = x + shape[0];
			int targetY = y + shape[1];
			
			this.segments[targetY][targetX] = process.segments[index];
			process.segments[index].gridX = targetX;
			process.segments[index].gridY = targetY;
		}
		return true;
	}

	/*
		When deleting a stack in a process chain, the chopped off head has to move back towards the heap to rechain itself
		The way it does this is like the game "Snake" (Every stack follows its buddy's path to "slither" back into place)
	*/
	public void removeSegment(Segment target) {
		int deletedIndex = -1;
		int index;

		int emptyGridX = target.gridX;
		int emptyGridY = target.gridY;
		int nextEmptyGridX;
		int nextEmptyGridY;

		// Find where this segment is in the process's chain
		for (index = 0; index < target.parentProcess.segments.length; index++) {
			if (target.parentProcess.segments[index] == target) {
				deletedIndex = index;
				break;
			}
		}

		this.segments[emptyGridY][emptyGridX] = null; // Remove from RAM Tray
		target.parentProcess.segments[deletedIndex] = null; // Remove from parent process
		OS.points += 8;

		// Slide all subsequent connected segments forward like a snake
		for (index = deletedIndex+1; index < target.parentProcess.segments.length; index++) {
			Segment currentSegment = target.parentProcess.segments[index];

			if (currentSegment != null) {
				nextEmptyGridX = currentSegment.gridX;
				nextEmptyGridY = currentSegment.gridY;
				this.segments[nextEmptyGridY][nextEmptyGridX] = null;
				this.segments[emptyGridY][emptyGridX] = currentSegment;

				currentSegment.gridX = emptyGridX;
				currentSegment.gridY = emptyGridY;
				emptyGridX = nextEmptyGridX;
				emptyGridY = nextEmptyGridY;
			}
		}
		// If there's literally just the heap left, remove the heap and its parent process
		int aliveSegments = 0;
		for (index = 0; index < target.parentProcess.segments.length; index++) {
			if (target.parentProcess.segments[index] != null) {
				aliveSegments++;
			}
		}
		if (aliveSegments == 1) {
			Heap heap = (Heap)target.parentProcess.segments[0];
			this.segments[heap.gridY][heap.gridX] = null; // Remove from RAM Tray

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

	@Override
	public void update() {
		Segment segment;
		int tileX;
		int tileY;
		int row;
		int col;

		for (row = 0; row < this.segments.length; row++) {
			for (col = 0; col < this.segments[0].length; col++) {
				segment = this.segments[row][col];
				tileX = this.x + Segment.size * col;
				tileY = this.y + Segment.size * row;
				if (segment != null) {
					// Is mouse in hitbox
					segment.isHovered = (OS.mouseX > tileX) && (OS.mouseX <= tileX + Segment.size) && (OS.mouseY > tileY) && (OS.mouseY <= tileY + Segment.size);
				}
			}
		}
	}

	@Override
	public void render(Graphics g) {
		Segment segment;
		int tileX;
		int tileY;
		int row;
		int col;
		String processInfoStr;

		for (row = 0; row < this.segments.length; row++) {
			for (col = 0; col < this.segments[0].length; col++) {
				segment = this.segments[row][col];
				tileX = this.x + Segment.size * col;
				tileY = this.y + Segment.size * row;

				g.setColor(GameColor.DGRAY);
				g.drawRect(tileX, tileY, Segment.size, Segment.size);

				tileX += Segment.margin;
				tileY += Segment.margin;

				if (segment != null) {
					g.setColor(segment.parentProcess.dColor);
					g.drawRect(tileX+1, tileY+1, Segment.innerSize, Segment.innerSize);
					
					g.setColor(segment.parentProcess.color);
					g.drawRect(tileX, tileY, Segment.innerSize-1, Segment.innerSize-1);
					
					if (segment.isHeap) {
						g.setColor(GameColor.BLACK);
						g.drawRect(tileX+1, tileY+1, Segment.innerSize-3, Segment.innerSize-3);
						
						g.setColor(segment.parentProcess.color);
						g.fillRect(tileX + Segment.padding, tileY + Segment.padding, Segment.innerSize - Segment.padding*2, Segment.innerSize - Segment.padding*2);
					}
					else {
						g.setColor(segment.parentProcess.dColor);
						g.fillRect(tileX+1, tileY+1, Segment.innerSize-2, Segment.innerSize-2);

						g.setColor(segment.parentProcess.color);
						g.fillRect(tileX+1, tileY+1, (int)Math.ceil(((Stack)segment).completion * (Segment.innerSize-3)), Segment.innerSize-2);
					}
				}
			}
		}
		
		// Drawn on top
		for (row = 0; row < this.segments.length; row++) {
			for (col = 0; col < this.segments[0].length; col++) {
				segment = this.segments[row][col];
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
					g.drawRect(this.x + Segment.size * col, this.y + Segment.size * row, Segment.size, Segment.size);
					g.drawRect(this.x + Segment.size * col - 1, this.y + Segment.size * row - 1, Segment.size + 2, Segment.size + 2);

					processInfoStr = "STACK\nTID: " + ((Stack)segment).tid + '\n' + segment.parentProcess.toString();
				}

				// Draw processInfo near the mouse
				Text.drawText(g, processInfoStr, OS.mouseX + 25, OS.mouseY - Text.getHeight()/2, segment.parentProcess.color, new Color(0,0,0,160));
			}
		}
	}

	private boolean isSameProcess(int col, int row, Process process) {
		return col >= 0 && col < this.segments[0].length
			&& row >= 0 && row < this.segments.length
			&& this.segments[row][col] != null
			&& this.segments[row][col].parentProcess == process;
	}

	private void drawProcessOutline(Graphics g, Process process, int thickness) { // Thickness expands OUTWARDS, not INWARDS
		int tileX;
		int tileY;
		int row;
		int col;
		int thickIndex;

		for (row = 0; row < this.segments.length; row++) {
			for (col = 0; col < this.segments[0].length; col++) {
				Segment segment = this.segments[row][col];
				if (segment != null && segment.parentProcess == process) {
					tileX = this.x + Segment.size * col;
					tileY = this.y + Segment.size * row;

					// Check cardinal neighbors once per tile
					boolean hasTop = isSameProcess(col, row - 1, process);
					boolean hasBottom = isSameProcess(col, row + 1, process);
					boolean hasLeft = isSameProcess(col - 1, row, process);
					boolean hasRight = isSameProcess(col + 1, row, process);

					for (thickIndex = 0; thickIndex < thickness; thickIndex++) {
						// Only extend outline outward if there is NO adjacent tile on that side
						int leftExt = hasLeft ? 0 : thickIndex;
						int rightExt = hasRight ? 0 : thickIndex;
						int topExt = hasTop ? 0 : thickIndex;
						int bottomExt = hasBottom ? 0 : thickIndex;

						// Top edge
						if (!hasTop) {
							g.drawLine(tileX - leftExt, tileY - thickIndex, tileX + Segment.size + rightExt, tileY - thickIndex);
						}
						// Bottom edge
						if (!hasBottom) {
							g.drawLine(tileX - leftExt, tileY + Segment.size + thickIndex, tileX + Segment.size + rightExt, tileY + Segment.size + thickIndex);
						}
						// Left edge
						if (!hasLeft) {
							g.drawLine(tileX - thickIndex, tileY - topExt, tileX - thickIndex, tileY + Segment.size + bottomExt);
						}
						// Right edge
						if (!hasRight) {
							g.drawLine(tileX + Segment.size + thickIndex, tileY - topExt, tileX + Segment.size + thickIndex, tileY + Segment.size + bottomExt);
						}
					}
				}
			}
		}
	}
}