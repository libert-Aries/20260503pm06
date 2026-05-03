import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("设置系统外观失败，使用默认外观");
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
