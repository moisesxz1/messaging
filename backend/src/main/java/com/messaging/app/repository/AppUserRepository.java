package com.messaging.app.repository;

import com.messaging.app.entity.AppUser;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    @Query("""
            SELECT DISTINCT u FROM AppUser u
            JOIN FETCH u.subscribedCategories c
            JOIN FETCH u.preferredChannels
            WHERE LOWER(c.name) = LOWER(:categoryName)
            """)
    List<AppUser> findSubscribersWithChannels(@Param("categoryName") String categoryName);
}
