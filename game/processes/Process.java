package game.processes;

import game.GameColor;
import game.Heap;
import game.OS;
import game.Rand;
import game.Segment;
import game.Stack;
import game.State;
import game.Time;
import game.tasks.Task;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public abstract class Process {
	public String name;
	public int pid;
	public int ppid;
	public String owner;
	public int priority;
	public String signature;
	public Task[] tasks;

	public int colorIndex;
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
	public int initialSegmentSize;

	public abstract Task[] getTasks();

	public Process() {
		this.pid = ++OS.id;

		// Randomly generate attributes
		this.ppid = 1;
		this.owner = "user";
		this.priority = 1;
		this.signature = "Valid";

		this.tasks = getTasks();

		initColor();
		initShape(1 + this.tasks.length);
	}

	public void initColor() {
		this.colorIndex = Rand.randInt(0, 5);
		applyColors();
	}
	public void applyColors() {
		Color[] bright = { GameColor.RED, GameColor.GREEN, GameColor.YELLOW, GameColor.BLUE, GameColor.MAGENTA, GameColor.CYAN };
		Color[] dark = { GameColor.DRED, GameColor.DGREEN, GameColor.DYELLOW, GameColor.DBLUE, GameColor.DMAGENTA, GameColor.DCYAN };
		this.color = bright[this.colorIndex];
		this.dColor = dark[this.colorIndex];
	}

	public void initShape(int length) {
		// Work out tile positions first, with no Segment objects yet
		int[] tileX = new int[length];
		int[] tileY = new int[length];

		int currentLength;		//	  -2 -1  0 1  2		A. Start with a tile at virtual space (0,0)
		int randChoice;			//	-2 ◻ ◻ ◻ ◻ ◻	 B. Randomly move in one of 4 adjacent directions and try to
		boolean alreadyExists;	//	-1 ◻ ◼ ◼ ◻ ◻		place a tile (this will make every possible polyomino)
		int x;					//	 0 ◻ ◻ ▣ ◻ ◻	 C. Repeat this until every tile has been placed
		int y;					//	 1 ◻ ◻ ◼ ◻ ◻	 D. Make first tile the Heap, and the rest become Stacks
		int dx = 0;				//	 2 ◻ ◻ ◻ ◻ ◻
		int dy = 0;
		int index;

		int minX;
		int maxX;
		int minY;
		int maxY;

		Stack stack;

		do {
			tileX[0] = 0;
			tileY[0] = 0;
			currentLength = 1;
			x = 0;
			y = 0;
			minX = 0;
			maxX = 0;
			minY = 0;
			maxY = 0;

			// Randomly move in one of 4 adjacent directions and try to place a tile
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

				for (index = 0; index < currentLength; index++) {
					// If this position already exists in the shape
					if (tileX[index] == x + dx && tileY[index] == y + dy) {
						alreadyExists = true;
						break;
					}
				}
				x += dx;
				y += dy;

				if (!alreadyExists) {
					tileX[currentLength] = x;
					tileY[currentLength] = y;
					currentLength++;

					if (x < minX) minX = x;
					if (x > maxX) maxX = x;
					if (y < minY) minY = y;
					if (y > maxY) maxY = y;
				}
			}
		} // Start over if too wide or too tall for the RAM tray
		while ((maxX - minX) + 1 > State.ramTrayCols || (maxY - minY) + 1 > State.ramTrayRows);

		// Create shape (and assign Task)
		this.segments = new ArrayList<>();
		this.segments.add(new Heap(this, 0, 0));
		for (index = 1; index < length; index++) {
			stack = new Stack(this, tileX[index], tileY[index]);
			stack.task = this.tasks[index - 1];
			this.tasks[index - 1].parentStack = stack;
			this.segments.add(stack);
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
			int scaled = (size + 2) / 9;
			this.segmentMargin = scaled;
			this.segmentPadding = scaled;
		}
	}

	public void rotate(boolean clockwise) {
		int temp;
		for (Segment segment : this.segments) {
			if (clockwise) {
				temp = segment.relativeX;
				segment.relativeX = -segment.relativeY;
				segment.relativeY = temp;
			}
			else {
				temp = segment.relativeY;
				segment.relativeY = -segment.relativeX;
				segment.relativeX = temp;
			}
		}
	}

	public void render(Graphics2D g, int x, int y) {
		Segment segment;
		Segment nextSegment;
		int tileX;
		int tileY;
		int index;
		int innerSize = this.segmentSize - 1 - (segmentMargin + 1) * 2;
		Color color;
		Color dColor;

		// Draw connecting lines
		for (index = 0; index < this.segments.size(); index++) {
			segment = this.segments.get(index);
			tileX = x + this.segmentSize * segment.relativeX;
			tileY = y + this.segmentSize * segment.relativeY;

			// Draw connecting line
			if (index < this.segments.size()-1) {
				nextSegment = this.segments.get(index+1);
				g.setColor(this.dColor);
				g.setStroke(new BasicStroke(this.segmentSize * 0.15f));
				g.drawLine(
					tileX + this.segmentSize/2,
					tileY + this.segmentSize/2,
					x + (this.segmentSize * nextSegment.relativeX) + this.segmentSize/2,
					y + (this.segmentSize * nextSegment.relativeY) + this.segmentSize/2
				);
				g.setStroke(new BasicStroke(1.0f));
			}
		}

		// Draw segment boxes
		for (index = 0; index < this.segments.size(); index++) {
			segment = this.segments.get(index);
			if (segment.isHoveredRAM && (segment.isHeap || !((Stack)segment).isInCPU)) {
				color = GameColor.whitenize(segment.parentProcess.color, Time.colorOscillator * .5);
				dColor = GameColor.whitenize(segment.parentProcess.dColor, Time.colorOscillator * 0.25);
			} else {
				color = segment.parentProcess.color;
				dColor = segment.parentProcess.dColor;
			}

			// Grid origin
			tileX = x + this.segmentSize * segment.relativeX;
			tileY = y + this.segmentSize * segment.relativeY;

			// Segment origin
			tileX += this.segmentMargin + 1;
			tileY += this.segmentMargin + 1;

			int decoOffset = (drawSegmentDeco ? -1 : 1);

			if (drawSegmentDeco) {
				g.setColor(dColor);
				g.drawRect(tileX+1, tileY+1, innerSize, innerSize);
			}
			g.setColor(color);
			g.drawRect(tileX, tileY, innerSize + decoOffset, innerSize + decoOffset);
			
			if (segment.isHeap) {
				g.setColor(GameColor.BLACK);
				g.fillRect(tileX+1, tileY+1, innerSize-1 + decoOffset, innerSize-1 + decoOffset);
				
				g.setColor(color);
				g.fillRect(
					tileX + this.segmentPadding + 1,
					tileY + this.segmentPadding + 1,
					innerSize + 1 + decoOffset - (segmentPadding + 1) * 2,
					innerSize + 1 + decoOffset - (segmentPadding + 1) * 2
				);
			}
			else {
				if (drawSegmentOutline) {
					g.setColor(dColor);
					g.fillRect(tileX+1, tileY+1, innerSize-1 + decoOffset, innerSize-1 + decoOffset);
					g.setColor(color);
					g.fillRect(tileX+1, tileY+1, (int)Math.ceil(((Stack)segment).task.completion * (innerSize-2 + decoOffset)), innerSize - 1 + decoOffset);
				}
				else {
					g.setColor(dColor);
					g.fillRect(tileX, tileY, innerSize+1 + decoOffset, innerSize+1 + decoOffset);
					g.setColor(color);
					g.fillRect(tileX, tileY, (int)Math.ceil(((Stack)segment).task.completion * (innerSize + 1 + decoOffset)), innerSize + 1 + decoOffset);
				}
			}
		}
	}
	
	public String toString1() {
		return String.format("Name: %s\nPPID: %d\nPID: %d", this.name.toUpperCase(), this.ppid, this.pid);
	}
	public String toString2() {
		return String.format("Owner: %s\nPriority: %d\nSignature: %s", this.owner, this.priority, this.signature);
	}
	@Override
	public String toString() {
		return toString1() + "\n" + toString2();
	}

	// Randomly choose process types (I got this code from the internet)
	private static final List<Supplier<Process>> TYPES = List.of(
		//ProcessDev::new,
		ProcessBuild::new,
		ProcessDefrag::new,
		ProcessMake::new,
		ProcessPing::new,
		ProcessRoute::new,
		ProcessRsync::new,
		ProcessSort::new,
		ProcessSSH::new,
		ProcessTrace::new
	);
	public static Process makeRandomProcess() {
		return TYPES.get(Rand.randInt(0, TYPES.size() - 1)).get();
	}
}