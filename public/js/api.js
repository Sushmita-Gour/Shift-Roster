// API Communication Module
const API_BASE = 'http://localhost:8080/api';

const API = {
    // Authentication
    async login(username, password) {
        const response = await fetch(`${API_BASE}/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        return await response.json();
    },

    async logout() {
        const sessionId = localStorage.getItem('sessionId');
        const response = await fetch(`${API_BASE}/logout`, {
            method: 'POST',
            headers: { 'X-Session-ID': sessionId }
        });
        return await response.json();
    },

    async validateSession() {
        const sessionId = localStorage.getItem('sessionId');
        const response = await fetch(`${API_BASE}/validate-session`, {
            headers: { 'X-Session-ID': sessionId }
        });
        return await response.json();
    },

    async changePassword(currentPassword, newPassword) {
        const sessionId = localStorage.getItem('sessionId');
        const response = await fetch(`${API_BASE}/change-password`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Session-ID': sessionId
            },
            body: JSON.stringify({ currentPassword, newPassword })
        });
        return await response.json();
    },

    async getUsers() {
        const sessionId = localStorage.getItem('sessionId');
        const response = await fetch(`${API_BASE}/users`, {
            headers: { 'X-Session-ID': sessionId }
        });
        return await response.json();
    },

    async addUser(username, password, fullName, email, phone, teamId, role) {
        const sessionId = localStorage.getItem('sessionId');
        const response = await fetch(`${API_BASE}/users`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Session-ID': sessionId
            },
            body: JSON.stringify({ username, password, fullName, email, phone, teamId, role })
        });
        return await response.json();
    },

    // Teams
    async getTeams() {
        const response = await fetch(`${API_BASE}/teams`);
        return await response.json();
    },

    async addTeam(teamName, description) {
        const response = await fetch(`${API_BASE}/teams`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ teamName, description })
        });
        return await response.json();
    },

    async deleteTeam(teamId) {
        const response = await fetch(`${API_BASE}/teams?id=${teamId}`, {
            method: 'DELETE'
        });
        return await response.json();
    },

    async updateTeam(teamId, teamName, description) {
        const response = await fetch(`${API_BASE}/teams`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ teamId, teamName, description })
        });
        return await response.json();
    },

    // Members
    async getMembers(teamId = null) {
        const url = teamId ? `${API_BASE}/members?teamId=${teamId}` : `${API_BASE}/members`;
        const response = await fetch(url);
        return await response.json();
    },

    async addMember(teamId, memberName, email, phone) {
        const response = await fetch(`${API_BASE}/members`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ teamId, memberName, email, phone })
        });
        return await response.json();
    },

    async deleteMember(memberId) {
        const response = await fetch(`${API_BASE}/members?id=${memberId}`, {
            method: 'DELETE'
        });
        return await response.json();
    },

    async linkMemberToUser(memberId, userId) {
        const sessionId = localStorage.getItem('sessionId');
        const response = await fetch(`${API_BASE}/members/link`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Session-ID': sessionId
            },
            body: JSON.stringify({ memberId, userId })
        });
        return await response.json();
    },

    // Shift Types
    async getShiftTypes() {
        const response = await fetch(`${API_BASE}/shifts`);
        return await response.json();
    },

    // Roster
    async getRoster(startDate, endDate) {
        const response = await fetch(`${API_BASE}/roster?startDate=${startDate}&endDate=${endDate}`);
        return await response.json();
    },

    async assignShift(memberId, date, shiftId, isManual = true, notes = '') {
        const response = await fetch(`${API_BASE}/roster`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ memberId, date, shiftId, isManual, notes })
        });
        return await response.json();
    },

    async deleteRosterEntry(memberId, date) {
        const response = await fetch(`${API_BASE}/roster?memberId=${memberId}&date=${date}`, {
            method: 'DELETE'
        });
        return await response.json();
    },

    async generateRoster(month) {
        const response = await fetch(`${API_BASE}/generate`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ month })
        });
        return await response.json();
    },
    async deleteRoster(month) {
        const sessionId = localStorage.getItem('sessionId');
        const response = await fetch(`${API_BASE}/roster/delete`, {
            method: 'DELETE',
            headers: { 
                'Content-Type': 'application/json',
                'X-Session-ID': sessionId
            },
            body: JSON.stringify({ month })
        });
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Failed to delete roster');
        }
        return await response.json();
    },


    // Leaves
    async getLeaves(memberId = null) {
        const url = memberId ? `${API_BASE}/leaves?memberId=${memberId}` : `${API_BASE}/leaves`;
        const response = await fetch(url);
        return await response.json();
    },

    async addLeave(memberId, leaveType, startDate, endDate, reason) {
        const sessionId = localStorage.getItem('sessionId');
        const response = await fetch(`${API_BASE}/leaves`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Session-ID': sessionId
            },
            body: JSON.stringify({ memberId, leaveType, startDate, endDate, reason })
        });
        return await response.json();
    },

    async updateLeaveStatus(leaveId, status, approvedBy = 'Admin') {
        const response = await fetch(`${API_BASE}/leaves`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ leaveId, status, approvedBy })
        });
        return await response.json();
    },

    // Availability
    async getAvailability(memberId, date) {
        const response = await fetch(`${API_BASE}/availability?memberId=${memberId}&date=${date}`);
        return await response.json();
    },

    async setAvailability(memberId, date, isAvailable, preferredShiftId = null, notes = '') {
        const response = await fetch(`${API_BASE}/availability`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ memberId, date, isAvailable, preferredShiftId, notes })
        });
        return await response.json();
    },

    async updateLeave(leaveId, leaveType, startDate, endDate, reason) {
        const sessionId = localStorage.getItem('sessionId');
        const response = await fetch(`${API_BASE}/leaves`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'X-Session-ID': sessionId
            },
            body: JSON.stringify({ leaveId, leaveType, startDate, endDate, reason })
        });
        return await response.json();
    },

    async deleteLeave(leaveId) {
        const sessionId = localStorage.getItem('sessionId');
        const response = await fetch(`${API_BASE}/leaves?id=${leaveId}`, {
            method: 'DELETE',
            headers: { 'X-Session-ID': sessionId }
        });
        return await response.json();
    },

    async updateUser(userId, username, fullName, email, phone, teamId, role) {
        const sessionId = localStorage.getItem('sessionId');
        const response = await fetch(`${API_BASE}/users`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'X-Session-ID': sessionId
            },
            body: JSON.stringify({ userId, username, fullName, email, phone, teamId, role })
        });
        return await response.json();
    },

    async deleteUser(userId) {
        const sessionId = localStorage.getItem('sessionId');
        const response = await fetch(`${API_BASE}/users?id=${userId}`, {
            method: 'DELETE',
            headers: { 'X-Session-ID': sessionId }
        });
        return await response.json();
    }
};

// Made with Bob
