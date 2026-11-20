package game;

import java.awt.Color;
import java.awt.Graphics2D;

public class LogicalProcessor extends GameObject {
	public Core parentCore;
	public Stack childStack;
	public int id;
	public boolean isHovered;
	
	public static int padding = 3;
	public static int barHeight = 6;

	public LogicalProcessor(int x, int y, int size, int id) {
		super(x, y);
		this.width = size;
		this.height = size;
		this.id = id;
	}

    @Override
    public void update() {
		this.isHovered = Time.trackHover(this.isHovered, OS.mouseCollides(this.x, this.y, this.width, this.height));

		if (this.childStack != null && this.childStack.task.completion >= 1.0) {
			OS.ramTray.removeSegment(this.childStack); // Remove from RAMTray
			this.childStack = null; // Remove from CPUTray
		}
    }

    @Override
    public void render(Graphics2D g) {
		Color color;
		Color dColor;
		int textX;
		int textY;
		int barY = this.y + 1 + this.height - LogicalProcessor.padding - LogicalProcessor.barHeight;
		int barWidth = this.width - (LogicalProcessor.padding * 2) + 1;

		if (this.childStack == null) {
			if (this.isHovered) {
				color = GameColor.whitenize(GameColor.DGRAY, Time.colorOscillator * .75);
			} else {
				color = GameColor.DGRAY;
			}
			g.setColor(color);
			g.drawRect(this.x, this.y, this.width, this.height);
			Text.drawText(g, ""+this.id, this.x + LogicalProcessor.padding, this.y + LogicalProcessor.padding - 1);
		}
		else {
			if (this.isHovered && OS.stackAtCursor == null) {
				color = GameColor.whitenize(this.childStack.parentProcess.color, Time.colorOscillator * .666);
				dColor = GameColor.whitenize(this.childStack.parentProcess.dColor, Time.colorOscillator * 0.333);
			} else {
				color = this.childStack.parentProcess.color;
				dColor = this.childStack.parentProcess.dColor;
			}

			// Outline
			g.setColor(color);
			g.drawRect(this.x, this.y, this.width, this.height);

			// Labels
			textX = this.x + LogicalProcessor.padding;
			textY = this.y + LogicalProcessor.padding - 1;
			textY = Text.drawText(g, this.childStack.parentProcess.type.toUpperCase(), textX, textY);

			g.setColor(dColor);
			Text.drawText(g,
				String.format("%s\n%d▸%d", this.childStack.task.name.toUpperCase(), this.childStack.parentProcess.pid, this.childStack.tid),
				textX, textY
			);

			// Completion bar
			g.fillRect(textX, barY, barWidth, LogicalProcessor.barHeight);
			g.setColor(color);
			g.fillRect(textX, barY, (int)(this.childStack.task.completion * barWidth), LogicalProcessor.barHeight);
		}
    }
}