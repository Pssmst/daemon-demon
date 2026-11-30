package game.processes;

import game.tasks.*;

public class SortProcess extends Process {
	public SortProcess() {
		this.name = "sort";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new SortTask("Order the records by key", 9),
		};
	}
}
