import javax.swing.*;
import java.awt.*;
import java.nio.charset.Charset;

public class Main {
    public static void main(String[] args) {
        try {
            System.setProperty("file.encoding", "UTF-8");
            System.setProperty("sun.jnu.encoding", "UTF-8");
            
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            Font chineseFont = new Font("微软雅黑", Font.PLAIN, 13);
            UIManager.put("Label.font", chineseFont);
            UIManager.put("Button.font", chineseFont);
            UIManager.put("TextField.font", chineseFont);
            UIManager.put("TextArea.font", chineseFont);
            UIManager.put("Table.font", chineseFont);
            UIManager.put("TableHeader.font", chineseFont);
            UIManager.put("ComboBox.font", chineseFont);
            UIManager.put("List.font", chineseFont);
            UIManager.put("MenuItem.font", chineseFont);
            UIManager.put("Menu.font", chineseFont);
            UIManager.put("MenuBar.font", chineseFont);
            UIManager.put("OptionPane.font", chineseFont);
            UIManager.put("TitledBorder.font", chineseFont);
            UIManager.put("ToolTip.font", chineseFont);
            
        } catch (Exception e) {
            System.err.println("设置系统外观失败，使用默认外观: " + e.getMessage());
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                WeatherGUI gui = new WeatherGUI();
                gui.showGUI();
            }
        });
    }
}
