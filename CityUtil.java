import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class CityUtil {
    
    public static List<Weather> fuzzySearchCity(List<Weather> weatherList, String keyword) {
        List<Weather> result = new ArrayList<>();
        
        if (weatherList == null || weatherList.isEmpty()) {
            return result;
        }
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>(weatherList);
        }
        
        String searchKeyword = keyword.trim().toLowerCase();
        
        for (Weather weather : weatherList) {
            String cityName = weather.getCityName();
            if (cityName != null && cityName.toLowerCase().contains(searchKeyword)) {
                result.add(weather);
            }
        }
        
        return result;
    }
    
    public static Weather exactSearchCity(List<Weather> weatherList, String cityName) {
        if (weatherList == null || weatherList.isEmpty()) {
            return null;
        }
        
        if (cityName == null || cityName.trim().isEmpty()) {
            return null;
        }
        
        String searchName = cityName.trim();
        
        for (Weather weather : weatherList) {
            if (searchName.equals(weather.getCityName())) {
                return weather;
            }
        }
        
        return null;
    }
    
    public static boolean cityExists(List<Weather> weatherList, String cityName) {
        return exactSearchCity(weatherList, cityName) != null;
    }
    
    public static List<Weather> sortByTemperature(List<Weather> weatherList, boolean ascending) {
        List<Weather> sortedList = new ArrayList<>();
        
        if (weatherList == null || weatherList.isEmpty()) {
            return sortedList;
        }
        
        sortedList.addAll(weatherList);
        
        Collections.sort(sortedList, new Comparator<Weather>() {
            @Override
            public int compare(Weather w1, Weather w2) {
                if (ascending) {
                    return Double.compare(w1.getTemperature(), w2.getTemperature());
                } else {
                    return Double.compare(w2.getTemperature(), w1.getTemperature());
                }
            }
        });
        
        return sortedList;
    }
    
    public static List<Weather> sortByCityName(List<Weather> weatherList) {
        List<Weather> sortedList = new ArrayList<>();
        
        if (weatherList == null || weatherList.isEmpty()) {
            return sortedList;
        }
        
        sortedList.addAll(weatherList);
        
        Collections.sort(sortedList, new Comparator<Weather>() {
            @Override
            public int compare(Weather w1, Weather w2) {
                if (w1.getCityName() == null && w2.getCityName() == null) {
                    return 0;
                }
                if (w1.getCityName() == null) {
                    return -1;
                }
                if (w2.getCityName() == null) {
                    return 1;
                }
                return w1.getCityName().compareTo(w2.getCityName());
            }
        });
        
        return sortedList;
    }
    
    public static List<Weather> getFavoriteCities(List<Weather> weatherList) {
        List<Weather> favorites = new ArrayList<>();
        
        if (weatherList == null || weatherList.isEmpty()) {
            return favorites;
        }
        
        for (Weather weather : weatherList) {
            if (weather.isFavorite()) {
                favorites.add(weather);
            }
        }
        
        return favorites;
    }
    
    public static String generateRandomForecast(double baseTemp) {
        String[] conditions = {"晴", "多云", "阴", "小雨", "中雨", "大雨", "雷阵雨", "小雪", "中雪", "大雪", "雾"};
        String[] winds = {"无持续风向", "东北风", "东风", "东南风", "南风", "西南风", "西风", "西北风", "北风"};
        String[] windLevels = {"微风", "1级", "2级", "3级", "4级", "5级", "6级"};
        
        String condition = conditions[(int)(Math.random() * conditions.length)];
        String wind = winds[(int)(Math.random() * winds.length)] + " " + windLevels[(int)(Math.random() * windLevels.length)];
        
        double tempVariation = (Math.random() - 0.5) * 10;
        double highTemp = Math.round((baseTemp + tempVariation + 3) * 10.0) / 10.0;
        double lowTemp = Math.round((baseTemp + tempVariation - 3) * 10.0) / 10.0;
        
        return condition + " " + wind + " " + (int)lowTemp + "°C ~ " + (int)highTemp + "°C";
    }
    
    public static List<String> generateThreeDayForecast(double baseTemp) {
        List<String> forecasts = new ArrayList<>();
        
        for (int i = 0; i < 3; i++) {
            double dayTemp = baseTemp + (Math.random() - 0.5) * 5;
            forecasts.add(generateRandomForecast(dayTemp));
        }
        
        return forecasts;
    }
}
