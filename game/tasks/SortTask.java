package game.tasks;

import game.GameColor;
import game.Rand;
import game.Text;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/*
UPGRADES
	Bubble sort
	Insertion sort
	Quick sort
	Quantum sort (direct placement)
*/
public class SortTask extends Task {
	private final int MAX_HEIGHT = 50;
	private final int ITEM_SIZE = 10;
	private final int ITEM_X_GAP = 5;

	private int hoveredIndex;
	private int heldIndex;

	private int numItems;
	private int[] items;

	private int numCorrect;
	private boolean[] correctItems;
	
	public SortTask(String description, int numItems) {
		super("sort", description);
		this.guide = "Use A/D or ←/→ to move between items in the array. Press Enter or Space to hold the item, then press again to place the item. Sort the items from smallest to largest.";

		this.hoveredIndex = 0;
		this.heldIndex = -1;

		// Make items array
		this.numItems = numItems;
		this.items = new int[this.numItems];
		int index;
		for (index = 0; index < this.numItems; index++) {
			this.items[index] = index+1;
		}
		shuffle();
		this.correctItems = new boolean[this.numItems];
	}

	// Fisher-yates shuffle
	public void shuffle() {
		int index;
		int randomIndex;
		int temp;
		this.numCorrect = this.numItems;

		// Reshuffle until enough items are incorrectly placed
		while (this.numCorrect >= Math.ceil(this.numItems / 3.0)) {
			for (index = this.numItems - 1; index > 0; index--) {
				randomIndex = Rand.randInt(0, index);
				temp = this.items[index];
				this.items[index] = this.items[randomIndex];
				this.items[randomIndex] = temp;
			}

			// Get numCorrect
			this.numCorrect = 0;
			for (index = 0; index < this.numItems; index++) {
				if (this.items[index] == index + 1) {
					this.numCorrect++;
				}
			}
		}
	}

	@Override
	public void keyPressed(KeyEvent e) {
		int keyCode = e.getKeyCode();
		int nextIndex;

		if (keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_A) {
			nextIndex = (this.hoveredIndex > 0 ? this.hoveredIndex - 1 : this.numItems - 1);

			// Move left
			if (this.heldIndex == -1) {
				this.hoveredIndex = nextIndex;
			}
			// Move held item left
			else {
				move(nextIndex);
			}
		}
		if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) {
			nextIndex = (this.hoveredIndex < this.numItems-1 ? this.hoveredIndex + 1 : 0);

			// Move right
			if (this.heldIndex == -1) {
				this.hoveredIndex = nextIndex;
			}
			// Move held item right
			else {
				move(nextIndex);
			}
		}

		if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
			// Pick up item
			if (this.heldIndex == -1) {
				this.heldIndex = this.hoveredIndex;
			}
			// Place item
			else {
				this.hoveredIndex = this.heldIndex;
				this.heldIndex = -1;
			}
		}
	}

	public void move(int nextIndex) {
		int temp;
		int index;

		// Wrapping left side
		if (nextIndex - this.heldIndex == this.numItems-1) {
			temp = this.items[this.heldIndex];
			for (index = 0; index < this.numItems - 1; index++) {
				this.items[index] = this.items[index + 1];
			}
			this.items[nextIndex] = temp;
		}
		// Wrapping right side
		else if (this.heldIndex - nextIndex == this.numItems - 1) {
			temp = this.items[this.heldIndex];
			for (index = this.numItems - 1; index > 0; index--) {
				this.items[index] = this.items[index - 1];
			}
			this.items[nextIndex] = temp;
		}
		// Normal
		else {
			temp = this.items[nextIndex];
			this.items[nextIndex] = this.items[this.heldIndex];
			this.items[this.heldIndex] = temp;
		}

		this.heldIndex = nextIndex;
		this.hoveredIndex = this.heldIndex;
	}

	@Override
	public void update() {
		int index;
		this.numCorrect = 0;

		for (index = 0; index < this.numItems; index++) {
			if (this.items[index] == index + 1) {
				this.numCorrect++;
				this.correctItems[index] = true;
			} else {
				this.correctItems[index] = false;
			}
		}
		this.completion = ((double)this.numCorrect / this.numItems);
		if (this.completion >= 1.0 && this.heldIndex == -1) {
			end();
		}
	}

	@Override
	public void render(Graphics2D g, int x, int y) {
		int itemHeight;
		int index;
		int heldYOffset;

		for (index = 0; index < this.numItems; index++) {
			heldYOffset = (index == this.heldIndex ? 5 : 0);

			if (index == this.heldIndex) {
				g.setColor(GameColor.RED);
			}
			else if (index == this.hoveredIndex) {
				g.setColor(GameColor.YELLOW);
			}
			else if (this.correctItems[index]) {
				g.setColor(GameColor.GREEN);
			}
			else {
				g.setColor(GameColor.GRAY);
			}
			
			itemHeight = ITEM_SIZE/2 * this.items[index];
			g.fillRect(x, y + MAX_HEIGHT - itemHeight - heldYOffset, ITEM_SIZE, itemHeight);
			Text.drawText(g, ""+this.items[index], x + ITEM_SIZE/2 - Text.getWidth()/2, y + MAX_HEIGHT - heldYOffset);

			x += ITEM_SIZE + ITEM_X_GAP;
		}
	}
}