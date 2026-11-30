package com.library.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private Jwt jwt = new Jwt();
    private Seed seed = new Seed();

    public Jwt getJwt() { return jwt; }
    public void setJwt(Jwt jwt) { this.jwt = jwt; }
    public Seed getSeed() { return seed; }
    public void setSeed(Seed seed) { this.seed = seed; }

    public static class Jwt {
        private String secret;
        private long expirationMs = 86400000L;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public long getExpirationMs() { return expirationMs; }
        public void setExpirationMs(long expirationMs) { this.expirationMs = expirationMs; }
    }

    public static class Seed {
        private boolean enabled = true;
        private String adminPassword = "admin123";
        private String librarianPassword = "librarian123";
        private String studentPassword = "student123";
        private String facultyPassword = "faculty123";
        private String memberPassword = "member123";

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getAdminPassword() { return adminPassword; }
        public void setAdminPassword(String adminPassword) { this.adminPassword = adminPassword; }
        public String getLibrarianPassword() { return librarianPassword; }
        public void setLibrarianPassword(String librarianPassword) { this.librarianPassword = librarianPassword; }
        public String getStudentPassword() { return studentPassword; }
        public void setStudentPassword(String studentPassword) { this.studentPassword = studentPassword; }
        public String getFacultyPassword() { return facultyPassword; }
        public void setFacultyPassword(String facultyPassword) { this.facultyPassword = facultyPassword; }
        public String getMemberPassword() { return memberPassword; }
        public void setMemberPassword(String memberPassword) { this.memberPassword = memberPassword; }
    }
}
