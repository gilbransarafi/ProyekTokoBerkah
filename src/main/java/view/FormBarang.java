package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import config.Koneksi; // Sesuaikan dengan package koneksi kamu

public class FormBarang extends JPanel {
    private JTextField txtID, txtNama, txtHarga, txtStok, txtCari;
    private JComboBox<String> cbKategori;
    private JTable tabelBarang;
    private DefaultTableModel model;
    private JButton btnSimpan, btnHapus, btnClear;
    private boolean isEditMode = false; // Flag untuk mendeteksi mode Create atau Update

    public FormBarang() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // =====================================================================
        // PANEL KIRI: FORM INPUT DATA
        // =====================================================================
        JPanel pnlInput = new JPanel();
        pnlInput.setLayout(new BoxLayout(pnlInput, BoxLayout.Y_AXIS));
        pnlInput.setBackground(Color.WHITE);
        pnlInput.setPreferredSize(new Dimension(340, 0));
        pnlInput.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 233, 238), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblTitleForm = new JLabel("Tambah & Edit Barang");
        lblTitleForm.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitleForm.setForeground(new Color(44, 62, 80));
        lblTitleForm.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlInput.add(lblTitleForm);
        pnlInput.add(Box.createRigidArea(new Dimension(0, 15)));

        // Kategori Produk
        pnlInput.add(createLabelField("Kategori Produk:"));
        cbKategori = new JComboBox<>(new String[]{"Makanan", "Minuman", "Kebutuhan Pokok", "Elektronik"});
        cbKategori.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbKategori.setPreferredSize(new Dimension(Integer.MAX_VALUE, 32));
        cbKategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cbKategori.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlInput.add(cbKategori);
        pnlInput.add(Box.createRigidArea(new Dimension(0, 10)));

        // Kode Barang (Otomatis)
        pnlInput.add(createLabelField("Kode Barang:"));
        txtID = new JTextField();
        styleTextField(txtID);
        txtID.setEditable(false); 
        txtID.setBackground(new Color(245, 247, 250));
        txtID.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlInput.add(txtID);
        pnlInput.add(Box.createRigidArea(new Dimension(0, 10)));

        // Nama Barang
        pnlInput.add(createLabelField("Nama Barang:"));
        txtNama = new JTextField();
        styleTextField(txtNama);
        pnlInput.add(txtNama);
        pnlInput.add(Box.createRigidArea(new Dimension(0, 10)));

        // Harga Jual (Bisa diisi menggunakan format titik seperti 50.000)
        pnlInput.add(createLabelField("Harga Jual (Rp):"));
        txtHarga = new JTextField();
        styleTextField(txtHarga);
        pnlInput.add(txtHarga);
        pnlInput.add(Box.createRigidArea(new Dimension(0, 10)));

        // Jumlah Stok
        pnlInput.add(createLabelField("Jumlah Stok:"));
        txtStok = new JTextField();
        styleTextField(txtStok);
        pnlInput.add(txtStok);
        pnlInput.add(Box.createRigidArea(new Dimension(0, 20)));

        // PANEL TOMBOL AKSI CRUD
        JPanel pnlTombol = new JPanel(new GridLayout(1, 3, 8, 0));
        pnlTombol.setBackground(Color.WHITE);
        pnlTombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlTombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        btnSimpan = new JButton("Simpan");
        styleButton(btnSimpan, new Color(46, 204, 113));
        
        btnHapus = new JButton("Hapus");
        styleButton(btnHapus, new Color(192, 41, 43));
        
        btnClear = new JButton("Batal");
        styleButton(btnClear, new Color(149, 165, 166));

        pnlTombol.add(btnSimpan);
        pnlTombol.add(btnHapus);
        pnlTombol.add(btnClear);
        pnlInput.add(pnlTombol);

        add(pnlInput, BorderLayout.WEST);

        // =====================================================================
        // PANEL KANAN: TABEL DATA & INPUT CARI BARANG
        // =====================================================================
        JPanel pnlKanan = new JPanel(new BorderLayout(0, 15));
        pnlKanan.setBackground(new Color(245, 247, 250));

        // Bar Pencarian Real-time Atas
        JPanel pnlCari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlCari.setBackground(new Color(245, 247, 250));
        
        JLabel lblCari = new JLabel("Cari Nama/Kode:");
        lblCari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtCari = new JTextField(18);
        styleTextField(txtCari);
        
        pnlCari.add(lblCari);
        pnlCari.add(txtCari);
        pnlKanan.add(pnlCari, BorderLayout.NORTH);

        // Komponen Tabel Barang
        String[] header = {"No ID", "Nama Barang", "Kategori", "Harga Jual", "Sisa Stok"};
        model = new DefaultTableModel(header, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabelBarang = new JTable(model);
        tabelBarang.setRowHeight(32);
        tabelBarang.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabelBarang.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabelBarang.getTableHeader().setBackground(new Color(245, 247, 250));
        
        JScrollPane scrollPane = new JScrollPane(tabelBarang);
        pnlKanan.add(scrollPane, BorderLayout.CENTER);
        
        add(pnlKanan, BorderLayout.CENTER);

        // =====================================================================
        // LOGIKA EVENT LISTENERS & OPERATIONS
        // =====================================================================
        btnSimpan.addActionListener(e -> simpanKeDatabase());
        btnHapus.addActionListener(e -> hapusDariDatabase());
        btnClear.addActionListener(e -> bersihkanForm());
        cbKategori.addActionListener(e -> {
            if (!isEditMode) {
                generateKodeOtomatis();
            }
        });

        // Event Klik Baris Tabel
        tabelBarang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = tabelBarang.getSelectedRow();
                if (selectedRow != -1) {
                    isEditMode = true;
                    cbKategori.setEnabled(false); // Kunci kategori saat mengedit
                    
                    txtID.setText(model.getValueAt(selectedRow, 0).toString());
                    txtNama.setText(model.getValueAt(selectedRow, 1).toString());
                    cbKategori.setSelectedItem(model.getValueAt(selectedRow, 2).toString());
                    
                    // Saat data tabel diklik, kita munculkan kembali dengan titik rapi (contoh: 50.000)
                    int hargaMentah = Integer.parseInt(model.getValueAt(selectedRow, 3).toString());
                    txtHarga.setText(String.format("%,d", hargaMentah).replace(",", "."));
                    
                    txtStok.setText(model.getValueAt(selectedRow, 4).toString());
                    
                    btnSimpan.setText("Update");
                    btnSimpan.setBackground(new Color(52, 152, 219)); // Biru saat mode edit
                }
            }
        });

        // Pencarian Real-time saat mengetik di kolom cari barang
        txtCari.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadDataKeTabel(txtCari.getText().trim());
            }
        });

        // Inisialisasi awal data
        loadDataKeTabel("");
        generateKodeOtomatis();
    }

    // --- LOGIKA QUERY OPERASI DATABASE ---

    private void generateKodeOtomatis() {
        if (cbKategori.getSelectedItem() == null) return;
        
        String kategoriPilihan = cbKategori.getSelectedItem().toString();
        String prefiks = "MK"; 
        if (kategoriPilihan.equals("Minuman")) prefiks = "MI";
        else if (kategoriPilihan.equals("Kebutuhan Pokok")) prefiks = "KP";
        else if (kategoriPilihan.equals("Elektronik")) prefiks = "EL";

        try {
            Connection conn = Koneksi.configDB();
            String sql = "SELECT MAX(id) FROM tb_barang WHERE id LIKE '" + prefiks + "%'";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            if (rs.next() && rs.getString(1) != null) {
                String idTerakhir = rs.getString(1); 
                int angkaUrutan = Integer.parseInt(idTerakhir.substring(2)); 
                angkaUrutan++; 
                txtID.setText(prefiks + String.format("%03d", angkaUrutan));
            } else {
                txtID.setText(prefiks + "001");
            }
        } catch (Exception e) {
            txtID.setText(prefiks + "001");
        }
    }

    private void loadDataKeTabel(String kataKunci) {
        model.setRowCount(0); 
        try {
            Connection conn = Koneksi.configDB();
            String sql = "SELECT * FROM tb_barang WHERE id LIKE ? OR nama_barang LIKE ? ORDER BY id ASC";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, "%" + kataKunci + "%");
            pst.setString(2, "%" + kataKunci + "%");
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                String idBarang = rs.getString("id"); 
                String namaBarang = rs.getString("nama_barang");
                int idKat = rs.getInt("id_kategori");
                String namaKat = "Lainnya";
                
                if (idKat == 1 || idBarang.startsWith("MK")) {
                    namaKat = "Makanan";
                } else if (idKat == 2 || idBarang.startsWith("MI")) {
                    namaKat = "Minuman";
                } else if (idKat == 3 || idBarang.startsWith("KP")) {
                    namaKat = "Kebutuhan Pokok";
                } else if (idKat == 4 || idBarang.startsWith("EL")) {
                    namaKat = "Elektronik";
                }

                model.addRow(new Object[]{
                    idBarang,                  
                    namaBarang,                
                    namaKat,                   
                    rs.getInt("harga_jual"),   
                    rs.getInt("stok")          
                });
            }
        } catch (SQLException e) {
            System.out.println("Gagal load data ke tabel: " + e.getMessage());
        }
    }

    private void simpanKeDatabase() {
        String idBarang = txtID.getText().trim();       
        String namaBarang = txtNama.getText().trim();   
        String kategoriTeks = cbKategori.getSelectedItem().toString();
        
        // 🛠️ FIX UTAMA: Menghapus karakter "." (titik) agar "50.000" dibaca bersih menjadi "50000"
        String hargaTeks = txtHarga.getText().trim().replace(".", "").replaceAll("[^0-9]", "");
        String stokTeks = txtStok.getText().trim().replace(".", "").replaceAll("[^0-9]", "");

        if (namaBarang.isEmpty() || hargaTeks.isEmpty() || stokTeks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua data wajib diisi dengan benar!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idKategoriAngka = 1; 
        if (kategoriTeks.equals("Minuman")) idKategoriAngka = 2;
        else if (kategoriTeks.equals("Kebutuhan Pokok")) idKategoriAngka = 3;
        else if (kategoriTeks.equals("Elektronik")) idKategoriAngka = 4;

        try {
            Connection conn = Koneksi.configDB();
            PreparedStatement pst;
            
            if (isEditMode) {
                String sqlUpdate = "UPDATE tb_barang SET nama_barang=?, id_kategori=?, harga_jual=?, stok=? WHERE id=?";
                pst = conn.prepareStatement(sqlUpdate);
                pst.setString(1, namaBarang);
                pst.setInt(2, idKategoriAngka);
                pst.setInt(3, Integer.parseInt(hargaTeks));
                pst.setInt(4, Integer.parseInt(stokTeks));
                pst.setString(5, idBarang);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data " + idBarang + " berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } else {
                String sqlInsert = "INSERT INTO tb_barang (id, nama_barang, id_kategori, harga_jual, stok) VALUES (?, ?, ?, ?, ?)";
                pst = conn.prepareStatement(sqlInsert);
                pst.setString(1, idBarang);      
                pst.setString(2, namaBarang);     
                pst.setInt(3, idKategoriAngka);   
                pst.setInt(4, Integer.parseInt(hargaTeks));        
                pst.setInt(5, Integer.parseInt(stokTeks));         
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data " + idBarang + " berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            
            loadDataKeTabel(""); 
            bersihkanForm();
            
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Harga Jual dan Stok harus berupa ANGKA!", "Format Salah", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Menolak: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusDariDatabase() {
        if (!isEditMode) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris barang pada tabel terlebih dahulu untuk menghapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idBarang = txtID.getText().trim();
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin menghapus barang " + idBarang + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                Connection conn = Koneksi.configDB();
                String sqlDelete = "DELETE FROM tb_barang WHERE id=?";
                PreparedStatement pst = conn.prepareStatement(sqlDelete);
                pst.setString(1, idBarang);
                pst.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Data barang " + idBarang + " berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadDataKeTabel("");
                bersihkanForm();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void bersihkanForm() {
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        txtCari.setText("");
        cbKategori.setEnabled(true);
        isEditMode = false;
        
        btnSimpan.setText("Simpan");
        btnSimpan.setBackground(new Color(46, 204, 113)); 
        
        generateKodeOtomatis();
        txtNama.requestFocus();
    }

    // --- HELPER COMPONENT DESIGN STYLING ---

    private JLabel createLabelField(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(127, 140, 141));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(5, 0, 5, 0));
        return lbl;
    }

    private void styleTextField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setPreferredSize(new Dimension(Integer.MAX_VALUE, 32));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
    }
}