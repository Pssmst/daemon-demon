package game.processes;

import game.tasks.*;

public class ProcessSort extends Process {
	public ProcessSort() {
		this.name = "sort";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new TaskSort("Order the records by key", 9),
		};
	}
}
