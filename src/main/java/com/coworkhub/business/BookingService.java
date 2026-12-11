package com.coworkhub.business;

import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.presentation.dto.BookingDtos.*;
import com.coworkhub.presentation.dto.CatalogDtos.RoomOutput;
import com.coworkhub.presentation.dto.MemberDtos.Consumption;
import java.time.*;
import java.util.*;

public interface BookingService {
    BookingOutput create(BookingInput input);
    BookingOutput get(Long id);
    List<BookingOutput> list(Long memberId,Long roomId,LocalDate date,BookingStatus status);
    BookingOutput addService(Long id,ServiceInput input);
    BookingOutput removeService(Long id,Long serviceId);
    BookingOutput transition(Long id,BookingStatus status);
    Consumption consumption(Long memberId,YearMonth month);
    List<RoomOutput> available(Long locationId,LocalDate date,LocalTime start,LocalTime end,Integer capacity,Set<Long> equipment);
}
