package com.coworkhub.business;
import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.CatalogDtos.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class CatalogServiceImpl implements CatalogService {
    private final LocationRepository locations;
    private final RoomRepository rooms;
    private final EquipmentRepository equipment;
    private final AdditionalServiceRepository additionalServices;
    private final MembershipPlanRepository plans;
    private final MemberRepository members;
    private final BookingRepository bookings;
    private final BookingItemRepository bookingItems;
    public CatalogServiceImpl(LocationRepository locations, RoomRepository rooms, EquipmentRepository equipment, AdditionalServiceRepository additionalServices, MembershipPlanRepository plans, MemberRepository members, BookingRepository bookings, BookingItemRepository bookingItems) {
        this.locations = locations;
        this.rooms = rooms;
        this.equipment = equipment;
        this.additionalServices = additionalServices;
        this.plans = plans;
        this.members = members;
        this.bookings = bookings;
        this.bookingItems = bookingItems;
    }

    @Override
    public List<LocationOutput> listLocation() {
        return (locations.findAll()).stream().map(this::outputLocation).toList();
    }
    @Override
    public LocationOutput getLocation(Long id) { return outputLocation(locations.findById(id).orElseThrow(() -> BusinessException.missing("Location"))); }
    @Override @Transactional
    public LocationOutput createLocation(LocationInput input) { return saveLocation(new Location(), input); }
    @Override @Transactional
    public LocationOutput updateLocation(Long id, LocationInput input) {
        return saveLocation(locations.findById(id).orElseThrow(() -> BusinessException.missing("Location")), input);
    }
    private LocationOutput saveLocation(Location entity, LocationInput input) {
        entity.setName(input.name());
        entity.setCity(input.city());
        entity.setAddress(input.address());
        entity.setOpeningTime(input.openingTime());
        entity.setClosingTime(input.closingTime());
        if (!input.openingTime().isBefore(input.closingTime())) throw new BusinessException(BusinessException.Kind.INVALID, "VALIDATION", "El horario de apertura debe preceder al cierre");
        return outputLocation(locations.saveAndFlush(entity));
    }
    private LocationOutput outputLocation(Location entity) { return new LocationOutput(entity.getId(), entity.getName(), entity.getCity(), entity.getAddress(), entity.getOpeningTime(), entity.getClosingTime()); }
    @Override @Transactional
    public void deleteLocation(Long id) {
        var entity = locations.findById(id).orElseThrow(() -> BusinessException.missing("Location"));
        if (rooms.existsByLocationId(id)) throw BusinessException.conflict("RN-12", "No se puede eliminar un recurso en uso");
        locations.delete(entity);
        locations.flush();
    }

    @Override
    public List<RoomOutput> listRoom(Long sedeId) {
        return (sedeId == null ? rooms.findAll() : rooms.findByLocationId(sedeId)).stream().map(this::outputRoom).toList();
    }
    @Override
    public RoomOutput getRoom(Long id) { return outputRoom(rooms.findById(id).orElseThrow(() -> BusinessException.missing("Room"))); }
    @Override @Transactional
    public RoomOutput createRoom(RoomInput input) { return saveRoom(new Room(), input); }
    @Override @Transactional
    public RoomOutput updateRoom(Long id, RoomInput input) {
        return saveRoom(rooms.findById(id).orElseThrow(() -> BusinessException.missing("Room")), input);
    }
    private RoomOutput saveRoom(Room entity, RoomInput input) {
        entity.setName(input.name());
        entity.setType(input.type());
        entity.setCapacity(input.capacity());
        entity.setHourlyRate(input.hourlyRate());
        entity.setActive(input.active());
        entity.setLocation(locations.findById(input.locationId()).orElseThrow(() -> BusinessException.missing("Sede")));
        Set<Equipment> selected = new LinkedHashSet<>();
        if (input.equipmentIds() != null) for (Long equipmentId : input.equipmentIds()) {
            selected.add(equipment.findById(equipmentId).orElseThrow(() -> BusinessException.missing("Equipamiento")));
        }
        entity.setEquipment(selected);
        return outputRoom(rooms.saveAndFlush(entity));
    }
    private RoomOutput outputRoom(Room entity) { return new RoomOutput(entity.getId(), entity.getName(), entity.getType(), entity.getCapacity(), entity.getHourlyRate(), entity.isActive(), entity.getLocation().getId(), entity.getEquipment().stream().map(Equipment::getId).collect(java.util.stream.Collectors.toSet())); }
    @Override @Transactional
    public void deleteRoom(Long id) {
        var entity = rooms.findById(id).orElseThrow(() -> BusinessException.missing("Room"));
        if (bookings.existsByRoomId(id)) throw BusinessException.conflict("RN-12", "No se puede eliminar un recurso en uso");
        rooms.delete(entity);
        rooms.flush();
    }

    @Override
    public List<EquipmentOutput> listEquipment() {
        return (equipment.findAll()).stream().map(this::outputEquipment).toList();
    }
    @Override
    public EquipmentOutput getEquipment(Long id) { return outputEquipment(equipment.findById(id).orElseThrow(() -> BusinessException.missing("Equipment"))); }
    @Override @Transactional
    public EquipmentOutput createEquipment(EquipmentInput input) { return saveEquipment(new Equipment(), input); }
    @Override @Transactional
    public EquipmentOutput updateEquipment(Long id, EquipmentInput input) {
        return saveEquipment(equipment.findById(id).orElseThrow(() -> BusinessException.missing("Equipment")), input);
    }
    private EquipmentOutput saveEquipment(Equipment entity, EquipmentInput input) {
        entity.setName(input.name());
        
        return outputEquipment(equipment.saveAndFlush(entity));
    }
    private EquipmentOutput outputEquipment(Equipment entity) { return new EquipmentOutput(entity.getId(), entity.getName()); }
    @Override @Transactional
    public void deleteEquipment(Long id) {
        var entity = equipment.findById(id).orElseThrow(() -> BusinessException.missing("Equipment"));
        if (rooms.existsByEquipmentId(id)) throw BusinessException.conflict("RN-12", "No se puede eliminar un recurso en uso");
        equipment.delete(entity);
        equipment.flush();
    }

    @Override
    public List<AdditionalServiceOutput> listAdditionalService() {
        return (additionalServices.findAll()).stream().map(this::outputAdditionalService).toList();
    }
    @Override
    public AdditionalServiceOutput getAdditionalService(Long id) { return outputAdditionalService(additionalServices.findById(id).orElseThrow(() -> BusinessException.missing("AdditionalService"))); }
    @Override @Transactional
    public AdditionalServiceOutput createAdditionalService(AdditionalServiceInput input) { return saveAdditionalService(new AdditionalService(), input); }
    @Override @Transactional
    public AdditionalServiceOutput updateAdditionalService(Long id, AdditionalServiceInput input) {
        return saveAdditionalService(additionalServices.findById(id).orElseThrow(() -> BusinessException.missing("AdditionalService")), input);
    }
    private AdditionalServiceOutput saveAdditionalService(AdditionalService entity, AdditionalServiceInput input) {
        entity.setName(input.name());
        entity.setUnitPrice(input.unitPrice());
        
        return outputAdditionalService(additionalServices.saveAndFlush(entity));
    }
    private AdditionalServiceOutput outputAdditionalService(AdditionalService entity) { return new AdditionalServiceOutput(entity.getId(), entity.getName(), entity.getUnitPrice()); }
    @Override @Transactional
    public void deleteAdditionalService(Long id) {
        var entity = additionalServices.findById(id).orElseThrow(() -> BusinessException.missing("AdditionalService"));
        if (bookingItems.existsByAdditionalServiceId(id)) throw BusinessException.conflict("RN-12", "No se puede eliminar un recurso en uso");
        additionalServices.delete(entity);
        additionalServices.flush();
    }

    @Override
    public List<MembershipPlanOutput> listMembershipPlan() {
        return (plans.findAll()).stream().map(this::outputMembershipPlan).toList();
    }
    @Override
    public MembershipPlanOutput getMembershipPlan(Long id) { return outputMembershipPlan(plans.findById(id).orElseThrow(() -> BusinessException.missing("MembershipPlan"))); }
    @Override @Transactional
    public MembershipPlanOutput createMembershipPlan(MembershipPlanInput input) { return saveMembershipPlan(new MembershipPlan(), input); }
    @Override @Transactional
    public MembershipPlanOutput updateMembershipPlan(Long id, MembershipPlanInput input) {
        return saveMembershipPlan(plans.findById(id).orElseThrow(() -> BusinessException.missing("MembershipPlan")), input);
    }
    private MembershipPlanOutput saveMembershipPlan(MembershipPlan entity, MembershipPlanInput input) {
        entity.setName(input.name());
        entity.setIncludedHoursPerMonth(input.includedHoursPerMonth());
        entity.setOverageDiscount(input.overageDiscount());
        entity.setMaxActiveBookings(input.maxActiveBookings());
        
        return outputMembershipPlan(plans.saveAndFlush(entity));
    }
    private MembershipPlanOutput outputMembershipPlan(MembershipPlan entity) { return new MembershipPlanOutput(entity.getId(), entity.getName(), entity.getIncludedHoursPerMonth(), entity.getOverageDiscount(), entity.getMaxActiveBookings()); }
    @Override @Transactional
    public void deleteMembershipPlan(Long id) {
        var entity = plans.findById(id).orElseThrow(() -> BusinessException.missing("MembershipPlan"));
        if (members.existsByPlanId(id)) throw BusinessException.conflict("RN-12", "No se puede eliminar un recurso en uso");
        plans.delete(entity);
        plans.flush();
    }
}
