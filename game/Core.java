package game;

public class Core {
	public static int numLogicalProcessors = 2;
	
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