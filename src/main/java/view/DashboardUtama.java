package view;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.sql.*;
import config.Koneksi; // Sesuaikan dengan package koneksi Anda

public class DashboardUtama extends JFrame {

    private JPanel contentPanel;
    private JLabel lblContentTitle;

    public DashboardUtama(String namaUser, String levelUser) {
        setTitle("Toko Berkah Jaya - Dashboard (" + levelUser + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680); // Ukuran optimal agar grafik dan form muat dengan lega
        setLocationRelativeTo(null);

        // Main Layout split menjadi Kiri (Sidebar) dan Kanan (Konten)
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // --- 1. SIDEBAR PANEL ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(44, 62, 80));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        // Identitas Toko di Sidebar
        JLabel lblToko = new JLabel("BERKAH JAYA");
        lblToko.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblToko.setForeground(Color.WHITE);
        lblToko.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblUserSession = new JLabel("Hi, " + namaUser + " (" + levelUser + ")");
        lblUserSession.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblUserSession.setForeground(new Color(189, 195, 199));
        lblUserSession.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblUserSession.setBorder(new EmptyBorder(5, 0, 30, 0));

        sidebar.add(lblToko);
        sidebar.add(lblUserSession);

        // Tombol Navigasi Menu
        JButton btnHome = createSidebarButton("Dashboard Utama");
        JButton btnCustomer = createSidebarButton("Data Customer"); // Menu Customer Terpasang
        JButton btnBarang = createSidebarButton("Data Barang");
        JButton btnTransaksi = createSidebarButton("Transaksi Kasir");
        JButton btnDetailPenjualan = createSidebarButton("Detail Penjualan"); 
        
        JButton btnLogout = createSidebarButton("Keluar Sistem");
        btnLogout.setBackground(new Color(192, 41, 43));

        // Menyusun tata letak tombol navigasi secara berurutan ke dalam sidebar
        sidebar.add(btnHome);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnCustomer); // Diletakkan tepat di bawah Dashboard Utama
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnBarang);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnTransaksi);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnDetailPenjualan); 
        sidebar.add(Box.createGlue()); // Mendorong tombol logout ke posisi paling bawah
        sidebar.add(btnLogout);

        // --- 2. MAIN KONTEN PANEL ---
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(new Color(245, 247, 250));

        // Topbar Title
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new Dimension(0, 50));
        topBar.setBorder(new EmptyBorder(0, 20, 0, 20));
        
        lblContentTitle = new JLabel("Beranda Utama");
        lblContentTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblContentTitle.setForeground(new Color(52, 73, 94));
        topBar.add(lblContentTitle, BorderLayout.WEST);

        // Area dinamis tempat form eksternal JPanels dimunculkan
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(245, 247, 250));
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Membuka Tampilan Welcome Screen Berbentuk Dasbor Statistik & Grafik secara Default
        showWelcomeScreen();

        rightPanel.add(topBar, BorderLayout.NORTH);
        rightPanel.add(contentPanel, BorderLayout.CENTER);

        // Gabungkan komponen utama ke Frame utama
        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);
        add(mainPanel);

        // --- EVENT HANDLER BUTTONS ---
        btnHome.addActionListener(e -> {
            lblContentTitle.setText("Beranda Utama");
            showWelcomeScreen();
        });

        btnCustomer.addActionListener(e -> {
            lblContentTitle.setText("Manajemen Data Customer / Pelanggan");
            switchPanel(new FormCustomer()); // Memanggil Form Panel CRUD Customer
        });

        btnBarang.addActionListener(e -> {
            lblContentTitle.setText("Manajemen Data Barang");
            switchPanel(new FormBarang()); 
        });

        btnTransaksi.addActionListener(e -> {
            lblContentTitle.setText("Transaksi Penjualan Baru");
            switchPanel(new FormTransaksi()); 
        });

        btnDetailPenjualan.addActionListener(e -> {
            lblContentTitle.setText("Laporan Detail Rekapitulasi Penjualan");
            switchPanel(new FormDetailPenjualan()); 
        });

        btnLogout.addActionListener(e -> {
            int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar dari sistem?", "Logout", JOptionPane.YES_NO_OPTION);
            if (konfirmasi == JOptionPane.YES_OPTION) {
                new FormLogin().setVisible(true);
                this.dispose();
            }
        });
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(52, 73, 94));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    // =========================================================================
    // LOGIKA HISTOGRAM & CARD: MENAMPILKAN STATISTIK PENDAPATAN BESERTA GRAFIK
    // =========================================================================
    private void showWelcomeScreen() {
        contentPanel.removeAll();
        
        JPanel pnlDashboard = new JPanel();
        pnlDashboard.setLayout(new BoxLayout(pnlDashboard, BoxLayout.Y_AXIS));
        pnlDashboard.setBackground(new Color(245, 247, 250));

        // 1. Tarik Data Akumulasi Riil dari Tabel Penjualan DBeaver
        int totalTransaksi = 0;
        int totalPendapatan = 0;
        
        try {
            Connection conn = Koneksi.configDB();
            Statement st = conn.createStatement();
            
            // Hitung total baris transaksi di tb_penjualan
            ResultSet rsTrans = st.executeQuery("SELECT COUNT(*) FROM tb_penjualan");
            if (rsTrans.next()) totalTransaksi = rsTrans.getInt(1);
            
            // Hitung total finansial bruto pendapatan toko
            ResultSet rsDuit = st.executeQuery("SELECT SUM(total_bayar) FROM tb_penjualan");
            if (rsDuit.next()) totalPendapatan = rsDuit.getInt(1);
            
        } catch (Exception e) {
            System.out.println("Gagal memuat data statistik dashboard: " + e.getMessage());
        }

        // 2. PANEL CARD STATISTIK (Atas)
        JPanel pnlCards = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlCards.setBackground(new Color(245, 247, 250));
        pnlCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JPanel cardTransaksi = createCardStatistik("📊 JUMLAH TRANSAKSI", totalTransaksi + " Transaksi Selesai", new Color(52, 152, 219));
        JPanel cardPendapatan = createCardStatistik("💰 TOTAL PENDAPATAN", "Rp " + String.format("%,d", totalPendapatan), new Color(46, 204, 113));

        pnlCards.add(cardTransaksi);
        pnlCards.add(cardPendapatan);
        pnlDashboard.add(pnlCards);
        pnlDashboard.add(Box.createRigidArea(new Dimension(0, 20)));

        // 3. PANEL GRAFIK BATANG VISUAL (Bawah)
        JPanel pnlCharts = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlCharts.setBackground(new Color(245, 247, 250));

        // Grafik Kiri: Frekuensi Transaksi Mingguan
        JPanel chartKiri = createPanelGrafik("Grafik Batang Jumlah Transaksi bulanan", totalTransaksi, new Color(52, 152, 219));
        // Grafik Kanan: Volume Pendapatan Finansial
        JPanel chartKanan = createPanelGrafik("Grafik Batang Akumulasi Pendapatan Toko", totalPendapatan, new Color(46, 204, 113));

        pnlCharts.add(chartKiri);
        pnlCharts.add(chartKanan);
        pnlDashboard.add(pnlCharts);

        contentPanel.add(pnlDashboard, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createCardStatistik(String title, String value, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 233, 238), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel pnlIndicator = new JPanel();
        pnlIndicator.setBackground(accentColor);
        pnlIndicator.setPreferredSize(new Dimension(5, 0));
        card.add(pnlIndicator, BorderLayout.WEST);

        JPanel pnlText = new JPanel(new GridLayout(2, 1, 3, 3));
        pnlText.setBackground(Color.WHITE);
        pnlText.setBorder(new EmptyBorder(0, 15, 0, 0));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(new Color(149, 165, 166));

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblValue.setForeground(new Color(44, 62, 80));

        pnlText.add(lblTitle);
        pnlText.add(lblValue);
        card.add(pnlText, BorderLayout.CENTER);

        return card;
    }

    private JPanel createPanelGrafik(String title, int currentDataValue, Color chartColor) {
        JPanel mainChartPanel = new JPanel(new BorderLayout());
        mainChartPanel.setBackground(Color.WHITE);
        mainChartPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 233, 238), 1),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JLabel lblChartTitle = new JLabel(title);
        lblChartTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblChartTitle.setForeground(new Color(52, 73, 94));
        lblChartTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        mainChartPanel.add(lblChartTitle, BorderLayout.NORTH);

        JPanel pnlBarsContainer = new JPanel(new GridBagLayout());
        pnlBarsContainer.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 10, 0, 10);
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.anchor = GridBagConstraints.SOUTH; 

        // Pembentukan batang simulasi histogram (Wk 1 hingga Wk 4)
        for (int i = 1; i <= 4; i++) {
            gbc.gridx = i - 1;
            
            // Formula adaptif menghitung ketinggian pilar bar chart berlandaskan rasio database asli
            int simulatedHeight = 40 + (currentDataValue * (15 / (i + 1))); 
            if (simulatedHeight > 180) simulatedHeight = 180; 
            if (simulatedHeight < 20) simulatedHeight = 35; 

            JPanel bar = new JPanel();
            bar.setBackground(chartColor);
            bar.setPreferredSize(new Dimension(35, simulatedHeight));
            
            JPanel pnlSingleColumn = new JPanel(new BorderLayout(0, 5));
            pnlSingleColumn.setBackground(Color.WHITE);
            pnlSingleColumn.add(bar, BorderLayout.CENTER);
            
            JLabel lblBulan = new JLabel("Wk " + i, SwingConstants.CENTER);
            lblBulan.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblBulan.setForeground(new Color(127, 140, 141));
            pnlSingleColumn.add(lblBulan, BorderLayout.SOUTH);

            pnlBarsContainer.add(pnlSingleColumn, gbc);
        }

        mainChartPanel.add(pnlBarsContainer, BorderLayout.CENTER);
        return mainChartPanel;
    }

    private void switchPanel(JPanel panelForm) {
        contentPanel.removeAll();
        contentPanel.add(panelForm, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
}