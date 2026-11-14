package game;

import java.awt.Color;
import java.awt.Graphics;

public class CPUTray extends GameObject {
	public int numCores = 1;
	public Core[] cores;
	
	public CPUTray(int x, int y) {
		super(x,y);
		init();
	}
	public void init() {
		this.cores = new Core[this.numCores];
		// Populate cores
		int index;
		for (index = 0; index < this.cores.length; index++) {
			this.cores[index] = new Core(index);
		}
	}

	@Override
	public void update() {
		int coreX;
		int stackX;
		int stackY;

		int index;
		int stackIndex;
		Stack stack;

		// Update every Stack/LogicalProcessor/Thread in every core
		for (index = 0; index < this.cores.length; index++) {
			coreX = this.x + (Core.size + Core.xGap) * index;
			stackX = coreX + Core.margin;
			stackY = this.y + Core.margin;

			// Iterate through logical processors in the core
			for (stackIndex = 0; stackIndex < Core.numLogicalProcessors; stackIndex++) {
				stack = this.cores[index].stacks[stackIndex];
				if (stack != null) {
					// Mouse collision
					stack.isHovered = (OS.mouseX > stackX) && (OS.mouseX <= stackX + Core.stackSize) && (OS.mouseY > stackY) && (OS.mouseY <= stackY + Core.stackSize);
					
					// Delete on completion
					if (stack.completion >= 1f) {
						OS.ramTray.removeSegment(stack); // Remove from RAMTray
						this.cores[index].stacks[stackIndex] = null; // Remove from CPUTray
					}
					else {
						stack.update();
					}
				}
				stackY += Core.stackSize + Core.margin;
			}
		}
	}

	@Override
	public void render(Graphics g) {
		int coreX;
		int stackX;
		int stackY;
		int stackTextX;
		int stackTextY;
		int barY;
		Color color;
		Color dColor;

		int index;
		int stackIndex;

		for (index = 0; index < this.cores.length; index++) {
			coreX = this.x + (Core.size + Core.xGap) * index;
			stackX = coreX + Core.margin;
			stackY = this.y + Core.margin;
			stackTextX = stackX + Core.padding;

			// Draw outer core border
			g.setColor(GameColor.WHITE);
			g.drawRect(coreX, this.y, Core.size, Core.height);

			// Iterate through logical processors in the core
			for (stackIndex = 0; stackIndex < Core.numLogicalProcessors; stackIndex++) {
				Stack stack = this.cores[index].stacks[stackIndex];
				stackTextY = stackY + Core.padding - 1; // Definitely won't be rendering anything in the text ascent, so subtract y by 1
				barY = stackY + 1 + Core.stackSize - Core.padding - Core.barHeight;

				if (stack == null) {
					g.setColor(GameColor.DGRAY);
					g.drawRect(stackX, stackY, Core.stackSize, Core.stackSize);
					Text.drawText(g, "" + stackIndex, stackTextX, stackTextY);
				}
				else {
					if (stack.isHovered) {
						color = GameColor.WHITE;
						dColor = GameColor.DGRAY;
					} else {
						color = stack.parentProcess.color;
						dColor = stack.parentProcess.dColor;
					}
					
					// Outline
					g.setColor(color);
					g.drawRect(stackX, stackY, Core.stackSize, Core.stackSize);

					stackTextY = Text.drawText(g, stack.type, stackTextX, stackTextY);
					stackTextY = Text.drawText(g, "PID " + stack.parentProcess.pid, stackTextX, stackTextY);
					g.setColor(dColor);
					Text.drawText(g, "TID " + stack.tid, stackTextX, stackTextY);

					// Completion bar
					g.fillRect(stackX + Core.padding, barY, Core.barWidth, Core.barHeight);
					g.setColor(color);
					g.fillRect(stackX + Core.padding, barY, (int)(stack.completion * Core.barWidth), Core.barHeight);
				}
				stackY += Core.stackSize + Core.margin;
			}
		}
	}
}

/* 
	[!] Dual-Core: Have at least 2 cores
	[!] Hyper-Stacking: Have at least 2 logical processors per core
	[!] Quad-Core: Have at least 4 cores and 2 logical processors per core
	[!] Ultra-Stacking: Have at least 4 logical processors per core
	[!] Console Grade: Have at least 8 cores and 2 logical processors per core
	[!] Crushing Apples: Have at least 10 cores
	[!] Omega-Stacking: Have at least 8 logical processors per core
	[!] SMT-16: Have at least 16 cores and 16 logical processors per core
	[!] Stackripper: Have at least 32 cores and 2 logical processors per core
	[!] Stackripper PRO: Have at least 64 cores and 2 logical processors per core
	[!] Better Than EPYC!: Have at least 256 cores
*/