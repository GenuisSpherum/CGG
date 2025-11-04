package com.vertex.ui;

import com.vertex.model.Model;
import com.vertex.model.Vector3f;
import com.vertex.service.VertexRemovalService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashSet;
import java.util.Set;

public class MainWindow extends JFrame {
    private Model currentModel;
    private VertexRemovalService removalService;
    private JList<String> vertexList;
    private DefaultListModel<String> vertexListModel;
    private JList<String> polygonList;
    private DefaultListModel<String> polygonListModel;
    private JTextArea logArea;
    private JLabel statusLabel;

    private Set<Integer> selectedVertices = new HashSet<>();

    public MainWindow() {
        removalService = new VertexRemovalService();
        currentModel = createSampleModel();

        initUI();
        updateUI();
    }

    private void initUI() {
        setTitle("Удаление вершин (3 таск 5 вариант)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 750);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        mainPanel.add(createTopPanel(), BorderLayout.NORTH);
        mainPanel.add(createCenterPanel(), BorderLayout.CENTER);
        mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        JButton loadBtn = new JButton("Загрузить модель");
        loadBtn.addActionListener(e -> loadModel());

        JButton saveBtn = new JButton("Сохранить модель");
        saveBtn.addActionListener(e -> saveModel());

        JButton createSampleBtn = new JButton("Создать тестовую модель");
        createSampleBtn.addActionListener(e -> {
            currentModel = createSampleModel();
            selectedVertices.clear();
            updateUI();
            log("Создана тестовая модель\n");
        });

        buttonPanel.add(loadBtn);
        buttonPanel.add(saveBtn);
        buttonPanel.add(createSampleBtn);

        statusLabel = new JLabel("Удалятор готов");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        statusLabel.setBorder(new EmptyBorder(5, 10, 5, 0));

        panel.add(buttonPanel, BorderLayout.WEST);
        panel.add(statusLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));
        panel.add(createVertexPanel());
        panel.add(createPolygonPanel());
        return panel;
    }

    private JPanel createVertexPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Вершины (v)",
                0, 0,
                new Font("Arial", Font.BOLD, 14)
        ));

        vertexListModel = new DefaultListModel<>();
        vertexList = new JList<>(vertexListModel);
        vertexList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        vertexList.setFont(new Font("Monospaced", Font.PLAIN, 12));

        vertexList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectedVertices();
            }
        });

        JScrollPane scrollPane = new JScrollPane(vertexList);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        JButton removeBtn = new JButton("Удалить выбранные вершины");
        removeBtn.setFocusPainted(false);
        removeBtn.addActionListener(e -> removeSelectedVertices());

        JButton clearBtn = new JButton("Снять выделение");
        clearBtn.addActionListener(e -> {
            vertexList.clearSelection();
            selectedVertices.clear();
            updateUI();
        });

        buttonPanel.add(removeBtn);
        buttonPanel.add(clearBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createPolygonPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Полигоны (f)",
                0, 0,
                new Font("Arial", Font.BOLD, 14)
        ));

        polygonListModel = new DefaultListModel<>();
        polygonList = new JList<>(polygonListModel);
        polygonList.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(polygonList);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        JLabel logLabel = new JLabel("Лог");
        logLabel.setFont(new Font("Arial", Font.BOLD, 12));

        logArea = new JTextArea(8, 50);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(logArea);

        JButton clearLogBtn = new JButton("Очистить");
        clearLogBtn.addActionListener(e -> logArea.setText(""));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(logLabel, BorderLayout.WEST);
        topPanel.add(clearLogBtn, BorderLayout.EAST);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void updateSelectedVertices() {
        selectedVertices.clear();
        int[] selected = vertexList.getSelectedIndices();
        for (int idx : selected) {
            selectedVertices.add(idx);
        }
        updatePolygonList();
    }

    private void removeSelectedVertices() {
        if (selectedVertices.isEmpty()) {
            showMessage("Ошибка", "Выберите хотя бы одну вершину для удаления",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                String.format("Вы уверены, что хотите удалить %d вершин(ы)?\n" +
                                "Все связанные полигоны также будут удалены.",
                        selectedVertices.size()),
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            VertexRemovalService.RemovalResult result = removalService.removeVertices(currentModel, selectedVertices);

            log(String.format(
                    "Операция завершена:\n" +
                            "  - Удалено вершин: %d\n" +
                            "  - Удалено полигонов: %d\n" +
                            "  - Осталось вершин: %d\n" +
                            "  - Осталось полигонов: %d\n\n",
                    result.removedVertices,
                    result.removedPolygons,
                    result.remainingVertices,
                    result.remainingPolygons
            ));

            selectedVertices.clear();
            updateUI();

            statusLabel.setText(String.format(
                    "Удалено: %d вершин, %d полигонов",
                    result.removedVertices,
                    result.removedPolygons
            ));

        } catch (Exception ex) {
            showMessage("Ошибка",
                    "Не удалось удалить вершины:\n" + ex.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
            log("Ошибка: " + ex.getMessage() + "\n\n");
            ex.printStackTrace();
        }
    }

    private void updateUI() {
        updateVertexList();
        updatePolygonList();
    }

    private void updateVertexList() {
        vertexListModel.clear();

        for (int i = 0; i < currentModel.vertices.size(); i++) {
            Vector3f v = currentModel.vertices.get(i);
            String item = String.format("v #%d: (%.2f, %.2f, %.2f)",
                    i, v.x, v.y, v.z);
            vertexListModel.addElement(item);
        }
    }

    private void updatePolygonList() {
        polygonListModel.clear();

        for (int i = 0; i < currentModel.polygons.size(); i++) {
            com.vertex.model.Polygon p = currentModel.polygons.get(i);

            boolean willBeDeleted = p.getVertexIndices().stream()
                    .anyMatch(idx -> selectedVertices.contains(idx));

            String prefix = willBeDeleted ? "X " : "   ";
            String item = String.format("%s f #%d: %s", prefix, i, p.getVertexIndices());
            polygonListModel.addElement(item);
        }
    }

    private void log(String message) {
        logArea.append(message);
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void showMessage(String title, String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    private void loadModel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Загрузить модель");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "OBJ файлы", "obj"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            log("Без ObjWriter не работает!!!\n");
            showMessage("Информация",
                    "soon...",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void saveModel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Сохранить модель");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "OBJ файлы", "obj"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            showMessage("Информация",
                    "soon...",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private Model createSampleModel() {
        Model model = new Model();

        model.vertices.add(new Vector3f(1.0f, 2.0f, 0.5f));
        model.vertices.add(new Vector3f(-1.0f, 1.5f, 0.0f));
        model.vertices.add(new Vector3f(0.5f, -1.0f, 1.0f));
        model.vertices.add(new Vector3f(2.0f, 0.0f, -0.5f));
        model.vertices.add(new Vector3f(0.0f, 0.0f, 0.0f));

        model.polygons.add(createPolygon(0, 1, 2));
        model.polygons.add(createPolygon(0, 2, 3));
        model.polygons.add(createPolygon(1, 2, 4));
        model.polygons.add(createPolygon(2, 3, 4));

        return model;
    }

    private com.vertex.model.Polygon createPolygon(int... indices) {
        com.vertex.model.Polygon p = new com.vertex.model.Polygon();
        for (int idx : indices) {
            p.addVertexIndex(idx);
        }
        return p;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}