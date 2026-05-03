import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class WeatherGUI extends JFrame {
    private WeatherService weatherService;
    
    private JTextField searchField;
    private JButton searchButton;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JTextArea detailArea;
    private JPanel favoritePanel;
    
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton setFavoriteButton;
    private JButton sortAscButton;
    private JButton sortDescButton;
    private JButton sortByNameButton;
    private JButton refreshButton;
    private JButton backupButton;
    private JButton restoreButton;
    private JButton showAllButton;
    private JButton showFavoriteButton;
    
    private static final Font FONT_MS_YAHEI_PLAIN_12 = new Font("微软雅黑", Font.PLAIN, 12);
    private static final Font FONT_MS_YAHEI_PLAIN_13 = new Font("微软雅黑", Font.PLAIN, 13);
    private static final Font FONT_MS_YAHEI_PLAIN_14 = new Font("微软雅黑", Font.PLAIN, 14);
    private static final Font FONT_MS_YAHEI_BOLD_13 = new Font("微软雅黑", Font.BOLD, 13);
    private static final Font FONT_MS_YAHEI_BOLD_20 = new Font("微软雅黑", Font.BOLD, 20);
    
    private static final String[] TABLE_COLUMNS = {"城市", "温度(°C)", "湿度(%)", "风力", "天气", "常用"};
    
    public WeatherGUI() {
        weatherService = new WeatherService();
        initializeGUI();
        loadAllData();
    }
    
    private TitledBorder createTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(title);
        border.setTitleFont(FONT_MS_YAHEI_PLAIN_13);
        return border;
    }
    
    private void initializeGUI() {
        setTitle("简易天气查询工具");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = createCenterPanel();
        add(centerPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
        
        JMenuBar menuBar = createMenuBar();
        setJMenuBar(menuBar);
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
    }
    
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("简易天气查询工具", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 100, 200));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JLabel searchLabel = new JLabel("城市查询:");
        searchField = new JTextField(20);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        searchButton = new JButton("查询");
        searchButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        searchButton.setBackground(new Color(100, 180, 255));
        searchButton.setForeground(Color.WHITE);
        
        showAllButton = new JButton("显示全部");
        showAllButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        showFavoriteButton = new JButton("显示常用");
        showFavoriteButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        showFavoriteButton.setBackground(new Color(255, 200, 100));
        
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);
        searchPanel.add(showFavoriteButton);
        
        panel.add(searchPanel, BorderLayout.CENTER);
        
        favoritePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        favoritePanel.setBorder(createTitledBorder("常用城市"));
        updateFavoriteButtons();
        panel.add(favoritePanel, BorderLayout.SOUTH);
        
        searchButton.addActionListener(e -> performSearch());
        searchField.addActionListener(e -> performSearch());
        showAllButton.addActionListener(e -> loadAllData());
        showFavoriteButton.addActionListener(e -> loadFavoriteData());
        
        return panel;
    }
    
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(5, 10, 5, 10));
        
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(createTitledBorder("城市天气列表"));
        
        tableModel = new DefaultTableModel(TABLE_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        resultTable = new JTable(tableModel);
        resultTable.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        resultTable.setRowHeight(25);
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        resultTable.getTableHeader().setBackground(new Color(240, 240, 255));
        
        resultTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        resultTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        resultTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        resultTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        resultTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        resultTable.getColumnModel().getColumn(5).setPreferredWidth(50);
        
        JScrollPane tableScrollPane = new JScrollPane(resultTable);
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);
        
        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBorder(createTitledBorder("详细信息（含未来3天预测）"));
        detailPanel.setPreferredSize(new Dimension(900, 180));
        
        detailArea = new JTextArea();
        detailArea.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        detailArea.setEditable(false);
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        detailArea.setBackground(new Color(250, 250, 255));
        
        JScrollPane detailScrollPane = new JScrollPane(detailArea);
        detailPanel.add(detailScrollPane, BorderLayout.CENTER);
        
        resultTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = resultTable.getSelectedRow();
                if (selectedRow >= 0) {
                    String cityName = (String) tableModel.getValueAt(selectedRow, 0);
                    showCityDetail(cityName);
                }
            }
        });
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tablePanel, detailPanel);
        splitPane.setDividerLocation(350);
        splitPane.setResizeWeight(0.6);
        
        panel.add(splitPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBorder(new EmptyBorder(5, 10, 10, 10));
        
        addButton = new JButton("添加城市");
        addButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        addButton.setBackground(new Color(100, 200, 100));
        addButton.setForeground(Color.WHITE);
        
        editButton = new JButton("编辑城市");
        editButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        editButton.setBackground(new Color(100, 180, 200));
        editButton.setForeground(Color.WHITE);
        
        deleteButton = new JButton("删除城市");
        deleteButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        deleteButton.setBackground(new Color(200, 100, 100));
        deleteButton.setForeground(Color.WHITE);
        
        setFavoriteButton = new JButton("设为常用");
        setFavoriteButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        setFavoriteButton.setBackground(new Color(255, 180, 100));
        
        sortAscButton = new JButton("温度升序");
        sortAscButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        
        sortDescButton = new JButton("温度降序");
        sortDescButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        
        sortByNameButton = new JButton("按城市名");
        sortByNameButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        
        refreshButton = new JButton("刷新预测");
        refreshButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        refreshButton.setBackground(new Color(150, 200, 200));
        
        backupButton = new JButton("备份数据");
        backupButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        backupButton.setBackground(new Color(100, 150, 200));
        
        restoreButton = new JButton("恢复数据");
        restoreButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        restoreButton.setBackground(new Color(180, 150, 200));
        
        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(setFavoriteButton);
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(sortAscButton);
        panel.add(sortDescButton);
        panel.add(sortByNameButton);
        panel.add(refreshButton);
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(backupButton);
        panel.add(restoreButton);
        
        addButton.addActionListener(e -> showAddCityDialog());
        editButton.addActionListener(e -> editSelectedCity());
        deleteButton.addActionListener(e -> deleteSelectedCity());
        setFavoriteButton.addActionListener(e -> toggleFavorite());
        sortAscButton.addActionListener(e -> sortByTemperature(true));
        sortDescButton.addActionListener(e -> sortByTemperature(false));
        sortByNameButton.addActionListener(e -> sortByCityName());
        refreshButton.addActionListener(e -> refreshForecasts());
        backupButton.addActionListener(e -> performBackup());
        restoreButton.addActionListener(e -> showRestoreDialog());
        
        return panel;
    }
    
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("文件(F)");
        fileMenu.setMnemonic('F');
        
        JMenuItem refreshItem = new JMenuItem("刷新数据", 'R');
        JMenuItem backupItem = new JMenuItem("备份数据", 'B');
        JMenuItem restoreItem = new JMenuItem("恢复数据", 'R');
        JMenuItem exitItem = new JMenuItem("退出", 'X');
        
        refreshItem.addActionListener(e -> loadAllData());
        backupItem.addActionListener(e -> performBackup());
        restoreItem.addActionListener(e -> showRestoreDialog());
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
        fileMenu.add(backupItem);
        fileMenu.add(restoreItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        JMenu helpMenu = new JMenu("帮助(H)");
        helpMenu.setMnemonic('H');
        
        JMenuItem aboutItem = new JMenuItem("关于", 'A');
        aboutItem.addActionListener(e -> showAboutDialog());
        
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        
        return menuBar;
    }
    
    private void performSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadAllData();
            return;
        }
        
        List<Weather> results = weatherService.searchWeatherByCity(keyword);
        updateTableData(results);
        
        if (results.isEmpty()) {
            detailArea.setText("未找到包含 \"" + keyword + "\" 的城市");
        }
    }
    
    private void loadAllData() {
        List<Weather> weathers = weatherService.getAllWeathers();
        updateTableData(weathers);
        searchField.setText("");
        detailArea.setText("当前共 " + weathers.size() + " 个城市数据");
    }
    
    private void loadFavoriteData() {
        List<Weather> favorites = weatherService.getFavoriteCities();
        updateTableData(favorites);
        detailArea.setText("常用城市共 " + favorites.size() + " 个");
    }
    
    private void updateTableData(List<Weather> weathers) {
        tableModel.setRowCount(0);
        
        for (Weather weather : weathers) {
            Object[] row = {
                weather.getCityName(),
                weather.getTemperature(),
                weather.getHumidity(),
                weather.getWindPower(),
                weather.getWeatherCondition(),
                weather.isFavorite() ? "★" : ""
            };
            tableModel.addRow(row);
        }
    }
    
    private void showCityDetail(String cityName) {
        Weather weather = weatherService.getWeatherByExactCityName(cityName);
        if (weather == null) {
            detailArea.setText("未找到城市: " + cityName);
            return;
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("城市: ").append(weather.getCityName());
        if (weather.isFavorite()) {
            sb.append("  [★ 常用城市]");
        }
        sb.append("\n\n");
        sb.append("当前天气:\n");
        sb.append("  温度: ").append(weather.getTemperature()).append("°C\n");
        sb.append("  湿度: ").append(weather.getHumidity()).append("%\n");
        sb.append("  风力: ").append(weather.getWindPower()).append("\n");
        sb.append("  天气状况: ").append(weather.getWeatherCondition()).append("\n\n");
        
        List<String> forecasts = weather.getForecastThreeDays();
        if (forecasts != null && !forecasts.isEmpty()) {
            sb.append("未来3天预测:\n");
            for (int i = 0; i < forecasts.size(); i++) {
                sb.append("  第").append(i + 1).append("天: ").append(forecasts.get(i)).append("\n");
            }
        }
        
        detailArea.setText(sb.toString());
    }
    
    private void updateFavoriteButtons() {
        favoritePanel.removeAll();
        
        List<Weather> favorites = weatherService.getFavoriteCities();
        
        if (favorites.isEmpty()) {
            JLabel label = new JLabel("暂无常用城市，选中城市后点击\"设为常用\"添加");
            label.setForeground(Color.GRAY);
            favoritePanel.add(label);
        } else {
            for (Weather weather : favorites) {
                JButton btn = new JButton(weather.getCityName());
                btn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                btn.setBackground(new Color(255, 240, 200));
                
                btn.addActionListener(e -> {
                    searchField.setText(weather.getCityName());
                    performSearch();
                    for (int i = 0; i < tableModel.getRowCount(); i++) {
                        if (tableModel.getValueAt(i, 0).equals(weather.getCityName())) {
                            resultTable.setRowSelectionInterval(i, i);
                            showCityDetail(weather.getCityName());
                            break;
                        }
                    }
                });
                
                favoritePanel.add(btn);
            }
        }
        
        favoritePanel.revalidate();
        favoritePanel.repaint();
    }
    
    private void showAddCityDialog() {
        JDialog dialog = new JDialog(this, "添加城市", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel nameLabel = new JLabel("城市名称:");
        JTextField nameField = new JTextField(20);
        
        JLabel tempLabel = new JLabel("温度(°C):");
        JTextField tempField = new JTextField(20);
        
        JLabel humidLabel = new JLabel("湿度(%):");
        JTextField humidField = new JTextField(20);
        
        JLabel windLabel = new JLabel("风力:");
        JTextField windField = new JTextField(20);
        
        JLabel conditionLabel = new JLabel("天气状况:");
        JComboBox<String> conditionCombo = new JComboBox<>(
            new String[]{"晴", "多云", "阴", "小雨", "中雨", "大雨", "雷阵雨", "小雪", "中雪", "大雪", "雾"}
        );
        
        JButton okButton = new JButton("确定");
        JButton cancelButton = new JButton("取消");
        
        gbc.gridx = 0; gbc.gridy = 0; dialog.add(nameLabel, gbc);
        gbc.gridx = 1; dialog.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; dialog.add(tempLabel, gbc);
        gbc.gridx = 1; dialog.add(tempField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; dialog.add(humidLabel, gbc);
        gbc.gridx = 1; dialog.add(humidField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; dialog.add(windLabel, gbc);
        gbc.gridx = 1; dialog.add(windField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; dialog.add(conditionLabel, gbc);
        gbc.gridx = 1; dialog.add(conditionCombo, gbc);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.add(okButton);
        btnPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        dialog.add(btnPanel, gbc);
        
        okButton.addActionListener(e -> {
            String cityName = nameField.getText().trim();
            String tempStr = tempField.getText().trim();
            String humidStr = humidField.getText().trim();
            String windPower = windField.getText().trim();
            String condition = (String) conditionCombo.getSelectedItem();
            
            if (cityName.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "城市名称不能为空!", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (weatherService.hasCity(cityName)) {
                JOptionPane.showMessageDialog(dialog, "该城市已存在!", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            double temperature, humidity;
            
            try {
                temperature = Double.parseDouble(tempStr);
                if (temperature < -100 || temperature > 100) {
                    JOptionPane.showMessageDialog(dialog, "温度范围应在 -100°C 到 100°C 之间!", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "温度格式不正确!", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                humidity = Double.parseDouble(humidStr);
                if (humidity < 0 || humidity > 100) {
                    JOptionPane.showMessageDialog(dialog, "湿度范围应在 0% 到 100% 之间!", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "湿度格式不正确!", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (windPower.isEmpty()) {
                windPower = "微风";
            }
            
            boolean success = weatherService.addCity(cityName, temperature, humidity, windPower, condition);
            
            if (success) {
                JOptionPane.showMessageDialog(dialog, "城市添加成功!", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadAllData();
                updateFavoriteButtons();
            } else {
                JOptionPane.showMessageDialog(dialog, "添加失败，请重试!", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }
    
    private void deleteSelectedCity() {
        int selectedRow = resultTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的城市!", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String cityName = (String) tableModel.getValueAt(selectedRow, 0);
        
        int option = JOptionPane.showConfirmDialog(this, 
            "确定要删除城市 \"" + cityName + "\" 吗?", 
            "确认删除", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (option == JOptionPane.YES_OPTION) {
            boolean success = weatherService.deleteCity(cityName);
            if (success) {
                JOptionPane.showMessageDialog(this, "删除成功!", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadAllData();
                updateFavoriteButtons();
                detailArea.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "删除失败!", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void toggleFavorite() {
        int selectedRow = resultTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择城市!", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String cityName = (String) tableModel.getValueAt(selectedRow, 0);
        Weather weather = weatherService.getWeatherByExactCityName(cityName);
        
        if (weather == null) return;
        
        boolean newStatus = !weather.isFavorite();
        boolean success = weatherService.setFavoriteCity(cityName, newStatus);
        
        if (success) {
            String msg = newStatus ? "已设为常用城市!" : "已取消常用城市!";
            JOptionPane.showMessageDialog(this, msg, "成功", JOptionPane.INFORMATION_MESSAGE);
            loadAllData();
            updateFavoriteButtons();
            showCityDetail(cityName);
        }
    }
    
    private void sortByTemperature(boolean ascending) {
        List<Weather> sorted = weatherService.sortByTemperature(ascending);
        updateTableData(sorted);
        String order = ascending ? "升序" : "降序";
        detailArea.setText("已按温度" + order + "排序，共 " + sorted.size() + " 个城市");
    }
    
    private void sortByCityName() {
        List<Weather> sorted = weatherService.sortByCityName();
        updateTableData(sorted);
        detailArea.setText("已按城市名称排序，共 " + sorted.size() + " 个城市");
    }
    
    private void editSelectedCity() {
        int selectedRow = resultTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要编辑的城市!", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String cityName = (String) tableModel.getValueAt(selectedRow, 0);
        Weather weather = weatherService.getWeatherByExactCityName(cityName);
        
        if (weather == null) {
            JOptionPane.showMessageDialog(this, "城市数据不存在!", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        showEditCityDialog(weather);
    }
    
    private void showEditCityDialog(final Weather weather) {
        JDialog dialog = new JDialog(this, "编辑城市天气", true);
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel nameLabel = new JLabel("城市名称:");
        JTextField nameField = new JTextField(20);
        nameField.setText(weather.getCityName());
        nameField.setEditable(false);
        nameField.setForeground(Color.GRAY);
        
        JLabel tempLabel = new JLabel("温度(°C):");
        JTextField tempField = new JTextField(20);
        tempField.setText(String.valueOf(weather.getTemperature()));
        
        JLabel humidLabel = new JLabel("湿度(%):");
        JTextField humidField = new JTextField(20);
        humidField.setText(String.valueOf(weather.getHumidity()));
        
        JLabel windLabel = new JLabel("风力:");
        JTextField windField = new JTextField(20);
        windField.setText(weather.getWindPower());
        
        JLabel conditionLabel = new JLabel("天气状况:");
        JComboBox<String> conditionCombo = new JComboBox<>(
            new String[]{"晴", "多云", "阴", "小雨", "中雨", "大雨", "雷阵雨", "小雪", "中雪", "大雪", "雾"}
        );
        conditionCombo.setSelectedItem(weather.getWeatherCondition());
        
        JButton okButton = new JButton("确定");
        JButton cancelButton = new JButton("取消");
        
        gbc.gridx = 0; gbc.gridy = 0; dialog.add(nameLabel, gbc);
        gbc.gridx = 1; dialog.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; dialog.add(tempLabel, gbc);
        gbc.gridx = 1; dialog.add(tempField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; dialog.add(humidLabel, gbc);
        gbc.gridx = 1; dialog.add(humidField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; dialog.add(windLabel, gbc);
        gbc.gridx = 1; dialog.add(windField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; dialog.add(conditionLabel, gbc);
        gbc.gridx = 1; dialog.add(conditionCombo, gbc);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.add(okButton);
        btnPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        dialog.add(btnPanel, gbc);
        
        okButton.addActionListener(e -> {
            String tempStr = tempField.getText().trim();
            String humidStr = humidField.getText().trim();
            String windPower = windField.getText().trim();
            String condition = (String) conditionCombo.getSelectedItem();
            
            double temperature, humidity;
            
            try {
                temperature = Double.parseDouble(tempStr);
                if (temperature < -100 || temperature > 100) {
                    JOptionPane.showMessageDialog(dialog, "温度范围应在 -100°C 到 100°C 之间!", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "温度格式不正确!", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                humidity = Double.parseDouble(humidStr);
                if (humidity < 0 || humidity > 100) {
                    JOptionPane.showMessageDialog(dialog, "湿度范围应在 0% 到 100% 之间!", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "湿度格式不正确!", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (windPower.isEmpty()) {
                windPower = "微风";
            }
            
            boolean success = weatherService.updateCityWeather(
                weather.getCityName(), temperature, humidity, windPower, condition);
            
            if (success) {
                JOptionPane.showMessageDialog(dialog, "城市天气更新成功!", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadAllData();
                showCityDetail(weather.getCityName());
            } else {
                JOptionPane.showMessageDialog(dialog, "更新失败，请重试!", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }
    
    private void refreshForecasts() {
        int option = JOptionPane.showConfirmDialog(this, 
            "确定要刷新所有城市的未来3天预测吗?", 
            "确认刷新", 
            JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            weatherService.refreshForecasts();
            loadAllData();
            JOptionPane.showMessageDialog(this, "预测数据已刷新!", "成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void performBackup() {
        String result = weatherService.backupData();
        if (result.contains("成功")) {
            JOptionPane.showMessageDialog(this, result, "备份成功", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, result, "备份失败", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showRestoreDialog() {
        List<String> backups = weatherService.listBackupFiles();
        
        if (backups.isEmpty()) {
            JOptionPane.showMessageDialog(this, "没有找到备份文件!", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JDialog dialog = new JDialog(this, "选择备份文件恢复", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));
        
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JLabel label = new JLabel("选择要恢复的备份文件:");
        listPanel.add(label, BorderLayout.NORTH);
        
        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (String backup : backups) {
            listModel.addElement(backup);
        }
        
        JList<String> backupList = new JList<>(listModel);
        backupList.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        backupList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(backupList);
        listPanel.add(scrollPane, BorderLayout.CENTER);
        
        dialog.add(listPanel, BorderLayout.CENTER);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton restoreBtn = new JButton("恢复");
        JButton cancelBtn = new JButton("取消");
        
        btnPanel.add(restoreBtn);
        btnPanel.add(cancelBtn);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        
        restoreBtn.addActionListener(e -> {
            String selected = backupList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(dialog, "请选择一个备份文件!", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int option = JOptionPane.showConfirmDialog(dialog, 
                "恢复将覆盖当前数据，确定继续吗?", 
                "确认恢复", 
                JOptionPane.YES_NO_OPTION);
            
            if (option == JOptionPane.YES_OPTION) {
                String result = weatherService.restoreFromBackup(selected);
                if (result.contains("成功")) {
                    JOptionPane.showMessageDialog(dialog, result, "恢复成功", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadAllData();
                    updateFavoriteButtons();
                } else {
                    JOptionPane.showMessageDialog(dialog, result, "恢复失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }
    
    private void showAboutDialog() {
        String aboutMsg = "简易天气查询工具 v1.0\n\n" +
            "功能说明:\n" +
            "• 支持城市天气查询（模糊查询）\n" +
            "• 支持城市添加/删除\n" +
            "• 支持设置常用城市快速查询\n" +
            "• 支持按温度排序\n" +
            "• 显示未来3天预测（本地预设）\n" +
            "• 支持数据备份与恢复\n\n" +
            "数据文件: " + WeatherDataUtil.getDataFilePath() + "\n" +
            "备份目录: " + WeatherDataUtil.getBackupDirPath();
        
        JOptionPane.showMessageDialog(this, aboutMsg, "关于", JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void showGUI() {
        setVisible(true);
    }
}
