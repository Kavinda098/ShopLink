
 package hibernate;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import org.hibernate.tuple.GeneratedValueGeneration;

@Entity
@Table(name="quality")
public class Quality implements Serializable{
    @Id
    @Column(name="id",nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name="value",length = 45,nullable = false)
    private String value;
    public Quality(){}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCatergory() {
        return value;
    }

    public void setCatergory(String catergory) {
        this.value = catergory;
    }
}
