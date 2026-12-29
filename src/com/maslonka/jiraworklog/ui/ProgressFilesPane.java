package com.maslonka.jiraworklog.ui;

import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.infrastructure.LocalTaskFolder;

import javax.swing.*;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.nio.file.Files;
import java.util.List;
import java.util.function.Consumer;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class ProgressFilesPane extends JSplitPane {
    ProgressFilesPane(Project project, ProgressTable table, ProgressTableModel model, Consumer<String> openIssue) {
        super(HORIZONTAL_SPLIT);
        setResizeWeight(0.38);
        setDividerSize(JBUI.scale(8));
        var title = new JLabel(text("progress.issues"));
        title.setOpaque(true);
        title.setBackground(TimelineColors.PANEL);
        title.setForeground(Look.TEXT);
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        title.setBorder(JBUI.Borders.empty(8, 10));
        var issues = new JPanel(new BorderLayout());
        issues.setBorder(JBUI.Borders.empty(14, 14, 0, 14));
        issues.add(title, BorderLayout.NORTH);
        issues.add(scroll(table), BorderLayout.CENTER);
        issues.setMinimumSize(JBUI.size(160, 80));
        setLeftComponent(Look.surface(issues));
        var empty = new JPanel(new BorderLayout());
        empty.add(new JLabel(text("progress.folder.empty"), SwingConstants.CENTER));
        setRightComponent(Look.surface(empty));
        table.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            int divider = getDividerLocation();
            setRightComponent(row < 0 ? empty
                    : Look.surface(detail(project, model.rowAt(table.convertRowIndexToModel(row)), openIssue)));
            setDividerLocation(divider);
        });
        addComponentListener(new ComponentAdapter() {
            private boolean sized;
            @Override public void componentResized(ComponentEvent event) {
                int orientation = getWidth() < JBUI.scale(620) ? VERTICAL_SPLIT : HORIZONTAL_SPLIT;
                if (sized && orientation == getOrientation()) return;
                sized = true;
                setOrientation(orientation);
                setDividerLocation(orientation == VERTICAL_SPLIT ? 0.45 : 0.38);
            }
        });
    }

    @Override public void updateUI() { IssueSplitLayout.installDivider(this); }

    private static JBScrollPane scroll(JComponent content) {
        var pane = new JBScrollPane(content);
        pane.setBorder(JBUI.Borders.empty());
        return pane;
    }

    private static JComponent detail(Project project, LocalTaskFolder.Row row, Consumer<String> openIssue) {
        var state = row.state();
        var panel = new IssueSurface(new com.intellij.ui.components.panels.VerticalLayout(JBUI.scale(10)));
        panel.setBorder(JBUI.Borders.empty(16, 20));

        var key = plain(state.key());
        key.setFont(key.getFont().deriveFont(Font.BOLD, key.getFont().getSize2D() * 1.6f));
        var open = PluginButtons.button(text("issue.quick.open").replace("…", ""));
        open.addActionListener(_ -> openIssue.accept(state.key()));
        panel.add(row(key, open));

        var phase = new Look.Pill();
        phase.setText(state.phase());
        phase.setForeground(ProgressTable.phaseColor(state.phase()));
        phase.setVisible(!state.phase().isBlank());
        var badge = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        badge.add(phase);
        panel.add(badge);
        var phases = new JPanel(new CommandRow());
        phases.setBorder(JBUI.Borders.empty(0, -6));
        for (String each : List.of("intake", "analysis", "plan", "implement", "verify", "review")) {
            boolean active = each.equals(state.phase());
            var chip = new Look.Box(new BorderLayout(), active ? Look.TINT : TimelineColors.PANEL, active ? Look.KEY : TimelineColors.GRID);
            var name = plain(each);
            name.setForeground(active ? Look.KEY : Look.TEXT);
            chip.add(name);
            chip.setBorder(JBUI.Borders.empty(6, 9));
            phases.add(chip);
        }
        panel.add(phases);

        var tree = tree(row.progressFile().getParent());
        Runnable openFile = () -> {
            if (tree.getLastSelectedPathComponent() instanceof ProgressFolderNode node && Files.isRegularFile(node.path()))
                ProgressFiles.open(project, node.path());
        };
        ProgressTreeInput.bind(tree, openFile);
        var openSelected = PluginButtons.button(text("progress.folder.open.file"));
        openSelected.setToolTipText(text("progress.folder.select.file"));
        openSelected.setEnabled(false);
        tree.addTreeSelectionListener(_ -> openSelected.setEnabled(
                tree.getLastSelectedPathComponent() instanceof ProgressFolderNode node && Files.isRegularFile(node.path())));
        openSelected.addActionListener(_ -> openFile.run());
        panel.add(row(heading("progress.files"), openSelected));
        var files = new Look.Box(new BorderLayout(), TimelineColors.SURFACE);
        files.setBorder(JBUI.Borders.empty(6));
        files.add(scroll(tree));
        files.setPreferredSize(JBUI.size(200, Math.clamp(tree.getRowCount() * 24L + 28, 90, 300)));
        panel.add(files);

        panel.add(heading("current.step"));
        var step = plain(state.currentStep());
        step.setForeground(Look.MUTED);
        step.setToolTipText(step.getText());
        panel.add(step);
        double done = state.steps().stream().filter(item -> "done".equals(item.status())).count() / (double) Math.max(1, state.steps().size());
        var bar = new JPanel() {
            @Override protected void paintComponent(Graphics g) { Look.bar(g, 0, 0, getWidth(), getHeight(), done, Look.GREEN); }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(JBUI.size(0, 5));
        bar.setToolTipText(state.progress());
        panel.add(bar);
        var pane = scroll(panel);
        pane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.setMinimumSize(JBUI.size(160, 100));
        return pane;
    }

    private static JPanel row(JComponent start, JComponent end) {
        var row = new JPanel(new BorderLayout(JBUI.scale(8), 0));
        row.add(start, BorderLayout.CENTER);
        row.add(end, BorderLayout.EAST);
        return row;
    }

    private static JLabel heading(String label) {
        var heading = plain(text(label));
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, heading.getFont().getSize2D() * 1.15f));
        return heading;
    }

    private static JLabel plain(String value) {
        var label = new JLabel();
        label.putClientProperty("html.disable", true);
        label.setText(value);
        label.setForeground(Look.TEXT);
        return label;
    }

    private static JTree tree(java.nio.file.Path folder) {
        var tree = new com.intellij.ui.treeStructure.Tree(new DefaultTreeModel(new ProgressFolderNode(folder), true));
        tree.setBackground(TimelineColors.SURFACE);
        tree.setCellRenderer(new com.intellij.ui.ColoredTreeCellRenderer() {
            @Override public void customizeCellRenderer(@org.jetbrains.annotations.NotNull JTree source, Object value, boolean selected,
                                                        boolean expanded, boolean leaf, int row, boolean focus) {
                if (!(value instanceof ProgressFolderNode node)) return;
                append(node.toString());
                setIcon(node.getAllowsChildren() ? com.intellij.icons.AllIcons.Nodes.Folder
                        : com.intellij.openapi.fileTypes.FileTypeManager.getInstance().getFileTypeByFileName(node.toString()).getIcon());
            }
        });
        tree.setRowHeight(JBUI.scale(24));
        tree.getAccessibleContext().setAccessibleName(text("open.progress.folder"));
        return tree;
    }
}
