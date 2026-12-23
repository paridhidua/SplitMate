package com.splitmate.repository;

import com.splitmate.entity.Settlement;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface SettlementRepository extends JpaRepository<Settlement, UUID> {
    Page<Settlement> findByGroupIdOrderByCreatedAtDescIdAsc(UUID group, Pageable page);
}
