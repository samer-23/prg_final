package hospital.model;

public class VitalSigns {

    private final String bloodPressure;
    private final int heartRate;
    private final double temperatureCelsius;
    private final int oxygenSaturation;

    public VitalSigns(String bloodPressure, int heartRate, double temperatureCelsius, int oxygenSaturation) {

        if (bloodPressure == null || bloodPressure.isBlank()) {
            throw new IllegalArgumentException("Blood pressure is required");
        }

        if (heartRate <= 0) {
            throw new IllegalArgumentException("Heart rate must be positive");
        }

        if (!Double.isFinite(temperatureCelsius) || temperatureCelsius <= 0) {
            throw new IllegalArgumentException("Temperature must be a positive finite value");
        }

        if (oxygenSaturation < 0 || oxygenSaturation > 100) {
            throw new IllegalArgumentException("Oxygen saturation must be between 0 and 100");
        }

        this.bloodPressure = bloodPressure.trim();
        this.heartRate = heartRate;
        this.temperatureCelsius = temperatureCelsius;
        this.oxygenSaturation = oxygenSaturation;
    }

    public String getBloodPressure() {
        return bloodPressure;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public double getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public int getOxygenSaturation() {
        return oxygenSaturation;
    }
}