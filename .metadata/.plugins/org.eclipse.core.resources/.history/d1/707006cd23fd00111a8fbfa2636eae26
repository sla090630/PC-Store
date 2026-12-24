package component;

import java.awt.Color;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.util.ArrayList;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

import jdbc.DBManager;

public class DevFrame extends JFrame {
	public static int uno = 1;
	public static String path = System.getProperty("user.dir").replace("\\", "/") + "/datafiles/";
	public static Color bg = new Color(18, 22, 34);
	public static Color card = new Color(29, 36, 52);
	public static ArrayList<String> cate = new ArrayList<String>();

	public DevFrame(String text, int w, int h, DevFrame bform) {
		setTitle(text);
		setSize(w, h);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(2);
		setIconImage(new ImageIcon(path + "icon/" + text + ".png").getImage());

		try {
			ResultSet rs = DBManager.getResultSet("SELECT * FROM pcdb.category;");
			while (rs.next()) {
				cate.add(rs.getString("cname"));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				dispose();
				if (bform != null) {
					bform.setVisible(true);
				}
			}

		});
	}

	public static void ei(String text, boolean info) {
		JOptionPane.showMessageDialog(null, text, info ? "정보" : "경고",
				info ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
	}

	public static String FormatPrice(int price) {
		return new DecimalFormat("#,###").format(price);
	}

	public static ImageIcon Devicon(String path2, int w, int h) {
		ImageIcon icon = new ImageIcon(path + path2);

		int ow = icon.getIconWidth();
		int oh = icon.getIconHeight();

		double ratio = Math.min((double) w / ow, (double) h / oh);

		int nw = (int) (ow * ratio);
		int nh = (int) (oh * ratio);

		return new ImageIcon(icon.getImage().getScaledInstance(nw, nh, 3));
	}

}
