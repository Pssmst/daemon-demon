package game;

import java.awt.Color;
import java.awt.Graphics;

public class RAMTray extends GameObject {
	public int maxSize = 148;
	public int segmentSize;
	public int segmentMargin;
	public int segmentPadding;
	public int segmentInnerSize;

	public boolean drawSegmentOutline;
	public boolean drawSegmentDeco;

	public int segmentsWidth;
	public int segmentsHeight;
	public Segment[][] segments;
	
	public RAMTray(int x, int y) {
		super(x,y);
		this.segmentsWidth = 4;
		this.segmentsHeight = 4;
		setSizes();
		init();
	}
	public void init() {
		this.segments = new Segment[this.segmentsHeight][this.segmentsWidth];
	}
	public void setSizes() {
		int desiredSize = this.maxSize / Math.max(this.segmentsWidth, this.segmentsHeight);
		this.segmentSize = desiredSize;

		this.drawSegmentOutline = true;
		this.drawSegmentDeco = true;
		
		if (desiredSize <= 5) {
			this.drawSegmentOutline = false;
			this.drawSegmentDeco = false;
			this.segmentMargin = 0;
			this.segmentPadding = 1;
		}
		else if (desiredSize <= 7) {
			this.drawSegmentDeco = false;
			this.segmentMargin = 0;
			this.segmentPadding = 1;
		}
		else if (desiredSize <= 10) {
			this.drawSegmentDeco = false;
			this.segmentMargin = 1;
			this.segmentPadding = 1;
		}
		else if (desiredSize <= 13) {
			this.segmentMargin = 1;
			this.segmentPadding = 1;
		}
		else if (desiredSize <= 16) {
			this.segmentMargin = 2;
			this.segmentPadding = 1;
		}
		else if (desiredSize <= 24) {
			this.segmentMargin = 2;
			this.segmentPadding = 2;
		}
		else if (desiredSize <= 33) {
			this.segmentMargin = 3;
			this.segmentPadding = 3;
		}
		else {
			this.drawSegmentOutline = true;
			this.drawSegmentDeco = true;
			this.segmentMargin = 4;
			this.segmentPadding = 4;
		}

		this.segmentInnerSize = this.segmentSize - 1 - (this.segmentMargin+1) * 2;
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
				tileX = this.x + this.segmentSize * col;
				tileY = this.y + this.segmentSize * row;
				if (segment != null) {
					// Is mouse in hitbox
					segment.isHovered = (OS.mouseX > tileX) && (OS.mouseX <= tileX + this.segmentSize) && (OS.mouseY > tileY) && (OS.mouseY <= tileY + this.segmentSize);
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
				tileX = this.x + this.segmentSize * col;
				tileY = this.y + this.segmentSize * row;

				g.setColor(GameColor.DGRAY);
				g.drawRect(tileX, tileY, this.segmentSize, this.segmentSize);

				tileX += this.segmentMargin + 1;
				tileY += this.segmentMargin + 1;

				if (segment != null) {
					int decoOffset = (this.drawSegmentDeco ? -1 : 1);

					if (this.drawSegmentDeco) {
						g.setColor(segment.parentProcess.dColor);
						g.drawRect(tileX+1, tileY+1, this.segmentInnerSize, this.segmentInnerSize);
					}
					g.setColor(segment.parentProcess.color);
					g.drawRect(tileX, tileY, this.segmentInnerSize + decoOffset, this.segmentInnerSize + decoOffset);
					
					if (segment.isHeap) {
						g.setColor(GameColor.BLACK);
						g.drawRect(tileX+1, tileY+1, this.segmentInnerSize-2 + decoOffset, this.segmentInnerSize-2 + decoOffset);
						
						g.setColor(segment.parentProcess.color);
						g.fillRect(tileX + this.segmentPadding+1, tileY + this.segmentPadding+1, this.segmentInnerSize +1 + decoOffset - (this.segmentPadding+1) *  2, this.segmentInnerSize +1 + decoOffset - (this.segmentPadding+1) * 2);
					}
					else {
						if (this.drawSegmentOutline) {
							g.setColor(segment.parentProcess.dColor);
							g.fillRect(tileX+1, tileY+1, this.segmentInnerSize-1 + decoOffset, this.segmentInnerSize-1 + decoOffset);
							g.setColor(segment.parentProcess.color);
							g.fillRect(tileX+1, tileY+1, (int)Math.ceil(((Stack)segment).completion * (this.segmentInnerSize-2 + decoOffset)), this.segmentInnerSize-1 + decoOffset);
						}
						else {
							g.setColor(segment.parentProcess.dColor);
							g.fillRect(tileX, tileY, this.segmentInnerSize+1 + decoOffset, this.segmentInnerSize+1 + decoOffset);
							g.setColor(segment.parentProcess.color);
							g.fillRect(tileX, tileY, (int)Math.ceil(((Stack)segment).completion * (this.segmentInnerSize + 1 + decoOffset)), this.segmentInnerSize + 1 + decoOffset);
						}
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
					g.drawRect(this.x + this.segmentSize * col, this.y + this.segmentSize * row, this.segmentSize, this.segmentSize);
					g.drawRect(this.x + this.segmentSize * col - 1, this.y + this.segmentSize * row - 1, this.segmentSize + 2, this.segmentSize + 2);

					processInfoStr = "STACK\nTID: " + ((Stack)segment).tid + '\n' + segment.parentProcess.toString();
				}

				// Draw processInfo near the mouse
				Text.drawText(g, processInfoStr, OS.mouseX + 25, OS.mouseY - Text.getHeight()/2, segment.parentProcess.color, GameColor.transparentize(GameColor.BLACK, 160));
			}
		}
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
					tileX = this.x + this.segmentSize * col;
					tileY = this.y + this.segmentSize * row;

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
}