package models;

import java.sql.Timestamp;

/**
 * Member model class
 */
public class Member {
    private int memberId;
    private int teamId;
    private String memberName;
    private String email;
    private String phone;
    private boolean isActive;
    private Timestamp createdAt;
    private String teamName; // For joined queries
    
    public Member() {}
    
    public Member(int memberId, int teamId, String memberName, String email, String phone) {
        this.memberId = memberId;
        this.teamId = teamId;
        this.memberName = memberName;
        this.email = email;
        this.phone = phone;
        this.isActive = true;
    }
    
    // Getters and Setters
    public int getMemberId() {
        return memberId;
    }
    
    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }
    
    public int getTeamId() {
        return teamId;
    }
    
    public void setTeamId(int teamId) {
        this.teamId = teamId;
    }
    
    public String getMemberName() {
        return memberName;
    }
    
    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getTeamName() {
        return teamName;
    }
    
    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }
    
    @Override
    public String toString() {
        return "Member{" +
                "memberId=" + memberId +
                ", teamId=" + teamId +
                ", memberName='" + memberName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", teamName='" + teamName + '\'' +
                '}';
    }
}

// Made with Bob
