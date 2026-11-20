package game;

import java.awt.Graphics2D;

public class CPUTray extends GameObject {
	public static int numCores = 2;
	public Core[] cores;

	public CPUTray(int x, int y) {
		super(x, y);
	}
	public void init() {
		int index;
		this.cores = new Core[CPUTray.numCores];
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