package view; // Sesuaikan dengan nama package asli Anda jika berbeda

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import config.Koneksi; // Sesuaikan dengan package koneksi Anda

public class FormDetailPenjualan extends JPanel {
    private JTable tabelDetail;
    private DefaultTableModel model;
    private JTextField txtCari;
    private JButton btnRefresh, btnCari;

    public FormDetailPenjualan() {
        setLayout(new BorderLayout(20, 20));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // --- PANEL ATAS: JUDUL DAN PENCARIAN ---
        JPanel pnlAtas = new JPanel(new BorderLayout(15, 0));
        pnlAtas.setBackground(Color.WHITE);

        JLabel lblJudul = new JLabel("Laporan Detail Transaksi Penjualan & Barang");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblJudul.setForeground(new Color(44, 62, 80));
        pnlAtas.add(lblJudul, BorderLayout.WEST);

        // Panel Aksi Cari & Refresh
        JPanel pnlAksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlAksi.setBackground(Color.WHITE);

        txtCari = new JTextField();
        txtCari.setPreferredSize(new Dimension(200, 35));
        txtCari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        btnCari = new JButton("Cari ID/Barang");
        styleButton(btnCari, new Color(52, 152, 219));

        btnRefresh = new JButton("Refresh Data");
        styleButton(btnRefresh, new Color(46, 204, 113));

        pnlAksi.add(new JLabel("Pencarian:"));
        pnlAksi.add(txtCari);
        pnlAksi.add(btnCari);
        pnlAksi.add(btnRefresh);
        pnlAtas.add(pnlAksi, BorderLayout.EAST);

        add(pnlAtas, BorderLayout.NORTH);

        // --- PANEL TENGAH: TABEL REKAPITULASI DATA ---
        String[] header = {
            "ID Transaksi", "Tanggal", "Nama Pelanggan", "Kode Barang", "Nama Barang", "Harga Jual", "Total Bayar (Rp)"
        };
        
        model = new DefaultTableModel(header, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabel tidak boleh diedit manual oleh user
            }
        };

        tabelDetail = new JTable(model);
        tabelDetail.setRowHeight(32);
        tabelDetail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabelDetail.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabelDetail.getTableHeader().setBackground(new Color(245, 247, 250));

        JScrollPane scrollPane = new JScrollPane(tabelDetail);
        add(scrollPane, BorderLayout.CENTER);

        // --- EVENT LISTENER ---
        btnRefresh.addActionListener(e -> loadDataGabunganOtomatis(""));
        btnCari.addActionListener(e -> {
            String kataKunci = txtCari.getText().trim();
            loadDataGabunganOtomatis(kataKunci);
        });

        // Load data pertama kali saat menu dibuka
        loadDataGabunganOtomatis("");
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setPreferredSize(new Dimension(130, 35));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
    }

    // =========================================================================
    // LOGIKA UTAMA KUNCI JAWABAN: MENGGABUNGKAN TB_PENJUALAN & TB_BARANG (INNER JOIN)
    // =========================================================================
    private void loadDataGabunganOtomatis(String keyword) {
        model.setRowCount(0); // Reset tabel biar gak double
        try {
            Connection conn = Koneksi.configDB();
            
            // Query SQL Sakti untuk menggabungkan dua tabel berdasarkan kecocokan nama barang / ID
            String sql = "SELECT p.id_penjualan, p.tanggal_transaksi, c.nama_customer, " +
                         "b.id AS kode_barang, p.nama_barang, b.harga_jual, p.total_bayar " +
                         "FROM tb_penjualan p " +
                         "LEFT JOIN tb_barang b ON p.nama_barang = b.nama_barang " +
                         "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer ";

            // Fitur Tambahan: Jika user mengetik sesuatu di kotak pencarian
            if (!keyword.isEmpty()) {
                sql += "WHERE p.id_penjualan LIKE ? OR p.nama_barang LIKE ? ORDER BY p.id_penjualan ASC";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, "%" + keyword + "%");
                pst.setString(2, "%" + keyword + "%");
                ResultSet rs = pst.executeQuery();
                tampilkanKeModelTabel(rs);
            } else {
                sql += "ORDER BY p.id_penjualan ASC";
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql);
                tampilkanKeModelTabel(rs);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menggabungkan tabel: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanKeModelTabel(ResultSet rs) throws SQLException {
        while (rs.next()) {
            String idPenjualan = rs.getString("id_penjualan");
            String tanggal = rs.getString("tanggal_transaksi");
            String namaCust = rs.getString("nama_customer");
            String kodeBarang = rs.getString("kode_barang");
            String namaBarang = rs.getString("nama_barang");
            int hargaJual = rs.getInt("harga_jual");
            int totalBayar = rs.getInt("total_bayar");

            // Jika kode barang di tb_barang kosong / belum terelasi sempurna, berikan teks pengganti bawaan
            if (kodeBarang == null) {
                kodeBarang = "-";
            }

            model.addRow(new Object[]{
                idPenjualan,
                tanggal,
                (namaCust != null ? namaCust : "Umum/Terhapus"),
                kodeBarang,
                namaBarang,
                hargaJual,
                totalBayar
            });
        }
    }
}