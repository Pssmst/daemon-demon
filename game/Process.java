package game;

import java.awt.Color;

public class Process {
	public int pid;
	public int ppid;
	public String type;
	public String owner;
	public int priority;
	public String signature;
	public Color color;
	public Color dColor;
	public Color antiColor;
	public Color antiDColor;
	
	public int[][] shape;		// [ (0,0), (dx,dy), (dx,dy), (dx,dy) ]
	public Segment[] segments;	// [ stack, HEAP,    stack,   stack   ]

	// Argument constructor is actually for dev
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
				this.antiColor = GameColor.CYAN;
				this.antiDColor = GameColor.DCYAN;
				break;
			case 1:
				this.color = GameColor.GREEN;
				this.dColor = GameColor.DGREEN;
				this.antiColor = GameColor.MAGENTA;
				this.antiDColor = GameColor.DMAGENTA;
				break;
			case 2:
				this.color = GameColor.YELLOW;
				this.dColor = GameColor.DYELLOW;
				this.antiColor = GameColor.BLUE;
				this.antiDColor = GameColor.DBLUE;
				break;
			case 3:
				this.color = GameColor.BLUE;
				this.dColor = GameColor.DBLUE;
				this.antiColor = GameColor.YELLOW;
				this.antiDColor = GameColor.DYELLOW;
				break;
			case 4:
				this.color = GameColor.MAGENTA;
				this.dColor = GameColor.DMAGENTA;
				this.antiColor = GameColor.GREEN;
				this.antiDColor = GameColor.DGREEN;
				break;
			case 5:
				this.color = GameColor.CYAN;
				this.dColor = GameColor.DCYAN;
				this.antiColor = GameColor.RED;
				this.antiDColor = GameColor.DRED;
				break;
		}
	}

	public void initShape(int length) {
		this.shape = new int[length][2];
		this.shape[0][0] = 0;
		this.shape[0][1] = 0;
		
		int currentLength = 1;	//	  -2 -1  0 1  2		A. Start with a tile at virtual space (0,0)
		int randChoice;			//	-2 ◻ ◻ ◻ ◻ ◻	 B. Randomly move in one of 4 adjacent directions and try to
		boolean alreadyExists;	//	-1 ◻ ◼ ◼ ◻ ◻		place a tile (this will make every possible polyomino)
		int x = 0;				//	 0 ◻ ◻ ▣ ◻ ◻	 C. Repeat this until every tile has been placed
		int y = 0;				//	 1 ◻ ◻ ◼ ◻ ◻	 D. Make first tile the Heap, and the rest become Stacks
		int dx = 0;				//	 2 ◻ ◻ ◻ ◻ ◻
		int dy = 0;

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

			for (int[] cord : this.shape) {
				// If this position already exists in the shape
				if (cord[0] == x + dx && cord[1] == y + dy) {
					alreadyExists = true;
					break;
				}
			}
			x += dx;
			y += dy;

			if (!alreadyExists) {
				this.shape[currentLength][0] = x;
				this.shape[currentLength][1] = y;
				currentLength++;
			}
		}
		
		int numSegments = this.shape.length;
		this.segments = new Segment[numSegments];
		
		int index;
		for (index = 0; index < numSegments; index++) {
			if (index == 0) {
				this.segments[index] = new Heap(this);
			} else {
				this.segments[index] = new Stack(this);
			}
		}
	}

	/*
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
	*/
		@Override
	public String toString() {
		// Find bounding box of the shape
		int minX = 0, maxX = 0, minY = 0, maxY = 0;
		for (int[] coord : this.shape) {
			if (coord[0] < minX) minX = coord[0];
			if (coord[0] > maxX) maxX = coord[0];
			if (coord[1] < minY) minY = coord[1];
			if (coord[1] > maxY) maxY = coord[1];
		}

		int cols = maxX - minX + 1;
		int rows = maxY - minY + 1;
		char[][] grid = new char[rows][cols];

		// Fill with spaces
		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				grid[r][c] = ' ';
			}
		}

		// Populate H (index 0) and S (all other indices)
		for (int i = 0; i < this.shape.length; i++) {
			int col = this.shape[i][0] - minX;
			int row = this.shape[i][1] - minY;
			grid[row][col] = (i == 0) ? '▣' : '■';
		}

		// Build ASCII shape string
		StringBuilder shapeStr = new StringBuilder();
		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				shapeStr.append(grid[r][c]);
			}
			if (r < rows - 1) {
				shapeStr.append('\n');
			}
		}

		return String.format("PID: %d\nPPID: %d\nType: %s\nOwner: %s\nPriority: %d\nSignature: %s\n\n%s",
			this.pid,
			this.ppid,
			this.type,
			this.owner,
			this.priority,
			this.signature,
			shapeStr.toString()
		);
	}

}