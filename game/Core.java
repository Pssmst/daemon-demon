package game;

public class Core {
	public static int numLogicalProcessors = 1;
	
	public static int size = 50;
	public static int xGap = 3;
	public static int margin = 2;
	public static int padding = 3;
	public static int barHeight = 6;

	public static int stackSize = Core.size - (Core.margin * 2);
	public static int barWidth = Core.stackSize - (Core.padding * 2) + 1;
	public static int height = (Core.margin * 2) + (Core.stackSize * Core.numLogicalProcessors) + (Core.margin * (Core.numLogicalProcessors - 1));
	
	public Stack[] stacks;
	public int id;

	/* In 2002, Intel introduced their "Hyper-Threading" CPU cores that had 2 logical processors rather than 1. Nowadays, the limit is even higher
		f(x): Percent efficiency of 1 logical processor
		x:    Number of logical processors per core
		a:    SMT scaling efficiency factor (typically between .25 and .40)
		f(x) = 1 / x^(1-a)
	*/
	public static final double SMT_EFFICIENCY = 0.32;

	public Core(int id) {
		this.id = id;
		this.stacks = new Stack[Core.numLogicalProcessors];
	}

	public boolean tryLoadStack(Stack stack, int index) {
		// Place stack into CPU stack
		if (index >= 0 && index < Core.numLogicalProcessors && this.stacks[index] == null) {
			this.stacks[index] = stack;
			stack.isActive = true;
			return true;
		}
		return false;
	}
}