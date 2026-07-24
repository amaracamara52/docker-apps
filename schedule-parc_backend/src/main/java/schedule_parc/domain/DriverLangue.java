package schedule_parc.domain;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;

@Entity
public class DriverLangue extends  AbstractDomainClass{
    @ManyToOne
    private Langue langue;
    @ManyToOne
    private Driver driver;

    public Langue getLangue() {
        return langue;
    }

    public void setLangue(Langue langue) {
        this.langue = langue;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }
}
