package com.splitmate.repository;

import com.splitmate.entity.Balance;
import com.splitmate.entity.Group;
import com.splitmate.entity.User;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface BalanceRepository extends JpaRepository<Balance, UUID> {
    Optional<Balance> findByGroupAndUserAndOtherUser(Group group, User user, User otherUser);

    List<Balance> findByGroupId(UUID group);

    @Query("select b from Balance b where b.group.id = :groupId and (b.user.id = :member or b.otherUser.id = :member)")
    List<Balance> involving(UUID groupId, UUID member);
}
