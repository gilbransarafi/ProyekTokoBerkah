package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import config.Koneksi;

public class FormTransaksi extends JPanel {
    private JTextField txtIDPenjualan, txtNamaBarang, txtTotalBayar, txtBayar, txtKembalian;
    private JSpinner spinTanggal; 
    private JComboBox<String> cbCustomer;
    private JTable tabelTransaksi;
    private DefaultTableModel model;
    private JButton btnSimpan, btnUpdate, btnHapus, btnClear, btnHitungKembalian;
    private boolean isEditMode = false; // Flag untuk mendeteksi mode tambah baru atau edit data
    
    // ID User Kasir bawaan default (Menyesuaikan tb_user id)
    private int idUserAktif = 1; 

    public FormTransaksi() {
        // Bersihkan komponen agar tidak ganda atau menumpuk di layar
        removeAll();
        
        setLayout(new BorderLayout(20, 20));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // --- PANEL INPUT FORM TRANSAKSI ---
        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 5, 6, 5); 
        gbc.weightx = 1.0;

        // Baris 1: ID Penjualan
        gbc.gridx = 0; gbc.gridy = 0;
        pnlInput.add(createLabel("ID Penjualan (Otomatis):"), gbc);
        txtIDPenjualan = createTextField();
        txtIDPenjualan.setEditable(false);
        txtIDPenjualan.setBackground(new Color(245, 247, 250));
        gbc.gridx = 1; gbc.gridy = 0;
        pnlInput.add(txtIDPenjualan, gbc);

        // Baris 2: Tanggal Transaksi Kalender Manual
        gbc.gridx = 0; gbc.gridy = 1;
        pnlInput.add(createLabel("Tanggal Transaksi (Pilih Kalender):"), gbc);
        
        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        spinTanggal = new JSpinner(dateModel);
        spinTanggal.setPreferredSize(new Dimension(0, 35));
        
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spinTanggal, "yyyy-MM-dd");
        spinTanggal.setEditor(dateEditor);
        
        gbc.gridx = 1; gbc.gridy = 1;
        pnlInput.add(spinTanggal, gbc);

        // Baris 3: Pilih Customer
        gbc.gridx = 0; gbc.gridy = 2;
        pnlInput.add(createLabel("Pilih Pelanggan / Customer:"), gbc);
        cbCustomer = new JComboBox<>();
        cbCustomer.setPreferredSize(new Dimension(0, 35));
        gbc.gridx = 1; gbc.gridy = 2;
        pnlInput.add(cbCustomer, gbc);

        // Baris 4: Nama Barang Manual
        gbc.gridx = 0; gbc.gridy = 3;
        pnlInput.add(createLabel("Nama Barang (Isi Manual):"), gbc);
        txtNamaBarang = createTextField();
        gbc.gridx = 1; gbc.gridy = 3;
        pnlInput.add(txtNamaBarang, gbc);

        // Baris 5: Total Belanja
        gbc.gridx = 0; gbc.gridy = 4;
        pnlInput.add(createLabel("Total Belanja (Rp):"), gbc);
        txtTotalBayar = createTextField();
        txtTotalBayar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 1; gbc.gridy = 4;
        pnlInput.add(txtTotalBayar, gbc);

        // Baris 6: Uang Bayar
        gbc.gridx = 0; gbc.gridy = 5;
        pnlInput.add(createLabel("Uang Bayar (Rp):"), gbc);
        txtBayar = createTextField();
        txtBayar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 1; gbc.gridy = 5;
        pnlInput.add(txtBayar, gbc);

        // Baris 7: Kembalian Uang & Tombol Hitung
        gbc.gridx = 0; gbc.gridy = 6;
        pnlInput.add(createLabel("Uang Kembalian (Rp):"), gbc);
        
        JPanel pnlKembalian = new JPanel(new BorderLayout(10, 0));
        pnlKembalian.setBackground(Color.WHITE);
        txtKembalian = new JTextField();
        txtKembalian.setEditable(false);
        txtKembalian.setBackground(new Color(245, 247, 250));
        txtKembalian.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtKembalian.setForeground(new Color(231, 76, 60));
        
        btnHitungKembalian = new JButton("Hitung");
        btnHitungKembalian.setBackground(new Color(52, 152, 219));
        btnHitungKembalian.setForeground(Color.WHITE);
        
        pnlKembalian.add(txtKembalian, BorderLayout.CENTER);
        pnlKembalian.add(btnHitungKembalian, BorderLayout.EAST);
        
        gbc.gridx = 1; gbc.gridy = 6;
        pnlInput.add(pnlKembalian, gbc);

        // Baris 8: PANEL TOMBOL UTAMA CRUD
        JPanel pnlTombolCRUD = new JPanel(new GridLayout(1, 4, 10, 0));
        pnlTombolCRUD.setBackground(Color.WHITE);
        pnlTombolCRUD.setPreferredSize(new Dimension(0, 40));

        btnSimpan = new JButton("Simpan Baru");
        styleButton(btnSimpan, new Color(46, 204, 113)); // Hijau
        
        btnUpdate = new JButton("Update (Edit)");
        styleButton(btnUpdate, new Color(52, 152, 219)); // Biru
        btnUpdate.setEnabled(false); // Dimatikan awal, aktif hanya saat klik tabel
        
        btnHapus = new JButton("Hapus");
        styleButton(btnHapus, new Color(192, 41, 43)); // Merah
        btnHapus.setEnabled(false); // Dimatikan awal, aktif hanya saat klik tabel
        
        btnClear = new JButton("Batal / Clear");
        styleButton(btnClear, new Color(149, 165, 166)); // Abu-abu

        pnlTombolCRUD.add(btnSimpan);
        pnlTombolCRUD.add(btnUpdate);
        pnlTombolCRUD.add(btnHapus);
        pnlTombolCRUD.add(btnClear);

        gbc.gridx = 1; gbc.gridy = 7;
        gbc.insets = new Insets(15, 5, 5, 5);
        pnlInput.add(pnlTombolCRUD, gbc);

        add(pnlInput, BorderLayout.NORTH);

        // --- PANEL TABEL RIWAYAT TRANSAKSI ---
        String[] header = {"ID Transaksi", "ID Customer", "Nama Barang", "ID Kasir", "Tanggal Transaksi", "Total Bayar (Rp)"};
        model = new DefaultTableModel(header, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        tabelTransaksi = new JTable(model);
        tabelTransaksi.setRowHeight(32);
        
        JScrollPane scrollPane = new JScrollPane(tabelTransaksi);
        add(scrollPane, BorderLayout.CENTER);

        // --- ACTION EVENT LISTENERS ---
        btnHitungKembalian.addActionListener(e -> hitungKembalianOtomatis());
        btnSimpan.addActionListener(e -> simpanTransaksiKeDBeaver());
        btnUpdate.addActionListener(e -> updateTransaksiKeDBeaver());
        btnHapus.addActionListener(e -> hapusTransaksiDariDBeaver());
        btnClear.addActionListener(e -> bersihkanForm());

        // Event Klik Baris JTable
        tabelTransaksi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = tabelTransaksi.getSelectedRow();
                if (selectedRow != -1) {
                    isEditMode = true;
                    btnSimpan.setEnabled(false); // Matikan tombol simpan baru
                    btnUpdate.setEnabled(true);  // Aktifkan tombol update
                    btnHapus.setEnabled(true);   // Aktifkan tombol hapus
                    
                    // Ambil data tabel dilempar ke form inputan
                    String idPenjualan = model.getValueAt(selectedRow, 0).toString();
                    String idCust = model.getValueAt(selectedRow, 1).toString();
                    String namaBarang = model.getValueAt(selectedRow, 2).toString();
                    String tglString = model.getValueAt(selectedRow, 4).toString();
                    String totalBayar = model.getValueAt(selectedRow, 5).toString();
                    
                    txtIDPenjualan.setText(idPenjualan);
                    txtNamaBarang.setText(namaBarang);
                    txtTotalBayar.setText(totalBayar);
                    
                    // Set combobox customer terpilih
                    for (int i = 0; i < cbCustomer.getItemCount(); i++) {
                        if (cbCustomer.getItemAt(i).startsWith(idCust)) {
                            cbCustomer.setSelectedIndex(i);
                            break;
                        }
                    }
                    
                    // Set kalender spinner tanggal sesuai database
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                        Date dateVal = sdf.parse(tglString);
                        spinTanggal.setValue(dateVal);
                    } catch (Exception ex) {
                        System.out.println("Gagal parse tanggal tabel: " + ex.getMessage());
                    }
                }
            }
        });

        loadComboCustomer();
        generateIDPenjualanOtomatis();
        loadDataPenjualanKeTabel();
        
        revalidate();
        repaint();
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(74, 85, 104));
        return lbl;
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setPreferredSize(new Dimension(0, 35)); 
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return tf;
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
    }

    private void loadComboCustomer() {
        cbCustomer.removeAllItems();
        try {
            Connection conn = Koneksi.configDB();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id_customer, nama_customer FROM tb_customer ORDER BY id_customer ASC");
            while (rs.next()) {
                cbCustomer.addItem(rs.getString("id_customer") + " - " + rs.getString("nama_customer"));
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat list customer: " + e.getMessage());
        }
    }

    private void generateIDPenjualanOtomatis() {
        try {
            Connection conn = Koneksi.configDB();
            String sql = "SELECT id_penjualan FROM tb_penjualan ORDER BY id_penjualan DESC LIMIT 1";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);

            if (rs.next()) {
                String idTerakhir = rs.getString("id_penjualan");
                int angkaUrutan = Integer.parseInt(idTerakhir.substring(2)); 
                angkaUrutan++; 
                String nomorFormat = String.format("%03d", angkaUrutan);
                txtIDPenjualan.setText("PJ" + nomorFormat);
            } else {
                txtIDPenjualan.setText("PJ001");
            }
        } catch (Exception e) {
            txtIDPenjualan.setText("PJ001");
        }
    }

    private void hitungKembalianOtomatis() {
        try {
            int total = Integer.parseInt(txtTotalBayar.getText().trim().replaceAll("[^0-9]", ""));
            int bayar = Integer.parseInt(txtBayar.getText().trim().replaceAll("[^0-9]", ""));
            if (bayar < total) {
                JOptionPane.showMessageDialog(this, "Uang pembayaran kurang!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                txtKembalian.setText("Uang Kurang");
            } else {
                txtKembalian.setText(String.valueOf(bayar - total));
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan nominal angka dengan benar!", "Format Salah", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDataPenjualanKeTabel() {
        model.setRowCount(0);
        try {
            Connection conn = Koneksi.configDB();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM tb_penjualan ORDER BY id_penjualan ASC");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_penjualan"),
                    rs.getString("id_customer"),
                    rs.getString("nama_barang"),
                    rs.getInt("id_user"),
                    rs.getString("tanggal_transaksi"), 
                    rs.getInt("total_bayar")
                });
            }
        } catch (SQLException e) {
            System.out.println("Gagal load tabel riwayat: " + e.getMessage());
        }
    }

    // =========================================================================
    // OPERASI CRUD DATABASE (CREATE)
    // =========================================================================
    private void simpanTransaksiKeDBeaver() {
        String idPenjualan = txtIDPenjualan.getText().trim();
        String namaBarang = txtNamaBarang.getText().trim();
        String totalBayarTeks = txtTotalBayar.getText().trim().replaceAll("[^0-9]", "");
        
        Date tanggalTerpilih = (Date) spinTanggal.getValue();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String tanggalFormat = sdf.format(tanggalTerpilih);
        
        if (cbCustomer.getSelectedItem() == null || namaBarang.isEmpty() || totalBayarTeks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lengkapi data transaksi, isi nama barang, dan total belanjaan!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idCustomer = cbCustomer.getSelectedItem().toString().split(" - ")[0];

        try {
            int totalBayarAngka = Integer.parseInt(totalBayarTeks);
            Connection conn = Koneksi.configDB();
            
            String sql = "INSERT INTO tb_penjualan (id_penjualan, id_customer, id_user, total_bayar, nama_barang, tanggal_transaksi) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            
            pst.setString(1, idPenjualan);         
            pst.setString(2, idCustomer);          
            pst.setInt(3, idUserAktif);            
            pst.setInt(4, totalBayarAngka);        
            pst.setString(5, namaBarang); 
            pst.setString(6, tanggalFormat); 

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Transaksi Penjualan " + idPenjualan + " Berhasil Masuk Database!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            
            loadDataPenjualanKeTabel();
            bersihkanForm();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DBeaver Menolak Simpan: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // OPERASI CRUD DATABASE (UPDATE)
    // =========================================================================
    private void updateTransaksiKeDBeaver() {
        String idPenjualan = txtIDPenjualan.getText().trim();
        String namaBarang = txtNamaBarang.getText().trim();
        String totalBayarTeks = txtTotalBayar.getText().trim().replaceAll("[^0-9]", "");
        
        Date tanggalTerpilih = (Date) spinTanggal.getValue();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String tanggalFormat = sdf.format(tanggalTerpilih);
        
        if (namaBarang.isEmpty() || totalBayarTeks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data riwayat tabel terlebih dahulu untuk di-update!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String idCustomer = cbCustomer.getSelectedItem().toString().split(" - ")[0];

        try {
            int totalBayarAngka = Integer.parseInt(totalBayarTeks);
            Connection conn = Koneksi.configDB();
            
            String sql = "UPDATE tb_penjualan SET id_customer=?, total_bayar=?, nama_barang=?, tanggal_transaksi=? WHERE id_penjualan=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            
            pst.setString(1, idCustomer);
            pst.setInt(2, totalBayarAngka);
            pst.setString(3, namaBarang);
            pst.setString(4, tanggalFormat);
            pst.setString(5, idPenjualan);
            
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Transaksi " + idPenjualan + " Berhasil Di-Update!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            
            loadDataPenjualanKeTabel();
            bersihkanForm();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DBeaver Menolak Update: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // OPERASI CRUD DATABASE (DELETE)
    // =========================================================================
    private void hapusTransaksiDariDBeaver() {
        String idPenjualan = txtIDPenjualan.getText().trim();
        if (!isEditMode) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris riwayat transaksi pada tabel untuk menghapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this, "Apakah yakin menghapus transaksi " + idPenjualan + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                Connection conn = Koneksi.configDB();
                String sql = "DELETE FROM tb_penjualan WHERE id_penjualan=?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, idPenjualan);
                pst.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Transaksi " + idPenjualan + " Berhasil Dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadDataPenjualanKeTabel();
                bersihkanForm();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal Hapus dari DBeaver: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // =========================================================================
    // RESET FORM KE KONDISI AWAL
    // =========================================================================
    private void bersihkanForm() {
        txtNamaBarang.setText("");
        txtTotalBayar.setText("");
        txtBayar.setText("");
        txtKembalian.setText("");
        spinTanggal.setValue(new Date());
        if (cbCustomer.getItemCount() > 0) cbCustomer.setSelectedIndex(0);
        
        isEditMode = false;
        btnSimpan.setEnabled(true);
        btnUpdate.setEnabled(false);
        btnHapus.setEnabled(false);
        
        generateIDPenjualanOtomatis();
        txtNamaBarang.requestFocus();
    }
}