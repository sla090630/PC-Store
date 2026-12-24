package frame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;
import java.text.DecimalFormat;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import component.DevButton;
import component.DevFrame;
import component.DevLabel;
import component.DevPanel;
import component.TpingLabel;
import jdbc.DBManager;

public class Search extends DevFrame {
	DevPanel panel_sh;
	String cte = "";
	JButton btn2[] = new JButton[8];
	JTextField field;

	JComboBox<String> combo;

	public Search(DevFrame bform, String ftxt) {
		super("search", 570, 800, bform);
		DevPanel panel = new DevPanel(new BorderLayout(), new EmptyBorder(10, 10, 10, 10));
		add(panel);

		DevPanel panel2 = new DevPanel(new BorderLayout(10, 10));
		panel2.setPreferredSize(new Dimension(0, 120));
		panel2.setBackground(null);
		panel.add(panel2, BorderLayout.NORTH);

		DevPanel panel3 = new DevPanel(new BorderLayout(5, 5));
		panel2.add(panel3, BorderLayout.NORTH);
		field = new JTextField(ftxt);
		field.setPreferredSize(new Dimension(100, 35));
		field.setBackground(card);
		field.setForeground(Color.white);
		field.setCaretColor(Color.white);
		field.setBorder(
				new CompoundBorder(new LineBorder(new Color(65, 80, 105), 1, true), new EmptyBorder(10, 12, 10, 12)));
		panel3.add(field);
		field.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if (field.getText().trim().isEmpty()) {
					ei("검색어를 입력해 주세요.", false);
					return;
				} else {
					updatelist();
				}
			}
		});

		DevButton btn = new DevButton("검색하기");
		btn.setBackground(card);
		panel3.add(btn, BorderLayout.EAST);
		btn.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				updatelist();
			}
		});

		DevPanel panel4 = new DevPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
		JScrollPane sc = new JScrollPane(panel4);
		sc.setBorder(null);

		panel2.add(sc);

		DevPanel panel_combo = new DevPanel(new FlowLayout(FlowLayout.CENTER, 5, 5), new EmptyBorder(5, 0, 0, 0));
		panel_combo.setPreferredSize(new Dimension(140, 0));

		JLabel label = new JLabel("정렬");
		label.setForeground(Color.white);
		label.setFont(new Font("맑은 고딕", Font.BOLD, 13));
		label.setHorizontalAlignment(JLabel.CENTER);
		label.setPreferredSize(new Dimension(100, 15));
		panel_combo.add(label);

		combo = new JComboBox<String>(new String[] { "기본", "가격↑", "가격↓" });
		combo.setFont(new Font("맑은 고딕", Font.BOLD, 15));
		combo.setPreferredSize(new Dimension(100, 35));
		panel_combo.add(combo);
		combo.setSelectedIndex(0);

		panel2.add(panel_combo, BorderLayout.EAST);

		for (int i = 0; i < btn2.length; i++) {
			String txt = cate.get(i);

			btn2[i] = new JButton(txt) {
				@Override
				protected void paintComponent(Graphics g) {
					Graphics2D g2 = (Graphics2D) g;

					g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
					Color b_color = getText().equals(cte) ? Color.green : card;

					g2.setColor(b_color);
					g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
					g2.setColor(getForeground());
					FontMetrics fm = g2.getFontMetrics(getFont());
					int x = (getWidth() - fm.stringWidth(getText())) / 2;
					int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

					g2.drawString(getText(), x, y);
					g2.dispose();
				}
			};
			btn2[i].setForeground(Color.white);
			btn2[i].addActionListener(e -> {
				if (cte == txt) {
					cte = "";
				} else {
					cte = txt;
				}
				updatelist();

				for (JButton b : btn2) {
					Color f_color = b.getText().equals(cte) ? card : Color.white;
					b.setForeground(f_color);
					b.repaint();
				}
			});

			btn2[i].setPreferredSize(new Dimension(120, 40));
			btn2[i].setFont(new Font("맑은 고딕", Font.BOLD, 15));
			btn2[i].setBorderPainted(false);
			btn2[i].setOpaque(false);
			panel4.add(btn2[i]);
		}

		DevPanel panel5 = new DevPanel(new BorderLayout());
		panel.add(panel5);

		panel_sh = new DevPanel(new BorderLayout());
		panel5.add(panel_sh);

		updatelist();
		setVisible(true);
	}

	private void updatelist() {
		panel_sh.removeAll();
		int cnt = 0;
		DevPanel panel = new DevPanel(new GridLayout(0, 1, 20, 10), new EmptyBorder(10, 10, 10, 10));
		JScrollPane sc = new JScrollPane(panel);
		sc.setBorder(null);
		panel_sh.add(sc);

		try {
			String sql = "SELECT pno,pname,pdesc,pprice,pstock,subcategory.sno,category.cno,category.cname FROM pcdb.product inner join subcategory on subcategory.sno = product.sno inner join category on category.cno = subcategory.cno where cname like '%"
					+ cte + "%' and pname like '%" + field.getText() + "%' ";
			if (combo.getSelectedIndex() == 1) {
				sql += "order by pprice desc";
			}
			if (combo.getSelectedIndex() == 2) {
				sql += "order by pprice";
			}

			ResultSet rs = DBManager.getResultSet(sql);
			while (rs.next()) {
				int no = rs.getInt("pno");
				DevPanel panel2 = new DevPanel(new BorderLayout(), new EmptyBorder(10, 0, 10, 10));
				panel2.setPreferredSize(new Dimension(0, 200));
				panel2.setBackground(card);
				panel.add(panel2);

				JLabel img = new JLabel(new ImageIcon(new ImageIcon(path + "product/" + rs.getInt("pno") + ".png")
						.getImage().getScaledInstance(120, 120, 4)));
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

				DevLabel label2 = new DevLabel(rs.getString("pdesc"),11);
				panel4.add(label2);
				DevPanel panel5 = new DevPanel(new BorderLayout());
				panel4.add(panel5);

				DevLabel label3 = new DevLabel(new DecimalFormat("#,###").format(rs.getInt("pprice")) + "원");
				panel5.add(label3, BorderLayout.WEST);

				DevLabel label4 = new DevLabel("남은 재고: " + rs.getString("pstock"));
				panel5.add(label4, BorderLayout.EAST);

				DevButton btn = new DevButton("상품 정보");
				panel4.add(btn);
				btn.addActionListener(new ActionListener() {

					@Override
					public void actionPerformed(ActionEvent e) {
						dispose();
						new ProductInfo(no, Search.this);
					}
				});
				cnt++;

			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		if (cnt == 0) {
			DevPanel panel2 = new DevPanel(new BorderLayout());
			panel_sh.add(panel2);

			JLabel label = new JLabel("검색 결과가 없습니다.");
			label.setFont(new Font("맑은 고딕", Font.BOLD, 13));
			label.setHorizontalAlignment(JLabel.CENTER);
			label.setForeground(Color.white);
			panel2.add(label);
		}

		panel_sh.revalidate();
		panel_sh.repaint();
	}

	public static void main(String[] args) {
		new DBManager();
		new Search(null, "");
	}

}
