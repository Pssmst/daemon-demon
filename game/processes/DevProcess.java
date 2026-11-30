package game.processes;

import game.tasks.*;

public class DevProcess extends Process {
	public DevProcess() {
		this.name = "dev";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new PayloadTask(0, 7),
			new RouteTask("Dev route"),
			new SortTask("Dev sort", 7),
		};
	}
}
