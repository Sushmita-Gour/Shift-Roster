// Main Application Module

// Initialize app on page load
document.addEventListener('DOMContentLoaded', function() {
    initializeTabs();
    updateDateTime();
    setInterval(updateDateTime, 1000);
    setDefaultMonth();
    loadInitialData();
    loadTeamsForRoster();
});

// Tab Management
function initializeTabs() {
    const tabButtons = document.querySelectorAll('.tab-btn');
    tabButtons.forEach(btn => {
        btn.addEventListener('click', () => switchTab(btn.dataset.tab));
    });
}

function switchTab(tabName) {
    // Hide all tabs
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.classList.remove('active');
    });
    
    // Remove active class from all buttons
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    
    // Show selected tab
    document.getElementById(`${tabName}-tab`).classList.add('active');
    document.querySelector(`[data-tab="${tabName}"]`).classList.add('active');
    
    // Get user role for access control
    const role = localStorage.getItem('role');
    const isAdmin = role === 'admin';
    
    // Load data for the tab
    switch(tabName) {
        case 'roster':
            // Show team selector for all users (both admin and regular users)
            const rosterTeamSelector = document.getElementById('rosterTeamSelector');
            if (rosterTeamSelector) {
                rosterTeamSelector.style.display = 'inline';
            }
            break;
        case 'teams':
            loadTeams();
            // Hide add team panel for non-admin users
            const addTeamPanel = document.getElementById('addTeamPanel');
            if (addTeamPanel) {
                addTeamPanel.style.display = isAdmin ? 'block' : 'none';
            }
            break;
        case 'members':
            loadMembers();
            loadTeamsForDropdown();
            loadTeamsForFilter(); // Load teams into the filter dropdown
            // Show filter dropdown for all users (both admin and regular)
            const filterGroup = document.getElementById('memberFilterGroup');
            if (filterGroup) {
                filterGroup.style.display = 'block';
            }
            break;
        case 'leaves':
            loadLeaves();
            loadMembersForDropdown();
            break;
        case 'users':
            loadUsers();
            break;
    }
}

// Update date/time display
function updateDateTime() {
    const now = new Date();
    const options = { 
        weekday: 'long', 
        year: 'numeric', 
        month: 'long', 
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
    };
    document.getElementById('currentDateTime').textContent = now.toLocaleDateString('en-US', options);
}

function setDefaultMonth() {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    document.getElementById('rosterMonth').value = `${year}-${month}`;
}

async function loadInitialData() {
    await loadTeams();
    await loadMembers();
    await loadLeaves();
}

// Teams Management
async function loadTeams() {
    try {
        const teams = await API.getTeams();
        const tbody = document.getElementById('teamsTableBody');
        tbody.innerHTML = '';
        
        const role = localStorage.getItem('role');
        const isAdmin = role === 'admin';
        
        teams.forEach(team => {
            const row = document.createElement('tr');
            
            if (isAdmin) {
                const editBtn = document.createElement('button');
                editBtn.className = 'btn btn-primary btn-small';
                editBtn.innerHTML = '✏️ Edit';
                editBtn.onclick = () => {
                    console.log('Edit button clicked for team:', team.teamId, team.teamName);
                    showEditTeamModal(team.teamId, team.teamName, team.description || '');
                };
                
                const deleteBtn = document.createElement('button');
                deleteBtn.className = 'btn btn-danger btn-small';
                deleteBtn.innerHTML = '🗑️ Delete';
                deleteBtn.onclick = () => deleteTeam(team.teamId, team.teamName);
                
                const actionsCell = document.createElement('td');
                actionsCell.appendChild(editBtn);
                actionsCell.appendChild(deleteBtn);
                
                row.innerHTML = `
                    <td>${team.teamName}</td>
                    <td>${team.description || '-'}</td>
                    <td>${team.memberCount}</td>
                `;
                row.appendChild(actionsCell);
            } else {
                row.innerHTML = `
                    <td>${team.teamName}</td>
                    <td>${team.description || '-'}</td>
                    <td>${team.memberCount}</td>
                    <td><span style="color: #999;">-</span></td>
                `;
            }
            
            tbody.appendChild(row);
        });
    } catch (error) {
        console.error('Error loading teams:', error);
        showToast('Failed to load teams', 'error');
    }
}

async function addTeam() {
    const teamName = document.getElementById('teamName').value.trim();
    const teamDescription = document.getElementById('teamDescription').value.trim();
    
    if (!teamName) {
        showToast('Please enter a team name', 'warning');
        return;
    }
    
    try {
        await API.addTeam(teamName, teamDescription);
        document.getElementById('teamName').value = '';
        document.getElementById('teamDescription').value = '';
        await loadTeams();
        await loadTeamsForDropdown();
        showToast('Team added successfully', 'success');
    } catch (error) {
        console.error('Error adding team:', error);
        showToast('Failed to add team', 'error');
    }
}

async function deleteTeam(teamId, teamName) {
    if (confirm(`Are you sure you want to delete team "${teamName}"?`)) {
        try {
            await API.deleteTeam(teamId);
            await loadTeams();
            await loadTeamsForDropdown();
            showToast('Team deleted successfully', 'success');
        } catch (error) {
            console.error('Error deleting team:', error);
            showToast('Failed to delete team', 'error');
        }
    }
}

function showEditTeamModal(teamId, teamName, description) {
    // Simple alert test
    const teamInfo = `Edit Team\n\nTeam ID: ${teamId}\nTeam Name: ${teamName}\nDescription: ${description || 'None'}`;
    
    const newName = prompt(teamInfo + '\n\nEnter new team name:', teamName);
    if (newName && newName !== teamName) {
        const newDesc = prompt('Enter new description (optional):', description || '');
        // Call update API
        API.updateTeam(teamId, newName, newDesc || '')
            .then(() => {
                showToast('Team updated successfully', 'success');
                loadTeams();
            })
            .catch(err => {
                showToast('Failed to update team', 'error');
                console.error(err);
            });
    }
}

function closeEditTeamModal() {
    document.getElementById('editTeamModal').style.display = 'none';
}

async function updateTeam() {
    const teamId = document.getElementById('editTeamId').value;
    const teamName = document.getElementById('editTeamName').value.trim();
    const description = document.getElementById('editTeamDescription').value.trim();
    
    if (!teamName) {
        showToast('Please enter a team name', 'warning');
        return;
    }
    
    try {
        await API.updateTeam(teamId, teamName, description);
        closeEditTeamModal();
        await loadTeams();
        await loadTeamsForDropdown();
        showToast('Team updated successfully', 'success');
    } catch (error) {
        console.error('Error updating team:', error);
        showToast('Failed to update team', 'error');
    }
}

// Members Management
async function loadMembers() {
    try {
        const members = await API.getMembers();
        const tbody = document.getElementById('membersTableBody');
        tbody.innerHTML = '';
        
        // Get selected team filter
        const filterTeamSelect = document.getElementById('filterTeam');
        const selectedTeamId = filterTeamSelect ? filterTeamSelect.value : '';
        
        // Filter members by team if a team is selected
        const filteredMembers = selectedTeamId
            ? members.filter(member => member.teamId == selectedTeamId)
            : members;
        
        filteredMembers.forEach(member => {
            const row = document.createElement('tr');
            
            row.innerHTML = `
                <td>${member.memberName}</td>
                <td>${member.teamName}</td>
                <td>${member.email || '-'}</td>
                <td>${member.phone || '-'}</td>
            `;
            tbody.appendChild(row);
        });
    } catch (error) {
        console.error('Error loading members:', error);
        showToast('Failed to load members', 'error');
    }
}

// Load teams into the filter dropdown
async function loadTeamsForFilter() {
    try {
        const teams = await API.getTeams();
        const select = document.getElementById('filterTeam');
        if (!select) return;
        
        // Keep the current selection
        const currentValue = select.value;
        
        select.innerHTML = '<option value="">All Teams</option>';
        
        teams.forEach(team => {
            const option = document.createElement('option');
            option.value = team.teamId;
            option.textContent = team.teamName;
            select.appendChild(option);
        });
        
        // Restore selection if it still exists
        if (currentValue) {
            select.value = currentValue;
        }
    } catch (error) {
        console.error('Error loading teams for filter:', error);
    }
}

async function loadTeamsForDropdown() {
    try {
        const teams = await API.getTeams();
        const select = document.getElementById('memberTeam');
        if (!select) return; // Element not in DOM yet
        
        select.innerHTML = '<option value="">Select Team</option>';
        
        teams.forEach(team => {
            const option = document.createElement('option');
            option.value = team.teamId;
            option.textContent = team.teamName;
            select.appendChild(option);
        });
    } catch (error) {
        console.error('Error loading teams for dropdown:', error);
    }
}

async function loadAvailableUsersForTeam() {
    const teamId = document.getElementById('memberTeam').value;
    const select = document.getElementById('memberUser');
    select.innerHTML = '<option value="">Select User</option>';
    
    if (!teamId) {
        return;
    }
    
    try {
        // Get all users
        const users = await API.getUsers();
        // Get members for this team
        const members = await API.getMembers(teamId);
        
        // Get user IDs that already have members in this team
        const existingUserIds = members
            .filter(m => m.userId)
            .map(m => m.userId);
        
        // Filter users who don't have a member in this team
        const availableUsers = users.filter(u => !existingUserIds.includes(u.userId));
        
        availableUsers.forEach(user => {
            const option = document.createElement('option');
            option.value = user.userId;
            option.textContent = `${user.fullName} (${user.username})`;
            select.appendChild(option);
        });
        
        if (availableUsers.length === 0) {
            select.innerHTML = '<option value="">No available users</option>';
        }
    } catch (error) {
        console.error('Error loading available users:', error);
        showToast('Failed to load available users', 'error');
    }
}

async function addMemberFromUser() {
    const teamId = document.getElementById('memberTeam').value;
    const userId = document.getElementById('memberUser').value;
    
    if (!teamId) {
        showToast('Please select a team', 'warning');
        return;
    }
    
    if (!userId) {
        showToast('Please select a user', 'warning');
        return;
    }
    
    try {
        // Get user details
        const users = await API.getUsers();
        const user = users.find(u => u.userId == userId);
        
        if (!user) {
            showToast('User not found', 'error');
            return;
        }
        
        // Add member with user's information
        await API.addMember(teamId, user.fullName, user.email || '', '');
        
        // Update the member's user_id
        const members = await API.getMembers(teamId);
        const newMember = members.find(m => m.memberName === user.fullName && !m.userId);
        
        if (newMember) {
            await API.linkMemberToUser(newMember.memberId, userId);
        }
        
        document.getElementById('memberTeam').value = '';
        document.getElementById('memberUser').innerHTML = '<option value="">Select User</option>';
        await loadMembers();
        await loadMembersForDropdown();
        showToast('Member added successfully', 'success');
    } catch (error) {
        console.error('Error adding member:', error);
        showToast('Failed to add member', 'error');
    }
}

async function addMember() {
    const teamId = document.getElementById('memberTeam').value;
    const memberName = document.getElementById('memberName').value.trim();
    const email = document.getElementById('memberEmail').value.trim();
    const phone = document.getElementById('memberPhone').value.trim();
    
    if (!teamId || !memberName) {
        showToast('Please select a team and enter member name', 'warning');
        return;
    }
    
    if (!phone) {
        showToast('Mobile number is required', 'warning');
        return;
    }
    
    try {
        await API.addMember(teamId, memberName, email, phone);
        document.getElementById('memberTeam').value = '';
        document.getElementById('memberName').value = '';
        document.getElementById('memberEmail').value = '';
        document.getElementById('memberPhone').value = '';
        await loadMembers();
        await loadMembersForDropdown();
        showToast('Member added successfully', 'success');
    } catch (error) {
        console.error('Error adding member:', error);
        showToast('Failed to add member', 'error');
    }
}

async function deleteMember(memberId, memberName) {
    if (confirm(`Are you sure you want to delete member "${memberName}"?`)) {
        try {
            await API.deleteMember(memberId);
            await loadMembers();
            await loadMembersForDropdown();
            showToast('Member deleted successfully', 'success');
        } catch (error) {
            console.error('Error deleting member:', error);
            showToast('Failed to delete member', 'error');
        }
    }
}

// Leaves Management
async function loadLeaves() {
    try {
        const leaves = await API.getLeaves();
        const tbody = document.getElementById('leavesTableBody');
        tbody.innerHTML = '';
        
        const currentUserId = parseInt(localStorage.getItem('userId'));
        const currentRole = localStorage.getItem('role');
        const isAdmin = currentRole === 'admin';
        
        leaves.forEach(leave => {
            const row = document.createElement('tr');
            
            // Check if current user can edit/delete this leave
            const canModify = isAdmin || (leave.userId && leave.userId === currentUserId);
            
            // Create cells
            row.innerHTML = `
                <td>${leave.memberName}</td>
                <td>${leave.teamName}</td>
                <td>${leave.startDate}</td>
                <td>${leave.endDate}</td>
                <td>${leave.reason || '-'}</td>
            `;
            
            // Create actions cell
            const actionsCell = document.createElement('td');
            
            if (canModify) {
                // Create Edit button programmatically
                const editBtn = document.createElement('button');
                editBtn.className = 'btn btn-primary btn-small';
                editBtn.innerHTML = '✏️ Edit';
                editBtn.onclick = () => {
                    console.log('Edit leave clicked:', leave.leaveId);
                    editLeave(leave.leaveId, leave.leaveType, leave.startDate, leave.endDate, leave.reason || '');
                };
                
                // Create Delete button programmatically
                const deleteBtn = document.createElement('button');
                deleteBtn.className = 'btn btn-danger btn-small';
                deleteBtn.innerHTML = '🗑️ Delete';
                deleteBtn.onclick = () => deleteLeaveConfirm(leave.leaveId);
                
                actionsCell.appendChild(editBtn);
                actionsCell.appendChild(deleteBtn);
            } else {
                actionsCell.innerHTML = '<span style="color: #999;">View Only</span>';
            }
            
            row.appendChild(actionsCell);
            tbody.appendChild(row);
        });
    } catch (error) {
        console.error('Error loading leaves:', error);
        showToast('Failed to load leaves', 'error');
    }
}

async function getCurrentUserId() {
    try {
        const session = await API.validateSession();
        return session.userId;
    } catch (error) {
        console.error('Error getting user ID:', error);
        return null;
    }
}

async function loadMembersForDropdown() {
    try {
        const role = localStorage.getItem('role');
        const currentUserId = parseInt(localStorage.getItem('userId'));
        const isAdmin = role === 'admin';
        
        console.log('Loading members for dropdown. Role:', role, 'UserId:', currentUserId);
        
        const members = await API.getMembers();
        console.log('Fetched members:', members.length);
        
        const select = document.getElementById('leaveMember');
        if (!select) {
            console.error('leaveMember select element not found!');
            return;
        }
        
        select.innerHTML = '<option value="">Select Member</option>';
        
        let addedCount = 0;
        members.forEach(member => {
            // Show all members for everyone
            // Backend will validate permissions when creating/updating leaves
            const option = document.createElement('option');
            option.value = member.memberId;
            option.textContent = `${member.memberName} (${member.teamName})`;
            select.appendChild(option);
            addedCount++;
            
            // Debug: log member details
            if (addedCount <= 3) {
                console.log('Member:', member.memberName, 'userId:', member.userId, 'memberId:', member.memberId);
            }
        });
        
        console.log('Added', addedCount, 'members to dropdown');
        
        // If regular user and only one option (themselves), auto-select it
        if (!isAdmin && select.options.length === 2) {
            select.selectedIndex = 1;
        }
    } catch (error) {
        console.error('Error loading members for dropdown:', error);
        showToast('Failed to load members', 'error');
    }
}

window.requestLeave = async function() {
    console.log('🔵 requestLeave function called!');
    
    const memberId = document.getElementById('leaveMember').value;
    const leaveType = 'Leave'; // Default leave type
    const startDate = document.getElementById('leaveStartDate').value;
    const endDate = document.getElementById('leaveEndDate').value;
    const reason = document.getElementById('leaveReason').value.trim();
    
    console.log('Form values:', { memberId, leaveType, startDate, endDate, reason });
    
    if (!memberId || !startDate || !endDate) {
        console.log('❌ Validation failed: missing required fields');
        showToast('Please fill in all required fields', 'warning');
        return;
    }
    
    if (new Date(startDate) > new Date(endDate)) {
        console.log('❌ Validation failed: end date before start date');
        showToast('End date must be after start date', 'warning');
        return;
    }
    
    console.log('✅ Validation passed, calling API...');
    
    try {
        const result = await API.addLeave(memberId, leaveType, startDate, endDate, reason);
        console.log('✅ API call successful:', result);
        document.getElementById('leaveMember').value = '';
        document.getElementById('leaveStartDate').value = '';
        document.getElementById('leaveEndDate').value = '';
        document.getElementById('leaveReason').value = '';
        await loadLeaves();
        showToast('Leave plan updated successfully', 'success');
    } catch (error) {
        console.error('❌ Error updating leave plan:', error);
        showToast('Failed to update leave plan: ' + error.message, 'error');
    }
}

console.log('✅ requestLeave function defined:', typeof window.requestLeave);

async function editLeave(leaveId, leaveType, startDate, endDate, reason) {
    document.getElementById('leaveStartDate').value = startDate;
    document.getElementById('leaveEndDate').value = endDate;
    document.getElementById('leaveReason').value = reason;
    
    const button = document.querySelector('#leaves-tab button.btn-primary');
    button.textContent = '💾 Save Changes';
    button.onclick = () => saveLeaveEdit(leaveId);
}

async function saveLeaveEdit(leaveId) {
    const leaveType = 'Leave'; // Default leave type
    const startDate = document.getElementById('leaveStartDate').value;
    const endDate = document.getElementById('leaveEndDate').value;
    const reason = document.getElementById('leaveReason').value.trim();
    
    if (!startDate || !endDate) {
        showToast('Please fill in all required fields', 'warning');
        return;
    }
    
    try {
        await API.updateLeave(leaveId, leaveType, startDate, endDate, reason);
        document.getElementById('leaveStartDate').value = '';
        document.getElementById('leaveEndDate').value = '';
        document.getElementById('leaveReason').value = '';
        
        const button = document.querySelector('#leaves-tab button.btn-primary');
        button.textContent = '📝 Update Leave Plan';
        button.onclick = requestLeave;
        
        await loadLeaves();
        showToast('Leave plan updated successfully', 'success');
    } catch (error) {
        console.error('Error updating leave:', error);
        showToast('Failed to update leave plan', 'error');
    }
}

async function deleteLeaveConfirm(leaveId) {
    if (confirm('Are you sure you want to delete this leave plan?')) {
        try {
            await API.deleteLeave(leaveId);
            await loadLeaves();
            showToast('Leave plan deleted successfully', 'success');
        } catch (error) {
            console.error('Error deleting leave:', error);
            showToast('Failed to delete leave plan', 'error');
        }
    }
}

// Users Management (Admin Only)
async function loadUsers() {
    try {
        // Load teams for dropdown
        await loadTeamsForUserDropdown();
        
        const users = await API.getUsers();
        const tbody = document.getElementById('usersTableBody');
        tbody.innerHTML = '';
        
        const role = localStorage.getItem('role');
        const isAdmin = role === 'admin';
        
        users.forEach(user => {
            const row = document.createElement('tr');
            const statusBadge = user.isActive ?
                '<span class="status-badge status-approved">Active</span>' :
                '<span class="status-badge status-rejected">Inactive</span>';
            
            const lastLogin = user.lastLogin ?
                new Date(user.lastLogin).toLocaleString() : 'Never';
            
            // Only admins can edit/delete users, and the default 'admin' user is protected
            const editButton = isAdmin && user.username !== 'admin' ? `
                <button class="btn btn-info btn-small" onclick="showEditUserModal(${user.userId}, '${user.username.replace(/'/g, "\\'")}', '${user.fullName.replace(/'/g, "\\'")}', '${user.email || ''}', '${user.phone || ''}', ${user.teamId || 'null'}, '${user.role}')">
                    ✏️ Edit
                </button>
            ` : '';
            
            const deleteButton = isAdmin && user.username !== 'admin' ? `
                <button class="btn btn-danger btn-small" onclick="deleteUserConfirm(${user.userId}, '${user.username}')">
                    🗑️ Delete
                </button>
            ` : '<span style="color: #999;">' + (user.username === 'admin' ? 'Protected' : '-') + '</span>';
            
            row.innerHTML = `
                <td>${user.username}</td>
                <td>${user.fullName}</td>
                <td>${user.email || '-'}</td>
                <td>${user.phone || '-'}</td>
                <td>${user.teamName || '-'}</td>
                <td><span class="status-badge ${user.role === 'admin' ? 'status-pending' : 'status-approved'}">${user.role}</span></td>
                <td>${statusBadge}</td>
                <td>${lastLogin}</td>
                <td>${editButton} ${deleteButton}</td>
            `;
            tbody.appendChild(row);
        });
    } catch (error) {
        console.error('Error loading users:', error);
        showToast('Failed to load users', 'error');
    }
}

async function loadTeamsForUserDropdown() {
    try {
        const teams = await API.getTeams();
        const select = document.getElementById('newUserTeam');
        select.innerHTML = '<option value="">Select Team</option>';
        
        teams.forEach(team => {
            const option = document.createElement('option');
            option.value = team.teamId;
            option.textContent = team.teamName;
            select.appendChild(option);
        });
    } catch (error) {
        console.error('Error loading teams for user dropdown:', error);
    }
}

async function createUser() {
    const username = document.getElementById('newUsername').value.trim();
    const password = document.getElementById('newPassword').value;
    const fullName = document.getElementById('newFullName').value.trim();
    const email = document.getElementById('newEmail').value.trim();
    const phone = document.getElementById('newUserPhone').value.trim();
    const teamId = document.getElementById('newUserTeam').value;
    const role = document.getElementById('newUserRole').value;
    
    if (!username || !password || !fullName) {
        showToast('Please fill in username, password, and full name', 'warning');
        return;
    }
    
    if (!phone) {
        showToast('Mobile number is required', 'warning');
        return;
    }
    
    if (!teamId) {
        showToast('Please select a team', 'warning');
        return;
    }
    
    if (password.length < 6) {
        showToast('Password must be at least 6 characters', 'warning');
        return;
    }
    
    try {
        await API.addUser(username, password, fullName, email, phone, teamId, role);
        
        document.getElementById('newUsername').value = '';
        document.getElementById('newPassword').value = '';
        document.getElementById('newFullName').value = '';
        document.getElementById('newEmail').value = '';
        document.getElementById('newUserPhone').value = '';
        document.getElementById('newUserTeam').value = '';
        document.getElementById('newUserRole').value = 'user';
        
        await loadUsers();
        await loadMembers(); // Refresh members list since we created a member too
        showToast('User and member created successfully', 'success');
    } catch (error) {
        console.error('Error creating user:', error);
        showToast('Failed to create user. Username may already exist.', 'error');
    }
}

async function deleteUserConfirm(userId, username) {
    if (confirm(`Are you sure you want to delete user "${username}"? This action cannot be undone.`)) {
        try {
            await API.deleteUser(userId);
            await loadUsers();
            await loadMembers(); // Refresh members list to reflect deletion
            showToast('User and associated member deleted successfully', 'success');
        } catch (error) {
            console.error('Error deleting user:', error);
            showToast('Failed to delete user', 'error');
        }
    }
}

// Make functions globally accessible
window.requestLeave = requestLeave;
window.editLeave = editLeave;
window.saveLeaveEdit = saveLeaveEdit;
window.deleteLeaveConfirm = deleteLeaveConfirm;
window.createUser = createUser;
window.deleteUserConfirm = deleteUserConfirm;

// Change Password Functions
function showChangePasswordModal() {
    document.getElementById('changePasswordModal').style.display = 'block';
    // Clear previous values
    document.getElementById('changeCurrentPassword').value = '';
    document.getElementById('changeNewPassword').value = '';
    document.getElementById('changeConfirmPassword').value = '';
}

function closeChangePasswordModal() {
    document.getElementById('changePasswordModal').style.display = 'none';
}

async function changePassword() {
    const currentPasswordEl = document.getElementById('changeCurrentPassword');
    const newPasswordEl = document.getElementById('changeNewPassword');
    const confirmPasswordEl = document.getElementById('changeConfirmPassword');
    
    if (!currentPasswordEl || !newPasswordEl || !confirmPasswordEl) {
        showToast('Error: Password fields not found', 'error');
        console.error('Password input elements not found');
        return;
    }
    
    const currentPassword = currentPasswordEl.value.trim();
    const newPassword = newPasswordEl.value.trim();
    const confirmPassword = confirmPasswordEl.value.trim();
    
    // Validation
    if (!currentPassword || !newPassword || !confirmPassword) {
        showToast('Please fill in all password fields', 'warning');
        return;
    }
    
    if (newPassword.length < 6) {
        showToast('New password must be at least 6 characters long', 'warning');
        return;
    }
    
    if (newPassword !== confirmPassword) {
        showToast('New passwords do not match', 'warning');
        return;
    }
    
    if (currentPassword === newPassword) {
        showToast('New password must be different from current password', 'warning');
        return;
    }
    
    try {
        const result = await API.changePassword(currentPassword, newPassword);
        
        if (result.success) {
            showToast('Password changed successfully! Please login again.', 'success');
            closeChangePasswordModal();
            
            // Logout after 2 seconds
            setTimeout(() => {
                localStorage.clear();
                window.location.href = '/login.html';
            }, 2000);
        } else {
            showToast(result.error || 'Failed to change password', 'error');
        }
    } catch (error) {
        console.error('Error changing password:', error);
        showToast('Failed to change password', 'error');
    }
}

// Close modal when clicking outside
window.onclick = function(event) {
    const changePasswordModal = document.getElementById('changePasswordModal');
    
    if (event.target === changePasswordModal) {
        closeChangePasswordModal();
    }
}

// Toast Notification
function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast ${type}`;
    toast.style.display = 'block';
    
    setTimeout(() => {
        toast.style.display = 'none';
    }, 3000);
}

// Made with Bob

// Edit User Functions
async function showEditUserModal(userId, username, fullName, email, phone, teamId, role) {
    const modal = document.getElementById('editUserModal');
    
    // Load teams for dropdown
    try {
        const teams = await API.getTeams();
        const select = document.getElementById('editUserTeam');
        select.innerHTML = '<option value="">Select Team</option>';
        
        teams.forEach(team => {
            const option = document.createElement('option');
            option.value = team.teamId;
            option.textContent = team.teamName;
            select.appendChild(option);
        });
    } catch (error) {
        console.error('Error loading teams:', error);
    }
    
    // Populate form fields
    document.getElementById('editUserId').value = userId;
    document.getElementById('editUsername').value = username;
    document.getElementById('editFullName').value = fullName;
    document.getElementById('editEmail').value = email || '';
    document.getElementById('editPhone').value = phone || '';
    document.getElementById('editUserTeam').value = teamId || '';
    document.getElementById('editUserRole').value = role;
    
    // Show modal
    modal.style.display = 'block';
}

function closeEditUserModal() {
    document.getElementById('editUserModal').style.display = 'none';
}

async function updateUser() {
    const userId = document.getElementById('editUserId').value;
    const username = document.getElementById('editUsername').value.trim();
    const fullName = document.getElementById('editFullName').value.trim();
    const email = document.getElementById('editEmail').value.trim();
    const phone = document.getElementById('editPhone').value.trim();
    const teamId = document.getElementById('editUserTeam').value;
    const role = document.getElementById('editUserRole').value;
    
    if (!username || !fullName) {
        showToast('Please fill in username and full name', 'warning');
        return;
    }
    
    if (!teamId) {
        showToast('Please select a team', 'warning');
        return;
    }
    
    try {
        await API.updateUser(userId, username, fullName, email, phone, teamId, role);
        
        closeEditUserModal();
        await loadUsers();
        await loadMembers(); // Refresh members list
        showToast('User updated successfully', 'success');
    } catch (error) {
        console.error('Error updating user:', error);
        showToast('Failed to update user', 'error');
    }
}

// Make functions globally accessible
window.showEditUserModal = showEditUserModal;
window.closeEditUserModal = closeEditUserModal;
window.updateUser = updateUser;
