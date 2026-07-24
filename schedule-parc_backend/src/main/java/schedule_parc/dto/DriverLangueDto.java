package schedule_parc.dto;

public class DriverLangueDto {
    private String uuid;
    private String langue;
    private String uuidLangue;
    private String uuidDriver;
    private String driver;

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getLangue() {
        return langue;
    }

    public void setLangue(String langue) {
        this.langue = langue;
    }

    public String getUuidLangue() {
        return uuidLangue;
    }

    public void setUuidLangue(String uuidLangue) {
        this.uuidLangue = uuidLangue;
    }

    public String getUuidDriver() {
        return uuidDriver;
    }

    public void setUuidDriver(String uuidDriver) {
        this.uuidDriver = uuidDriver;
    }

    public String getDriver() {
        return driver;
    }

    public void setDriver(String driver) {
        this.driver = driver;
    }
}
