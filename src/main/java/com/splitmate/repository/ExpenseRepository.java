package com.splitmate.repository;

import com.splitmate.entity.Expense;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface ExpenseRepository extends JpaRepository<Expense, UUID> {
    @Query("select count(s) > 0 from ExpenseSplit s where s.expense.group.id = :groupId and s.user.id = :userId")
    boolean hasParticipant(UUID groupId, UUID userId);

    @Query("select e.group.id from Expense e where e.id = :id")
    Optional<UUID> groupId(UUID id);

    List<Expense> findByGroupIdOrderByExpenseDateDescIdAsc(UUID group);
}
