package com.library.fx.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MemberModel {
    private Long id;
    private String fullName;
    private String fatherName;
    private String enrollmentNumber;
    private String gender;
    private String department;
    private String course;
    private String year;
    private String semester;
    private String state;
    private String district;
    private String aadhaarId;
    private String email;
    private String role;
    private String phone;
    private String address;
    private String membershipCode;
    private boolean active;
    private long activeLoansCount;
    private BigDecimal unpaidFinesTotal;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }
    public String getEnrollmentNumber() { return enrollmentNumber; }
    public void setEnrollmentNumber(String enrollmentNumber) { this.enrollmentNumber = enrollmentNumber; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getAadhaarId() { return aadhaarId; }
    public void setAadhaarId(String aadhaarId) { this.aadhaarId = aadhaarId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getMembershipCode() { return membershipCode; }
    public void setMembershipCode(String membershipCode) { this.membershipCode = membershipCode; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public long getActiveLoansCount() { return activeLoansCount; }
    public void setActiveLoansCount(long activeLoansCount) { this.activeLoansCount = activeLoansCount; }
    public BigDecimal getUnpaidFinesTotal() { return unpaidFinesTotal; }
    public void setUnpaidFinesTotal(BigDecimal unpaidFinesTotal) { this.unpaidFinesTotal = unpaidFinesTotal; }

    @Override
    public String toString() {
        String code = membershipCode != null ? membershipCode : email;
        String dept = department != null && !department.isBlank() ? " | " + department : "";
        return fullName + " (" + code + dept + ")";
    }
}
