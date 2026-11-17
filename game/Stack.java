package game;

public class Stack extends Segment {
	public int tid;
	public double completion;
	public boolean isActive;
	public boolean isComplete;
	public String type;

	public Stack(Process parentProcess, int relativeX, int relativeY) {
		super(parentProcess, false, relativeX, relativeY);
		this.tid = ++OS.id;
		this.completion = 0.0;
		this.isActive = false;
		this.isComplete = false;
		this.type = "CLEAN";
	}

	public void update() {
		if (this.completion < 1.0) {
			this.completion += 0.4 * Time.dt();
		}
		else {
			this.isComplete = true;
		}
	}
}