package view;

import com.formdev.flatlaf.FlatLightLaf;
import config.Koneksi;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FormLogin extends JFrame {

    private JTextField txtUserLogin, txtUserReg, txtNamaReg, txtTelpReg;
    private JPasswordField txtPassLogin, txtPassReg;
    private JTextArea txtAlamatReg;
    private JScrollPane scrollAlamat;
    private JComboBox<String> cmbLevelReg;
    private JTabbedPane tabbedPane;
    
    private JLabel lblNama, lblUser, lblPass, lblAlamat, lblTelp;

    public FormLogin() {
        setTitle("Toko Berkah Jaya - Sistem Otentikasi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 620); // Sedikit disesuaikan agar menampung input alamat customer
        setLocationRelativeTo(null);
        setResizable(false);

        // Main Panel Utama
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Header Judul Aplikasi
        JLabel lblHeader = new JLabel("TOKO BERKAH JAYA", JLabel.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblHeader.setForeground(new Color(44, 62, 80));
        lblHeader.setBorder(new EmptyBorder(10, 0, 15, 0));
        mainPanel.add(lblHeader, BorderLayout.NORTH);

        // TabbedPane Navigasi Login & Register
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabbedPane.addTab("Masuk Aplikasi", createLoginPanel());
        tabbedPane.addTab("Daftar Akun Baru", createRegisterPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0); 
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        JLabel lblUserL = new JLabel("Username");
        lblUserL.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUserL.setForeground(new Color(74, 85, 104));
        
        txtUserLogin = new JTextField();
        txtUserLogin.setPreferredSize(new Dimension(0, 35));

        JLabel lblPassL = new JLabel("Password");
        lblPassL.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPassL.setForeground(new Color(74, 85, 104));
        
        txtPassLogin = new JPasswordField();
        txtPassLogin.setPreferredSize(new Dimension(0, 35));

        JButton btnLogin = new JButton("Log In");
        btnLogin.setPreferredSize(new Dimension(0, 40));
        btnLogin.setBackground(new Color(52, 152, 219)); 
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnLogin.addActionListener((ActionEvent e) -> aksiLogin());

        gbc.gridy = 0; panel.add(lblUserL, gbc);
        gbc.gridy = 1; panel.add(txtUserLogin, gbc);
        gbc.gridy = 2; panel.add(lblPassL, gbc);
        gbc.gridy = 3; panel.add(txtPassLogin, gbc);
        gbc.gridy = 4; gbc.insets = new Insets(20, 0, 5, 0); panel.add(btnLogin, gbc);

        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 25, 15, 25));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // Inisialisasi Komponen Form Input
        lblNama = new JLabel("Nama Lengkap");
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 11));
        txtNamaReg = new JTextField();
        txtNamaReg.setPreferredSize(new Dimension(0, 32));

        lblUser = new JLabel("Username Baru");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 11));
        txtUserReg = new JTextField();
        txtUserReg.setPreferredSize(new Dimension(0, 32));

        lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 11));
        txtPassReg = new JPasswordField();
        txtPassReg.setPreferredSize(new Dimension(0, 32));

        lblAlamat = new JLabel("Alamat Customer");
        lblAlamat.setFont(new Font("Segoe UI", Font.BOLD, 11));
        txtAlamatReg = new JTextArea();
        txtAlamatReg.setRows(2);
        txtAlamatReg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        scrollAlamat = new JScrollPane(txtAlamatReg);

        lblTelp = new JLabel("Nomor HP / Telepon");
        lblTelp.setFont(new Font("Segoe UI", Font.BOLD, 11));
        txtTelpReg = new JTextField();
        txtTelpReg.setPreferredSize(new Dimension(0, 32));

        JLabel lblLevel = new JLabel("Hak Akses (Level)");
        lblLevel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        
        cmbLevelReg = new JComboBox<>(new String[]{"Admin", "Kasir", "Customer"});
        cmbLevelReg.setPreferredSize(new Dimension(0, 32));

        // --- DINAMIS LAYOUT FILTER: Menyesuaikan Form Input saat tipe Akses diubah ---
        cmbLevelReg.addActionListener((ActionEvent e) -> {
            String opsi = cmbLevelReg.getSelectedItem().toString();
            if (opsi.equals("Customer")) {
                lblNama.setText("Nama Customer");
                lblUser.setVisible(false);  txtUserReg.setVisible(false);
                lblPass.setVisible(false);  txtPassReg.setVisible(false);
                lblAlamat.setVisible(true); scrollAlamat.setVisible(true);
                lblTelp.setVisible(true);   txtTelpReg.setVisible(true);
            } else {
                lblNama.setText("Nama Lengkap");
                lblUser.setVisible(true);   txtUserReg.setVisible(true);
                lblPass.setVisible(true);   txtPassReg.setVisible(true);
                lblAlamat.setVisible(false); scrollAlamat.setVisible(false);
                lblTelp.setVisible(false);   txtTelpReg.setVisible(false);
            }
            panel.revalidate();
            panel.repaint();
        });

        JButton btnRegister = new JButton("Daftar & Buat Akun / Data");
        btnRegister.setPreferredSize(new Dimension(0, 38));
        btnRegister.setBackground(new Color(21, 101, 192)); 
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 13));

        btnRegister.addActionListener((ActionEvent e) -> aksiRegister());

        // Menyusun tata letak form register ke panel
        gbc.gridy = 0; panel.add(lblLevel, gbc);
        gbc.gridy = 1; panel.add(cmbLevelReg, gbc);
        gbc.gridy = 2; panel.add(lblNama, gbc);
        gbc.gridy = 3; panel.add(txtNamaReg, gbc);
        
        // Komponen Admin / Kasir
        gbc.gridy = 4; panel.add(lblUser, gbc);
        gbc.gridy = 5; panel.add(txtUserReg, gbc);
        gbc.gridy = 6; panel.add(lblPass, gbc);
        gbc.gridy = 7; panel.add(txtPassReg, gbc);
        
        // Komponen Customer (Sembunyikan default awal saat pertama kali buka)
        gbc.gridy = 8; panel.add(lblAlamat, gbc);
        gbc.gridy = 9; panel.add(scrollAlamat, gbc);
        gbc.gridy = 10; panel.add(lblTelp, gbc);
        gbc.gridy = 11; panel.add(txtTelpReg, gbc);
        
        gbc.gridy = 12; gbc.insets = new Insets(15, 0, 5, 0); panel.add(btnRegister, gbc);

        // Pengaturan Awal: Sembunyikan isian customer di awal pembukaan
        lblAlamat.setVisible(false); scrollAlamat.setVisible(false);
        lblTelp.setVisible(false);   txtTelpReg.setVisible(false);

        return panel;
    }

    private void aksiLogin() {
        String username = txtUserLogin.getText().trim();
        String password = new String(txtPassLogin.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan Password wajib diisi!", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection conn = Koneksi.configDB();
            String sqlUser = "SELECT * FROM tb_user WHERE username=? AND password=?";
            PreparedStatement pstUser = conn.prepareStatement(sqlUser);
            pstUser.setString(1, username);
            pstUser.setString(2, password);
            ResultSet rsUser = pstUser.executeQuery();

            if (rsUser.next()) {
                String nama = rsUser.getString("nama_lengkap");
                String level = rsUser.getString("level");

                JOptionPane.showMessageDialog(this, "Selamat Datang, " + nama, "Login Sukses", JOptionPane.INFORMATION_MESSAGE);
                new DashboardUtama(nama, level).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Username atau Password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Koneksi Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiRegister() {
        String level = cmbLevelReg.getSelectedItem().toString();
        String nama = txtNamaReg.getText().trim();

        try {
            Connection conn = Koneksi.configDB();

            if (level.equals("Customer")) {
                String alamat = txtAlamatReg.getText().trim();
                String telepon = txtTelpReg.getText().trim();

                if (nama.isEmpty() || alamat.isEmpty() || telepon.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Data Customer (Nama, Alamat, Telepon) wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 1. GENERATE ID_CUSTOMER OTOMATIS (C001, C002, dst.)
                String idCustomer = "C001";
                String sqlCek = "SELECT id_customer FROM tb_customer ORDER BY id_customer DESC LIMIT 1";
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sqlCek);
                if (rs.next()) {
                    String lastId = rs.getString("id_customer");
                    int urutan = Integer.parseInt(lastId.substring(1));
                    urutan++;
                    idCustomer = "C" + String.format("%03d", urutan);
                }

                // 2. INSERT PAS SESUAI 4 KOLOM DI DBEAVER KAMU (id_customer, nama_customer, alamat, telepon)
                String sqlCust = "INSERT INTO tb_customer (id_customer, nama_customer, alamat, telepon) VALUES (?, ?, ?, ?)";
                PreparedStatement pstCust = conn.prepareStatement(sqlCust);
                pstCust.setString(1, idCustomer);
                pstCust.setString(2, nama);
                pstCust.setString(3, alamat);
                pstCust.setString(4, telepon);

                if (pstCust.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Data Customer " + idCustomer + " (" + nama + ") Berhasil Tersimpan ke DBeaver!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    bersihkanFormRegister();
                }

            } else {
                // Proses Simpan untuk Admin & Kasir ke tb_user
                String username = txtUserReg.getText().trim();
                String password = new String(txtPassReg.getPassword()).trim();

                if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Semua data pendaftaran wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String sqlUser = "INSERT INTO tb_user (username, password, nama_lengkap, level) VALUES (?, ?, ?, ?)";
                PreparedStatement pstUser = conn.prepareStatement(sqlUser);
                pstUser.setString(1, username);
                pstUser.setString(2, password);
                pstUser.setString(3, nama);
                pstUser.setString(4, level);

                if (pstUser.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Akun " + level + " Berhasil Dibuat!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    bersihkanFormRegister();
                    tabbedPane.setSelectedIndex(0); // Pindah ke tab login
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DBeaver Menolak: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bersihkanFormRegister() {
        txtNamaReg.setText("");
        txtUserReg.setText("");
        txtPassReg.setText("");
        txtAlamatReg.setText("");
        txtTelpReg.setText("");
        cmbLevelReg.setSelectedIndex(0);
    }

    public static void main(String args[]) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("FlatLaf Gagal Dimuat");
        }

        EventQueue.invokeLater(() -> {
            new FormLogin().setVisible(true);
        });
    }
}