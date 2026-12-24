package frame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.ResultSet;
import java.text.DecimalFormat;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import component.DevButton;
import component.DevFrame;
import component.DevLabel;
import component.DevPanel;
import jdbc.DBManager;
import tools.SlotItem;

public class CratePc extends DevFrame {

	private static final SlotItem[] SLOT = { new SlotItem(70, 128, 80, 80, "CPU", 4),
			new SlotItem(150, 140, 50, 80, "RAM", 5), new SlotItem(40, 70, 300, 250, "메인보드", 1),
			new SlotItem(100, 220, 150, 70, "그래픽카드", 6), new SlotItem(380, 340, 170, 160, "파워", 2),
			new SlotItem(105, 280, 100, 70, "SSD", 3), new SlotItem(0, 50, 430, 440, "케이스", 0),
			new SlotItem(85, 23, 140, 140, "쿨러", 7), new SlotItem(370, 60, 130, 130, "케이스팬", 8) };
	int total = 0;
	int[] required = { 2, 2, -1, 2, 6, 2, -1, 2, 6 };
	DevPanel openPanel;
	DevLabel openLabel;
	DevPanel panel6;
	DevPanel panel_sh;
	DevPanel btmPanel;

	JTextField field;

	JTextField field2;
	JTextArea area;
	JTextField field3;

	JLayeredPane layered;

	int openCno = 0;
	int setno = 0;

	int[] selectedSub = new int[100];

	DevLabel[] subLabels = new DevLabel[100];

	int[] placed = new int[9];

	JLabel[] placedImages = new JLabel[9];

	public CratePc(DevFrame bform, int setno) {
		super("pc", 1600, 850, bform);

		this.setno = setno;

		DevPanel panel = new DevPanel(new BorderLayout());
		panel.setBackground(bg);
		getContentPane().add(panel);

		DevPanel panel2 = new DevPanel(new BorderLayout());
		panel2.setPreferredSize(new Dimension(150, 0));
		panel.add(panel2, BorderLayout.WEST);

		DevPanel panel3 = new DevPanel(new FlowLayout(FlowLayout.LEFT));
		panel3.setPreferredSize(new Dimension(130, 0));

		JScrollPane sc = new JScrollPane(panel3);
		sc.setBorder(null);
		panel2.add(sc);

		try {
			ResultSet rs = DBManager.getResultSet("SELECT * FROM pcdb.category");

			while (rs.next()) {

				int cno = rs.getInt("cno");

				DevPanel categoryPanel = new DevPanel(new FlowLayout(FlowLayout.LEFT));

				categoryPanel.setPreferredSize(new Dimension(130, 30));

				DevLabel label = new DevLabel("▲ " + rs.getString("cname"));

				label.addMouseListener(new MouseAdapter() {

					@Override
					public void mousePressed(MouseEvent e) {

						updatecate(cno, categoryPanel, label);

					}
				});

				categoryPanel.add(label);
				panel3.add(categoryPanel);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		DevPanel right = new DevPanel(new BorderLayout(10, 10), new EmptyBorder(10, 10, 10, 10));

		right.setPreferredSize(new Dimension(500, 0));
		panel.add(right, BorderLayout.EAST);

		DevPanel rightTop = new DevPanel(new BorderLayout(10, 10));

		rightTop.setPreferredSize(new Dimension(0, 40));
		right.add(rightTop, BorderLayout.NORTH);

		field = new JTextField();
		field.setBackground(card);
		field.setForeground(Color.white);
		field.setCaretColor(Color.white);

		rightTop.add(field, BorderLayout.CENTER);

		DevButton btn = new DevButton("검색하기");
		btn.setBackground(bg);

		btn.addActionListener(e -> updateproduct());

		field.addActionListener(e -> updateproduct());

		rightTop.add(btn, BorderLayout.EAST);

		DevPanel rightList = new DevPanel(new BorderLayout());

		right.add(rightList, BorderLayout.CENTER);
		panel_sh = rightList;

		JPanel panel5 = new JPanel(new BorderLayout());
		panel5.setBackground(card);
		panel5.setBorder(new EmptyBorder(30, 30, 30, 30));

		panel.add(panel5, BorderLayout.CENTER);

		layered = new JLayeredPane();
		layered.setOpaque(false);

		panel5.add(layered, BorderLayout.CENTER);

		panel6 = new DevPanel(new BorderLayout());

		panel6.setPreferredSize(new Dimension(0, 100));

		panel.add(panel6, BorderLayout.SOUTH);

		btmPanel = new DevPanel(new BorderLayout());
		btmPanel.setPreferredSize(new Dimension(100, 100));
		panel6.add(btmPanel, BorderLayout.SOUTH);

		updateproduct();

		// 기존 조립 PC 불러오기
		if (setno != 0) {

			try {
				ResultSet rs = DBManager.getResultSet("SELECT * FROM pcdb.pcset WHERE setno = " + setno);

				if (rs.next()) {

					int[] pnos = new int[9];

					for (int i = 0; i < 9; i++) {
						pnos[i] = rs.getInt(5 + i);
					}

					for (int i = 0; i < 9; i++) {

						if (pnos[i] != 0) {

							ResultSet rs2 = DBManager
									.getResultSet("SELECT pname, sno FROM pcdb.product WHERE pno = " + pnos[i]);

							if (rs2.next()) {

								placePart(pnos[i], rs2.getInt("sno"), rs2.getString("pname"));
							}
						}
					}
				}

			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		setVisible(true);
	}

	private void updatecate(int cno, DevPanel p4, DevLabel label) {

		// 이미 열린 카테고리를 다시 누르면 닫기
		if (openPanel == p4) {
			collapseCategory();
			return;
		}

		// 기존 카테고리 닫기
		collapseCategory();

		openPanel = p4;
		openLabel = label;
		openCno = cno;

		label.setText("▼ " + label.getText().substring(2));
		label.setForeground(Color.green);

		try {

			ResultSet rs = DBManager.getResultSet("SELECT * FROM pcdb.subcategory WHERE cno = " + cno);

			int count = 0;

			while (rs.next()) {

				DevLabel label2 = new DevLabel(rs.getString("sname"));

				label2.setPreferredSize(new Dimension(100, 20));

				int sno = rs.getInt("sno");

				subLabels[sno] = label2;

				// 이미 선택된 하위 카테고리라면 초록색
				if (selectedSub[cno] == sno) {
					label2.setForeground(Color.green);
				}

				label2.addMouseListener(new MouseAdapter() {

					@Override
					public void mousePressed(MouseEvent e) {

						// 같은 항목을 다시 누르면 선택 해제
						if (selectedSub[cno] == sno) {

							selectedSub[cno] = 0;
							label2.setForeground(Color.white);

						} else {

							// 이전 선택 색상 초기화
							if (selectedSub[cno] != 0) {

								int old = selectedSub[cno];

								subLabels[old].setForeground(Color.white);
							}

							// 새로운 항목 선택
							selectedSub[cno] = sno;
							label2.setForeground(Color.green);
						}

						updateproduct();
					}
				});

				openPanel.add(label2);
				count++;
			}

			openPanel.setPreferredSize(new Dimension(130, 30 + count * 25));

			openPanel.revalidate();
			openPanel.repaint();

		} catch (Exception e) {
			e.printStackTrace();
		}

		updateproduct();
	}

	// 카테고리 닫기
	private void collapseCategory() {

		if (openPanel == null) {
			return;
		}

		openPanel.removeAll();

		openLabel.setText("▲ " + openLabel.getText().substring(2));

		openLabel.setForeground(Color.white);

		openPanel.add(openLabel);

		openPanel.setPreferredSize(new Dimension(130, 30));

		openPanel.revalidate();
		openPanel.repaint();

		// 선택 정보 초기화
		selectedSub[openCno] = 0;

		openPanel = null;
		openLabel = null;

		openCno = 0;

		// 하위 카테고리 라벨 초기화
		for (int i = 0; i < subLabels.length; i++) {
			subLabels[i] = null;
		}

		updateproduct();
	}

	// 상품 검색 및 출력
	private void updateproduct() {

		panel_sh.removeAll();

		DevPanel list = new DevPanel(new GridLayout(0, 1, 8, 8), new EmptyBorder(5, 5, 5, 5));

		JScrollPane sc2 = new JScrollPane(list);
		sc2.setBorder(null);

		panel_sh.add(sc2);

		String sql = "SELECT product.pno, product.pname, product.pdesc, "
				+ "product.pprice, product.pstock, product.sno " + "FROM pcdb.product " + "INNER JOIN subcategory "
				+ "ON product.sno = subcategory.sno " + "WHERE 1=1 ";

		// 선택한 하위 카테고리 검색
		String categorySql = "";

		for (int i = 0; i < selectedSub.length; i++) {
			if (selectedSub[i] != 0) {
				if (!categorySql.isEmpty()) {
					categorySql += " OR ";
				}
				categorySql += "product.sno = " + selectedSub[i];
			}
		}

		if (!categorySql.isEmpty()) {
			sql += "AND (" + categorySql + ") ";
		}

		String kw = field.getText().trim();

		if (!kw.isEmpty()) {
			sql += "AND product.pname LIKE '%" + kw.replace("'", "''") + "%' ";
		}

		sql += "ORDER BY product.pno";

		try {

			ResultSet rs = DBManager.getResultSet(sql);

			int found = 0;

			while (rs.next()) {

				found++;

				int pno = rs.getInt("pno");
				int psno = rs.getInt("sno");

				String pname = rs.getString("pname");
				String pdesc = rs.getString("pdesc");
				if (pdesc == null) {
					pdesc = "";
				}

				if (pdesc.length() > 34) {
					pdesc = pdesc.substring(0, 34) + "...";
				}

				String price = new DecimalFormat("#,###").format(rs.getInt("pprice")) + "원";

				String stock = "재고 " + rs.getInt("pstock");

				DevPanel item = new DevPanel(new BorderLayout(8, 4), new EmptyBorder(8, 8, 8, 8));

				item.setBackground(DevFrame.card);

				item.setPreferredSize(new Dimension(0, 155));

				DevPanel panel_img = new DevPanel(new BorderLayout());
				panel_img.setBackground(card);
				panel_img.setPreferredSize(new Dimension(85, 85));
				item.add(panel_img, BorderLayout.WEST);

				JLabel img = new JLabel(Devicon("product/" + pno + ".png", 85, 85));
				img.setHorizontalAlignment(SwingConstants.CENTER);
				img.setVerticalAlignment(SwingConstants.CENTER);

				panel_img.add(img, BorderLayout.CENTER);

				DevPanel info = new DevPanel(new BorderLayout(4, 4));

				item.add(info, BorderLayout.CENTER);

				DevPanel topLine = new DevPanel(new BorderLayout());

				topLine.add(new DevLabel(pname, 12), BorderLayout.WEST);

				DevButton add = new DevButton("조립하기");
				add.setBackground(DevFrame.card);

				add.addActionListener(e -> placePart(pno, psno, pname));

				topLine.add(add, BorderLayout.EAST);

				info.add(topLine, BorderLayout.NORTH);

				info.add(new DevLabel(pdesc, 11), BorderLayout.CENTER);

				DevPanel bottom = new DevPanel(new BorderLayout());

				bottom.add(new DevLabel(price, 12), BorderLayout.WEST);

				bottom.add(new DevLabel(stock, 11), BorderLayout.EAST);

				info.add(bottom, BorderLayout.SOUTH);

				list.add(item);
			}

			if (found == 0) {
				list.add(new DevLabel("검색 결과가 없습니다."));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		panel_sh.revalidate();
		panel_sh.repaint();
	}

	// sno를 슬롯 번호로 변경
	private int slotOf(int sno) {

		if (sno == 1 || sno == 2) {
			return 0;
		}

		if (sno >= 3 && sno <= 5) {
			return 1;
		}

		if (sno >= 6 && sno <= 8) {
			return 2;
		}

		if (sno >= 9 && sno <= 11) {
			return 3;
		}

		if (sno >= 12 && sno <= 14) {
			return 4;
		}

		if (sno >= 15 && sno <= 16) {
			return 5;
		}

		if (sno >= 17 && sno <= 19) {
			return 6;
		}

		if (sno >= 20 && sno <= 21) {
			return 7;
		}

		if (sno == 22) {
			return 8;
		}

		return -1;
	}

	// 부품을 조립 영역에 배치 (마우스로 이동 가능)
	private void placePart(int pno, int sno, String pname) {

		int slot = slotOf(sno);

		if (slot < 0) {
			return;
		}

		// 필수 부품 검사
		if (required[slot] != -1 && placed[required[slot]] == 0) {

			if (required[slot] == 6) {
				ei("케이스를 먼저 선택해주세요.", false);
			} else {
				ei("메인보드를 먼저 선택해주세요.", false);
			}

			return;
		}

		int x = 0;
		int y = 0;
		int w = 0;
		int h = 0;

		try {
			ResultSet rs = DBManager.getResultSet("SELECT category.x, category.y, subcategory.w, subcategory.h "
					+ "FROM pcdb.product " + "INNER JOIN pcdb.subcategory ON product.sno = subcategory.sno "
					+ "INNER JOIN pcdb.category ON subcategory.cno = category.cno " + "WHERE product.pno = " + pno);

			if (rs.next()) {
				x = rs.getInt("x");
				y = rs.getInt("y");
				w = rs.getInt("w");
				h = rs.getInt("h");
			} else {
				return;
			}

		} catch (Exception e) {
			e.printStackTrace();
			return;
		}

		if (w <= 0 || h <= 0) {
			return;
		}

		if (placedImages[slot] != null) {
			layered.remove(placedImages[slot]);
		}

		JLabel img;
		if (slot == 6) {
			Image image = new ImageIcon(path + "product/" + pno + ".png").getImage();
			img = new JLabel(new ImageIcon(image.getScaledInstance(w, h, Image.SCALE_SMOOTH)));
		} else {
			img = new JLabel(Devicon("product/" + pno + ".png", w, h));
		}
		img.setBounds(x, y, w, h);
		img.setToolTipText(pname);
		JPopupMenu pop = new JPopupMenu();
		img.setComponentPopupMenu(pop);

		JMenuItem item = new JMenuItem("정보");
		pop.add(item);

		JMenuItem item2 = new JMenuItem("삭제");
		pop.add(item2);

		item.addActionListener(e -> new ProductInfo(pno, CratePc.this));

		item2.addActionListener(e -> {
			removePart(slot);
		});

		placed[slot] = pno;
		placedImages[slot] = img;

		layered.add(img, Integer.valueOf(SLOT[slot].getLayer()));
		updateLayout();
		updatebtm();
	}

	private void updateLayout() {

		for (int i = 0; i < SLOT.length; i++) {

			if (placedImages[i] == null) {
				continue;
			}

			layered.setLayer(placedImages[i], SLOT[i].getLayer());
		}

		layered.repaint();
	}

	private void removePart(int slot) {
		String[] names = { "CPU", "RAM", "메인보드", "그래픽카드", "파워", "SSD", "케이스", "쿨러", "케이스 팬" };

		// 삭제할 하위 부품 확인
		String message = "";

		int[][] childSlots = { {}, {}, { 0, 1, 3, 5, 7 }, {}, {}, {}, { 4, 8 }, {}, {} };

		if (slot != -1) {
			for (int child : childSlots[slot]) {
				if (placed[child] != 0) {
					message += names[child] + "\n";
				}
			}
		}

		if (!message.isEmpty()) {

			int result = JOptionPane.showConfirmDialog(this,
					names[slot] + "을(를) 삭제하면 다음 부품도 함께 삭제됩니다.\n\n" + message + "\n계속하시겠습니까?", "부품 삭제 확인",
					JOptionPane.YES_NO_OPTION);

			if (result != JOptionPane.YES_OPTION) {
				return;
			}
		}

		if (slot == -1) {
			for (int i = 0; i < placedImages.length; i++) {
				deleteSlot(i);
			}
		} else {
			for (int child : childSlots[slot]) {
				deleteSlot(child);
			}
			deleteSlot(slot);
		}

		updatebtm();

		layered.revalidate();
		layered.repaint();
	}

	private void deleteSlot(int slot) {

		if (placedImages[slot] != null) {
			layered.remove(placedImages[slot]);
			placedImages[slot] = null;
		}

		placed[slot] = 0;
	}

	private void updatebtm() {

		btmPanel.removeAll();

		int count = 0;
		int requiredCount = 0;
		for (int i = 0; i < placed.length; i++) {
			if (i == 8) {
				continue; // 케이스팬(시스템팬)은 선택 안 해도 됨
			}
			requiredCount++;
			if (placed[i] != 0) {
				count++;
			}
		}
		if (count == requiredCount) {

			total = 0;
			try {
				String ids = "";
				for (int i = 0; i < placed.length; i++) {
					if (i == 8) {
						continue; // 케이스팬(시스템팬)은 선택 안 해도 됨
					}

					if (i > 0) {
						ids += ",";
					}
					ids += placed[i];
				}

				ResultSet rs = DBManager
						.getResultSet("SELECT SUM(pprice) AS total FROM pcdb.product WHERE pno IN (" + ids + ")");
				if (rs.next()) {
					total = rs.getInt("total");
				}

			} catch (Exception e) {
				e.printStackTrace();
			}

			DevPanel summary = new DevPanel(new BorderLayout(), new EmptyBorder(10, 20, 10, 20));
			summary.setBackground(card);
			btmPanel.add(summary);

			DevPanel panel = new DevPanel(new GridLayout(1, 3, 10, 10), new EmptyBorder(5, 5, 5, 5));
			panel.setBackground(null);
			summary.add(panel);
			DevPanel panel2 = new DevPanel(new FlowLayout());
			panel2.setBackground(null);
			summary.add(panel2, BorderLayout.EAST);

			for (int i = 0; i < 3; i++) {

				if (uno == 0) {
					if (i == 0) {
						field2 = new JTextField();
						panel.add(field2);
					} else if (i == 1) {
						area = new JTextArea();
						JScrollPane sc = new JScrollPane(area);
						panel.add(sc);
					} else {
						field3 = new JTextField();
						panel.add(field3);
					}
				}
			}

			DevButton btn = new DevButton(uno == 0 ? "등록하기" : "구매하기");
			btn.setPreferredSize(new Dimension(100, 30));
			panel2.add(btn);

			DevButton cancel = new DevButton("취소하기");
			cancel.setPreferredSize(new Dimension(100, 30));
			panel2.add(cancel);
			
			cancel.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					removePart(-1);
				}
			});

			DevLabel info = new DevLabel("모든 부품이 선택되었습니다.   총 합계: " + new DecimalFormat("#,###").format(total) + "원",
					16);

			if (uno == 0) {
				field3.addKeyListener(new KeyAdapter() {
					@Override
					public void keyReleased(KeyEvent e) {

						String value = field3.getText().trim();

						if (!value.matches("[0-9]*")) {
							ei("숫자만 입력해주세요.", false);
							field3.setText(value.replaceAll("[^0-9]", ""));
							value = field3.getText();
						}

						int crate = 0;

						try {
							if (!value.isEmpty()) {
								crate = Integer.parseInt(value);
							}

						} catch (NumberFormatException e2) {
							ei("입력 가능한 숫자의 범위를 초과했습니다.", false);
							field3.setText("");
						}

						info.setText(
								"모든 부품이 선택되었습니다.   총 합계: " + new DecimalFormat("#,###").format(total + crate) + "원");
					}
				});
			}

			info.setForeground(Color.green);
			summary.add(info, BorderLayout.SOUTH);

		}

		btmPanel.revalidate();
		btmPanel.repaint();
	}

	public static void main(String[] args) {

		new DBManager();
		new CratePc(null, 1);
	}
}
