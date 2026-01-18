
package hibernate;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
@Entity
@Table(name="status")
public class Status implements Serializable{
    @Id
    @Column(name="id",nullable=false)
    private int id;
    @Column(name="status",length = 45,nullable = false)
    private String status;
    
    
    public Status(){}


}
