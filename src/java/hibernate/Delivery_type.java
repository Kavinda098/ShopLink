
package hibernate;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
@Entity
@Table(name="delivery_type")
public class Delivery_type implements Serializable{
     @Id
    @Column(name="id",nullable=false)
    private int id;
    @Column(name="name",length = 45,nullable = false)
    private String name;
    
    @Column(name="price",nullable = false)
    private Double price;
    
    
    public Delivery_type(){}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
