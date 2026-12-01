package game.menus;

import game.Button;
import game.Game;
import game.GameColor;
import game.OS;
import game.Text;
import java.awt.Graphics2D;

public class PauseMenu extends Menu {
	public PauseMenu() {
		int buttonWidth = 100;
		int buttonHeight = 20;
		
		this.buttons = new Button[] {
			new Button("Exit Game", Game.gameDim.width/2 - buttonWidth/2, 30, buttonWidth, buttonHeight, true, () -> {
				System.exit(0);
			})
		};
	}

	@Override
	public void update() {
		this.isActive = !OS.isInStart && OS.isPaused && !OS.isGameOver;
		super.update();
	}
	
	@Override
	public void render(Graphics2D g) {
		if (!this.isActive) return;

		g.setColor(GameColor.transparentize(GameColor.DGRAY, .8));
		g.fillRect(0, 0, Game.gameDim.width, Game.gameDim.height);
		String str = "PAUSED";
		Text.drawText(g, str, Game.gameDim.width/2 - Text.getWidth(str)/2, Text.getHeight(2) - Text.getHeight(str)/2, GameColor.WHITE, GameColor.BLACK);
		super.render(g);
	}
}