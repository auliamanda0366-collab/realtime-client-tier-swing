package view;

import api.AnggotaApiClient;
import api.ApiConfig;
import api.ApiResponse;
import api.RealtimeClient;
import model.Anggota;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class DataAnggotaPanel extends JPanel {

    private static final String[] PRODI_OPTIONS = {
        "Teknik Informatika",
        "Rekayasa Perangkat Lunak",
        "Teknik Mesin",
        "Teknik Pendingin dan Tata Udara",
        "Teknik Elektronika",
        "Perancangan Manufaktur",
        "Teknik Komputer",
        "Sistem Informasi"
    };

    private static final String[] STATUS_OPTIONS = {
        "Aktif",
        "Nonaktif"
    };

    private final AnggotaApiClient apiClient = new AnggotaApiClient();
    private final List<Anggota> records = new ArrayList<>();

    private final DefaultTableModel model;
    private final JTable table;

    private final JTextField search;
    private final JComboBox<String> prodiFilter;
    private final JLabel countLabel;

    private final JButton refreshBtn;
    private final JButton addBtn;
    private final JButton detailBtn;
    private final JButton editBtn;
    private final JButton deleteBtn;

    private final Timer searchTimer;
    private int requestSeq = 0;

    public DataAnggotaPanel() {

        setLayout(new BorderLayout(0, 18));
        setBackground(PinjambuStyle.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 26, 24, 26));

        // Top section: breadcrumb + header (single primary action button)
        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        JPanel crumb = PinjambuStyle.breadcrumb("Perpustakaan / PINJAMBU");
        crumb.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Data Anggota");
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setForeground(PinjambuStyle.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Kelola data anggota perpustakaan");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(PinjambuStyle.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        titles.add(title);
        titles.add(Box.createVerticalStrut(3));
        titles.add(sub);

        addBtn = PinjambuStyle.button("+ Tambah Anggota");
        addBtn.addActionListener(e -> addMember());

        JPanel headAction = new JPanel(new GridBagLayout());
        headAction.setOpaque(false);
        headAction.add(addBtn);

        head.add(titles, BorderLayout.CENTER);
        head.add(headAction, BorderLayout.EAST);

        topSection.add(crumb);
        topSection.add(Box.createVerticalStrut(12));
        topSection.add(head);

        add(topSection, BorderLayout.NORTH);

        // Center area: filter bar + table card
        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filters.setOpaque(false);

        search = PinjambuStyle.field("Cari NIM, nama, atau email");

        String[] filterItems = new String[PRODI_OPTIONS.length + 1];
        filterItems[0] = "Semua prodi";
        System.arraycopy(PRODI_OPTIONS, 0, filterItems, 1, PRODI_OPTIONS.length);

        prodiFilter = new JComboBox<>(filterItems);
        PinjambuStyle.styleCombo(prodiFilter, 210);

        refreshBtn = PinjambuStyle.secondaryButton("Refresh");
        refreshBtn.setPreferredSize(new Dimension(94, 38));
        refreshBtn.addActionListener(e -> loadData());

        filters.add(PinjambuStyle.group("Pencarian", search));
        filters.add(PinjambuStyle.group("Program Studi", prodiFilter));
        filters.add(PinjambuStyle.group(" ", refreshBtn));

        center.add(filters, BorderLayout.NORTH);

        // Table model
        model = new DefaultTableModel(
            new Object[]{
                "Nama Anggota",
                "NIM",
                "Program Studi",
                "Email",
                "Status",
                "Tahun"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        PinjambuStyle.table(table);
        table.setRowSorter(new TableRowSorter<>(model));

        // Card container
        JPanel card = PinjambuStyle.card();

        JPanel cardHead = new JPanel(new BorderLayout(12, 0));
        cardHead.setOpaque(false);

        JPanel cardTitles = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cardTitles.setOpaque(false);

        JLabel label = new JLabel("Daftar Anggota");
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(PinjambuStyle.TEXT);

        countLabel = new JLabel("Memuat data...");
        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        countLabel.setForeground(PinjambuStyle.MUTED);

        cardTitles.add(label);
        cardTitles.add(countLabel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        detailBtn = PinjambuStyle.secondaryButton("Detail");
        editBtn = PinjambuStyle.secondaryButton("Edit");
        deleteBtn = PinjambuStyle.dangerButton("Hapus");

        detailBtn.addActionListener(e -> showDetail());
        editBtn.addActionListener(e -> editMember());
        deleteBtn.addActionListener(e -> deleteMember());

        actions.add(detailBtn);
        actions.add(editBtn);
        actions.add(deleteBtn);

        cardHead.add(cardTitles, BorderLayout.WEST);
        cardHead.add(actions, BorderLayout.EAST);

        card.add(cardHead, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        sp.setOpaque(false);
        sp.getViewport().setBackground(Color.WHITE);

        card.add(sp, BorderLayout.CENTER);

        center.add(card, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        // Debounced server-side search
        searchTimer = new Timer(300, e -> loadData());
        searchTimer.setRepeats(false);

        search.getDocument().addDocumentListener(new SimpleDocumentListener(() -> searchTimer.restart()));
        prodiFilter.addActionListener(e -> loadData());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateActionState();
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && getSelectedAnggota() != null) {
                    editMember();
                }
            }
        });

        updateActionState();
        RealtimeClient.getInstance().on("anggota_updated", this::loadData);
        loadData();
    }

    private void loadData() {
        final int seq = ++requestSeq;
        final String q = search.getText().trim();
        final String selectedProdi = prodiFilter.getSelectedItem() != null
            ? prodiFilter.getSelectedItem().toString()
            : "Semua prodi";

        countLabel.setForeground(PinjambuStyle.MUTED);
        countLabel.setText("Memuat data...");

        new SwingWorker<ApiResponse.PagedResult<Anggota>, Void>() {
            @Override
            protected ApiResponse.PagedResult<Anggota> doInBackground() throws Exception {
                return apiClient.findAll(q, selectedProdi, ApiConfig.DEFAULT_LIMIT);
            }

            @Override
            protected void done() {
                if (seq != requestSeq) {
                    return;
                }
                try {
                    ApiResponse.PagedResult<Anggota> result = get();
                    records.clear();
                    records.addAll(result.getRows());

                    model.setRowCount(0);
                    for (Anggota a : records) {
                        model.addRow(a.toRow());
                    }

                    int shown = records.size();
                    int total = result.getTotal();
                    countLabel.setForeground(PinjambuStyle.MUTED);
                    countLabel.setText(
                        shown == total
                            ? "(" + total + " anggota)"
                            : "(menampilkan " + shown + " dari " + total + " anggota)"
                    );
                } catch (Exception ex) {
                    countLabel.setForeground(PinjambuStyle.DANGER);
                    countLabel.setText("Gagal memuat data dari server");
                    System.err.println("Gagal load anggota: " + ex.getMessage());
                } finally {
                    updateActionState();
                }
            }
        }.execute();
    }

    private Anggota getSelectedAnggota() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= records.size()) {
            return null;
        }
        return records.get(modelRow);
    }

    private void updateActionState() {
        boolean selected = getSelectedAnggota() != null;
        detailBtn.setEnabled(selected);
        editBtn.setEnabled(selected);
        deleteBtn.setEnabled(selected);
    }

    private Anggota showMemberDialog(String dialogTitle, Anggota existing) {
        JTextField namaField = new JTextField(existing != null ? safe(existing.getNama()) : "", 22);
        JTextField nimField = new JTextField(existing != null ? safe(existing.getNim()) : "", 22);
        JTextField emailField = new JTextField(existing != null ? safe(existing.getEmail()) : "", 22);
        JTextField telpField = new JTextField(existing != null ? safe(existing.getNoTelepon()) : "", 22);

        DefaultComboBoxModel<String> prodiModel = new DefaultComboBoxModel<>(PRODI_OPTIONS);
        if (existing != null && existing.getProgramStudi() != null
            && prodiModel.getIndexOf(existing.getProgramStudi()) == -1) {
            prodiModel.addElement(existing.getProgramStudi());
        }
        JComboBox<String> prodiBox = new JComboBox<>(prodiModel);
        JComboBox<String> statusBox = new JComboBox<>(STATUS_OPTIONS);

        if (existing != null) {
            prodiBox.setSelectedItem(existing.getProgramStudi());
            statusBox.setSelectedItem(existing.getStatus());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Nama anggota *"));
        form.add(namaField);
        form.add(new JLabel("NIM *"));
        form.add(nimField);
        form.add(new JLabel("Email *"));
        form.add(emailField);
        form.add(new JLabel("Program studi *"));
        form.add(prodiBox);
        form.add(new JLabel("No. Telepon"));
        form.add(telpField);
        form.add(new JLabel("Status *"));
        form.add(statusBox);

        while (true) {
            int result = JOptionPane.showConfirmDialog(
                this,
                form,
                dialogTitle,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            String nama = namaField.getText().trim();
            String nim = nimField.getText().trim();
            String email = emailField.getText().trim();

            if (nama.isEmpty() || nim.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Nama, NIM, dan email wajib diisi.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                JOptionPane.showMessageDialog(
                    this,
                    "Format email tidak valid.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            Anggota a = new Anggota();
            if (existing != null) {
                a.setIdAnggota(existing.getIdAnggota());
            }
            a.setNama(nama);
            a.setNim(nim);
            a.setEmail(email);
            a.setProgramStudi(String.valueOf(prodiBox.getSelectedItem()));
            a.setNoTelepon(telpField.getText().trim());
            a.setStatus(String.valueOf(statusBox.getSelectedItem()));
            return a;
        }
    }

    private void addMember() {
        Anggota anggota = showMemberDialog("Tambah Anggota", null);
        if (anggota == null) {
            return;
        }

        setBusy(true);
        new SwingWorker<Anggota, Void>() {
            @Override
            protected Anggota doInBackground() throws Exception {
                return apiClient.create(anggota);
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    Anggota saved = get();
                    JOptionPane.showMessageDialog(
                        DataAnggotaPanel.this,
                        "Anggota \"" + saved.getNama() + "\" berhasil disimpan ke database.",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    loadData();
                } catch (Exception ex) {
                    showError("Gagal menambahkan anggota", ex);
                }
            }
        }.execute();
    }

    private void showDetail() {
        Anggota a = getSelectedAnggota();
        if (a == null) {
            return;
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 12, 8));
        panel.add(new JLabel("ID Anggota:"));
        panel.add(boldValue(a.getIdAnggota() != null ? String.valueOf(a.getIdAnggota()) : "-"));
        panel.add(new JLabel("Nama Anggota:"));
        panel.add(boldValue(safeOrDash(a.getNama())));
        panel.add(new JLabel("NIM:"));
        panel.add(boldValue(safeOrDash(a.getNim())));
        panel.add(new JLabel("Email:"));
        panel.add(boldValue(safeOrDash(a.getEmail())));
        panel.add(new JLabel("Program Studi:"));
        panel.add(boldValue(safeOrDash(a.getProgramStudi())));
        panel.add(new JLabel("No. Telepon:"));
        panel.add(boldValue(safeOrDash(a.getNoTelepon())));
        panel.add(new JLabel("Status:"));
        panel.add(boldValue(safeOrDash(a.getStatus())));
        panel.add(new JLabel("Terdaftar:"));
        panel.add(boldValue(safeOrDash(a.getCreatedAt())));

        JOptionPane.showMessageDialog(
            this,
            panel,
            "Detail Anggota",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void editMember() {
        Anggota existing = getSelectedAnggota();
        if (existing == null || existing.getIdAnggota() == null) {
            return;
        }

        Anggota updated = showMemberDialog("Edit Anggota", existing);
        if (updated == null) {
            return;
        }

        setBusy(true);
        new SwingWorker<Anggota, Void>() {
            @Override
            protected Anggota doInBackground() throws Exception {
                return apiClient.update(updated);
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    Anggota saved = get();
                    JOptionPane.showMessageDialog(
                        DataAnggotaPanel.this,
                        "Data anggota \"" + saved.getNama() + "\" berhasil diperbarui.",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    loadData();
                } catch (Exception ex) {
                    showError("Gagal memperbarui anggota", ex);
                }
            }
        }.execute();
    }

    private void deleteMember() {
        Anggota a = getSelectedAnggota();
        if (a == null || a.getIdAnggota() == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Hapus anggota \"" + a.getNama() + "\" (NIM: " + a.getNim() + ") dari database?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setBusy(true);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                apiClient.delete(a.getIdAnggota());
                return null;
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    get();
                    JOptionPane.showMessageDialog(
                        DataAnggotaPanel.this,
                        "Anggota \"" + a.getNama() + "\" berhasil dihapus.",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    loadData();
                } catch (Exception ex) {
                    showError("Gagal menghapus anggota", ex);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        addBtn.setEnabled(!busy);
        refreshBtn.setEnabled(!busy);
        if (busy) {
            detailBtn.setEnabled(false);
            editBtn.setEnabled(false);
            deleteBtn.setEnabled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        } else {
            setCursor(Cursor.getDefaultCursor());
            updateActionState();
        }
    }

    private void showError(String title, Exception ex) {
        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
        String msg = cause.getMessage() != null ? cause.getMessage() : "Terjadi kesalahan.";
        JOptionPane.showMessageDialog(this, msg, title, JOptionPane.ERROR_MESSAGE);
    }

    private String safe(String s) {
        return s != null ? s : "";
    }

    private String safeOrDash(String s) {
        return s != null && !s.isBlank() ? s : "-";
    }

    private JLabel boldValue(String value) {
        JLabel l = new JLabel(value);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(PinjambuStyle.TEXT);
        return l;
    }
}
