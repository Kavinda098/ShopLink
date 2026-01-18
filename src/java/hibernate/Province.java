
package hibernate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="province")
public class Province {
      @Id
    @Column(name="id",nullable=false)
    private int id;
    @Column(name="province_name",length = 45,nullable = false)
    private String province_name;
    
    
    public Province(){}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCity_name() {
        return province_name;
    }

    public void setCity_name(String city_name) {
        this.province_name = city_name;
    }
}
