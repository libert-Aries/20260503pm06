import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.Enumeration;

public class Main {
    
    public static final Font FONT_PLAIN_12 = new Font("微软雅黑", Font.PLAIN, 12);
    public static final Font FONT_PLAIN_13 = new Font("微软雅黑", Font.PLAIN, 13);
    public static final Font FONT_PLAIN_14 = new Font("微软雅黑", Font.PLAIN, 14);
    public static final Font FONT_BOLD_13 = new Font("微软雅黑", Font.BOLD, 13);
    public static final Font FONT_BOLD_20 = new Font("微软雅黑", Font.BOLD, 20);
    
    public static void main(String[] args) {
        try {
            System.setProperty("file.encoding", "UTF-8");
            System.setProperty("sun.jnu.encoding", "UTF-8");
            System.setProperty("awt.useSystemAAFontSettings", "on");
            System.setProperty("swing.aatext", "true");
            
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            initChineseFonts();
            
        } catch (Exception e) {
            System.err.println("设置系统外观失败，使用默认外观: " + e.getMessage());
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                WeatherGUI gui = new WeatherGUI();
                gui.showGUI();
            }
        });
    }
    
    private static void initChineseFonts() {
        Font font12 = FONT_PLAIN_12;
        Font font13 = FONT_PLAIN_13;
        Font font14 = FONT_PLAIN_14;
        Font bold13 = FONT_BOLD_13;
        
        UIManager.put("Label.font", font13);
        UIManager.put("Label.foreground", Color.BLACK);
        
        UIManager.put("Button.font", font13);
        UIManager.put("ToggleButton.font", font13);
        UIManager.put("RadioButton.font", font13);
        UIManager.put("CheckBox.font", font13);
        
        UIManager.put("TextField.font", font13);
        UIManager.put("PasswordField.font", font13);
        UIManager.put("TextArea.font", font13);
        UIManager.put("TextPane.font", font13);
        UIManager.put("EditorPane.font", font13);
        UIManager.put("FormattedTextField.font", font13);
        
        UIManager.put("Table.font", font13);
        UIManager.put("TableHeader.font", bold13);
        
        UIManager.put("ComboBox.font", font13);
        UIManager.put("List.font", font13);
        
        UIManager.put("Menu.font", font13);
        UIManager.put("MenuBar.font", font13);
        UIManager.put("MenuItem.font", font13);
        UIManager.put("PopupMenu.font", font13);
        UIManager.put("CheckBoxMenuItem.font", font13);
        UIManager.put("RadioButtonMenuItem.font", font13);
        
        UIManager.put("OptionPane.font", font13);
        UIManager.put("OptionPane.messageFont", font13);
        UIManager.put("OptionPane.buttonFont", font14);
        
        UIManager.put("TitledBorder.font", font13);
        UIManager.put("TitledBorder.titleColor", Color.BLACK);
        
        UIManager.put("ToolTip.font", font12);
        UIManager.put("TabbedPane.font", font13);
        UIManager.put("Spinner.font", font13);
        UIManager.put("Tree.font", font13);
        UIManager.put("ToolBar.font", font13);
        UIManager.put("ProgressBar.font", font13);
        UIManager.put("ColorChooser.font", font13);
        UIManager.put("FileChooser.font", font13);
        
        UIManager.put("InternalFrame.titleFont", bold13);
        UIManager.put("DesktopIcon.font", font13);
        
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof javax.swing.plaf.FontUIResource) {
                UIManager.put(key, font13);
            }
        }
    }
    
    public static void setFontRecursive(Container container, Font font) {
        for (Component component : container.getComponents()) {
            component.setFont(font);
            if (component instanceof Container) {
                setFontRecursive((Container) component, font);
            }
        }
    }
}
