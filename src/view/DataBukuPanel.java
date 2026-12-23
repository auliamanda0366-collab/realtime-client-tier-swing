
package view;

import api.ApiConfig;
import api.ApiResponse;
import api.BukuApiClient;
import api.RealtimeClient;
import model.Buku;
import model.OptionItem;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class DataBukuPanel extends JPanel {

    private final BukuApiClient apiClient = new BukuApiClient();

    private final List<Buku> records = new ArrayList<>();
    private final List<OptionItem> kategoriList = new ArrayList<>();
    private final List<OptionItem> penerbitList = new ArrayList<>();

    private final DefaultTableModel model;
    private final JTable table;

    private final JTextField search;
    private final JComboBox<OptionItem> kategoriFilter;
    private final JLabel countLabel;

    private final JButton refreshBtn;
    private final JButton addBtn;
    private final JButton detailBtn;
    private final JButton editBtn;
    private final JButton deleteBtn;

    private final Timer searchTimer;

    private boolean updatingFilter = false;
    private int requestSeq = 0;

    public DataBukuPanel() {

        setLayout(new BorderLayout(0, 18));
        setBackground(PinjambuStyle.BG);
        setBorder(
            BorderFactory.createEmptyBorder(20, 26, 24, 26)
        );

        // =====================================
        // HEADER
        // =====================================

        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(
            new BoxLayout(topSection, BoxLayout.Y_AXIS)
        );

        JPanel crumb = PinjambuStyle.breadcrumb(
            "Perpustakaan / PINJAMBU"
        );

        crumb.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(
            new BoxLayout(titles, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Data Buku");
        title.setFont(
            new Font("SansSerif", Font.BOLD, 25)
        );
        title.setForeground(PinjambuStyle.TEXT);

        JLabel subtitle = new JLabel(
            "Kelola koleksi buku perpustakaan"
        );
        subtitle.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );
        subtitle.setForeground(PinjambuStyle.MUTED);

        titles.add(title);
        titles.add(Box.createVerticalStrut(3));
        titles.add(subtitle);

        addBtn = PinjambuStyle.button("+ Tambah Buku");
        addBtn.addActionListener(e -> addBook());

        JPanel headAction = new JPanel(new GridBagLayout());
        headAction.setOpaque(false);
        headAction.add(addBtn);

        head.add(titles, BorderLayout.CENTER);
        head.add(headAction, BorderLayout.EAST);

        topSection.add(crumb);
        topSection.add(Box.createVerticalStrut(12));
        topSection.add(head);

        add(topSection, BorderLayout.NORTH);

        // =====================================
        // FILTER
        // =====================================

        JPanel center = new JPanel(
            new BorderLayout(0, 16)
        );

        center.setOpaque(false);

        JPanel filters = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 0)
        );

        filters.setOpaque(false);

        search = PinjambuStyle.field(
            "Cari kode, judul, atau penulis"
        );

        kategoriFilter = new JComboBox<>(
            new OptionItem[]{
                new OptionItem(0, "Semua kategori")
            }
        );

        PinjambuStyle.styleCombo(
            kategoriFilter,
            185
        );

        refreshBtn = PinjambuStyle.secondaryButton("Refresh");

        refreshBtn.setPreferredSize(
            new Dimension(94, 38)
        );

        refreshBtn.addActionListener(e -> refreshData());

        filters.add(
            PinjambuStyle.group("Pencarian", search)
        );

        filters.add(
            PinjambuStyle.group("Kategori", kategoriFilter)
        );

        filters.add(
            PinjambuStyle.group(" ", refreshBtn)
        );

        center.add(filters, BorderLayout.NORTH);

        // =====================================
        // TABLE MODEL
        // =====================================

        model = new DefaultTableModel(
            new Object[]{
                "Kode Buku",
                "Judul Buku",
                "Kategori",
                "Penulis",
                "Stok",
                "Tersedia"
            },
            0
        ) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {

                return (columnIndex == 4 || columnIndex == 5)
                    ? Integer.class
                    : String.class;
            }
        };

        table = new JTable(model);

        PinjambuStyle.table(table);

        table.setRowSorter(
            new TableRowSorter<>(model)
        );

        // =====================================
        // TABLE CARD
        // =====================================

        JPanel card = PinjambuStyle.card();

        JPanel cardHead = new JPanel(
            new BorderLayout(12, 0)
        );

        cardHead.setOpaque(false);

        JPanel cardTitles = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 4)
        );

        cardTitles.setOpaque(false);

        JLabel label = new JLabel("Daftar Koleksi Buku");

        label.setFont(
            new Font("SansSerif", Font.BOLD, 16)
        );

        label.setForeground(PinjambuStyle.TEXT);

        countLabel = new JLabel("Memuat data...");

        countLabel.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        countLabel.setForeground(PinjambuStyle.MUTED);

        cardTitles.add(label);
        cardTitles.add(countLabel);

        // =====================================
        // ACTION BUTTONS
        // =====================================

        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        actions.setOpaque(false);

        detailBtn = PinjambuStyle.secondaryButton("Detail");
        editBtn = PinjambuStyle.secondaryButton("Edit");
        deleteBtn = PinjambuStyle.dangerButton("Hapus");

        detailBtn.addActionListener(e -> showDetail());
        editBtn.addActionListener(e -> editBook());
        deleteBtn.addActionListener(e -> deleteBook());

        actions.add(detailBtn);
        actions.add(editBtn);
        actions.add(deleteBtn);

        cardHead.add(cardTitles, BorderLayout.WEST);
        cardHead.add(actions, BorderLayout.EAST);

        card.add(cardHead, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
            BorderFactory.createEmptyBorder(14, 0, 0, 0)
        );

        scrollPane.setOpaque(false);
        scrollPane.getViewport().setBackground(Color.WHITE);

        card.add(scrollPane, BorderLayout.CENTER);

        center.add(card, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // =====================================
        // SEARCH LISTENER
        // =====================================

        searchTimer = new Timer(
            300,
            e -> loadData()
        );

        searchTimer.setRepeats(false);

        search.getDocument().addDocumentListener(
            new DocumentListener() {

                @Override
                public void insertUpdate(DocumentEvent e) {
                    searchTimer.restart();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    searchTimer.restart();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    searchTimer.restart();
                }
            }
        );

        kategoriFilter.addActionListener(e -> {

            if (!updatingFilter) {
                loadData();
            }
        });

        // =====================================
        // TABLE LISTENER
        // =====================================

        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                updateActionState();
            }
        });

        table.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2
                    && getSelectedBuku() != null) {

                    editBook();
                }
            }
        });

        // =====================================
        // REALTIME WEBSOCKET
        // =====================================

        updateActionState();

        RealtimeClient realtime =
            RealtimeClient.getInstance();

        realtime.on(
            "BUKU_DITAMBAHKAN",
            this::loadData
        );

        realtime.on(
            "BUKU_DIPERBARUI",
            this::loadData
        );

        realtime.on(
            "BUKU_DIHAPUS",
            this::loadData
        );

        // =====================================
        // INITIAL DATA
        // =====================================

        loadReferenceData();
        loadData();
    }

    // =====================================
    // REFRESH DATA
    // =====================================

    private void refreshData() {

        searchTimer.stop();

        loadReferenceData();
        loadData();
    }

    // =====================================
    // LOAD KATEGORI DAN PENERBIT
    // =====================================

    private void loadReferenceData() {

        refreshBtn.setEnabled(false);

        new SwingWorker<Void, Void>() {

            private List<OptionItem> loadedKategori =
                new ArrayList<>();

            private List<OptionItem> loadedPenerbit =
                new ArrayList<>();

            @Override
            protected Void doInBackground() throws Exception {

                loadedKategori = apiClient.getKategoriList();
                loadedPenerbit = apiClient.getPenerbitList();

                return null;
            }

            @Override
            protected void done() {

                refreshBtn.setEnabled(true);

                try {

                    get();

                    OptionItem current =
                        (OptionItem) kategoriFilter.getSelectedItem();

                    Long selectedId = current != null
                        && current.getId() > 0
                            ? current.getId()
                            : 0L;

                    kategoriList.clear();
                    if (loadedKategori != null) {
                        kategoriList.addAll(loadedKategori);
                    }

                    penerbitList.clear();
                    if (loadedPenerbit != null) {
                        penerbitList.addAll(loadedPenerbit);
                    }

                    updatingFilter = true;

                    kategoriFilter.removeAllItems();

                    kategoriFilter.addItem(
                        new OptionItem(0, "Semua kategori")
                    );

                    for (OptionItem item : kategoriList) {
                        kategoriFilter.addItem(item);
                    }

                    selectKategori(selectedId);

                } catch (Exception ex) {

                    System.err.println(
                        "Gagal memuat kategori/penerbit: "
                        + ex.getMessage()
                    );

                } finally {

                    updatingFilter = false;
                }
            }
        }.execute();
    }

    private void selectKategori(Long id) {

        if (id == null || id <= 0) {
            kategoriFilter.setSelectedIndex(0);
            return;
        }

        for (int i = 0; i < kategoriFilter.getItemCount(); i++) {

            OptionItem item = kategoriFilter.getItemAt(i);

            if (item.getId() == id) {
                kategoriFilter.setSelectedIndex(i);
                return;
            }
        }

        kategoriFilter.setSelectedIndex(0);
    }

    // =====================================
    // LOAD DATA BUKU
    // =====================================

    private void loadData() {

        final int seq = ++requestSeq;

        final String keyword = search.getText().trim();

        final OptionItem selectedKategori =
            (OptionItem) kategoriFilter.getSelectedItem();

        final Long idKategori =
            selectedKategori != null
                && selectedKategori.getId() > 0
                    ? selectedKategori.getId()
                    : null;

        countLabel.setForeground(PinjambuStyle.MUTED);
        countLabel.setText("Memuat data...");

        new SwingWorker<ApiResponse.PagedResult<Buku>, Void>() {

            @Override
            protected ApiResponse.PagedResult<Buku> doInBackground()
                    throws Exception {

                return apiClient.findAll(
                    keyword,
                    idKategori,
                    ApiConfig.DEFAULT_LIMIT
                );
            }

            @Override
            protected void done() {

                if (seq != requestSeq) {
                    return;
                }

                try {

                    ApiResponse.PagedResult<Buku> result = get();

                    records.clear();

                    if (result.getRows() != null) {
                        records.addAll(result.getRows());
                    }

                    model.setRowCount(0);

                    for (Buku buku : records) {
                        model.addRow(buku.toRow());
                    }

                    int shown = records.size();
                    int total = result.getTotal();

                    countLabel.setForeground(
                        PinjambuStyle.MUTED
                    );

                    countLabel.setText(
                        shown == total
                            ? "(" + total + " buku)"
                            : "(menampilkan " + shown
                                + " dari " + total + " buku)"
                    );

                } catch (Exception ex) {

                    countLabel.setForeground(
                        PinjambuStyle.DANGER
                    );

                    countLabel.setText(
                        "Gagal memuat data dari server"
                    );

                    System.err.println(
                        "Gagal load buku: " + ex.getMessage()
                    );

                } finally {

                    updateActionState();
                }
            }

        }.execute();
    }

    // =====================================
    // SELECTED BOOK
    // =====================================

    private Buku getSelectedBuku() {

        int viewRow = table.getSelectedRow();

        if (viewRow == -1) {
            return null;
        }

        int modelRow =
            table.convertRowIndexToModel(viewRow);

        if (modelRow < 0 || modelRow >= records.size()) {
            return null;
        }

        return records.get(modelRow);
    }

    private void updateActionState() {

        boolean selected =
            getSelectedBuku() != null;

        detailBtn.setEnabled(selected);
        editBtn.setEnabled(selected);
        deleteBtn.setEnabled(selected);
    }

    // =====================================
    // CHECK REFERENCE DATA
    // =====================================

    private boolean ensureReferenceDataLoaded() {

        if (!kategoriList.isEmpty()
            && !penerbitList.isEmpty()) {

            return true;
        }

        try {

            kategoriList.clear();
            kategoriList.addAll(apiClient.getKategoriList());

            penerbitList.clear();
            penerbitList.addAll(apiClient.getPenerbitList());

        } catch (Exception ex) {

            showError(
                "Gagal memuat kategori/penerbit",
                ex
            );

            return false;
        }

        if (kategoriList.isEmpty()
            || penerbitList.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Data kategori atau penerbit di database masih kosong. "
                    + "Pastikan tabel kategori dan penerbit sudah terisi.",
                "Data Referensi Kosong",
                JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        return true;
    }

    // =====================================
    // FORM TAMBAH / EDIT BUKU
    // =====================================

    private Buku showBookDialog(
            String dialogTitle,
            Buku existing) {

        if (!ensureReferenceDataLoaded()) {
            return null;
        }

        JTextField kodeField = new JTextField(
            existing != null
                ? safe(existing.getKodeBuku())
                : "",
            22
        );

        JTextField judulField = new JTextField(
            existing != null
                ? safe(existing.getJudul())
                : "",
            22
        );

        JTextField penulisField = new JTextField(
            existing != null
                ? safe(existing.getPenulis())
                : "",
            22
        );

        JTextField tahunField = new JTextField(
            existing != null && existing.getTahunTerbit() > 0
                ? String.valueOf(existing.getTahunTerbit())
                : "",
            22
        );

        JTextField stokField = new JTextField(
            existing != null
                ? String.valueOf(existing.getStok())
                : "",
            22
        );

        JTextField deskripsiField = new JTextField(
            existing != null
                ? safe(existing.getDeskripsi())
                : "",
            22
        );

        JComboBox<OptionItem> kategoriBox =
            new JComboBox<>(
                kategoriList.toArray(new OptionItem[0])
            );

        JComboBox<OptionItem> penerbitBox =
            new JComboBox<>(
                penerbitList.toArray(new OptionItem[0])
            );

        if (existing != null) {

            selectOption(
                kategoriBox,
                existing.getIdKategori()
            );

            selectOption(
                penerbitBox,
                existing.getIdPenerbit()
            );
        }

        JPanel form = new JPanel(
            new GridLayout(0, 2, 10, 9)
        );

        form.add(new JLabel("Kode buku *"));
        form.add(kodeField);

        form.add(new JLabel("Judul buku *"));
        form.add(judulField);

        form.add(new JLabel("Penulis *"));
        form.add(penulisField);

        form.add(new JLabel("Kategori *"));
        form.add(kategoriBox);

        form.add(new JLabel("Penerbit *"));
        form.add(penerbitBox);

        form.add(new JLabel("Tahun terbit *"));
        form.add(tahunField);

        form.add(new JLabel("Stok *"));
        form.add(stokField);

        form.add(new JLabel("Deskripsi"));
        form.add(deskripsiField);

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

            String kode = kodeField.getText().trim();
            String judul = judulField.getText().trim();
            String penulis = penulisField.getText().trim();
            String tahunText = tahunField.getText().trim();
            String stokText = stokField.getText().trim();

            if (kode.isEmpty()
                || judul.isEmpty()
                || penulis.isEmpty()
                || tahunText.isEmpty()
                || stokText.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Kode buku, judul, penulis, tahun terbit, "
                        + "dan stok wajib diisi.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
                );

                continue;
            }

            int tahun;

            try {

                tahun = Integer.parseInt(tahunText);

                if (tahun < 1901 || tahun > 2155) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Tahun terbit harus berupa angka antara "
                        + "1901 sampai 2155.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
                );

                continue;
            }

            int stok;

            try {

                stok = Integer.parseInt(stokText);

                if (stok < 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Stok harus berupa angka bulat 0 atau lebih.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
                );

                continue;
            }

            OptionItem kategori =
                (OptionItem) kategoriBox.getSelectedItem();

            OptionItem penerbit =
                (OptionItem) penerbitBox.getSelectedItem();

            if (kategori == null || penerbit == null) {

                JOptionPane.showMessageDialog(
                    this,
                    "Kategori dan penerbit wajib dipilih.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
                );

                continue;
            }

            Buku buku = new Buku();

            if (existing != null) {
                buku.setIdBuku(existing.getIdBuku());
            }

            buku.setKodeBuku(kode);
            buku.setJudul(judul);
            buku.setPenulis(penulis);

            buku.setIdKategori(kategori.getId());
            buku.setNamaKategori(kategori.getLabel());

            buku.setIdPenerbit(penerbit.getId());
            buku.setNamaPenerbit(penerbit.getLabel());

            buku.setTahunTerbit(tahun);
            buku.setStok(stok);

            buku.setDeskripsi(
                deskripsiField.getText().trim()
            );

            return buku;
        }
    }

    private void selectOption(
            JComboBox<OptionItem> combo,
            Long id) {

        if (id == null) {
            return;
        }

        for (int i = 0; i < combo.getItemCount(); i++) {

            OptionItem item = combo.getItemAt(i);

            if (item.getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    // =====================================
    // TAMBAH BUKU
    // =====================================

    private void addBook() {

        Buku buku = showBookDialog(
            "Tambah Buku",
            null
        );

        if (buku == null) {
            return;
        }

        setBusy(true);

        new SwingWorker<Buku, Void>() {

            @Override
            protected Buku doInBackground() throws Exception {
                return apiClient.create(buku);
            }

            @Override
            protected void done() {

                setBusy(false);

                try {

                    Buku saved = get();

                    JOptionPane.showMessageDialog(
                        DataBukuPanel.this,
                        "Buku \"" + saved.getJudul()
                            + "\" berhasil disimpan ke database.",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    loadData();

                } catch (Exception ex) {

                    showError(
                        "Gagal menambahkan buku",
                        ex
                    );
                }
            }

        }.execute();
    }

    // =====================================
    // DETAIL BUKU
    // =====================================

    private void showDetail() {

        Buku buku = getSelectedBuku();

        if (buku == null) {
            return;
        }

        JPanel panel = new JPanel(
            new GridLayout(0, 2, 12, 8)
        );

        panel.add(new JLabel("ID Buku:"));
        panel.add(boldValue(
            buku.getIdBuku() != null
                ? String.valueOf(buku.getIdBuku())
                : "-"
        ));

        panel.add(new JLabel("Kode Buku:"));
        panel.add(boldValue(
            safeOrDash(buku.getKodeBuku())
        ));

        panel.add(new JLabel("Judul Buku:"));
        panel.add(boldValue(
            safeOrDash(buku.getJudul())
        ));

        panel.add(new JLabel("Penulis:"));
        panel.add(boldValue(
            safeOrDash(buku.getPenulis())
        ));

        panel.add(new JLabel("Kategori:"));
        panel.add(boldValue(
            safeOrDash(buku.getNamaKategori())
        ));

        panel.add(new JLabel("Penerbit:"));
        panel.add(boldValue(
            safeOrDash(buku.getNamaPenerbit())
        ));

        panel.add(new JLabel("Tahun Terbit:"));
        panel.add(boldValue(
            buku.getTahunTerbit() > 0
                ? String.valueOf(buku.getTahunTerbit())
                : "-"
        ));

        panel.add(new JLabel("Stok / Tersedia:"));
        panel.add(boldValue(
            buku.getStok() + " / " + buku.getStokTersedia()
        ));

        panel.add(new JLabel("Deskripsi:"));
        panel.add(boldValue(
            safeOrDash(buku.getDeskripsi())
        ));

        JOptionPane.showMessageDialog(
            this,
            panel,
            "Detail Buku",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =====================================
    // EDIT BUKU
    // =====================================

    private void editBook() {

        Buku existing = getSelectedBuku();

        if (existing == null
            || existing.getIdBuku() == null) {
            return;
        }

        Buku updated = showBookDialog(
            "Edit Buku",
            existing
        );

        if (updated == null) {
            return;
        }

        setBusy(true);

        new SwingWorker<Buku, Void>() {

            @Override
            protected Buku doInBackground() throws Exception {
                return apiClient.update(updated);
            }

            @Override
            protected void done() {

                setBusy(false);

                try {

                    Buku saved = get();

                    JOptionPane.showMessageDialog(
                        DataBukuPanel.this,
                        "Data buku \"" + saved.getJudul()
                            + "\" berhasil diperbarui.",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    loadData();

                } catch (Exception ex) {

                    showError(
                        "Gagal memperbarui buku",
                        ex
                    );
                }
            }

        }.execute();
    }

    // =====================================
    // HAPUS BUKU
    // =====================================

    private void deleteBook() {

        Buku buku = getSelectedBuku();

        if (buku == null
            || buku.getIdBuku() == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Hapus buku \"" + buku.getJudul()
                + "\" (Kode: " + buku.getKodeBuku()
                + ") dari database?",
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

                apiClient.delete(
                    buku.getIdBuku()
                );

                return null;
            }

            @Override
            protected void done() {

                setBusy(false);

                try {

                    get();

                    JOptionPane.showMessageDialog(
                        DataBukuPanel.this,
                        "Buku \"" + buku.getJudul()
                            + "\" berhasil dihapus.",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    loadData();

                } catch (Exception ex) {

                    showError(
                        "Gagal menghapus buku",
                        ex
                    );
                }
            }

        }.execute();
    }

    // =====================================
    // UI STATE
    // =====================================

    private void setBusy(boolean busy) {

        addBtn.setEnabled(!busy);
        refreshBtn.setEnabled(!busy);

        if (busy) {

            detailBtn.setEnabled(false);
            editBtn.setEnabled(false);
            deleteBtn.setEnabled(false);

            setCursor(
                Cursor.getPredefinedCursor(
                    Cursor.WAIT_CURSOR
                )
            );

        } else {

            setCursor(Cursor.getDefaultCursor());
            updateActionState();
        }
    }

    // =====================================
    // ERROR HANDLING
    // =====================================

    private void showError(
            String title,
            Exception ex) {

        Throwable cause = ex.getCause() != null
            ? ex.getCause()
            : ex;

        String message = cause.getMessage() != null
            ? cause.getMessage()
            : "Terjadi kesalahan.";

        JOptionPane.showMessageDialog(
            this,
            message,
            title,
            JOptionPane.ERROR_MESSAGE
        );
    }

    // =====================================
    // HELPER
    // =====================================

    private String safe(String value) {
        return value != null ? value : "";
    }

    private String safeOrDash(String value) {

        return value != null && !value.isBlank()
            ? value
            : "-";
    }

    private JLabel boldValue(String value) {

        JLabel label = new JLabel(value);

        label.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        label.setForeground(PinjambuStyle.TEXT);

        return label;
    }
}
