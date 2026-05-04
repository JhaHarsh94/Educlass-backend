package Educlass.DataBaseQuery;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
public class meetingTable {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer id;
                            
    @Column(name="roomId",unique=true)
    private Long roomId;
                          
    @Column(name="hostId",length=50)
    private String hostId;

    @Column(name="creationDate")
    private LocalDate creationDate;
    
    @Column(name="creationTime")
    private LocalTime creationTime;

    public meetingTable(){}
    public meetingTable(Long roomId,String hostid){
        this.roomId=roomId;
        this.hostId=hostid;
    }
}
