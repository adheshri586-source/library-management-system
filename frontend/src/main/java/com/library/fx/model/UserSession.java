package com.library.fx.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserSession {
    private String token;
    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private String membershipCode;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getMembershipCode() { return membershipCode; }
    public void setMembershipCode(String membershipCode) { this.membershipCode = membershipCode; }

    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }
    public boolean isLibrarian() { return "LIBRARIAN".equalsIgnoreCase(role); }
    public boolean isStaff() { return isAdmin() || isLibrarian(); }
    public boolean isStudent() { return "STUDENT".equalsIgnoreCase(role); }
    public boolean isFaculty() { return "FACULTY".equalsIgnoreCase(role); }
    public boolean isMember() { return !isStaff(); }
    public boolean isPatron() { return !isStaff(); }
}
