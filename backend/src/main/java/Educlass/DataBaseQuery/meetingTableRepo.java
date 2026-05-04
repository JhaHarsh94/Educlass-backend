package Educlass.DataBaseQuery;

import java.beans.Transient;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface meetingTableRepo extends JpaRepository<meetingTable,Integer> {
    @Modifying
    @Transactional
    @Query(value="insert into meetingtable(roomId,hostId) values(:m,:n)",nativeQuery=true)
    public void insertIntoMeetingTable(@Param("m") long a,@Param("n") String b);

    @Query(value="select * from meetingtable where roomId=:m ",nativeQuery=true)
    public meetingTable findByRoomId(@Param("m") long a);

    @Query(value="select * from meetingtable where hostId=:m",nativeQuery=true)
    public List<meetingTable> allPreviousMeetings(@Param("m") String email);
}
