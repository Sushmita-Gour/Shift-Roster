// Holiday List Functions

// Make functions globally accessible
window.showHolidayListModal = function() {
    const modal = document.getElementById('holidayListModal');
    modal.style.display = 'flex';
    modal.classList.add('show');
    document.getElementById('holidayCountry').value = '';
    document.getElementById('holidayListContent').innerHTML = '<p style="text-align: center; color: #666;">Please select a country to view holidays</p>';
}

window.closeHolidayListModal = function() {
    const modal = document.getElementById('holidayListModal');
    modal.classList.remove('show');
    modal.style.display = 'none';
    
    // Reload roster to show holiday highlighting if a country was selected
    const selectedCountry = document.getElementById('holidayCountry').value;
    if (selectedCountry && typeof loadRoster === 'function') {
        loadRoster();
    }
}

window.displayHolidays = function() {
    const country = document.getElementById('holidayCountry').value;
    const contentDiv = document.getElementById('holidayListContent');
    
    if (!country) {
        contentDiv.innerHTML = '<p style="text-align: center; color: #666;">Please select a country to view holidays</p>';
        return;
    }
    
    const holidays = getHolidaysForCountry(country);
    
    if (holidays) {
        let html = `<h3 style="color: #2c3e50; margin-bottom: 15px;">${holidays.title}</h3>`;
        html += '<table class="data-table" style="width: 100%;">';
        html += '<thead><tr><th>Holiday</th><th>Day</th><th>Date</th></tr></thead>';
        html += '<tbody>';
        
        holidays.list.forEach(holiday => {
            html += `<tr>
                <td><strong>${holiday.name}</strong></td>
                <td>${holiday.day}</td>
                <td>${holiday.date}</td>
            </tr>`;
        });
        
        html += '</tbody></table>';
        contentDiv.innerHTML = html;
        
        // Note: Roster will be reloaded when modal is closed to show holiday highlighting
    } else {
        contentDiv.innerHTML = '<p style="text-align: center; color: #e74c3c;">Holiday data not available for this country yet.</p>';
    }
}

function getHolidaysForCountry(country) {
    const holidayData = {
        'us': {
            title: '2026 U.S. Holiday Schedule',
            list: [
                { name: 'New Year\'s Day', day: 'Thursday', date: 'January 1' },
                { name: 'Martin Luther King Jr. Day', day: 'Monday', date: 'January 19' },
                { name: 'Memorial Day', day: 'Monday', date: 'May 25' },
                { name: 'Independence Day (observed)', day: 'Friday', date: 'July 3' },
                { name: 'Labor Day', day: 'Monday', date: 'September 7' },
                { name: 'Thanksgiving Day', day: 'Thursday', date: 'November 26' },
                { name: 'Day After Thanksgiving', day: 'Friday', date: 'November 27' },
                { name: 'Christmas Day', day: 'Friday', date: 'December 25' }
            ]
        },
        'bromont': {
            title: '2026 Bromont (Canada) Holidays',
            list: [
                { name: 'New Year\'s Day', day: 'Thursday', date: 'January 1' },
                { name: 'Easter Monday', day: 'Monday', date: 'April 6' },
                { name: 'Victoria Day', day: 'Monday', date: 'May 18' },
                { name: 'Fête Nationale du Québec', day: 'Wednesday', date: 'June 24' },
                { name: 'Canada Day', day: 'Monday', date: 'June 29' },
                { name: 'Labour Day', day: 'Monday', date: 'September 7' },
                { name: 'Thanksgiving Day', day: 'Monday', date: 'October 12' },
                { name: 'Christmas Day', day: 'Friday', date: 'December 25' }
            ]
        },
        'india': {
            title: '2026 India National Holidays',
            list: [
                { name: 'Republic Day', day: 'Monday', date: 'January 26' },
                { name: 'Holi', day: 'Friday', date: 'March 13' },
                { name: 'Good Friday', day: 'Friday', date: 'April 3' },
                { name: 'Independence Day', day: 'Saturday', date: 'August 15' },
                { name: 'Gandhi Jayanti', day: 'Friday', date: 'October 2' },
                { name: 'Diwali', day: 'Sunday', date: 'November 1' },
                { name: 'Christmas Day', day: 'Friday', date: 'December 25' }
            ]
        },
        'brazil': {
            title: '2026 Brazil National Holidays',
            list: [
                { name: 'New Year\'s Day', day: 'Thursday', date: 'January 1' },
                { name: 'Carnival', day: 'Monday-Tuesday', date: 'February 16-17' },
                { name: 'Good Friday', day: 'Friday', date: 'April 3' },
                { name: 'Tiradentes Day', day: 'Tuesday', date: 'April 21' },
                { name: 'Labor Day', day: 'Friday', date: 'May 1' },
                { name: 'Independence Day', day: 'Monday', date: 'September 7' },
                { name: 'Our Lady of Aparecida', day: 'Monday', date: 'October 12' },
                { name: 'All Souls\' Day', day: 'Monday', date: 'November 2' },
                { name: 'Republic Day', day: 'Sunday', date: 'November 15' },
                { name: 'Christmas Day', day: 'Friday', date: 'December 25' }
            ]
        },
        'vietnam': {
            title: '2026 Vietnam National Holidays',
            list: [
                { name: 'New Year\'s Day', day: 'Thursday', date: 'January 1' },
                { name: 'Tet Holiday', day: 'Monday-Friday', date: 'February 16-20' },
                { name: 'Hung Kings\' Festival', day: 'Monday', date: 'April 6' },
                { name: 'Reunification Day', day: 'Thursday', date: 'April 30' },
                { name: 'International Labor Day', day: 'Friday', date: 'May 1' },
                { name: 'National Day', day: 'Wednesday', date: 'September 2' }
            ]
        },
        'mexico': {
            title: '2026 Mexico National Holidays',
            list: [
                { name: 'New Year\'s Day', day: 'Thursday', date: 'January 1' },
                { name: 'Constitution Day', day: 'Monday', date: 'February 2' },
                { name: 'Benito Juárez\'s Birthday', day: 'Monday', date: 'March 16' },
                { name: 'Labor Day', day: 'Friday', date: 'May 1' },
                { name: 'Independence Day', day: 'Wednesday', date: 'September 16' },
                { name: 'Revolution Day', day: 'Monday', date: 'November 16' },
                { name: 'Christmas Day', day: 'Friday', date: 'December 25' }
            ]
        },
        'ireland': {
            title: '2026 Ireland National Holidays',
            list: [
                { name: 'New Year\'s Day', day: 'Thursday', date: 'January 1' },
                { name: 'St. Patrick\'s Day', day: 'Tuesday', date: 'March 17' },
                { name: 'Easter Monday', day: 'Monday', date: 'April 6' },
                { name: 'May Day', day: 'Monday', date: 'May 4' },
                { name: 'June Bank Holiday', day: 'Monday', date: 'June 1' },
                { name: 'August Bank Holiday', day: 'Monday', date: 'August 3' },
                { name: 'October Bank Holiday', day: 'Monday', date: 'October 26' },
                { name: 'Christmas Day', day: 'Friday', date: 'December 25' },
                { name: 'St. Stephen\'s Day', day: 'Saturday', date: 'December 26' }
            ]
        }
    };
    
    return holidayData[country] || null;
}

// Close modal when clicking outside
window.addEventListener('click', function(event) {
    const holidayListModal = document.getElementById('holidayListModal');
    if (event.target === holidayListModal) {
        closeHolidayListModal();
    }
});

// Made with Bob
