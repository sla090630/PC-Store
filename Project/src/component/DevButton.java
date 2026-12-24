
package component;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.GlyphVector;

import javax.swing.JButton;
import javax.swing.plaf.basic.BasicButtonUI;

public class DevButton extends JButton {

	public DevButton(String text) {
		this(text, 13);
		setForeground(new Color(0, 0, 0, 0));
	}

	public DevButton(String text, int size) {
		setText(text);
		setFont(new Font("맑은 고딕", Font.BOLD, size));
		setForeground(new Color(0, 0, 0, 0));
		setBackground(Color.CYAN);
		setContentAreaFilled(true);
		setFocusPainted(false);
		setBorderPainted(false);
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		FontMetrics fm = g2.getFontMetrics();
		int x = (getWidth() - fm.stringWidth(getText())) / 2;
		int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

		Shape shape = getFont().createGlyphVector(g2.getFontRenderContext(), getText()).getOutline(x, y);

		g2.setColor(Color.BLACK);
		g2.setStroke(new BasicStroke(2));
		g2.draw(shape);

		g2.setColor(Color.WHITE);
		g2.fill(shape);
	}

}
