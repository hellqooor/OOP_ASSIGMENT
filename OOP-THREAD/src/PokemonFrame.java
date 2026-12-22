import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PokemonFrame extends JFrame {
    private static final String[] ELEMENTS = {"Grass", "Fire", "Water"};

    private final PokeData dao = new PokeData();
    private final JTextField namaField = new JTextField();
    private final JTextField levelField = new JTextField();
    private final JComboBox<String> typeBox = new JComboBox<>(ELEMENTS);
    private final JComboBox<String> weaknessBox = new JComboBox<>(ELEMENTS);
    private final JTextField deskripsiField = new JTextField();

    private final JButton saveButton = new JButton("Save");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton refreshButton = new JButton("Refresh");
    private final JLabel statusLabel = new JLabel("Ready", SwingConstants.CENTER);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private int selectedId = -1;

    public PokemonFrame() {
        setTitle("Pokemon Manager - Thread & MariaDB");
        setSize(720, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(5, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        form.add(new JLabel("Nama Pokemon:"));
        form.add(namaField);
        form.add(new JLabel("Level (1-100):"));
        form.add(levelField);
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("Weakness:"));
        form.add(weaknessBox);
        form.add(new JLabel("Deskripsi:"));
        form.add(deskripsiField);

        tableModel = new DefaultTableModel(new String[]{"ID", "Nama", "Level", "Type", "Weakness", "Deskripsi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                namaField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                levelField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                typeBox.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 3)));
                weaknessBox.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 4)));
                deskripsiField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        buttons.add(saveButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);

        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD));

        JPanel south = new JPanel(new BorderLayout());
        south.add(buttons, BorderLayout.NORTH);
        south.add(statusLabel, BorderLayout.SOUTH);

        add(form, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        saveButton.addActionListener(e -> {
            Pokemon p = readForm(0);
            if (p != null) runAction("Saving...", "Saved!", "save", p, 0);
        });
        updateButton.addActionListener(e -> {
            if (selectedId == -1) {
                statusLabel.setText("Pilih baris tabel dulu.");
                return;
            }
            Pokemon p = readForm(selectedId);
            if (p != null) runAction("Updating...", "Updated!", "update", p, 0);
        });
        deleteButton.addActionListener(e -> {
            if (selectedId == -1) {
                statusLabel.setText("Pilih baris tabel dulu.");
                return;
            }
            runAction("Deleting...", "Deleted!", "delete", null, selectedId);
        });
        refreshButton.addActionListener(e -> runAction("Loading...", "Ready", "load", null, 0));

        runAction("Loading...", "Ready", "load", null, 0);
    }

    private void runAction(String loadingText, String doneText, String action, Pokemon data, int deleteId) {
        setButtonsEnabled(false);
        statusLabel.setText(loadingText);

        new Thread(() -> {
            try {
                Thread.sleep(1000);
                if (action.equals("save")) dao.insert(data);
                else if (action.equals("update")) dao.update(data);
                else if (action.equals("delete")) dao.delete(deleteId);

                List<Pokemon> rows = dao.findAll();
                SwingUtilities.invokeLater(() -> {
                    updateTable(rows);
                    if (!action.equals("load")) clearForm();
                    statusLabel.setText(doneText);
                    setButtonsEnabled(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("Error: " + ex.getMessage());
                    setButtonsEnabled(true);
                });
            }
        }).start();
    }

    private Pokemon readForm(int id) {
        String nama = namaField.getText().trim();
        String levelText = levelField.getText().trim();
        String deskripsi = deskripsiField.getText().trim();

        if (nama.isEmpty() || levelText.isEmpty() || deskripsi.isEmpty()) {
            statusLabel.setText("Isi semua field terlebih dahulu.");
            return null;
        }
        try {
            int level = Integer.parseInt(levelText);
            return new Pokemon(id, nama, level, (String) typeBox.getSelectedItem(),
                    (String) weaknessBox.getSelectedItem(), deskripsi);
        } catch (NumberFormatException ex) {
            statusLabel.setText("Level harus berupa angka.");
            return null;
        }
    }

    private void updateTable(List<Pokemon> rows) {
        tableModel.setRowCount(0);
        for (Pokemon p : rows) {
            tableModel.addRow(new Object[]{
                p.getIdPoke(), p.getNama(), p.getLevel(), p.getType(), p.getWeakness(), p.getDeskripsi()
            });
        }
        table.clearSelection();
    }

    private void clearForm() {
        selectedId = -1;
        namaField.setText("");
        levelField.setText("");
        typeBox.setSelectedIndex(0);
        weaknessBox.setSelectedIndex(0);
        deskripsiField.setText("");
        table.clearSelection();
    }

    private void setButtonsEnabled(boolean enabled) {
        saveButton.setEnabled(enabled);
        updateButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }
}