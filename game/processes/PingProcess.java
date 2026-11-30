package game.processes;

import game.tasks.*;

public class PingProcess extends Process {
	public PingProcess() {
		this.name = "ping";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new PayloadTask(2, 7),
			new RouteTask("Route packet to server")
		};
	}
}
