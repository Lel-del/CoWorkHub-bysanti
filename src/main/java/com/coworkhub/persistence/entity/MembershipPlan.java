package com.coworkhub.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "membership_plans")
public class MembershipPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal includedHoursPerMonth;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal overageDiscount;

    @Column(nullable = false)
    private int maxActiveBookings;

    @OneToMany(mappedBy = "plan", fetch = FetchType.LAZY)
    private List<Member> members = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getIncludedHoursPerMonth() {
        return includedHoursPerMonth;
    }

    public void setIncludedHoursPerMonth(BigDecimal includedHoursPerMonth) {
        this.includedHoursPerMonth = includedHoursPerMonth;
    }

    public BigDecimal getOverageDiscount() {
        return overageDiscount;
    }

    public void setOverageDiscount(BigDecimal overageDiscount) {
        this.overageDiscount = overageDiscount;
    }

    public int getMaxActiveBookings() {
        return maxActiveBookings;
    }

    public void setMaxActiveBookings(int maxActiveBookings) {
        this.maxActiveBookings = maxActiveBookings;
    }

    public List<Member> getMembers() {
        return members;
    }

    public void setMembers(List<Member> members) {
        this.members = members;
    }
}

