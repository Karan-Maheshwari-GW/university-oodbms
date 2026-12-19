package com.university.oodbms.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "postgraduate_student")
public class PostgraduateStudent extends Student {

    private static final BigDecimal FEE_PER_CREDIT = new BigDecimal("220.00");
    private static final BigDecimal RESEARCH_FEE = new BigDecimal("500.00");

    @Column(name = "thesis_title", length = 200)
    private String thesisTitle;

    /** Object reference to another persistent object (Teacher). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supervisor_oid")
    private Teacher supervisor;

    protected PostgraduateStudent() {
    }

    public PostgraduateStudent(String name, String email, LocalDate dob, Address address,
                               String rollNo, int enrollmentYear, String thesisTitle, Teacher supervisor) {
        super(name, email, dob, address, rollNo, enrollmentYear);
        this.thesisTitle = thesisTitle;
        this.supervisor = supervisor;
    }

    public void updateResearch(String thesisTitle, Teacher supervisor) {
        this.thesisTitle = thesisTitle;
        this.supervisor = supervisor;
    }

    @Override
    public String getStudentType() {
        return "POSTGRADUATE";
    }

    @Override
    public BigDecimal feePerCreditHour() {
        return FEE_PER_CREDIT;
    }

    /** Postgraduate fee = credit hours x 220 + flat research fee of 500. */
    @Override
    public BigDecimal calculateFee() {
        return baseTuition().add(RESEARCH_FEE);
    }

    @Override
    public Map<String, Object> typeSpecificDetails() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("thesisTitle", thesisTitle);
        m.put("supervisorOid", supervisor == null ? null : supervisor.getOid());
        m.put("supervisorName", supervisor == null ? null : supervisor.getName());
        return m;
    }

    public String getThesisTitle() {
        return thesisTitle;
    }

    public Teacher getSupervisor() {
        return supervisor;
    }
}
