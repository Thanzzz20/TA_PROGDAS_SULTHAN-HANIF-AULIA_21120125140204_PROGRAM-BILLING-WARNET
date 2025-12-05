import javax.swing.*;
import java.awt.*;
import java.util.*;

// ===================== MODEL =====================
class Pelanggan {
    String nama;
    String spek;
    int jam;
    int harga;
    int total;

    Pelanggan(String nama, int jam, String spek, int harga) {
        this.nama = nama;
        this.jam = jam;
        this.spek = spek;
        this.harga = harga;
        this.total = jam * harga;
    }

    public String toString() {
        return nama + " | " + spek + " | " + jam + " jam | Rp " + total;
    }
}

// ===================== SYSTEM QUEUE =====================
class BillingSystem {
    Queue<Pelanggan> antrian = new LinkedList<>();
    Stack<Pelanggan> undo = new Stack<>();

    boolean tambah(String nama, int jam, String spek, int harga) {
        if (nama.isEmpty() || jam <= 0) return false;

        Pelanggan p = new Pelanggan(nama, jam, spek, harga);
        antrian.add(p);
        undo.push(p);
        return true;
    }

    Pelanggan layani() {
        return antrian.poll(); // selalu ambil paling depan
    }

    Pelanggan batal() {
        if (undo.isEmpty()) return null;
        Pelanggan p = undo.pop();
        antrian.remove(p);
        return p;
    }

    java.util.List<String> getList() {
        java.util.List<String> out = new ArrayList<>();
        int nomor = 1;
        for (Pelanggan p : antrian) {
            out.add(nomor++ + ". " + p.toString());
        }
        return out;
    }
}

// ===================== GUI =====================
public class tesaja {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrameBilling().setVisible(true));
    }
}

class FrameBilling extends JFrame {
    BillingSystem sys = new BillingSystem();

    JTextField tfNama = new JTextField(10);
    JTextField tfJam = new JTextField(5);

    // pilihan spek
    String[] spekList = {
            "Low-End | Rp 5000/jam",
            "Mid-End | Rp 7000/jam",
            "High-End | Rp 10000/jam"
    };

    JComboBox<String> cbSpek = new JComboBox<>(spekList);
    DefaultListModel<String> model = new DefaultListModel<>();

    FrameBilling() {
        setTitle("Billing Warnet");
        setSize(550, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Panel atas
        JPanel top = new JPanel();
        top.add(new JLabel("Nama:"));
        top.add(tfNama);

        top.add(new JLabel("Jam:"));
        top.add(tfJam);

        top.add(new JLabel("Spek:"));
        top.add(cbSpek);

        JButton btnAdd = new JButton("Tambah");
        top.add(btnAdd);

        // Tombol bawah
        JButton btnServe = new JButton("Layani");
        JButton btnUndo = new JButton("Undo");

        JList<String> list = new JList<>(model);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(list));

        JPanel bottom = new JPanel();
        bottom.add(btnServe);
        bottom.add(btnUndo);
        add(bottom, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> tambah());
        btnServe.addActionListener(e -> layani());
        btnUndo.addActionListener(e -> undo());

        refresh();
    }

    // mengambil harga dari spek
    int hargaSpek() {
        int idx = cbSpek.getSelectedIndex();
        return switch (idx) {
            case 0 -> 5000;
            case 1 -> 7000;
            default -> 10000;
        };
    }

    // nama spek yang rapi
    String namaSpek() {
        return cbSpek.getSelectedItem().toString().split("\\|")[0].trim();
    }

    void tambah() {
        try {
            String n = tfNama.getText().trim();
            int j = Integer.parseInt(tfJam.getText().trim());

            String spek = namaSpek();
            int harga = hargaSpek();

            if (sys.tambah(n, j, spek, harga)) {
                tfNama.setText("");
                tfJam.setText("");
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, "Input salah!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Jam harus angka!");
        }
    }

    void layani() {
        Pelanggan p = sys.layani();

        if (p == null) {
            JOptionPane.showMessageDialog(this, "Antrian kosong");
        } else {
            JOptionPane.showMessageDialog(this,
                    "=== STRUK PEMBAYARAN ===\n" +
                            "Nama  : " + p.nama + "\n" +
                            "Spek  : " + p.spek + "\n" +
                            "Jam   : " + p.jam + "\n" +
                            "Harga : Rp " + p.harga + "\n" +
                            "Total : Rp " + p.total);
        }
        refresh();
    }

    void undo() {
        Pelanggan p = sys.batal();
        JOptionPane.showMessageDialog(this, p == null ? "Tidak ada undo" : "Dibatalkan: " + p.nama);
        refresh();
    }

    void refresh() {
        model.clear();
        for (String s : sys.getList()) model.addElement(s);
    }
}