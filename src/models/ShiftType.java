package models;

/**
 * ShiftType model class
 */
public class ShiftType {
    private int shiftId;
    private String shiftCode;
    private String shiftName;
    private String shiftColor;
    private String startTime;
    private String endTime;
    private String description;
    
    public ShiftType() {}
    
    public ShiftType(int shiftId, String shiftCode, String shiftName, String shiftColor) {
        this.shiftId = shiftId;
        this.shiftCode = shiftCode;
        this.shiftName = shiftName;
        this.shiftColor = shiftColor;
    }
    
    // Getters and Setters
    public int getShiftId() {
        return shiftId;
    }
    
    public void setShiftId(int shiftId) {
        this.shiftId = shiftId;
    }
    
    public String getShiftCode() {
        return shiftCode;
    }
    
    public void setShiftCode(String shiftCode) {
        this.shiftCode = shiftCode;
    }
    
    public String getShiftName() {
        return shiftName;
    }
    
    public void setShiftName(String shiftName) {
        this.shiftName = shiftName;
    }
    
    public String getShiftColor() {
        return shiftColor;
    }
    
    public void setShiftColor(String shiftColor) {
        this.shiftColor = shiftColor;
    }
    
    public String getStartTime() {
        return startTime;
    }
    
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
    
    public String getEndTime() {
        return endTime;
    }
    
    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    @Override
    public String toString() {
        return "ShiftType{" +
                "shiftId=" + shiftId +
                ", shiftCode='" + shiftCode + '\'' +
                ", shiftName='" + shiftName + '\'' +
                ", shiftColor='" + shiftColor + '\'' +
                '}';
    }
}

// Made with Bob
