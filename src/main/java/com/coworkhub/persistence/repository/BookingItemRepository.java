package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.*;

public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {
    boolean existsByAdditionalServiceId(Long additionalServiceId);
}

