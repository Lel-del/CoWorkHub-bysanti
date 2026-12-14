package com.coworkhub.business;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.BookingDtos.*;
import com.coworkhub.presentation.dto.CatalogDtos.RoomOutput;
import com.coworkhub.presentation.dto.MemberDtos.Consumption;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly=true)
public class BookingServiceImpl implements BookingService {
    private static final Set<BookingStatus> ACTIVE=EnumSet.of(BookingStatus.PENDING,BookingStatus.CONFIRMED);
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final MemberRepository members;
    private final AdditionalServiceRepository services;
    private final LocationRepository locations;
    private final Clock clock;

    public BookingServiceImpl(BookingRepository bookings,RoomRepository rooms,MemberRepository members,
        AdditionalServiceRepository services,LocationRepository locations,Clock clock) {
        this.bookings=bookings; this.rooms=rooms; this.members=members; this.services=services; this.locations=locations; this.clock=clock;
    }
    private Booking booking(Long id) { return bookings.findById(id).orElseThrow(()->BusinessException.missing("Reserva")); }
    private Member member(Long id) { return members.findById(id).orElseThrow(()->BusinessException.missing("Miembro")); }
    private Booking locked(Long id) { return bookings.lockById(id).orElseThrow(()->BusinessException.missing("Reserva")); }
    private BookingOutput output(Booking b) {
        return new BookingOutput(b.getId(),b.getRoom().getId(),b.getMember().getId(),b.getStartTime(),b.getEndTime(),b.getAttendees(),
            b.getStatus(),b.getRoomCost(),b.getServicesCost(),b.getTotalCost(),b.getCancellationFee(),
            b.getItems().stream().map(i->new ItemOutput(i.getId(),i.getAdditionalService().getId(),i.getQuantity(),i.getAppliedUnitPrice())).toList());
    }
    private void append(Booking b,ServiceInput input) {
        var s=services.findById(input.serviceId()).orElseThrow(()->BusinessException.missing("Servicio adicional"));
        var item=new BookingItem(); item.setAdditionalService(s); item.setQuantity(input.quantity()); item.setAppliedUnitPrice(s.getUnitPrice()); b.addItem(item);
    }
    private void totals(Booking b) {
        var cost=b.getItems().stream().map(i->i.getAppliedUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
            .reduce(BigDecimal.ZERO,BigDecimal::add);
        b.setServicesCost(cost); b.setTotalCost(b.getRoomCost().add(cost));
    }
    @Override @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingOutput create(BookingInput input) {
        var m=members.lockById(input.memberId()).orElseThrow(()->BusinessException.missing("Miembro"));
        var room=rooms.lockById(input.roomId()).orElseThrow(()->BusinessException.missing("Sala"));
        var now=LocalDateTime.now(clock);
        BookingRules.validateInterval(input.startTime(),input.endTime(),room.getLocation().getOpeningTime(),room.getLocation().getClosingTime(),now);
        if(!room.isActive() || input.attendees()>room.getCapacity()) throw BusinessException.conflict("RN-04","Sala inactiva o capacidad insuficiente");
        if(m.getStatus()!=MemberStatus.ACTIVE) throw BusinessException.conflict("RN-05","El miembro está suspendido");
        if(bookings.existsByRoomIdAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(room.getId(),ACTIVE,input.endTime(),input.startTime()))
            throw BusinessException.conflict("RN-01","La sala ya está reservada en ese horario");
        if(bookings.countByMemberIdAndStatusInAndStartTimeGreaterThan(m.getId(),ACTIVE,now)>=m.getPlan().getMaxActiveBookings())
            throw BusinessException.conflict("RN-06","El miembro alcanzó el límite de reservas activas");
        var b=new Booking(); b.setMember(m); b.setRoom(room); b.setStartTime(input.startTime()); b.setEndTime(input.endTime()); b.setAttendees(input.attendees());
        var usage=consumption(m.getId(),YearMonth.from(input.startTime()));
        b.setRoomCost(BookingRules.roomCost(BookingRules.hours(input.startTime(),input.endTime()),usage.remainingHours(),room.getHourlyRate(),m.getPlan().getOverageDiscount()));
        if(input.services()!=null) input.services().forEach(s->append(b,s));
        totals(b); return output(bookings.saveAndFlush(b));
    }
    @Override public BookingOutput get(Long id) { return output(booking(id)); }
    @Override public List<BookingOutput> list(Long memberId,Long roomId,LocalDate date,BookingStatus status) {
        List<Booking> result;
        if(memberId!=null) result=bookings.findByMemberId(memberId);
        else if(roomId!=null && date!=null) result=bookings.findByRoomIdAndStartTimeGreaterThanEqualAndStartTimeLessThan(roomId,date.atStartOfDay(),date.plusDays(1).atStartOfDay());
        else if(status!=null) result=bookings.findByStatus(status);
        else throw new BusinessException(BusinessException.Kind.INVALID,"VALIDATION","Indique miembroId, salaId y fecha, o estado");
        return result.stream().filter(b->status==null || b.getStatus()==status).map(this::output).toList();
    }
    private void pending(Booking b) {
        if(b.getStatus()!=BookingStatus.PENDING) throw BusinessException.conflict("RN-10","Solo se modifican servicios de reservas pendientes");
    }
    @Override @Transactional public BookingOutput addService(Long id,ServiceInput input) {
        var b=locked(id); pending(b); append(b,input); totals(b); return output(bookings.saveAndFlush(b));
    }
    @Override @Transactional public BookingOutput removeService(Long id,Long serviceId) {
        var b=locked(id); pending(b);
        if(!b.getItems().removeIf(i->i.getAdditionalService().getId().equals(serviceId))) throw BusinessException.missing("Servicio en la reserva");
        totals(b); return output(bookings.saveAndFlush(b));
    }
    @Override @Transactional public BookingOutput transition(Long id,BookingStatus status) {
        var b=locked(id); BookingRules.validateTransition(b.getStatus(),status);
        if(status==BookingStatus.CANCELLED) b.setCancellationFee(BookingRules.cancellationFee(b.getStartTime(),LocalDateTime.now(clock),b.getRoomCost()));
        b.setStatus(status); return output(bookings.saveAndFlush(b));
    }
    @Override public Consumption consumption(Long memberId,YearMonth month) {
        var m=member(memberId);
        var used=bookings.findByMemberIdAndStartTimeGreaterThanEqualAndStartTimeLessThan(memberId,month.atDay(1).atStartOfDay(),month.plusMonths(1).atDay(1).atStartOfDay())
            // RN-08: solo la cancelacion con 24 h o mas devuelve las horas (fee = 0); la tardia conserva el consumo.
            .stream().filter(b->b.getStatus()!=BookingStatus.CANCELLED || b.getCancellationFee().compareTo(BigDecimal.ZERO)>0).map(b->BookingRules.hours(b.getStartTime(),b.getEndTime())).reduce(BigDecimal.ZERO,BigDecimal::add);
        var included=m.getPlan().getIncludedHoursPerMonth();
        return new Consumption(month,included,used,included.subtract(used).max(BigDecimal.ZERO),used.subtract(included).max(BigDecimal.ZERO));
    }
    @Override public List<RoomOutput> available(Long locationId,LocalDate date,LocalTime start,LocalTime end,Integer capacity,Set<Long> equipment) {
        var location=locations.findById(locationId).orElseThrow(()->BusinessException.missing("Sede"));
        var from=date.atTime(start); var to=date.atTime(end);
        BookingRules.validateInterval(from,to,location.getOpeningTime(),location.getClosingTime(),LocalDateTime.now(clock));
        var occupied=bookings.findOccupiedRoomIds(locationId,ACTIVE,from,to);
        return rooms.findByLocationId(locationId).stream().filter(Room::isActive)
            .filter(r->capacity==null || r.getCapacity()>=capacity).filter(r->!occupied.contains(r.getId()))
            .map(r->new RoomOutput(r.getId(),r.getName(),r.getType(),r.getCapacity(),r.getHourlyRate(),r.isActive(),locationId,
                    r.getEquipment().stream().map(Equipment::getId).collect(Collectors.toSet())))
            .filter(r->equipment==null || r.equipmentIds().containsAll(equipment)).toList();
    }
}
