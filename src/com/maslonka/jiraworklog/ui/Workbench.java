package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** The three views of the plugin under one header with their names. */
final class Workbench extends JPanel {
    private final CardLayout layout = new CardLayout();
    private final JPanel views = new JPanel(layout);
    private final JPanel names = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
    private final JPanel end = new JPanel(new FlowLayout(FlowLayout.TRAILING, JBUI.scale(4), 0));
    private final JLabel site = new JLabel();
    private final JLabel brand = new JLabel("Jira Worklog", Look.icon("brand"), SwingConstants.LEADING);
    private final Map<JComponent, Tab> tabs = new LinkedHashMap<>();
    private final ButtonGroup group = new ButtonGroup();
    private JComponent selected;

    Workbench() {
        super(new BorderLayout());
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, brand.getFont().getSize2D() * 1.08f));
        brand.setForeground(Look.TEXT);
        brand.setIconTextGap(JBUI.scale(10));
        brand.setBorder(JBUI.Borders.empty(0, 13, 0, 20));
        site.setFont(Look.small(site.getFont()));
        site.setForeground(Look.MUTED);
        site.setIcon(Look.dot(() -> JiraConnection.configuredSite() == null ? Look.AMBER : Look.GREEN));
        names.setOpaque(false);
        end.setOpaque(false);
        end.add(site);
        end.setBorder(JBUI.Borders.empty(5, 0, 0, 6));
        var header = new JPanel(new BorderLayout()) {
            @Override public void doLayout() {
                // The names of the views are needed, the rest only when there is room for it.
                int room = getWidth() - names.getPreferredSize().width - JBUI.scale(60);
                brand.setVisible(room >= brand.getPreferredSize().width);
                if (brand.isVisible()) room -= brand.getPreferredSize().width;
                site.setVisible(room >= site.getPreferredSize().width);
                super.doLayout();
            }
        };
        header.setBackground(TimelineColors.PANEL);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID));
        header.add(brand, BorderLayout.WEST);
        header.add(names, BorderLayout.CENTER);
        header.add(end, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        add(views, BorderLayout.CENTER);
    }

    void menu(JButton menu) { end.add(menu); }

    void addView(String name, JComponent view, Runnable shown) {
        if (tabs.containsKey(view)) return;
        var tab = new Tab(name, shown);
        tab.addActionListener(_ -> select(view));
        tabs.put(view, tab);
        group.add(tab);
        names.add(tab);
        views.add(view, name);
        if (selected == null) select(view);
        revalidate();
    }

    void removeView(JComponent view) {
        var tab = tabs.remove(view);
        if (tab == null) return;
        group.remove(tab);
        names.remove(tab);
        views.remove(view);
        if (selected == view) select(tabs.keySet().iterator().next());
        revalidate();
        repaint();
    }

    void select(JComponent view) {
        var tab = tabs.get(view);
        if (tab == null || selected == view) return;
        selected = view;
        tab.setSelected(true);
        layout.show(views, tab.getText());
        connection();
        tab.shown.run();
    }

    void connection() {
        String url = JiraConnection.configuredSite();
        site.setText(url == null ? "Jira Cloud" : url.replaceFirst("^https?://", ""));
    }

    @Override public void addNotify() {
        super.addNotify();
        connection();
    }

    private static final class Tab extends JToggleButton {
        private final transient Runnable shown;

        /** The IDE focuses the first tab on its own when a view goes away, the ring is for the Tab key. */
        private boolean ring;

        Tab(String name, Runnable shown) {
            super(name);
            this.shown = shown;
            setContentAreaFilled(false);
            setRequestFocusEnabled(false);
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override public void focusGained(java.awt.event.FocusEvent event) {
                    ring = EventQueue.getCurrentEvent() instanceof java.awt.event.KeyEvent;
                    repaint();
                }
                @Override public void focusLost(java.awt.event.FocusEvent event) { repaint(); }
            });
            setBorder(JBUI.Borders.empty(0, 13));
        }

        @Override public Dimension getPreferredSize() {
            return new Dimension(getFontMetrics(getFont()).stringWidth(getText()) + JBUI.scale(28), JBUI.scale(38));
        }

        @Override protected void paintComponent(Graphics g) {
            com.intellij.util.ui.GraphicsUtil.setupAntialiasing(g);
            if (isSelected() || getModel().isRollover()) {
                g.setColor(isSelected() ? Look.SELECTED : Look.HOVER);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            if (isSelected()) {
                g.setColor(Look.ACCENT);
                g.fillRect(0, getHeight() - JBUI.scale(2), getWidth(), JBUI.scale(2));
            }
            if (ring && isFocusOwner()) Look.round(g, 1, 1, getWidth() - 2, getHeight() - 2, null, Look.KEY);
            g.setFont(getFont());
            g.setColor(isSelected() ? Look.TEXT : Look.MUTED);
            var metrics = g.getFontMetrics();
            g.drawString(getText(), (getWidth() - metrics.stringWidth(getText())) / 2,
                    (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
        }
    }
}
