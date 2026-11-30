package game.processes;

import game.tasks.*;

public class RsyncProcess extends Process {
	public RsyncProcess() {
		this.name = "rsync"; // Remote sync
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new SortTask("Order the files by age", 6),
			new RouteTask("Push changes to the backup"),
			new PayloadTask(2, 4),
		};
	}
}
