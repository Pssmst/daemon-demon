package game.processes;

import game.tasks.*;

public class BuildProcess extends Process {
	public BuildProcess() {
		this.name = "build";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new PayloadTask(1, 9),
		};
	}
}
