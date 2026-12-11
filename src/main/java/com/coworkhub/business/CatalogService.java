package com.coworkhub.business;
import com.coworkhub.presentation.dto.CatalogDtos.*;
import java.util.List;
public interface CatalogService {
    List<LocationOutput> listLocation();
    LocationOutput getLocation(Long id);
    LocationOutput createLocation(LocationInput input);
    LocationOutput updateLocation(Long id, LocationInput input);
    void deleteLocation(Long id);

    List<RoomOutput> listRoom(Long sedeId);
    RoomOutput getRoom(Long id);
    RoomOutput createRoom(RoomInput input);
    RoomOutput updateRoom(Long id, RoomInput input);
    void deleteRoom(Long id);

    List<EquipmentOutput> listEquipment();
    EquipmentOutput getEquipment(Long id);
    EquipmentOutput createEquipment(EquipmentInput input);
    EquipmentOutput updateEquipment(Long id, EquipmentInput input);
    void deleteEquipment(Long id);

    List<AdditionalServiceOutput> listAdditionalService();
    AdditionalServiceOutput getAdditionalService(Long id);
    AdditionalServiceOutput createAdditionalService(AdditionalServiceInput input);
    AdditionalServiceOutput updateAdditionalService(Long id, AdditionalServiceInput input);
    void deleteAdditionalService(Long id);

    List<MembershipPlanOutput> listMembershipPlan();
    MembershipPlanOutput getMembershipPlan(Long id);
    MembershipPlanOutput createMembershipPlan(MembershipPlanInput input);
    MembershipPlanOutput updateMembershipPlan(Long id, MembershipPlanInput input);
    void deleteMembershipPlan(Long id);
}
