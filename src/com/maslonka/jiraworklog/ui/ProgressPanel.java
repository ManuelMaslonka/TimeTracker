package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.OpenFileDescriptor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.table.JBTable;
import com.maslonka.jiraworklog.domain.TaskState;
import com.maslonka.jiraworklog.infrastructure.LocalTaskFolder;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

final class ProgressPanel extends JPanel {
    private final Project project;
    private final TaskTable model = new TaskTable();
    private final JBTable table = new JBTable(model);
    private final JButton refresh = new JButton("Obnoviť");
    private final JButton logTime = new JButton("+ Zapísať čas");
    private final JBLabel status = new JBLabel();
    private int generation;

    ProgressPanel(Project project) {
        super(new BorderLayout());
        this.project = project;
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getAccessibleContext().setAccessibleName("RIS úlohy");
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                Component cell = super.getTableCellRendererComponent(source, value, selected, focus, row, column);
                if (!selected && (column == 1 || column == 2)) {
                    cell.setForeground(switch (model.rows.get(row).state().progressTone()) {
                        case COMPLETE -> new JBColor(0x17623C, 0x7BD5A6);
                        case ACTIVE -> new JBColor(0x235DB0, 0x8CB9FA);
                        case WAITING -> new JBColor(0x805600, 0xE9BE69);
                        case BLOCKED -> new JBColor(0xA62332, 0xFA8892);
                    });
                }
                return cell;
            }
        });

        JButton open = new JButton("Otvoriť progres");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING));
        actions.add(refresh);
        actions.add(open);
        logTime.setToolTipText("Zapísať čas do Jiry pre vybraný ticket");
        actions.add(logTime);
        open.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(event -> open.setEnabled(table.getSelectedRow() >= 0));
        open.addActionListener(event -> {
            int selected = table.getSelectedRow();
            if (selected < 0) {
                return;
            }
            Path progress = model.rows.get(selected).progressFile();
            var file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(progress);
            if (file != null && !file.isDirectory()) {
                new OpenFileDescriptor(project, file).navigate(true);
            } else {
                Messages.showWarningDialog(project, "Chýba " + progress, "Jira Worklog Tracker");
            }
        });

        refresh.addActionListener(event -> reload());
        add(actions, BorderLayout.NORTH);
        add(new JBScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    JBTable focusTable() { return table; }

    void onLogTime(Consumer<String> openWorklog) {
        logTime.addActionListener(event -> {
            int selected = table.getSelectedRow();
            openWorklog.accept(selected < 0 ? "" : model.rows.get(selected).state().key());
        });
    }

    void reload() {
        int request = ++generation;
        String folder = ProgressSettings.folder();
        if (folder.isBlank()) {
            showSnapshot(new LocalTaskFolder.Snapshot(List.of(), "Vyber priečinok úloh v nastavení Progresu."));
            return;
        }
        Path root;
        try {
            root = Path.of(folder);
        } catch (java.nio.file.InvalidPathException _) {
            showSnapshot(new LocalTaskFolder.Snapshot(List.of(), "Cesta k priečinku úloh je neplatná."));
            return;
        }
        refresh.setEnabled(false);
        status.setText("Načítavam úlohy…");
        var application = ApplicationManager.getApplication();
        application.executeOnPooledThread(() -> {
            var snapshot = LocalTaskFolder.load(root);
            application.invokeLater(() -> {
                if (!project.isDisposed() && request == generation) {
                    showSnapshot(snapshot);
                }
            });
        });
    }

    private void showSnapshot(LocalTaskFolder.Snapshot snapshot) {
        table.clearSelection();
        model.rows = snapshot.rows();
        model.fireTableDataChanged();
        status.setText(snapshot.message());
        refresh.setEnabled(true);
    }

    private static final class TaskTable extends AbstractTableModel {
        private static final String[] COLUMNS = {"Ticket", "Fáza", "Kroky", "Aktuálny krok"};
        private List<LocalTaskFolder.Row> rows = List.of();

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return COLUMNS.length; }
        @Override public String getColumnName(int column) { return COLUMNS[column]; }

        @Override
        public Object getValueAt(int row, int column) {
            TaskState state = rows.get(row).state();
            return switch (column) {
                case 0 -> state.key();
                case 1 -> state.phase();
                case 2 -> state.progress();
                case 3 -> state.currentStep();
                default -> throw new IllegalArgumentException("Neznámy stĺpec " + column);
            };
        }
    }
}
