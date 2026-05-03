import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class WeatherDataUtil {
    private static final String DATA_FILE = "weather_data.json";
    private static final String BACKUP_DIR = "backup";
    
    public static List<Weather> readWeatherData() {
        List<Weather> weatherList = new ArrayList<>();
        File file = new File(DATA_FILE);
        
        if (!file.exists()) {
            System.out.println("数据文件不存在，将创建新文件: " + DATA_FILE);
            return weatherList;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            StringBuilder jsonContent = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonContent.append(line);
            }
            
            weatherList = parseJsonToList(jsonContent.toString());
            
        } catch (IOException e) {
            System.err.println("读取数据文件失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return weatherList;
    }
    
    public static boolean writeWeatherData(List<Weather> weatherList) {
        String jsonContent = convertListToJson(weatherList);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {
            writer.write(jsonContent);
            return true;
        } catch (IOException e) {
            System.err.println("写入数据文件失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private static List<Weather> parseJsonToList(String json) {
        List<Weather> weatherList = new ArrayList<>();
        
        if (json == null || json.trim().isEmpty()) {
            return weatherList;
        }
        
        json = json.trim();
        
        if (!json.startsWith("[") || !json.endsWith("]")) {
            return weatherList;
        }
        
        json = json.substring(1, json.length() - 1).trim();
        
        if (json.isEmpty()) {
            return weatherList;
        }
        
        List<String> objectStrs = splitJsonObjects(json);
        
        for (String objStr : objectStrs) {
            Weather weather = parseWeatherObject(objStr);
            if (weather != null) {
                weatherList.add(weather);
            }
        }
        
        return weatherList;
    }
    
    private static List<String> splitJsonObjects(String json) {
        List<String> objects = new ArrayList<>();
        int braceCount = 0;
        int startIndex = -1;
        boolean inString = false;
        
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                inString = !inString;
                continue;
            }
            
            if (inString) continue;
            
            if (c == '{') {
                if (braceCount == 0) {
                    startIndex = i;
                }
                braceCount++;
            } else if (c == '}') {
                braceCount--;
                if (braceCount == 0 && startIndex != -1) {
                    objects.add(json.substring(startIndex, i + 1));
                    startIndex = -1;
                }
            }
        }
        
        return objects;
    }
    
    private static Weather parseWeatherObject(String objStr) {
        if (objStr == null || objStr.isEmpty()) {
            return null;
        }
        
        objStr = objStr.trim();
        if (!objStr.startsWith("{") || !objStr.endsWith("}")) {
            return null;
        }
        
        objStr = objStr.substring(1, objStr.length() - 1).trim();
        
        Weather weather = new Weather();
        
        String[] pairs = splitKeyValuePairs(objStr);
        
        for (String pair : pairs) {
            if (pair == null || pair.trim().isEmpty()) continue;
            
            String[] keyValue = pair.split(":", 2);
            if (keyValue.length != 2) continue;
            
            String key = extractStringValue(keyValue[0].trim());
            String value = keyValue[1].trim();
            
            if ("cityName".equals(key)) {
                weather.setCityName(extractStringValue(value));
            } else if ("temperature".equals(key)) {
                try {
                    weather.setTemperature(Double.parseDouble(value));
                } catch (NumberFormatException e) {
                    weather.setTemperature(0.0);
                }
            } else if ("humidity".equals(key)) {
                try {
                    weather.setHumidity(Double.parseDouble(value));
                } catch (NumberFormatException e) {
                    weather.setHumidity(0.0);
                }
            } else if ("windPower".equals(key)) {
                weather.setWindPower(extractStringValue(value));
            } else if ("weatherCondition".equals(key)) {
                weather.setWeatherCondition(extractStringValue(value));
            } else if ("favorite".equals(key)) {
                weather.setFavorite(Boolean.parseBoolean(value));
            } else if ("forecastThreeDays".equals(key)) {
                weather.setForecastThreeDays(parseStringArray(value));
            }
        }
        
        if (weather.getCityName() == null || weather.getCityName().isEmpty()) {
            return null;
        }
        
        return weather;
    }
    
    private static String[] splitKeyValuePairs(String objStr) {
        List<String> pairs = new ArrayList<>();
        StringBuilder currentPair = new StringBuilder();
        int braceCount = 0;
        int bracketCount = 0;
        boolean inString = false;
        
        for (int i = 0; i < objStr.length(); i++) {
            char c = objStr.charAt(i);
            
            if (c == '"' && (i == 0 || objStr.charAt(i - 1) != '\\')) {
                inString = !inString;
                currentPair.append(c);
                continue;
            }
            
            if (inString) {
                currentPair.append(c);
                continue;
            }
            
            if (c == '{') {
                braceCount++;
                currentPair.append(c);
            } else if (c == '}') {
                braceCount--;
                currentPair.append(c);
            } else if (c == '[') {
                bracketCount++;
                currentPair.append(c);
            } else if (c == ']') {
                bracketCount--;
                currentPair.append(c);
            } else if (c == ',' && braceCount == 0 && bracketCount == 0) {
                pairs.add(currentPair.toString().trim());
                currentPair = new StringBuilder();
            } else {
                currentPair.append(c);
            }
        }
        
        if (currentPair.length() > 0) {
            pairs.add(currentPair.toString().trim());
        }
        
        return pairs.toArray(new String[0]);
    }
    
    private static String extractStringValue(String value) {
        if (value == null) return "";
        value = value.trim();
        
        if (value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
            value = value.replace("\\\"", "\"");
        }
        
        return value;
    }
    
    private static List<String> parseStringArray(String arrayStr) {
        List<String> list = new ArrayList<>();
        
        if (arrayStr == null || arrayStr.trim().isEmpty()) {
            return list;
        }
        
        arrayStr = arrayStr.trim();
        
        if (!arrayStr.startsWith("[") || !arrayStr.endsWith("]")) {
            return list;
        }
        
        arrayStr = arrayStr.substring(1, arrayStr.length() - 1).trim();
        
        if (arrayStr.isEmpty()) {
            return list;
        }
        
        List<String> elements = splitArrayElements(arrayStr);
        
        for (String element : elements) {
            list.add(extractStringValue(element.trim()));
        }
        
        return list;
    }
    
    private static List<String> splitArrayElements(String arrayContent) {
        List<String> elements = new ArrayList<>();
        StringBuilder currentElement = new StringBuilder();
        boolean inString = false;
        
        for (int i = 0; i < arrayContent.length(); i++) {
            char c = arrayContent.charAt(i);
            
            if (c == '"' && (i == 0 || arrayContent.charAt(i - 1) != '\\')) {
                inString = !inString;
                currentElement.append(c);
                continue;
            }
            
            if (inString) {
                currentElement.append(c);
                continue;
            }
            
            if (c == ',') {
                elements.add(currentElement.toString().trim());
                currentElement = new StringBuilder();
            } else {
                currentElement.append(c);
            }
        }
        
        if (currentElement.length() > 0) {
            elements.add(currentElement.toString().trim());
        }
        
        return elements;
    }
    
    private static String convertListToJson(List<Weather> weatherList) {
        if (weatherList == null || weatherList.isEmpty()) {
            return "[]";
        }
        
        StringBuilder json = new StringBuilder();
        json.append("[\n");
        
        for (int i = 0; i < weatherList.size(); i++) {
            Weather weather = weatherList.get(i);
            
            json.append("  {\n");
            json.append("    \"cityName\": \"").append(escapeJson(weather.getCityName())).append("\",\n");
            json.append("    \"temperature\": ").append(weather.getTemperature()).append(",\n");
            json.append("    \"humidity\": ").append(weather.getHumidity()).append(",\n");
            json.append("    \"windPower\": \"").append(escapeJson(weather.getWindPower())).append("\",\n");
            json.append("    \"weatherCondition\": \"").append(escapeJson(weather.getWeatherCondition())).append("\",\n");
            json.append("    \"favorite\": ").append(weather.isFavorite()).append(",\n");
            
            json.append("    \"forecastThreeDays\": [");
            List<String> forecasts = weather.getForecastThreeDays();
            if (forecasts != null && !forecasts.isEmpty()) {
                for (int j = 0; j < forecasts.size(); j++) {
                    if (j > 0) json.append(", ");
                    json.append("\"").append(escapeJson(forecasts.get(j))).append("\"");
                }
            }
            json.append("]\n");
            
            json.append("  }");
            if (i < weatherList.size() - 1) {
                json.append(",");
            }
            json.append("\n");
        }
        
        json.append("]");
        return json.toString();
    }
    
    private static String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
    
    public static String backupData() {
        try {
            File dataFile = new File(DATA_FILE);
            if (!dataFile.exists()) {
                return "数据文件不存在，无法备份";
            }
            
            File backupDir = new File(BACKUP_DIR);
            if (!backupDir.exists()) {
                backupDir.mkdirs();
            }
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String timestamp = sdf.format(new Date());
            String backupFileName = "weather_data_backup_" + timestamp + ".json";
            
            Path sourcePath = Paths.get(DATA_FILE);
            Path targetPath = Paths.get(BACKUP_DIR, backupFileName);
            
            Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
            
            return "备份成功，备份文件: " + targetPath.toString();
            
        } catch (IOException e) {
            e.printStackTrace();
            return "备份失败: " + e.getMessage();
        }
    }
    
    public static List<String> listBackupFiles() {
        List<String> backupFiles = new ArrayList<>();
        
        File backupDir = new File(BACKUP_DIR);
        if (!backupDir.exists() || !backupDir.isDirectory()) {
            return backupFiles;
        }
        
        File[] files = backupDir.listFiles((dir, name) -> 
            name.startsWith("weather_data_backup_") && name.endsWith(".json"));
        
        if (files != null) {
            for (File file : files) {
                backupFiles.add(file.getName());
            }
        }
        
        return backupFiles;
    }
    
    public static String restoreFromBackup(String backupFileName) {
        try {
            File backupFile = new File(BACKUP_DIR, backupFileName);
            if (!backupFile.exists()) {
                return "备份文件不存在: " + backupFileName;
            }
            
            Path sourcePath = backupFile.toPath();
            Path targetPath = Paths.get(DATA_FILE);
            
            Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
            
            return "恢复成功，已从 " + backupFileName + " 恢复数据";
            
        } catch (IOException e) {
            e.printStackTrace();
            return "恢复失败: " + e.getMessage();
        }
    }
    
    public static String getDataFilePath() {
        return new File(DATA_FILE).getAbsolutePath();
    }
    
    public static String getBackupDirPath() {
        return new File(BACKUP_DIR).getAbsolutePath();
    }
}
