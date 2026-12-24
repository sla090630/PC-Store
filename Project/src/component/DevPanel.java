package component;

import java.awt.Color;
import java.awt.LayoutManager;

import javax.swing.JPanel;
import javax.swing.border.Border;

public class DevPanel extends JPanel {
	public DevPanel(LayoutManager layout) {
		setLayout(layout);
		setBackground(Color.black);
		setForeground(Color.white);
	}

	public DevPanel(LayoutManager layout, Border border) {
		setLayout(layout);
		setBorder(border);
		setBackground(Color.black);
		setForeground(Color.white);
	}
}
