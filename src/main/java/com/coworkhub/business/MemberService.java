package com.coworkhub.business;

import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.presentation.dto.MemberDtos.*;
import java.util.List;

public interface MemberService {
    List<MemberOutput> list(String name, MemberStatus status);
    MemberOutput get(Long id);
    MemberOutput create(CreateMember input);
    MemberOutput update(Long id, UpdateMember input);
    MemberOutput changeStatus(Long id, MemberStatus status);
    void delete(Long id);
}
