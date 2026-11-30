package game;

import java.awt.Graphics2D;

public class CPUTray extends GameObject {
	public Core[] cores;

	public CPUTray() {
		super(OS.PADDING, Text.getHeight()+1 + OS.PADDING + OS.ramTray.maxSize + OS.PADDING);
	}
	public void init() {
		int index;
		this.cores = new Core[State.numCores];
		for (index = 0; index < this.cores.length; index++) {
			this.cores[index] = new Core(this.x + (Core.size + Core.coreXGap) * index, this.y, index);
		}
	}

	@Override
	public void update() {
		for (Core core : this.cores) {
			core.update();
		}
	}

	@Override
	public void render(Graphics2D g) {
		for (Core core : this.cores) {
			core.render(g);
		}
	}
}