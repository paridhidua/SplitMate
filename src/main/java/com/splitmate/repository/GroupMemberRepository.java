package com.splitmate.repository;

import com.splitmate.entity.GroupMember;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface GroupMemberRepository extends JpaRepository<GroupMember, UUID> {
    Optional<GroupMember> findByGroupIdAndUserId(UUID groupId, UUID userId);

    @Query("select count(a) > 0 from GroupMember a, GroupMember b where a.group = b.group and a.user.id = :actor and b.user.id = :target")
    boolean shareGroup(UUID actor, UUID target);
}
