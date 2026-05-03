import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Weather implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String cityName;
    private double temperature;
    private double humidity;
    private String windPower;
    private String weatherCondition;
    private boolean isFavorite;
    private List<String> forecastThreeDays;
    
    public Weather() {
        this.forecastThreeDays = new ArrayList<>();
    }
    
    public Weather(String cityName, double temperature, double humidity, 
                   String windPower, String weatherCondition) {
        this.cityName = cityName;
        this.temperature = temperature;
        this.humidity = humidity;
        this.windPower = windPower;
        this.weatherCondition = weatherCondition;
        this.isFavorite = false;
        this.forecastThreeDays = new ArrayList<>();
    }
    
    public Weather(String cityName, double temperature, double humidity, 
                   String windPower, String weatherCondition, boolean isFavorite,
                   List<String> forecastThreeDays) {
        this.cityName = cityName;
        this.temperature = temperature;
        this.humidity = humidity;
        this.windPower = windPower;
        this.weatherCondition = weatherCondition;
        this.isFavorite = isFavorite;
        this.forecastThreeDays = forecastThreeDays != null ? forecastThreeDays : new ArrayList<>();
    }
    
    public String getCityName() {
        return cityName;
    }
    
    public void setCityName(String cityName) {
        this.cityName = cityName;
    }
    
    public double getTemperature() {
        return temperature;
    }
    
    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }
    
    public double getHumidity() {
        return humidity;
    }
    
    public void setHumidity(double humidity) {
        this.humidity = humidity;
    }
    
    public String getWindPower() {
        return windPower;
    }
    
    public void setWindPower(String windPower) {
        this.windPower = windPower;
    }
    
    public String getWeatherCondition() {
        return weatherCondition;
    }
    
    public void setWeatherCondition(String weatherCondition) {
        this.weatherCondition = weatherCondition;
    }
    
    public boolean isFavorite() {
        return isFavorite;
    }
    
    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }
    
    public List<String> getForecastThreeDays() {
        return forecastThreeDays;
    }
    
    public void setForecastThreeDays(List<String> forecastThreeDays) {
        this.forecastThreeDays = forecastThreeDays;
    }
    
    public void addForecast(String forecast) {
        if (this.forecastThreeDays == null) {
            this.forecastThreeDays = new ArrayList<>();
        }
        this.forecastThreeDays.add(forecast);
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("城市: ").append(cityName);
        if (isFavorite) {
            sb.append(" [★常用]");
        }
        sb.append("\n温度: ").append(temperature).append("°C");
        sb.append("\n湿度: ").append(humidity).append("%");
        sb.append("\n风力: ").append(windPower);
        sb.append("\n天气状况: ").append(weatherCondition);
        
        if (forecastThreeDays != null && !forecastThreeDays.isEmpty()) {
            sb.append("\n未来3天预测:");
            for (int i = 0; i < forecastThreeDays.size(); i++) {
                sb.append("\n  第").append(i + 1).append("天: ").append(forecastThreeDays.get(i));
            }
        }
        return sb.toString();
    }
}
