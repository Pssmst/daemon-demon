package game.processes;

import game.tasks.*;

public class RouteProcess extends Process {
	public RouteProcess() {
		this.name = "route";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new RouteTask("Route packet to server", 12),
		};
	}
}
