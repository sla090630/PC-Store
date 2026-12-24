
package component;

import java.awt.*;
import javax.swing.*;

public class DevLabel extends JLabel {

	public DevLabel(String text) {
		this(text, 13);
	}

	public DevLabel(String text, int size) {
		setText(text);
		setFont(new Font("맑은 고딕", Font.BOLD, size));
		setForeground(Color.white);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();

		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		g2.setStroke(new BasicStroke(2));
		
		g2.setColor(DevFrame.card);
		g2.drawString(getText(), 0, getHeight() / 2 + 5);

		g2.setColor(getForeground());
		g2.drawString(getText(), 0, getHeight() / 2 + 5);

		g2.dispose();
	}
}
