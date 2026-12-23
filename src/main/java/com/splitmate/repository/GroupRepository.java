package com.splitmate.repository;

import com.splitmate.entity.Group;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface GroupRepository extends JpaRepository<Group, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from Group g where g.id = :id")
    Optional<Group> lockById(UUID id);

    @Query("select m.group from GroupMember m where m.user.id = :user order by m.joinedAt, m.id")
    List<Group> forUser(UUID user);
}
