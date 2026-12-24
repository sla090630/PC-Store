
package frame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.ResultSet;
import java.text.DecimalFormat;

import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import component.DevButton;
import component.DevFrame;
import component.DevLabel;
import component.DevPanel;
import jdbc.DBManager;

public class LikeList extends DevFrame {

	DevPanel panel_sh;
	JTextField field;
	JComboBox<String> combo;
	Timer timer;

	public LikeList(DevFrame bform) {
		super("Like", 500, 700, bform);

		DevPanel panel = new DevPanel(new BorderLayout(10, 10), new EmptyBorder(10, 10, 10, 10));
		panel.setBackground(bg);
		add(panel);

		DevPanel panel2 = new DevPanel(new BorderLayout(5, 5));
		panel2.setBackground(null);
		panel.add(panel2, BorderLayout.NORTH);

		field = new JTextField();
		field.setBackground(card);
		field.setForeground(Color.white);
		field.setCaretColor(Color.white);
		field.setBorder(
				new CompoundBorder(new LineBorder(new Color(65, 80, 105), 1, true), new EmptyBorder(10, 12, 10, 12)));
		panel2.add(field, BorderLayout.CENTER);

		DevButton btn = new DevButton("검색");
		btn.setBackground(card);
		panel2.add(btn, BorderLayout.EAST);

		btn.addActionListener(e -> updatelist(field.getText()));
		field.addActionListener(e -> updatelist(field.getText()));

		DevPanel panel3 = new DevPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
		panel3.setBackground(null);
		panel2.add(panel3, BorderLayout.SOUTH);

		combo = new JComboBox<>(new String[] { "기본", "가격↑", "가격↓" });
		combo.setFont(new Font("맑은 고딕", Font.BOLD, 13));
		combo.setPreferredSize(new Dimension(95, 35));
		combo.addActionListener(e -> updatelist(field.getText()));
		panel3.add(combo);


		panel_sh = new DevPanel(new BorderLayout());
		panel.add(panel_sh);

		updatelist("");
		timer = new Timer(30, e -> updatelist(""));
		timer.start();

		setVisible(true);
	}

	private void updatelist(String txt) {

		panel_sh.removeAll();

		int cnt = 0;

		DevPanel panel = new DevPanel(new GridLayout(0, 1, 10, 10), new EmptyBorder(10, 10, 10, 10));

		JScrollPane sc = new JScrollPane(panel);
		sc.setBorder(null);
		panel_sh.add(sc);

		try {

			String sql = "SELECT * FROM pcdb.`like` l " + "INNER JOIN pcdb.product p ON p.pno = l.pno "
					+ "WHERE l.uno = " + uno + " AND p.pname LIKE '%" + field.getText().trim() + "%' ";

			if (combo.getSelectedIndex() == 1) {
				sql += "ORDER BY p.pprice ASC";
			}

			if (combo.getSelectedIndex() == 2) {
				sql += "ORDER BY p.pprice DESC";
			}

			ResultSet rs = DBManager.getResultSet(sql);

			while (rs.next()) {

				int pno = rs.getInt("pno");

				DevPanel panel2 = new DevPanel(new BorderLayout(), new EmptyBorder(10, 0, 10, 10));

				panel2.setPreferredSize(new Dimension(0, 160));
				panel2.setBackground(card);
				panel.add(panel2);

				JLabel img = new JLabel(new ImageIcon(
						new ImageIcon(path + "product/" + pno + ".png").getImage().getScaledInstance(120, 120, 4)));
				panel2.add(img, BorderLayout.WEST);

				DevPanel panel3 = new DevPanel(new BorderLayout());
				panel2.add(panel3);

				DevPanel panel_typing = new DevPanel(new FlowLayout(FlowLayout.LEFT));

				panel_typing.setPreferredSize(new Dimension(200, 30));
				panel3.add(panel_typing, BorderLayout.NORTH);

				DevLabel label = new DevLabel(rs.getString("pname"));
				panel_typing.add(label);

				DevPanel panel4 = new DevPanel(new GridLayout(3, 1, 10, 10), new EmptyBorder(10, 10, 10, 10));
				panel3.add(panel4);

				DevLabel label2 = new DevLabel(rs.getString("pdesc"));
				panel4.add(label2);

				DevPanel panel5 = new DevPanel(new BorderLayout());
				panel4.add(panel5);

				DevLabel label3 = new DevLabel(new DecimalFormat("#,###").format(rs.getInt("pprice")) + "원");
				panel5.add(label3, BorderLayout.WEST);

				DevLabel label4 = new DevLabel("남은 재고: " + rs.getString("pstock"));
				panel5.add(label4, BorderLayout.EAST);

				DevButton btn = new DevButton("정보 보기");
				panel4.add(btn);

				btn.addActionListener(new ActionListener() {

					@Override
					public void actionPerformed(ActionEvent e) {
						dispose();
						new ProductInfo(pno, null);
					}
				});

				cnt++;
			}
			

			while (cnt < 3) {
				DevPanel panel_n = new DevPanel(null);
				panel.add(panel_n);
				cnt++;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		if (cnt == 0) {

			DevPanel panel2 = new DevPanel(new BorderLayout());

			JLabel label = new JLabel("<html><center>상품이 없습니다.<br><u>클릭해서 상품 검색하기");
			label.setFont(new Font("맑은 고딕", Font.BOLD, 13));
			label.setHorizontalAlignment(JLabel.CENTER);
			label.setForeground(Color.white);
			panel2.add(label);
			label.addMouseListener(new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent e) {

					dispose();
					new Search(LikeList.this, "");

				}
			});

			panel_sh.add(panel2);
		}

		panel_sh.revalidate();
		panel_sh.repaint();
	}

	public static void main(String[] args) {
		new DBManager();
		new LikeList(null);
	}
}
