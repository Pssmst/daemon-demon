package game;

import java.awt.Color;
import java.awt.Graphics2D;

public abstract class GameObject {
	public int x;
	public int y;
	public int width;
	public int height;
	public Color color;
	
	public GameObject() {
		this.x = 0;
		this.y = 0;
		this.width = 50;
		this.height = 50;
		this.color = GameColor.WHITE;
	}
	public GameObject(int x, int y) {
		this.x = x;
		this.y = y;
		this.width = 50;
		this.height = 50;
		this.color = GameColor.WHITE;
	}
	
	public abstract void update();
	public abstract void render(Graphics2D g);
}