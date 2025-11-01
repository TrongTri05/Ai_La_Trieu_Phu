package ailatrieuphu;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.net.URL;
import java.util.Comparator;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class RankingFrame extends JFrame {

    private JTable table;
    private TableRowSorter<?> sorter;
    private int hoveredRow = -1;

    public RankingFrame() {
        setTitle("Player ratings");
        setSize(700, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Nền
        BackgroundPanel backgroundPanel = new BackgroundPanel("/img/nenxanh.jpg");
        backgroundPanel.setLayout(new BorderLayout());
        setContentPane(backgroundPanel);

        // Dữ liệu
        List<PlayerResult> results = RankingManager.loadRankings();
        results.sort(Comparator.comparingInt(PlayerResult::getAnswered).reversed());

        String[] columnNames = {"ID", "Name", "Correct question", "Bonus"};
        Object[][] data = new Object[results.size()][4];
        for (int i = 0; i < results.size(); i++) {
            PlayerResult r = results.get(i);
            data[i][0] = r.getId();
            data[i][1] = r.getName();
            data[i][2] = r.getAnswered();
            data[i][3] = r.getMoney();
        }

        table = new JTable(data, columnNames);

        // Kích thước và font
        table.setRowHeight(50);
        table.setIntercellSpacing(new Dimension(0, 10));
        table.setFont(new Font("Arial", Font.PLAIN, 16));
        table.setForeground(Color.WHITE);

        // Set độ rộng cột
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);

        // Header
        JTableHeaderRenderer headerRenderer = new JTableHeaderRenderer();
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        // Tìm kiếm
        sorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        JTextField searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(200, 30));
        searchField.setToolTipText("Search by name...");

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                filter();
            }

            public void removeUpdate(DocumentEvent e) {
                filter();
            }

            public void changedUpdate(DocumentEvent e) {
                filter();
            }

            private void filter() {
                String keyword = searchField.getText();
                if (keyword.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + keyword, 1)); // cột Name
                }
            }
        });

        table.getTableHeader().setBackground(new Color(255, 215, 0)); // Vàng ánh kim cho header
        table.getTableHeader().setForeground(Color.WHITE);            // Chữ trắng
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 18));
        table.getTableHeader().setOpaque(true); // Bắt buộc nếu dùng màu nền
        // Renderer dữ liệu: hover + dòng top vàng
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(CENTER);
                c.setForeground(Color.WHITE);

                int modelRow = table.convertRowIndexToModel(row);

                if (modelRow == 0) {
                    c.setBackground(new Color(255, 215, 0, 180)); // Vàng cho top
                } else if (row == hoveredRow) {
                    c.setBackground(new Color(0, 100, 255, 150)); // Hover
                } else {
                    c.setBackground(new Color(0, 0, 0, 50)); // Bình thường
                }
                return c;
            }
        });

        // Bắt sự kiện hover chuột
        table.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent evt) {
                hoveredRow = table.rowAtPoint(evt.getPoint());
                table.repaint();
            }
        });

        // Trong suốt
        table.setOpaque(false);
        table.getTableHeader().setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panel tìm kiếm + bảng
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search for players: ");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 16)); // Font chữ to đẹp
        searchLabel.setForeground(Color.ORANGE); // 🎨 Chỉnh màu chữ ở đây

        topPanel.add(searchLabel);
        topPanel.add(searchField);

        backgroundPanel.add(topPanel, BorderLayout.NORTH);
        backgroundPanel.add(scrollPane, BorderLayout.CENTER);
        // Tạo nút Thoát
        JButton btnThoat = new JButton("Thoát");
        btnThoat.setFont(new Font("Arial", Font.BOLD, 16));
        btnThoat.setForeground(Color.WHITE);
        btnThoat.setBackground(Color.RED);
        btnThoat.setFocusPainted(false);

// Sự kiện click nút Thoát
        btnThoat.addActionListener(e -> dispose());

// Panel chứa nút Thoát căn trái dưới cùng
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); // padding
        bottomPanel.add(btnThoat);

// Thêm vào dưới cùng
        backgroundPanel.add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);

    }

    static class JTableHeaderRenderer extends DefaultTableCellRenderer {

        public JTableHeaderRenderer() {
            setFont(new Font("Arial", Font.BOLD, 16));
            setBackground(new Color(0, 0, 80));
            setForeground(Color.ORANGE);
            setHorizontalAlignment(CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            return this;
        }
    }

    static class BackgroundPanel extends JPanel {

        private Image backgroundImage;

        public BackgroundPanel(String imagePath) {
            try {
                URL imageURL = getClass().getResource(imagePath);
                if (imageURL != null) {
                    backgroundImage = new ImageIcon(imageURL).getImage();
                } else {
                    System.err.println("Không tìm thấy ảnh: " + imagePath);
                }
            } catch (Exception e) {
                System.err.println("Lỗi khi tải ảnh nền: " + e.getMessage());
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

}
