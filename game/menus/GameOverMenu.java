package game.menus;

import game.Button;
import game.Game;
import game.GameColor;
import game.OS;
import game.Text;
import game.Time;
import java.awt.Graphics2D;

public class GameOverMenu extends Menu {
	public GameOverMenu() {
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
		this.isActive = OS.isGameOver;
		super.update();
	}

	@Override
	public void render(Graphics2D g) {
		if (!this.isActive) return;

		String str = String.format(
			"GAME OVER!\n\n\n\nPoints: ₿%d\nUptime: %.2f seconds\nLast PID: %d",
			OS.points, Time.elapsed / 1000.0, OS.id
		);
		Text.drawText(g, str, Game.gameDim.width/2 - Text.getWidth(str)/2, Game.gameDim.height/2 - Text.getHeight(str)/2, GameColor.WHITE);
		super.render(g);
	}
}