
package hibernate;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
@Entity
@Table(name="city")
public class City implements Serializable{
    @Id
    @Column(name="id",nullable=false)
    private int id;
    @Column(name="city_name",length = 45,nullable = false)
    private String city_name;
    
    
    public City(){}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCity_name() {
        return city_name;
    }

    public void setCity_name(String city_name) {
        this.city_name = city_name;
    }
}
