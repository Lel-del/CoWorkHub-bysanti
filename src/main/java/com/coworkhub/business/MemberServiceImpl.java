package com.coworkhub.business;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.MemberDtos.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly=true)
public class MemberServiceImpl implements MemberService {
    private final MemberRepository members;
    private final MembershipPlanRepository plans;
    private final UserAccountRepository accounts;
    private final BookingRepository bookings;
    private final PasswordEncoder encoder;

    public MemberServiceImpl(MemberRepository members, MembershipPlanRepository plans,
                             UserAccountRepository accounts, BookingRepository bookings, PasswordEncoder encoder) {
        this.members=members; this.plans=plans; this.accounts=accounts; this.bookings=bookings; this.encoder=encoder;
    }
    private Member member(Long id) { return members.findById(id).orElseThrow(() -> BusinessException.missing("Miembro")); }
    private MembershipPlan plan(Long id) { return plans.findById(id).orElseThrow(() -> BusinessException.missing("Plan")); }
    private MemberOutput output(Member m) {
        return new MemberOutput(m.getId(),m.getDocumentNumber(),m.getFullName(),m.getEmail(),m.getStatus(),
                m.getPlan().getId(), m.getUserAccount()==null?null:m.getUserAccount().getUsername());
    }
    @Override public List<MemberOutput> list(String name, MemberStatus status) {
        List<Member> data;
        if(name!=null && status!=null) data=members.findByFullNameContainingIgnoreCaseAndStatus(name,status);
        else if(name!=null) data=members.findByFullNameContainingIgnoreCase(name);
        else if(status!=null) data=members.findByStatus(status);
        else data=members.findAll();
        return data.stream().map(this::output).toList();
    }
    @Override public MemberOutput get(Long id) { return output(member(id)); }
    @Override @Transactional public MemberOutput create(CreateMember input) {
        var plan=plan(input.planId());
        if(members.existsByDocumentNumber(input.documentNumber()) || members.existsByEmail(input.email()) || accounts.existsByUsername(input.username()))
            throw BusinessException.conflict("RN-11","Documento, email o usuario duplicado");
        if(input.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)
            throw new BusinessException(BusinessException.Kind.INVALID,"VALIDATION","La contraseña supera 72 bytes");
        var account=new UserAccount();
        account.setUsername(input.username()); account.setPassword(encoder.encode(input.password())); account.setRole(Role.MEMBER);
        var m=new Member();
        m.setDocumentNumber(input.documentNumber()); m.setFullName(input.fullName()); m.setEmail(input.email());
        m.setPlan(plan); m.setStatus(MemberStatus.ACTIVE); m.setUserAccount(accounts.saveAndFlush(account));
        return output(members.saveAndFlush(m));
    }
    @Override @Transactional public MemberOutput update(Long id, UpdateMember input) {
        var m=member(id); m.setFullName(input.fullName()); m.setEmail(input.email()); m.setPlan(plan(input.planId()));
        return output(members.saveAndFlush(m));
    }
    @Override @Transactional public MemberOutput changeStatus(Long id, MemberStatus status) {
        var m=member(id); m.setStatus(status); return output(members.saveAndFlush(m));
    }
    @Override @Transactional public void delete(Long id) {
        var m=member(id);
        if(bookings.existsByMemberId(id)) throw BusinessException.conflict("RN-12","El miembro tiene reservas");
        var account=m.getUserAccount();
        members.delete(m); members.flush();
        if(account!=null) accounts.delete(account);
    }
}

