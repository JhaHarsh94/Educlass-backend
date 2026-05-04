package Educlass;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepo extends JpaRepository<User,Long> {
    @Query(value="Select * from user where username=:m",nativeQuery=true)
    public User getUserByUserName(@Param("m") String userName);
}
