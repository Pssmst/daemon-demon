package game;

import java.awt.Graphics2D; 

public class Core extends GameObject {
	public static int numLogicalProcessors = 2;
	public LogicalProcessor[] logicalProcessors;

	public static int size = 50;
	public static int padding = 2;
	public static int coreXGap = 3;

	public Core(int x, int y, int id) {
		super(x, y);
		this.width = Core.size;
		init();
	}
	public void init() {
		int index;
		int logicalProcessorSize = Core.size - Core.padding * 2;
		int logicalProcessorY;
		this.logicalProcessors = new LogicalProcessor[Core.numLogicalProcessors];
		
		for (index = 0; index < this.logicalProcessors.length; index++) {
			logicalProcessorY = this.y + Core.padding + index * (logicalProcessorSize + Core.padding);
			this.logicalProcessors[index] = new LogicalProcessor(this.x + Core.padding, logicalProcessorY, logicalProcessorSize, index);
			this.logicalProcessors[index].parentCore = this;
		}
		this.height = (Core.padding * 2) + (logicalProcessorSize * Core.numLogicalProcessors) + (Core.padding * (Core.numLogicalProcessors - 1));
	}

	public boolean tryLoadStack(Stack stack, int index) {
		if (this.logicalProcessors[index].childStack == null) {
			OS.stackAtCursor = null;
			this.logicalProcessors[index].childStack = stack;
			stack.isInCPU = true;
			stack.parentLogicalProcessor = this.logicalProcessors[index];
			return true;
		}
		return false;
	}

    @Override
    public void update() {
		for (LogicalProcessor logicalProcessor : this.logicalProcessors) {
			logicalProcessor.update();
		}
    }

    @Override
    public void render(Graphics2D g) {
		g.setColor(GameColor.WHITE);
		g.drawRect(this.x, this.y, this.width, this.height);

		for (LogicalProcessor logicalProcessor : this.logicalProcessors) {
			logicalProcessor.render(g);
		}
    }
}
/* In 2002, Intel introduced their "Hyper-Threading" CPU cores that had 2 logical processors rather than 1. Nowadays, the limit is even higher
	f(x): Percent efficiency of 1 logical processor
	x:    Number of logical processors per core
	a:    SMT scaling efficiency factor (typically between .25 and .40)
	f(x) = 1 / x^(1-a)
*/