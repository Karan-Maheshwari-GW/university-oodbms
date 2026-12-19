package com.university.oodbms.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "undergraduate_student")
public class UndergraduateStudent extends Student {

    private static final BigDecimal FEE_PER_CREDIT = new BigDecimal("150.00");

    @Column(name = "major", length = 100)
    private String major;

    protected UndergraduateStudent() {
    }

    public UndergraduateStudent(String name, String email, LocalDate dob, Address address,
                                String rollNo, int enrollmentYear, String major) {
        super(name, email, dob, address, rollNo, enrollmentYear);
        this.major = major;
    }

    public void changeMajor(String major) {
        this.major = major;
    }

    @Override
    public String getStudentType() {
        return "UNDERGRADUATE";
    }

    @Override
    public BigDecimal feePerCreditHour() {
        return FEE_PER_CREDIT;
    }

    /** Undergraduate fee = credit hours x 150. */
    @Override
    public BigDecimal calculateFee() {
        return baseTuition();
    }

    @Override
    public Map<String, Object> typeSpecificDetails() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("major", major);
        return m;
    }

    public String getMajor() {
        return major;
    }
}
