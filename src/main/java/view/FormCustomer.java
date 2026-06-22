package view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import config.Koneksi; // Pastikan nama package koneksi Anda sudah benar

public class FormCustomer extends JPanel {
    private JTextField txtId, txtNama, txtTelepon, txtCari;
    private JTextArea txtAlamat;
    private JTable tabelCustomer;
    private DefaultTableModel model;
    private JButton btnTambah, btnSimpan, btnHapus, btnBatal;

    public FormCustomer() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // PANEL FORM INPUT (KIRI)
        JPanel pnlInput = new JPanel();
        pnlInput.setLayout(new BoxLayout(pnlInput, BoxLayout.Y_AXIS));
        pnlInput.setBackground(Color.WHITE);
        pnlInput.setPreferredSize(new Dimension(320, 0));
        pnlInput.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 233, 238), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblTitleForm = new JLabel("Tambah & Edit Customer");
        lblTitleForm.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitleForm.setForeground(new Color(44, 62, 80));
        lblTitleForm.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlInput.add(lblTitleForm);
        pnlInput.add(Box.createRigidArea(new Dimension(0, 15)));

        // ID Customer
        pnlInput.add(createLabelField("ID Customer:"));
        txtId = new JTextField();
        styleTextField(txtId);
        pnlInput.add(txtId);
        pnlInput.add(Box.createRigidArea(new Dimension(0, 10)));

        // Nama Customer
        pnlInput.add(createLabelField("Nama Lengkap:"));
        txtNama = new JTextField();
        styleTextField(txtNama);
        pnlInput.add(txtNama);
        pnlInput.add(Box.createRigidArea(new Dimension(0, 10)));

        // Telepon
        pnlInput.add(createLabelField("No. Telepon:"));
        txtTelepon = new JTextField();
        styleTextField(txtTelepon);
        pnlInput.add(txtTelepon);
        pnlInput.add(Box.createRigidArea(new Dimension(0, 10)));

        // Alamat
        pnlInput.add(createLabelField("Alamat Rumah:"));
        txtAlamat = new JTextArea(4, 20);
        txtAlamat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        JScrollPane scrollAlamat = new JScrollPane(txtAlamat);
        scrollAlamat.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlInput.add(scrollAlamat);
        pnlInput.add(Box.createRigidArea(new Dimension(0, 20)));

        // Tombol Aksi
        JPanel pnlTombol = new JPanel(new GridLayout(2, 2, 10, 10));
        pnlTombol.setBackground(Color.WHITE);
        pnlTombol.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnTambah = new JButton("Tambah Baru");
        styleButton(btnTambah, new Color(52, 152, 219));
        btnSimpan = new JButton("Simpan (Edit)");
        styleButton(btnSimpan, new Color(46, 204, 113));
        btnHapus = new JButton("Hapus");
        styleButton(btnHapus, new Color(192, 41, 43));
        btnBatal = new JButton("Batal");
        styleButton(btnBatal, new Color(149, 165, 166));

        pnlTombol.add(btnTambah);
        pnlTombol.add(btnSimpan);
        pnlTombol.add(btnHapus);
        pnlTombol.add(btnBatal);
        pnlInput.add(pnlTombol);

        add(pnlInput, BorderLayout.WEST);

        // PANEL TABEL DATA (KANAN)
        JPanel pnlKanan = new JPanel(new BorderLayout(0, 15));
        pnlKanan.setBackground(new Color(245, 247, 250));

        JPanel pnlCari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlCari.setBackground(new Color(245, 247, 250));
        
        JLabel lblCari = new JLabel("Cari Nama/ID:");
        lblCari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtCari = new JTextField(18);
        styleTextField(txtCari);
        
        pnlCari.add(lblCari);
        pnlCari.add(txtCari);
        pnlKanan.add(pnlCari, BorderLayout.NORTH);

        String[] header = {"ID Customer", "Nama Customer", "No. Telepon", "Alamat"};
        model = new DefaultTableModel(header, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tabelCustomer = new JTable(model);
        tabelCustomer.setRowHeight(30);
        tabelCustomer.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabelCustomer.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JScrollPane scrollTabel = new JScrollPane(tabelCustomer);
        pnlKanan.add(scrollTabel, BorderLayout.CENTER);
        
        add(pnlKanan, BorderLayout.CENTER);

        // DATABASE OPERATIONS & LISTENERS
        loadData("");
        buatIdOtomatis();

        btnTambah.addActionListener(e -> {
            if(txtId.getText().isEmpty() || txtNama.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "ID dan Nama wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                Connection conn = Koneksi.configDB();
                String sql = "INSERT INTO tb_customer VALUES (?, ?, ?, ?)";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, txtId.getText());
                pst.setString(2, txtNama.getText());
                pst.setString(3, txtTelepon.getText());
                pst.setString(4, txtAlamat.getText());
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data Customer berhasil ditambahkan!");
                bersihkanForm();
                loadData("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal Tambah: " + ex.getMessage());
            }
        });

        btnSimpan.addActionListener(e -> {
            try {
                Connection conn = Koneksi.configDB();
                String sql = "UPDATE tb_customer SET nama_customer=?, telepon=?, alamat=? WHERE id_customer=?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, txtNama.getText());
                pst.setString(2, txtTelepon.getText());
                pst.setString(3, txtAlamat.getText());
                pst.setString(4, txtId.getText());
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data Customer berhasil diperbarui!");
                bersihkanForm();
                loadData("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal Update: " + ex.getMessage());
            }
        });

        btnHapus.addActionListener(e -> {
            int tanya = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus customer ini?", "Hapus Data", JOptionPane.YES_NO_OPTION);
            if (tanya == JOptionPane.YES_OPTION) {
                try {
                    Connection conn = Koneksi.configDB();
                    String sql = "DELETE FROM tb_customer WHERE id_customer=?";
                    PreparedStatement pst = conn.prepareStatement(sql);
                    pst.setString(1, txtId.getText());
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Data terhapus!");
                    bersihkanForm();
                    loadData("");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Gagal Hapus: " + ex.getMessage());
                }
            }
        });

        tabelCustomer.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int baris = tabelCustomer.getSelectedRow();
                txtId.setText(model.getValueAt(baris, 0).toString());
                txtNama.setText(model.getValueAt(baris, 1).toString());
                txtTelepon.setText(model.getValueAt(baris, 2).toString());
                txtAlamat.setText(model.getValueAt(baris, 3).toString());
                txtId.setEditable(false);
            }
        });

        btnBatal.addActionListener(e -> bersihkanForm());
        txtCari.addCaretListener(e -> loadData(txtCari.getText().trim()));
    }

    private void loadData(String kataKunci) {
        model.setRowCount(0);
        try {
            Connection conn = Koneksi.configDB();
            String sql = "SELECT * FROM tb_customer WHERE id_customer LIKE ? OR nama_customer LIKE ? ORDER BY id_customer ASC";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, "%" + kataKunci + "%");
            pst.setString(2, "%" + kataKunci + "%");
            ResultSet rs = pst.executeQuery();
            while(rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_customer"),
                    rs.getString("nama_customer"),
                    rs.getString("telepon"),
                    rs.getString("alamat")
                });
            }
        } catch (Exception e) {
            System.out.println("Gagal load data: " + e.getMessage());
        }
    }

    private void buatIdOtomatis() {
        try {
            Connection conn = Koneksi.configDB();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id_customer FROM tb_customer ORDER BY id_customer DESC LIMIT 1");
            if (rs.next()) {
                String idTerakhir = rs.getString("id_customer");
                int angka = Integer.parseInt(idTerakhir.replaceAll("[^0-9]", "")) + 1;
                txtId.setText("CST-" + String.format("%03d", angka));
            } else {
                txtId.setText("CST-001");
            }
        } catch (Exception e) {
            txtId.setText("CST-001");
        }
    }

    private void bersihkanForm() {
        txtNama.setText("");
        txtTelepon.setText("");
        txtAlamat.setText("");
        txtCari.setText("");
        txtId.setEditable(true);
        buatIdOtomatis();
    }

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
