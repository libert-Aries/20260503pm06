import java.util.ArrayList;
import java.util.List;

public class WeatherService {
    private List<Weather> weatherList;
    
    public WeatherService() {
        this.weatherList = WeatherDataUtil.readWeatherData();
    }
    
    public void reloadData() {
        this.weatherList = WeatherDataUtil.readWeatherData();
    }
    
    public List<Weather> getAllWeathers() {
        return new ArrayList<>(weatherList);
    }
    
    public List<Weather> searchWeatherByCity(String cityName) {
        return CityUtil.fuzzySearchCity(weatherList, cityName);
    }
    
    public Weather getWeatherByExactCityName(String cityName) {
        return CityUtil.exactSearchCity(weatherList, cityName);
    }
    
    public boolean addCity(Weather weather) {
        if (weather == null || weather.getCityName() == null || weather.getCityName().trim().isEmpty()) {
            return false;
        }
        
        if (CityUtil.cityExists(weatherList, weather.getCityName())) {
            return false;
        }
        
        weatherList.add(weather);
        return WeatherDataUtil.writeWeatherData(weatherList);
    }
    
    public boolean addCity(String cityName, double temperature, double humidity, 
                           String windPower, String weatherCondition) {
        if (CityUtil.cityExists(weatherList, cityName)) {
            return false;
        }
        
        Weather weather = new Weather(cityName, temperature, humidity, windPower, weatherCondition);
        weather.setForecastThreeDays(CityUtil.generateThreeDayForecast(temperature));
        
        return addCity(weather);
    }
    
    public boolean deleteCity(String cityName) {
        Weather weather = CityUtil.exactSearchCity(weatherList, cityName);
        
        if (weather == null) {
            return false;
        }
        
        weatherList.remove(weather);
        return WeatherDataUtil.writeWeatherData(weatherList);
    }
    
    public boolean updateCityWeather(String cityName, double temperature, double humidity,
                                      String windPower, String weatherCondition) {
        Weather weather = CityUtil.exactSearchCity(weatherList, cityName);
        
        if (weather == null) {
            return false;
        }
        
        weather.setTemperature(temperature);
        weather.setHumidity(humidity);
        weather.setWindPower(windPower);
        weather.setWeatherCondition(weatherCondition);
        weather.setForecastThreeDays(CityUtil.generateThreeDayForecast(temperature));
        
        return WeatherDataUtil.writeWeatherData(weatherList);
    }
    
    public boolean setFavoriteCity(String cityName, boolean isFavorite) {
        Weather weather = CityUtil.exactSearchCity(weatherList, cityName);
        
        if (weather == null) {
            return false;
        }
        
        weather.setFavorite(isFavorite);
        return WeatherDataUtil.writeWeatherData(weatherList);
    }
    
    public List<Weather> getFavoriteCities() {
        return CityUtil.getFavoriteCities(weatherList);
    }
    
    public List<Weather> sortByTemperature(boolean ascending) {
        return CityUtil.sortByTemperature(weatherList, ascending);
    }
    
    public List<Weather> sortByCityName() {
        return CityUtil.sortByCityName(weatherList);
    }
    
    public String backupData() {
        return WeatherDataUtil.backupData();
    }
    
    public List<String> listBackupFiles() {
        return WeatherDataUtil.listBackupFiles();
    }
    
    public String restoreFromBackup(String backupFileName) {
        String result = WeatherDataUtil.restoreFromBackup(backupFileName);
        if (result.contains("成功")) {
            reloadData();
        }
        return result;
    }
    
    public int getCityCount() {
        return weatherList != null ? weatherList.size() : 0;
    }
    
    public boolean hasCity(String cityName) {
        return CityUtil.cityExists(weatherList, cityName);
    }
    
    public void refreshForecasts() {
        for (Weather weather : weatherList) {
            weather.setForecastThreeDays(CityUtil.generateThreeDayForecast(weather.getTemperature()));
        }
        WeatherDataUtil.writeWeatherData(weatherList);
    }
}
