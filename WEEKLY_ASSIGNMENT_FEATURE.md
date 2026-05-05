# Weekly Shift Assignment Feature

## Overview
The Weekly Shift Assignment feature allows you to assign the same shift to a team member for multiple consecutive days, with an option to automatically skip weekends (Saturday and Sunday).

## How to Use

### Step 1: Load the Roster
1. Select a month from the "Select Month" dropdown
2. Click "Load Roster" to display the current roster

### Step 2: Open Weekly Assignment
1. Click the **"📅 Weekly Assignment"** button in the roster controls panel
2. A modal dialog will open with the weekly assignment form

### Step 3: Configure the Assignment
Fill in the following fields:

1. **Select Member**: Choose the team member from the dropdown
   - Members are listed with their team names for easy identification
   - Example: "John Doe (Engineering Team)"

2. **Select Shift**: Choose the shift type to assign
   - All available shifts are shown with their codes and timings
   - Example: "FS - First Shift (07:30 - 16:40)"

3. **Start Date**: Select the first day of the assignment period
   - Use the date picker to choose the date
   - Default: Current Monday

4. **End Date**: Select the last day of the assignment period
   - Use the date picker to choose the date
   - Default: Current Friday

5. **Weekdays Only**: Check this option to skip weekends
   - ✅ Checked (default): Only Monday-Friday will be assigned
   - ☐ Unchecked: All days including weekends will be assigned

### Step 4: Assign Shifts
1. Review your selections
2. Click **"✅ Assign Shifts"** button
3. Confirm the assignment in the popup dialog
4. Wait for the assignment to complete
5. The roster will automatically refresh to show the new assignments

## Use Cases

### Example 1: Standard Work Week
**Scenario**: Assign First Shift to John for the entire week (Mon-Fri)
- Member: John Doe
- Shift: FS - First Shift (07:30 - 16:40)
- Start Date: 2026-04-21 (Monday)
- End Date: 2026-04-25 (Friday)
- Weekdays Only: ✅ Checked
- **Result**: 5 shifts assigned (Monday through Friday)

### Example 2: Two-Week Assignment
**Scenario**: Assign Second Shift to Sarah for two weeks
- Member: Sarah Smith
- Shift: SS - Second Shift (10:30 - 19:30)
- Start Date: 2026-04-21 (Monday)
- End Date: 2026-05-02 (Friday)
- Weekdays Only: ✅ Checked
- **Result**: 10 shifts assigned (2 weeks × 5 weekdays)

### Example 3: Including Weekends
**Scenario**: Assign Third Shift to Mike for a full week including weekends
- Member: Mike Johnson
- Shift: TS - Third Shift (13:00 - 22:30)
- Start Date: 2026-04-21 (Monday)
- End Date: 2026-04-27 (Sunday)
- Weekdays Only: ☐ Unchecked
- **Result**: 7 shifts assigned (all 7 days)

### Example 4: Single Day Assignment
**Scenario**: Assign a shift for just one day
- Member: Any member
- Shift: Any shift
- Start Date: 2026-04-21
- End Date: 2026-04-21
- Weekdays Only: Either option
- **Result**: 1 shift assigned

## Features

### Automatic Weekend Skipping
When "Weekdays Only" is checked:
- Saturday (day 6) is automatically skipped
- Sunday (day 0) is automatically skipped
- Only Monday through Friday are assigned

### Validation
The system validates:
- ✅ Member is selected
- ✅ Shift is selected
- ✅ Start date is provided
- ✅ End date is provided
- ✅ Start date is before or equal to end date
- ✅ At least one valid date exists in the range

### Confirmation
Before assigning:
- A confirmation dialog shows the summary
- Example: "Assign First Shift to John Doe for 5 day(s)?"
- Click OK to proceed or Cancel to abort

### Success Feedback
After assignment:
- Success message shows number of shifts assigned
- Example: "Successfully assigned 5 shifts"
- Roster automatically refreshes to show changes
- If some assignments fail, you'll see: "Assigned 4 shifts, 1 failed"

## Benefits

1. **Time Saving**: Assign multiple days at once instead of clicking each day individually
2. **Consistency**: Ensure the same shift is assigned across multiple days
3. **Flexibility**: Choose custom date ranges and include/exclude weekends
4. **Error Reduction**: Less manual clicking reduces mistakes
5. **Efficiency**: Perfect for planning regular work schedules

## Tips

1. **Planning Ahead**: Use this feature at the start of each month to plan regular schedules
2. **Bulk Updates**: Quickly update multiple days when someone's schedule changes
3. **Weekend Coverage**: Uncheck "Weekdays Only" when assigning weekend shifts
4. **Overlapping Assignments**: New assignments will overwrite existing ones for the same dates
5. **Manual Override**: You can still click individual days to change specific assignments

## Technical Details

- **Backend**: Uses existing single-day assignment API endpoint
- **Processing**: Assignments are made sequentially for each date
- **Error Handling**: If one date fails, others continue processing
- **Performance**: Optimized for up to 31 days (full month)
- **Compatibility**: Works with all existing shift types and team members

## Troubleshooting

### Issue: "Please load a roster first"
**Solution**: Select a month and click "Load Roster" before opening weekly assignment

### Issue: "No valid dates in the selected range"
**Solution**: 
- Check that start date is before end date
- If "Weekdays Only" is checked, ensure the range includes at least one weekday

### Issue: Some shifts failed to assign
**Solution**:
- Check if the member already has conflicting assignments
- Verify the dates are within the loaded roster month
- Try assigning failed dates individually to see specific error

### Issue: Modal doesn't open
**Solution**:
- Ensure roster is loaded first
- Refresh the page and try again
- Check browser console for errors

## Future Enhancements

Potential improvements for future versions:
- Bulk assignment for multiple members at once
- Template-based scheduling (e.g., "Rotating 3-shift pattern")
- Copy previous week's schedule
- Import schedules from CSV/Excel
- Recurring patterns (e.g., "Every Monday for 3 months")

## Support

For issues or questions:
1. Check this documentation first
2. Review the main README.md file
3. Check browser console for error messages
4. Contact your system administrator

---

**Last Updated**: April 22, 2026
**Feature Version**: 1.0
**Compatible With**: TSE Roster Management System v1.0+
