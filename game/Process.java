package game;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;

public class Process {
	public int pid;
	public int ppid;
	public String type;
	public String owner;
	public int priority;
	public String signature;
	public Color color;
	public Color dColor;
	
	public ArrayList<Segment> segments;
	public int segmentsWidth;
	public int segmentsHeight;
	public int minX;
	public int minY;

	public boolean drawSegmentOutline;
	public boolean drawSegmentDeco;
	public int segmentSize;
	public int segmentMargin;
	public int segmentPadding;

	public int initialClickX; // Vertical line at where the cursor was at as it took this process from its window
	public int initialSegmentSize; // Vertical line at where the cursor was at as it took this process from its window

	// Debug constructor
	public Process(int length) {
		this.pid = ++OS.id;
		this.ppid = 1;
		this.type = "";
		this.owner = "user";
		this.priority = 1;
		this.signature = "Valid";
		initColor();
		initShape(length);
	}
	public Process() {
		this.pid = ++OS.id;

		// Randomly generate attributes
		this.ppid = 1;
		this.type = "";
		this.owner = "user";
		this.priority = 1;
		this.signature = "Valid";
		initColor();
		initShape(Rand.randInt(2,5));
	}

	public void initColor() {
		switch (Rand.randInt(0, 5)) {
			case 0:
				this.color = GameColor.RED;
				this.dColor = GameColor.DRED;
				break;
			case 1:
				this.color = GameColor.GREEN;
				this.dColor = GameColor.DGREEN;
				break;
			case 2:
				this.color = GameColor.YELLOW;
				this.dColor = GameColor.DYELLOW;
				break;
			case 3:
				this.color = GameColor.BLUE;
				this.dColor = GameColor.DBLUE;
				break;
			case 4:
				this.color = GameColor.MAGENTA;
				this.dColor = GameColor.DMAGENTA;
				break;
			case 5:
				this.color = GameColor.CYAN;
				this.dColor = GameColor.DCYAN;
				break;
		}
	}

	public void initShape(int length) {
		this.segments = new ArrayList<>();
		this.segments.add(new Heap(this, 0, 0));
		
		int currentLength = 1;	//	  -2 -1  0 1  2		A. Start with a tile at virtual space (0,0)
		int randChoice;			//	-2 ◻ ◻ ◻ ◻ ◻	 B. Randomly move in one of 4 adjacent directions and try to
		boolean alreadyExists;	//	-1 ◻ ◼ ◼ ◻ ◻		place a tile (this will make every possible polyomino)
		int x = 0;				//	 0 ◻ ◻ ▣ ◻ ◻	 C. Repeat this until every tile has been placed
		int y = 0;				//	 1 ◻ ◻ ◼ ◻ ◻	 D. Make first tile the Heap, and the rest become Stacks
		int dx = 0;				//	 2 ◻ ◻ ◻ ◻ ◻
		int dy = 0;
		int index;

		int minX = 0;
		int maxX = 0;
		int minY = 0;
		int maxY = 0;

		while (currentLength < length) {
			alreadyExists = false;
			randChoice = Rand.randInt(0, 3);
			switch (randChoice) {
				case 0:
					dx = -1;
					dy = 0;
					break;
				case 1:
					dx = 0;
					dy = 1;
					break;
				case 2:
					dx = 1;
					dy = 0;
					break;
				case 3:
					dx = 0;
					dy = -1;
					break;
			}

			for (index = 0; index < this.segments.size(); index++) {
				// If this position already exists in the shape
				if ((this.segments.get(index).relativeX == x + dx) && (this.segments.get(index).relativeY == y + dy)) {
					alreadyExists = true;
					break;
				}
			}
			x += dx;
			y += dy;

			if (!alreadyExists) {
				this.segments.add(new Stack(this, x, y));
				currentLength++;

				if (x < minX) minX = x;
				if (x > maxX) maxX = x;
				if (y < minY) minY = y;
				if (y > maxY) maxY = y;
			}
		}
		this.segmentsWidth = (maxX - minX) + 1;
		this.segmentsHeight = (maxY - minY) + 1;
		this.minX = minX;
		this.minY = minY;
	}

	public void setSizes(int size) {
		this.segmentSize = size;

		this.drawSegmentOutline = true;
		this.drawSegmentDeco = true;
		
		if (size <= 5) {
			this.drawSegmentOutline = false;
			this.drawSegmentDeco = false;
			this.segmentMargin = 0;
			this.segmentPadding = 1;
		}
		else if (size <= 7) {
			this.drawSegmentDeco = false;
			this.segmentMargin = 0;
			this.segmentPadding = 1;
		}
		else if (size <= 10) {
			this.drawSegmentDeco = false;
			this.segmentMargin = 1;
			this.segmentPadding = 1;
		}
		else if (size <= 13) {
			this.segmentMargin = 1;
			this.segmentPadding = 1;
		}
		else if (size <= 16) {
			this.segmentMargin = 2;
			this.segmentPadding = 1;
		}
		else if (size <= 24) {
			this.segmentMargin = 2;
			this.segmentPadding = 2;
		}
		else if (size <= 33) {
			this.segmentMargin = 3;
			this.segmentPadding = 3;
		}
		else {
			this.segmentMargin = 4;
			this.segmentPadding = 4;
		}
	}

	public void render(Graphics g, int x, int y) {
		Segment segment;
		int tileX;
		int tileY;
		int index;
		int innerSize = this.segmentSize - 1 - (segmentMargin + 1) * 2;

		for (index = 0; index < this.segments.size(); index++) {
			segment = this.segments.get(index);

			// Grid origin
			tileX = x + this.segmentSize * segment.relativeX;
			tileY = y + this.segmentSize * segment.relativeY;

			// Draw connecting line
			if (index < this.segments.size()-1) {
				Segment nextSegment = this.segments.get(index+1);
				g.setColor(this.dColor);
				g.drawLine(
					tileX + this.segmentSize/2,
					tileY + this.segmentSize/2,
					x + (segmentSize * nextSegment.relativeX) + this.segmentSize/2,
					y + (segmentSize * nextSegment.relativeY) + this.segmentSize/2
				);
			}

			// Segment origin
			tileX += this.segmentMargin + 1;
			tileY += this.segmentMargin + 1;

			int decoOffset = (drawSegmentDeco ? -1 : 1);

			if (drawSegmentDeco) {
				g.setColor(segment.parentProcess.dColor);
				g.drawRect(tileX+1, tileY+1, innerSize, innerSize);
			}
			g.setColor(segment.parentProcess.color);
			g.drawRect(tileX, tileY, innerSize + decoOffset, innerSize + decoOffset);
			
			if (segment.isHeap) {
				g.setColor(GameColor.BLACK);
				g.drawRect(tileX+1, tileY+1, innerSize-2 + decoOffset, innerSize-2 + decoOffset);
				
				g.setColor(segment.parentProcess.color);
				g.fillRect(
					tileX + this.segmentPadding + 1,
					tileY + this.segmentPadding + 1,
					innerSize + 1 + decoOffset - (segmentPadding + 1) * 2,
					innerSize + 1 + decoOffset - (segmentPadding + 1) * 2
				);
			}
			else {
				if (drawSegmentOutline) {
					g.setColor(segment.parentProcess.dColor);
					g.fillRect(tileX+1, tileY+1, innerSize-1 + decoOffset, innerSize-1 + decoOffset);
					g.setColor(segment.parentProcess.color);
					g.fillRect(tileX+1, tileY+1, (int)Math.ceil(((Stack)segment).completion * (innerSize-2 + decoOffset)), innerSize - 1 + decoOffset);
				}
				else {
					g.setColor(segment.parentProcess.dColor);
					g.fillRect(tileX, tileY, innerSize+1 + decoOffset, innerSize+1 + decoOffset);
					g.setColor(segment.parentProcess.color);
					g.fillRect(tileX, tileY, (int)Math.ceil(((Stack)segment).completion * (innerSize + 1 + decoOffset)), innerSize + 1 + decoOffset);
				}
			}
		}
	}
	@Override
	public String toString() {
		return String.format("PID: %d\nPPID: %d\nType: %s\nOwner: %s\nPriority: %d\nSignature: %s",
			this.pid,
			this.ppid,
			this.type,
			this.owner,
			this.priority,
			this.signature
		);
	}
}