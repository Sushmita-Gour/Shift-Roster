// Roster Management Module

let currentMonth = '';
let shiftTypes = [];
let members = [];
let rosterData = {};
let allTeams = [];

// Load teams for roster filter
async function loadTeamsForRoster() {
    try {
        const role = localStorage.getItem('role');
        const userTeamId = localStorage.getItem('teamId');
        
        allTeams = await API.getTeams();
        const select = document.getElementById('rosterTeam');
        select.innerHTML = '';
        
        // Show all teams option for both admin and regular users
        const allOption = document.createElement('option');
        allOption.value = '';
        allOption.textContent = 'All Teams';
        select.appendChild(allOption);
        
        // Add all teams to dropdown for both admin and regular users
        allTeams.forEach(team => {
            const option = document.createElement('option');
            option.value = team.teamId;
            option.textContent = team.teamName;
            select.appendChild(option);
        });
        
        // For regular users, pre-select their team but keep dropdown enabled
        if (role !== 'admin' && userTeamId) {
            select.value = userTeamId;
        }
    } catch (error) {
        console.error('Error loading teams for roster:', error);
    }
}

// Load only current user's shifts
async function loadMyShifts() {
    const monthInput = document.getElementById('rosterMonth').value;
    if (!monthInput) {
        showToast('Please select a month', 'warning');
        return;
    }

    const userId = parseInt(localStorage.getItem('userId'));
    if (!userId) {
        showToast('User information not found', 'error');
        return;
    }

    currentMonth = monthInput;
    const [year, month] = monthInput.split('-');
    const daysInMonth = new Date(year, month, 0).getDate();
    
    const startDate = `${year}-${month}-01`;
    const endDate = `${year}-${month}-${daysInMonth}`;

    try {
        // Load data including leaves
        const [roster, shifts, mems, leaves] = await Promise.all([
            API.getRoster(startDate, endDate),
            API.getShiftTypes(),
            API.getMembers(),
            API.getLeaves()
        ]);

        shiftTypes = shifts;
        
        // Filter to only show current user's member profile
        members = mems.filter(m => m.userId === userId);
        
        if (members.length === 0) {
            showToast('No member profile found for your account', 'warning');
            return;
        }
        
        // Process roster data
        rosterData = {};
        roster.forEach(entry => {
            const key = `${entry.memberId}-${entry.shiftDate}`;
            rosterData[key] = entry;
        });

        // Find the "L" (Leave) shift type
        const leaveShift = shifts.find(s => s.shiftCode === 'L');
        
        // Process leaves and add them to roster (overriding any existing shifts)
        if (leaveShift) {
            leaves.forEach(leave => {
                // Only process leaves for current user's member
                if (!members.find(m => m.memberId === leave.memberId)) {
                    return;
                }
                
                // Parse dates as local dates (YYYY-MM-DD format)
                const leaveStartParts = leave.startDate.split('-');
                const leaveEndParts = leave.endDate.split('-');
                const leaveStart = new Date(leaveStartParts[0], leaveStartParts[1] - 1, leaveStartParts[2]);
                const leaveEnd = new Date(leaveEndParts[0], leaveEndParts[1] - 1, leaveEndParts[2]);
                
                // Iterate through each day of the leave
                const currentDate = new Date(leaveStart);
                while (currentDate <= leaveEnd) {
                    const dateStr = `${currentDate.getFullYear()}-${String(currentDate.getMonth() + 1).padStart(2, '0')}-${String(currentDate.getDate()).padStart(2, '0')}`;
                    
                    // Check if this date is within the current month being displayed
                    if (dateStr >= startDate && dateStr <= endDate) {
                        const key = `${leave.memberId}-${dateStr}`;
                        
                        // Add leave - it will override any existing shift
                        rosterData[key] = {
                            memberId: leave.memberId,
                            shiftDate: dateStr,
                            shiftId: leaveShift.shiftId,
                            shiftCode: leaveShift.shiftCode,
                            shiftName: leaveShift.shiftName,
                            shiftColor: leaveShift.shiftColor,
                            isManual: false,
                            notes: `Leave: ${leave.leaveType}`,
                            isLeave: true
                        };
                    }
                    
                    // Move to next day
                    currentDate.setDate(currentDate.getDate() + 1);
                }
            });
        }

        // Display roster
        displayRoster(year, month, daysInMonth);
        displayShiftLegend();
        
        document.getElementById('rosterMonthDisplay').textContent =
            new Date(year, month - 1).toLocaleDateString('en-US', { month: 'long', year: 'numeric' });
        
        showToast('Your shifts loaded successfully', 'success');
    } catch (error) {
        console.error('Error loading your shifts:', error);
        showToast('Failed to load your shifts', 'error');
    }
}

// Load and display roster
async function loadRoster() {
    const monthInput = document.getElementById('rosterMonth').value;
    if (!monthInput) {
        showToast('Please select a month', 'warning');
        return;
    }

    currentMonth = monthInput;
    const [year, month] = monthInput.split('-');
    const daysInMonth = new Date(year, month, 0).getDate();
    
    const startDate = `${year}-${month}-01`;
    const endDate = `${year}-${month}-${daysInMonth}`;
    
    // Get selected team
    const role = localStorage.getItem('role');
    const userTeamId = localStorage.getItem('teamId');
    let selectedTeamId = document.getElementById('rosterTeam').value;

    try {
        // Load data including leaves
        const [roster, shifts, mems, leaves] = await Promise.all([
            API.getRoster(startDate, endDate),
            API.getShiftTypes(),
            API.getMembers(),
            API.getLeaves()
        ]);

        shiftTypes = shifts;
        
        // Filter members by selected team
        if (selectedTeamId) {
            members = mems.filter(m => m.teamId == selectedTeamId);
            if (members.length === 0) {
                showToast('No members found in this team', 'warning');
                return;
            }
        } else {
            members = mems;
        }
        
        // Process roster data
        rosterData = {};
        roster.forEach(entry => {
            const key = `${entry.memberId}-${entry.shiftDate}`;
            rosterData[key] = entry;
        });

        // Find the "L" (Leave) shift type
        const leaveShift = shifts.find(s => s.shiftCode === 'L');
        
        // Process leaves and add them to roster (overriding any existing shifts)
        if (leaveShift) {
            leaves.forEach(leave => {
                // Parse dates as local dates (YYYY-MM-DD format)
                const leaveStartParts = leave.startDate.split('-');
                const leaveEndParts = leave.endDate.split('-');
                const leaveStart = new Date(leaveStartParts[0], leaveStartParts[1] - 1, leaveStartParts[2]);
                const leaveEnd = new Date(leaveEndParts[0], leaveEndParts[1] - 1, leaveEndParts[2]);
                
                // Iterate through each day of the leave
                const currentDate = new Date(leaveStart);
                while (currentDate <= leaveEnd) {
                    const dateStr = `${currentDate.getFullYear()}-${String(currentDate.getMonth() + 1).padStart(2, '0')}-${String(currentDate.getDate()).padStart(2, '0')}`;
                    
                    // Check if this date is within the current month being displayed
                    if (dateStr >= startDate && dateStr <= endDate) {
                        const key = `${leave.memberId}-${dateStr}`;
                        
                        // Add leave - it will override any existing shift
                        rosterData[key] = {
                            memberId: leave.memberId,
                            shiftDate: dateStr,
                            shiftId: leaveShift.shiftId,
                            shiftCode: leaveShift.shiftCode,
                            shiftName: leaveShift.shiftName,
                            shiftColor: leaveShift.shiftColor,
                            isManual: false,
                            notes: `Leave: ${leave.leaveType}`,
                            isLeave: true
                        };
                    }
                    
                    // Move to next day
                    currentDate.setDate(currentDate.getDate() + 1);
                }
            });
        }

        // Display roster
        displayRoster(year, month, daysInMonth);
        displayShiftLegend();
        
        document.getElementById('rosterMonthDisplay').textContent =
            new Date(year, month - 1).toLocaleDateString('en-US', { month: 'long', year: 'numeric' });
        
        showToast('Roster loaded successfully', 'success');
    } catch (error) {
        console.error('Error loading roster:', error);
        showToast('Failed to load roster', 'error');
    }
}

// Get holiday for a specific date
function getHolidayForDate(year, month, day, country) {
    if (!country || typeof getHolidaysForCountry !== 'function') {
        return null;
    }
    
    const holidays = getHolidaysForCountry(country);
    if (!holidays || !holidays.list) {
        return null;
    }
    
    // Format the date to match holiday data (e.g., "January 1")
    const date = new Date(year, month - 1, day);
    const monthName = date.toLocaleDateString('en-US', { month: 'long' });
    const dateStr = `${monthName} ${day}`;
    
    // Find matching holiday
    return holidays.list.find(h => h.date === dateStr);
}

// Display roster table
function displayRoster(year, month, daysInMonth) {
    const thead = document.getElementById('rosterTableHead');
    const tbody = document.getElementById('rosterTableBody');
    
    // Clear existing content
    thead.innerHTML = '';
    tbody.innerHTML = '';
    
    // Get selected country for holidays (from roster controls dropdown)
    const holidayCountrySelect = document.getElementById('rosterHolidayCountry');
    const selectedCountry = holidayCountrySelect ? holidayCountrySelect.value : '';
    
    // Create header row with dates
    const headerRow = document.createElement('tr');
    headerRow.innerHTML = '<th>Team</th><th>Member</th>';
    for (let day = 1; day <= daysInMonth; day++) {
        const date = new Date(year, month - 1, day);
        const dayName = date.toLocaleDateString('en-US', { weekday: 'short' });
        
        // Check if this day is a holiday
        const holiday = getHolidayForDate(year, month, day, selectedCountry);
        const holidayClass = holiday ? ' holiday-header' : '';
        const holidayTitle = holiday ? ` title="${holiday.name}"` : '';
        
        headerRow.innerHTML += `<th class="${holidayClass}"${holidayTitle}>${day}<br><small>${dayName}</small>${holiday ? '<br>🎉' : ''}</th>`;
    }
    thead.appendChild(headerRow);
    
    // Group members by team
    const teamGroups = {};
    members.forEach(member => {
        if (!teamGroups[member.teamName]) {
            teamGroups[member.teamName] = [];
        }
        teamGroups[member.teamName].push(member);
    });
    
    // Create rows for each team and member
    Object.keys(teamGroups).sort().forEach(teamName => {
        const teamMembers = teamGroups[teamName];
        
        teamMembers.forEach((member, index) => {
            const row = document.createElement('tr');
            
            // Team cell (only for first member)
            if (index === 0) {
                const teamCell = document.createElement('td');
                teamCell.textContent = teamName;
                teamCell.className = 'team-cell';
                teamCell.rowSpan = teamMembers.length;
                row.appendChild(teamCell);
            }
            
            // Member cell
            const memberCell = document.createElement('td');
            memberCell.textContent = member.memberName;
            memberCell.className = 'member-cell';
            row.appendChild(memberCell);
            
            // Shift cells for each day
            for (let day = 1; day <= daysInMonth; day++) {
                const date = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
                const dateObj = new Date(year, month - 1, day);
                const dayOfWeek = dateObj.getDay(); // 0 = Sunday, 6 = Saturday
                const isWeekend = (dayOfWeek === 0 || dayOfWeek === 6);
                
                const key = `${member.memberId}-${date}`;
                const rosterEntry = rosterData[key];
                
                const cell = document.createElement('td');
                cell.className = 'shift-cell';
                cell.dataset.memberId = member.memberId;
                cell.dataset.date = date;
                
                // Check if this day is a holiday
                const holiday = getHolidayForDate(year, month, day, selectedCountry);
                if (holiday) {
                    cell.classList.add('holiday-cell');
                }
                
                // For weekends (Saturday/Sunday), show blank by default unless there's a roster entry
                if (isWeekend && !rosterEntry) {
                    cell.textContent = '';
                    cell.classList.add('weekend-blank');
                    cell.style.backgroundColor = '#f9f9f9';
                    const holidayInfo = holiday ? ` | Holiday: ${holiday.name}` : '';
                    cell.title = `Weekend${holidayInfo} - Click to assign shift`;
                    cell.onclick = () => openShiftModal(member.memberId, member.memberName, date);
                } else if (rosterEntry) {
                    cell.textContent = rosterEntry.shiftCode;
                    cell.style.backgroundColor = rosterEntry.shiftColor;
                    
                    // Check if this is a leave entry
                    if (rosterEntry.isLeave) {
                        const holidayInfo = holiday ? ` | Holiday: ${holiday.name}` : '';
                        cell.title = `${rosterEntry.shiftName} - ${rosterEntry.notes || 'Leave'}${holidayInfo}`;
                        cell.style.fontWeight = 'bold';
                        cell.style.cursor = 'not-allowed';
                        // Don't allow clicking on leave days
                    } else {
                        const holidayInfo = holiday ? ` | Holiday: ${holiday.name}` : '';
                        cell.title = `${rosterEntry.shiftName}${rosterEntry.isManual ? ' (Manual)' : ' (Auto)'}${holidayInfo}`;
                        cell.onclick = () => openShiftModal(member.memberId, member.memberName, date);
                    }
                } else {
                    cell.textContent = '-';
                    cell.classList.add('empty');
                    const holidayInfo = holiday ? ` | Holiday: ${holiday.name}` : '';
                    cell.title = `Click to assign shift${holidayInfo}`;
                    cell.onclick = () => openShiftModal(member.memberId, member.memberName, date);
                }
                
                row.appendChild(cell);
            }
            
            tbody.appendChild(row);
        });
    });
}

// Display shift legend
function displayShiftLegend() {
    const legend = document.getElementById('shiftLegend');
    legend.innerHTML = '';
    
    // Define the desired order
    const order = ['MS', 'GS', 'ES', 'WKS', 'WE', 'L'];
    
    // Sort shifts according to the order
    const sortedShifts = [...shiftTypes].sort((a, b) => {
        const indexA = order.indexOf(a.shiftCode);
        const indexB = order.indexOf(b.shiftCode);
        // If not in order array, put at end
        if (indexA === -1) return 1;
        if (indexB === -1) return -1;
        return indexA - indexB;
    });
    
    sortedShifts.forEach(shift => {
        const item = document.createElement('div');
        item.className = 'legend-item';
        item.innerHTML = `
            <div class="legend-color" style="background-color: ${shift.shiftColor}"></div>
            <div>
                <strong>${shift.shiftCode}</strong> - ${shift.shiftName}
                ${shift.startTime ? `<br><small>${shift.startTime} - ${shift.endTime}</small>` : ''}
            </div>
        `;
        legend.appendChild(item);
    });
}

// Open shift assignment modal
function openShiftModal(memberId, memberName, date) {
    const role = localStorage.getItem('role');
    const isAdmin = role === 'admin';
    
    const modal = document.getElementById('shiftModal');
    const modalBody = document.getElementById('shiftModalBody');
    
    if (!isAdmin) {
        // View-only mode for regular users
        modalBody.innerHTML = `
            <p><strong>Member:</strong> ${memberName}</p>
            <p><strong>Date:</strong> ${new Date(date).toLocaleDateString('en-US', {
                weekday: 'long', year: 'numeric', month: 'long', day: 'numeric'
            })}</p>
            <div style="padding: 15px; background: #fff3cd; border-radius: 5px; margin-top: 10px;">
                <strong>ℹ️ View Only:</strong> Only administrators can modify shifts.
            </div>
        `;
    } else {
        // Edit mode for admins only
        modalBody.innerHTML = `
            <p><strong>Member:</strong> ${memberName}</p>
            <p><strong>Date:</strong> ${new Date(date).toLocaleDateString('en-US', {
                weekday: 'long', year: 'numeric', month: 'long', day: 'numeric'
            })}</p>
            <div class="shift-options" id="shiftOptions"></div>
            <button class="btn btn-danger btn-small" style="margin-top: 15px;" onclick="removeShift(${memberId}, '${date}')">
                Remove Shift
            </button>
        `;
        
        const shiftOptions = document.getElementById('shiftOptions');
        shiftTypes.forEach(shift => {
            const option = document.createElement('div');
            option.className = 'shift-option';
            option.style.backgroundColor = shift.shiftColor;
            option.onclick = () => assignShiftToMember(memberId, date, shift.shiftId);
            option.innerHTML = `
                <div class="shift-option-code">${shift.shiftCode}</div>
                <div class="shift-option-name">${shift.shiftName}</div>
            `;
            shiftOptions.appendChild(option);
        });
    }
    
    modal.style.display = 'block';
}

// Close shift modal
function closeShiftModal() {
    document.getElementById('shiftModal').style.display = 'none';
}

// Assign shift to member
async function assignShiftToMember(memberId, date, shiftId) {
    try {
        await API.assignShift(memberId, date, shiftId, true, 'Manually assigned');
        closeShiftModal();
        await loadRoster();
        showToast('Shift assigned successfully', 'success');
    } catch (error) {
        console.error('Error assigning shift:', error);
        showToast('Failed to assign shift', 'error');
    }
}

// Remove shift
async function removeShift(memberId, date) {
    if (!confirm('Are you sure you want to remove this shift?')) {
        return;
    }
    
    try {
        await API.deleteRosterEntry(memberId, date);
        closeShiftModal();
        await loadRoster();
        showToast('Shift removed successfully', 'success');
    } catch (error) {
        console.error('Error removing shift:', error);
        showToast('Failed to remove shift', 'error');
    }
}

// Generate roster automatically
async function generateRoster() {
    const monthInput = document.getElementById('rosterMonth').value;
    if (!monthInput) {
        showToast('Please select a month first', 'warning');
        return;
    }
    
    if (!confirm('This will generate a random roster for the entire month. Continue?')) {
        return;
    }
    
    try {
        const result = await API.generateRoster(monthInput);
        showToast(`Roster generated! ${result.assignedCount} shifts assigned to ${result.members} members`, 'success');
        await loadRoster();
    } catch (error) {
        console.error('Error generating roster:', error);
        showToast('Failed to generate roster', 'error');
    }
}
// Delete roster for selected month
async function deleteRoster() {
    const monthInput = document.getElementById('rosterMonth').value;
    if (!monthInput) {
        showToast('Please select a month first', 'warning');
        return;
    }
    
    const confirmMsg = `⚠️ WARNING: This will permanently delete ALL roster entries for ${monthInput}.\n\nThis action CANNOT be undone!\n\nAre you absolutely sure you want to continue?`;
    if (!confirm(confirmMsg)) {
        return;
    }
    
    // Double confirmation for safety
    if (!confirm('Final confirmation: Delete entire roster for ' + monthInput + '?')) {
        return;
    }
    
    try {
        const result = await API.deleteRoster(monthInput);
        showToast(`Roster deleted! ${result.deletedCount} entries removed`, 'success');
        await loadRoster(); // Reload to show empty roster
    } catch (error) {
        console.error('Error deleting roster:', error);
        showToast('Failed to delete roster: ' + error.message, 'error');
    }
}


// Open weekly assignment modal
window.openWeeklyAssignmentModal = async function() {
    if (!currentMonth) {
        showToast('Please load a roster first', 'warning');
        return;
    }
    
    const modal = document.getElementById('weeklyModal');
    const memberSelect = document.getElementById('weeklyMember');
    const shiftSelect = document.getElementById('weeklyShift');
    
    // Load members if not already loaded
    if (!members || members.length === 0) {
        try {
            const allMembers = await API.getMembers();
            // Get selected team from roster
            const selectedTeamId = document.getElementById('rosterTeam').value;
            if (selectedTeamId) {
                members = allMembers.filter(m => m.teamId == selectedTeamId);
            } else {
                members = allMembers;
            }
        } catch (error) {
            console.error('Error loading members:', error);
            showToast('Failed to load members', 'error');
            return;
        }
    }
    
    // Load shift types if not already loaded
    if (!shiftTypes || shiftTypes.length === 0) {
        try {
            shiftTypes = await API.getShiftTypes();
        } catch (error) {
            console.error('Error loading shift types:', error);
            showToast('Failed to load shift types', 'error');
            return;
        }
    }
    
    // Populate members dropdown
    memberSelect.innerHTML = '<option value="">-- Select Member --</option>';
    members.forEach(member => {
        const option = document.createElement('option');
        option.value = member.memberId;
        option.textContent = `${member.memberName} (${member.teamName})`;
        memberSelect.appendChild(option);
    });
    
    // Populate shifts dropdown
    shiftSelect.innerHTML = '<option value="">-- Select Shift --</option>';
    shiftTypes.forEach(shift => {
        const option = document.createElement('option');
        option.value = shift.shiftId;
        option.textContent = `${shift.shiftCode} - ${shift.shiftName}`;
        if (shift.startTime) {
            option.textContent += ` (${shift.startTime} - ${shift.endTime})`;
        }
        shiftSelect.appendChild(option);
    });
    
    // Set default date range to current week
    const today = new Date();
    const monday = new Date(today);
    monday.setDate(today.getDate() - today.getDay() + 1);
    const friday = new Date(monday);
    friday.setDate(monday.getDate() + 4);
    
    document.getElementById('weeklyStartDate').valueAsDate = monday;
    document.getElementById('weeklyEndDate').valueAsDate = friday;
    
    modal.style.display = 'block';
}

// Close weekly assignment modal
function closeWeeklyModal() {
    document.getElementById('weeklyModal').style.display = 'none';
}

// Assign weekly shift
async function assignWeeklyShift() {
    const memberId = document.getElementById('weeklyMember').value;
    const shiftId = document.getElementById('weeklyShift').value;
    const startDate = document.getElementById('weeklyStartDate').value;
    const endDate = document.getElementById('weeklyEndDate').value;
    const weekdaysOnly = document.getElementById('weekdaysOnly').checked;
    
    // Validation
    if (!memberId) {
        showToast('Please select a member', 'warning');
        return;
    }
    if (!shiftId) {
        showToast('Please select a shift', 'warning');
        return;
    }
    if (!startDate || !endDate) {
        showToast('Please select start and end dates', 'warning');
        return;
    }
    if (new Date(startDate) > new Date(endDate)) {
        showToast('Start date must be before end date', 'error');
        return;
    }
    
    // Generate list of dates
    const dates = [];
    const current = new Date(startDate);
    const end = new Date(endDate);
    
    while (current <= end) {
        const dayOfWeek = current.getDay();
        
        // If weekdays only, skip weekends (0 = Sunday, 6 = Saturday)
        if (!weekdaysOnly || (dayOfWeek !== 0 && dayOfWeek !== 6)) {
            const dateStr = current.toISOString().split('T')[0];
            dates.push(dateStr);
        }
        
        current.setDate(current.getDate() + 1);
    }
    
    if (dates.length === 0) {
        showToast('No valid dates in the selected range', 'warning');
        return;
    }
    
    // Confirm assignment
    const member = members.find(m => m.memberId == memberId);
    const shift = shiftTypes.find(s => s.shiftId == shiftId);
    const confirmMsg = `Assign ${shift.shiftName} to ${member.memberName} for ${dates.length} day(s)?`;
    
    if (!confirm(confirmMsg)) {
        return;
    }
    
    try {
        // Assign shifts for all dates
        let successCount = 0;
        let errorCount = 0;
        
        for (const date of dates) {
            try {
                await API.assignShift(memberId, date, shiftId, true, 'Weekly bulk assignment');
                successCount++;
            } catch (error) {
                console.error(`Error assigning shift for ${date}:`, error);
                errorCount++;
            }
        }
        
        closeWeeklyModal();
        await loadRoster();
        
        if (errorCount === 0) {
            showToast(`Successfully assigned ${successCount} shifts`, 'success');
        } else {
            showToast(`Assigned ${successCount} shifts, ${errorCount} failed`, 'warning');
        }
    } catch (error) {
        console.error('Error in weekly assignment:', error);
        showToast('Failed to assign weekly shifts', 'error');
    }
}

// Close modal when clicking outside
window.onclick = function(event) {
    const shiftModal = document.getElementById('shiftModal');
    const weeklyModal = document.getElementById('weeklyModal');
    
    if (event.target === shiftModal) {
        closeShiftModal();
    }
    if (event.target === weeklyModal) {
        closeWeeklyModal();
    }
}

// Make functions globally accessible
window.loadMyShifts = loadMyShifts;
window.loadRoster = loadRoster;
window.generateRoster = generateRoster;
window.openWeeklyAssignmentModal = openWeeklyAssignmentModal;
window.closeWeeklyModal = closeWeeklyModal;
window.assignWeeklyShift = assignWeeklyShift;
window.closeShiftModal = closeShiftModal;
window.openShiftModal = openShiftModal;
window.removeShift = removeShift;
window.assignShiftToMember = assignShiftToMember;

// Made with Bob
