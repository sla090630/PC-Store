package frame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.util.ArrayList;

import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

import component.DevButton;
import component.DevFrame;
import component.DevLabel;
import component.DevPanel;
import jdbc.DBManager;

public class PcInfo extends DevFrame {
	ArrayList<Integer> pno = new ArrayList<Integer>();
	int total = 0;

	public PcInfo(DevFrame bform, int pcno) {
		super("PcInfo", 1000, 800, bform);

		DevPanel panel = new DevPanel(new BorderLayout(), new EmptyBorder(10, 10, 10, 10));
		add(panel);

		DevPanel panel2 = new DevPanel(new BorderLayout());
		panel2.setPreferredSize(new Dimension(0, 200));
		panel.add(panel2, BorderLayout.NORTH);

		DevPanel panel3 = new DevPanel(new GridLayout(0, 1, 30, 30), new EmptyBorder(30, 30, 30, 30));

		JScrollPane sc = new JScrollPane(panel3);
		sc.setBorder(null);
		panel.add(sc);

		try {
			ResultSet rs = DBManager.getResultSet("SELECT * FROM pcdb.pcset where setno = " + pcno);
			if (rs.next()) {
				DevLabel label = new DevLabel(rs.getString("setname"), 25);
				panel2.add(label, BorderLayout.NORTH);

				JTextArea area = new JTextArea(rs.getString("setdesc"));
				area.setBorder(new EmptyBorder(10, 10, 10, 10));
				area.setBackground(null);
				area.setForeground(Color.white);
				area.setCaretColor(Color.white);
				area.setFont(new Font("맑은 고딕", Font.BOLD, 15));
				area.setLineWrap(true);
				panel2.add(area);

				DevLabel label2 = new DevLabel("전체 상품목록");
				panel2.add(label2, BorderLayout.SOUTH);

				for (int i = 0; i < 8; i++) {
					pno.add(rs.getInt((6 + i)));
				}
				System.out.println(pno);

			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		for (int i = 0; i < pno.size(); i++) {
			try {
				ResultSet rs = DBManager.getResultSet("SELECT * FROM pcdb.product where pno = " + pno.get(i));
				if (rs.next()) {
					DevPanel panel4 = new DevPanel(new BorderLayout(), new EmptyBorder(10, 15, 10, 15));
					panel4.setPreferredSize(new Dimension(0, 200));
					panel4.setBackground(bg);
					panel3.add(panel4);

					DevPanel panel_img = new DevPanel(new BorderLayout());
					panel_img.setBackground(null);
					panel_img.setPreferredSize(new Dimension(150, 150));
					panel4.add(panel_img, BorderLayout.WEST);

					JLabel img = new JLabel(Devicon("product/" + pno.get(i) + ".png", 150, 150));
					panel_img.add(img);

					DevPanel panel5 = new DevPanel(new BorderLayout(), new EmptyBorder(0, 15, 0, 0));
					panel5.setBackground(null);
					panel4.add(panel5);

					DevLabel label3 = new DevLabel(rs.getString("pname"), 20);
					panel5.add(label3, BorderLayout.NORTH);

					DevPanel panel6 = new DevPanel(new BorderLayout());
					panel6.setBackground(null);
					panel5.add(panel6);

					int price = rs.getInt("pprice");
					DevLabel label4 = new DevLabel("부품 가격 : " + FormatPrice(price));
					panel6.add(label4, BorderLayout.NORTH);
				}

			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		DevPanel panel6 = new DevPanel(new BorderLayout());
		panel.add(panel6, BorderLayout.SOUTH);

		DevPanel panel7 = new DevPanel(new FlowLayout(FlowLayout.RIGHT), new EmptyBorder(50, 0, 0, 10));
		panel7.setPreferredSize(new Dimension(0, 100));
		panel6.add(panel7);

		DevLabel label4 = new DevLabel("총 금액 : " + total);
		panel6.add(label4);

		for (int i = 0; i < 2; i++) {
			DevButton btn = new DevButton(i == 0 ? (uno == 0 ? "수정" : "구매") : "닫기");
			btn.setBackground(i == 0 ? Color.CYAN : Color.red);
			btn.setPreferredSize(new Dimension(100, 25));
			panel7.add(btn);
		}

		setVisible(true);
	}

	public static void main(String[] args) {
		new DBManager();
		new PcInfo(null, 1);
	}

}
