package models;

import java.sql.Timestamp;

/**
 * Team model class
 */
public class Team {
    private int teamId;
    private String teamName;
    private String description;
    private Timestamp createdAt;
    
    public Team() {}
    
    public Team(int teamId, String teamName, String description, Timestamp createdAt) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.description = description;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public int getTeamId() {
        return teamId;
    }
    
    public void setTeamId(int teamId) {
        this.teamId = teamId;
    }
    
    public String getTeamName() {
        return teamName;
    }
    
    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return "Team{" +
                "teamId=" + teamId +
                ", teamName='" + teamName + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}

// Made with Bob
