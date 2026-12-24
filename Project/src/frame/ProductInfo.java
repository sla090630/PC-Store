package frame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.TextArea;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import component.DevButton;
import component.DevFrame;
import component.DevLabel;
import component.DevPanel;
import jdbc.DBManager;

public class ProductInfo extends DevFrame {
	JTextArea area;
	JTextField field[] = new JTextField[5];

	int no = 0;

	public ProductInfo(int pno, DevFrame bform) {
		super("Product", 600, 800, bform);
		DevPanel panel = new DevPanel(new BorderLayout(), new EmptyBorder(10, 10, 10, 10));
		add(panel);
		panel.setBackground(card);

		JLabel img = new JLabel(Devicon("product/" + pno + ".png", 200, 200));
		panel.add(img, BorderLayout.NORTH);

		DevPanel panel2 = new DevPanel(new BorderLayout(10, 10), new EmptyBorder(15, 15, 15, 15));
		panel.add(panel2);

		DevPanel panel3 = new DevPanel(new GridLayout(6, 2, -200, 10));
		panel2.add(panel3, BorderLayout.NORTH);
		try {
			ResultSet rs = DBManager.getResultSet(
					"SELECT * FROM pcdb.product inner join subcategory on product.sno = subcategory.sno inner join category on subcategory.cno = category.cno left join `like` on `like`.pno = product.pno where product.pno = "
							+ pno);
			rs.next();
			String txt[] = { "제품명 : ", "가격 : ", "재고 : ", "부품종류 : ", "추가 정보 : ", "추가 정보" };

			String info[] = { rs.getString("pname"), rs.getString("pprice"), rs.getString("pstock"),
					rs.getString("cname"), rs.getString("sname"), rs.getString("pdesc") };

			DevPanel panel5 = new DevPanel(new BorderLayout());
			panel2.add(panel5);

			DevPanel panel6 = new DevPanel(new BorderLayout());
			panel2.add(panel6, BorderLayout.SOUTH);

			DevLabel label = new DevLabel((uno == 0) ? "정보수정" : rs.getInt("uno") == uno ? "즐겨찾기★" : "즐겨찾기☆");
			panel5.add(label);
			
			no = rs.getInt("uno");
			label.addMouseListener(new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent e) {

					if (uno == 0) {
						return;
					}

					try {
						String sql = "";

						if (no == uno) {
							sql = "DELETE FROM pcdb.`like` WHERE pno = " + pno + " AND uno = " + uno;
						} else {
							sql = "INSERT INTO pcdb.`like` (uno, pno) VALUES (" + uno + ", " + pno + ")";
						}

						PreparedStatement prep = DBManager.getPreparedStatement(sql);
						prep.executeUpdate();
						prep.close();

						no = (no == uno) ? 0 : uno;

						label.setText(no == uno ? "즐겨찾기★" : "즐겨찾기☆");

						panel5.revalidate();
						panel5.repaint();

					} catch (Exception e2) {
						e2.printStackTrace();
					}
				}
			});

			DevButton btn = new DevButton(uno == 0 ? "수정하기" : "장바구니 담기");
			panel6.add(btn, BorderLayout.SOUTH);

			int i = 0;
			for (String tt : txt) {
				DevLabel label2 = new DevLabel(tt);
				panel3.add(label2);
				if (i == 5) {
					area = new JTextArea(info[i]);
					area.setBorder(new LineBorder(Color.white));
					area.setBackground(Color.black);
					area.setForeground(Color.white);
					area.setCaretColor(Color.white);
					area.setPreferredSize(new Dimension(0, 250));
					area.setLineWrap(true);
					panel5.add(area, BorderLayout.NORTH);

				} else {
					field[i] = new JTextField(info[i]);
					field[i].setBorder(new LineBorder(Color.white));
					field[i].setBackground(Color.black);
					field[i].setForeground(Color.white);
					field[i].setCaretColor(Color.white);
					panel3.add(field[i]);
				}
				i++;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		if (uno != 0) {
			for (int k = 0; k < 5; k++) {
				field[k].setEditable(false);
			}
			area.setEditable(false);
		}
		setVisible(true);
	}

	public static void main(String[] args) {
		new DBManager();
		new ProductInfo(10, null);
	}

}
