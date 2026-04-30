// SL2 Frontend Application

const API_BASE = 'http://localhost:8080/api';

// Store authentication token
let authToken = localStorage.getItem('token');
let userRole = localStorage.getItem('role');
let userId = localStorage.getItem('userId');

// Initialize app
document.addEventListener('DOMContentLoaded', () => {
    if (authToken) {
        showDashboard(userRole);
    } else {
        showLoginPage();
    }
});

// Authentication Functions
function showLogin() {
    document.getElementById('login-form').style.display = 'block';
    document.getElementById('signup-form').style.display = 'none';
    document.querySelectorAll('.tab')[0].classList.add('active');
    document.querySelectorAll('.tab')[1].classList.remove('active');
}

function showSignup() {
    document.getElementById('login-form').style.display = 'none';
    document.getElementById('signup-form').style.display = 'block';
    document.querySelectorAll('.tab')[0].classList.remove('active');
    document.querySelectorAll('.tab')[1].classList.add('active');
}

function showLoginPage() {
    hideAllPages();
    document.getElementById('login-page').style.display = 'block';
}

async function login() {
    const email = document.getElementById('login-email').value;
    const password = document.getElementById('login-password').value;
    
    try {
        const response = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });
        
        const data = await response.json();
        
        if (data.success) {
            authToken = data.data.token;
            userRole = data.data.role;
            userId = data.data.userId;
            
            localStorage.setItem('token', authToken);
            localStorage.setItem('role', userRole);
            localStorage.setItem('userId', userId);
            
            showDashboard(userRole);
        } else {
            alert(data.message || 'Login failed');
        }
    } catch (error) {
        console.error('Login error:', error);
        alert('Login failed. Please check if the backend is running.');
    }
}

async function signup() {
    const name = document.getElementById('signup-name').value;
    const email = document.getElementById('signup-email').value;
    const password = document.getElementById('signup-password').value;
    const role = document.getElementById('signup-role').value;
    
    if (!name || !email || !password || !role) {
        alert('Please fill in all fields');
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE}/auth/signup`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name, email, password, role })
        });
        
        const data = await response.json();
        
        if (data.success) {
            authToken = data.data.token;
            userRole = data.data.role;
            userId = data.data.userId;
            
            localStorage.setItem('token', authToken);
            localStorage.setItem('role', userRole);
            localStorage.setItem('userId', userId);
            
            showDashboard(userRole);
        } else {
            alert(data.message || 'Signup failed');
        }
    } catch (error) {
        console.error('Signup error:', error);
        alert('Signup failed. Please check if the backend is running.');
    }
}

function logout() {
    authToken = null;
    userRole = null;
    userId = null;
    
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('userId');
    
    showLoginPage();
}

// Dashboard Routing
function hideAllPages() {
    document.querySelectorAll('.page').forEach(page => {
        page.style.display = 'none';
    });
}

function showDashboard(role) {
    hideAllPages();
    
    switch(role) {
        case 'STUDENT':
            document.getElementById('student-dashboard').style.display = 'block';
            loadStudentDashboard();
            break;
        case 'TRAINER':
            document.getElementById('trainer-dashboard').style.display = 'block';
            loadTrainerDashboard();
            break;
        case 'INSTITUTION':
            document.getElementById('institution-dashboard').style.display = 'block';
            loadInstitutionDashboard();
            break;
        case 'PROGRAMME_MANAGER':
            document.getElementById('pm-dashboard').style.display = 'block';
            loadPMDashboard();
            break;
        case 'MONITORING_OFFICER':
            document.getElementById('monitoring-dashboard').style.display = 'block';
            loadMonitoringDashboard();
            break;
        default:
            showLoginPage();
    }
}

// API Helper
async function apiCall(endpoint, options = {}) {
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };
    
    if (authToken) {
        headers['Authorization'] = `Bearer ${authToken}`;
    }
    
    const response = await fetch(`${API_BASE}${endpoint}`, {
        ...options,
        headers
    });
    
    const data = await response.json();
    return data;
}

// Student Dashboard Functions
async function loadStudentDashboard() {
    try {
        const data = await apiCall('/sessions/my-sessions');
        
        const sessionsDiv = document.getElementById('student-sessions');
        const sessionSelect = document.getElementById('student-session-select');
        
        sessionsDiv.innerHTML = '';
        sessionSelect.innerHTML = '<option value="">Select Session</option>';
        
        if (data.success && data.data) {
            data.data.forEach(session => {
                // Add to list
                const card = createSessionCard(session);
                sessionsDiv.innerHTML += card;
                
                // Add to select
                sessionSelect.innerHTML += `<option value="${session.id}">${session.title} - ${session.sessionDate}</option>`;
            });
        }
        
        if (!data.success) {
            sessionsDiv.innerHTML = '<p>No sessions found</p>';
        }
    } catch (error) {
        console.error('Load student dashboard error:', error);
    }
}

function createSessionCard(session) {
    return `
        <div class="card">
            <h3>${session.title}</h3>
            <p>Date: ${session.sessionDate}</p>
            <p>Time: ${session.startTime} - ${session.endTime}</p>
        </div>
    `;
}

async function studentMarkAttendance() {
    const sessionId = document.getElementById('student-session-select').value;
    
    if (!sessionId) {
        alert('Please select a session');
        return;
    }
    
    try {
        const data = await apiCall('/sessions/attendance', {
            method: 'POST',
            body: JSON.stringify({
                sessionId: parseInt(sessionId),
                studentId: parseInt(userId),
                isPresent: true
            })
        });
        
        if (data.success) {
            alert('Attendance marked successfully!');
        } else {
            alert(data.message || 'Failed to mark attendance');
        }
    } catch (error) {
        console.error('Mark attendance error:', error);
        alert('Failed to mark attendance');
    }
}

// Trainer Dashboard Functions
async function loadTrainerDashboard() {
    try {
        // Load trainer's sessions
        const sessionsData = await apiCall('/sessions/trainer');
        
        const sessionsDiv = document.getElementById('trainer-sessions');
        const sessionSelect = document.getElementById('trainer-session-select');
        const batchSelect = document.getElementById('session-batch');
        const inviteBatchSelect = document.getElementById('invite-batch-select');
        
        sessionsDiv.innerHTML = '';
        sessionSelect.innerHTML = '<option value="">Select Session</option>';
        batchSelect.innerHTML = '<option value="">Select Batch</option>';
        inviteBatchSelect.innerHTML = '<option value="">Select Batch</option>';
        
        if (sessionsData.success && sessionsData.data) {
            sessionsData.data.forEach(session => {
                const card = createSessionCard(session);
                sessionsDiv.innerHTML += card;
                sessionSelect.innerHTML += `<option value="${session.id}">${session.title}</option>`;
            });
        }
        
        // Load batches for creation and invites
        const batchesData = await apiCall('/batches');
        
        if (batchesData.success && batchesData.data) {
            batchesData.data.forEach(batch => {
                batchSelect.innerHTML += `<option value="${batch.id}">${batch.name}</option>`;
                inviteBatchSelect.innerHTML += `<option value="${batch.id}">${batch.name}</option>`;
            });
        }
        
        if (!sessionsData.success) {
            sessionsDiv.innerHTML = '<p>No sessions found</p>';
        }
    } catch (error) {
        console.error('Load trainer dashboard error:', error);
    }
}

async function createSession() {
    const title = document.getElementById('session-title').value;
    const sessionDate = document.getElementById('session-date').value;
    const startTime = document.getElementById('session-start').value;
    const endTime = document.getElementById('session-end').value;
    const batchId = document.getElementById('session-batch').value;
    
    if (!title || !sessionDate || !startTime || !endTime || !batchId) {
        alert('Please fill in all fields');
        return;
    }
    
    try {
        const data = await apiCall('/sessions', {
            method: 'POST',
            body: JSON.stringify({
                title,
                sessionDate,
                startTime,
                endTime,
                batchId: parseInt(batchId)
            })
        });
        
        if (data.success) {
            alert('Session created successfully!');
            loadTrainerDashboard();
        } else {
            alert(data.message || 'Failed to create session');
        }
    } catch (error) {
        console.error('Create session error:', error);
        alert('Failed to create session');
    }
}

async function trainerViewAttendance() {
    const sessionId = document.getElementById('trainer-session-select').value;
    
    if (!sessionId) {
        alert('Please select a session');
        return;
    }
    
    try {
        const data = await apiCall(`/sessions/${sessionId}/attendance`);
        
        const attendanceDiv = document.getElementById('trainer-attendance-list');
        
        if (data.success && data.data && data.data.length > 0) {
            let html = '<table><thead><tr><th>Student</th><th>Present</th></tr></thead><tbody>';
            
            data.data.forEach(attendance => {
                html += `<tr><td>${attendance.student?.name || 'N/A'}</td><td>${attendance.isPresent ? 'Yes' : 'No'}</td></tr>`;
            });
            
            html += '</tbody></table>';
            attendanceDiv.innerHTML = html;
        } else {
            attendanceDiv.innerHTML = '<p>No attendance records found</p>';
        }
    } catch (error) {
        console.error('View attendance error:', error);
    }
}

async function generateInviteLink() {
    const batchId = document.getElementById('invite-batch-select').value;
    
    if (!batchId) {
        alert('Please select a batch');
        return;
    }
    
    try {
        const data = await apiCall('/invites/generate', {
            method: 'POST',
            body: JSON.stringify({
                batchId: parseInt(batchId),
                maxUses: 50
            })
        });
        
        const resultDiv = document.getElementById('invite-link-result');
        
        if (data.success) {
            const inviteLink = `${window.location.origin}/?invite=${data.data.token}`;
            resultDiv.innerHTML = `
                <div class="success">
                    <p>Invite Link Generated!</p>
                    <input type="text" value="${inviteLink}" readonly>
                    <button onclick="copyInviteLink()">Copy Link</button>
                </div>
            `;
        } else {
            resultDiv.innerHTML = `<p class="error">${data.message || 'Failed to generate invite link'}</p>`;
        }
    } catch (error) {
        console.error('Generate invite error:', error);
    }
}

function copyInviteLink() {
    const input = document.querySelector('#invite-link-result input');
    input.select();
    document.execCommand('copy');
    alert('Link copied to clipboard!');
}

// Institution Dashboard Functions
async function loadInstitutionDashboard() {
    try {
        const batchesData = await apiCall('/batches');
        const trainersData = await apiCall('/dashboard/trainers');
        
        const batchesDiv = document.getElementById('institution-batches');
        const trainersDiv = document.getElementById('institution-trainers');
        const summaryDiv = document.getElementById('institution-summary');
        
        batchesDiv.innerHTML = '';
        trainersDiv.innerHTML = '';
        
        if (batchesData.success && batchesData.data) {
            batchesData.data.forEach(batch => {
                const card = createBatchCard(batch);
                batchesDiv.innerHTML += card;
                
                // Get attendance summary for batch
                getBatchSummary(batch.id, summaryDiv);
            });
        }
        
        if (trainersData.success && trainersData.data) {
            trainersData.data.forEach(trainer => {
                trainersDiv.innerHTML += `<div class="list-item"><span>${trainer.name}</span><span>${trainer.email}</span></div>`;
            });
        }
        
        if (!batchesData.success) {
            batchesDiv.innerHTML = '<p>No batches found</p>';
        }
        if (!trainersData.success) {
            trainersDiv.innerHTML = '<p>No trainers found</p>';
        }
    } catch (error) {
        console.error('Load institution dashboard error:', error);
    }
}

function createBatchCard(batch) {
    return `
        <div class="card">
            <h3>${batch.name}</h3>
            <p>Students: ${batch.studentCount || 0}</p>
        </div>
    `;
}

async function getBatchSummary(batchId, container) {
    try {
        const data = await apiCall(`/sessions/batch/${batchId}/summary`);
        
        if (data.success && data.data) {
            container.innerHTML += `
                <div class="stat-card">
                    <div class="value">${data.data.attendance_rate.toFixed(1)}%</div>
                    <div class="label">Attendance Rate</div>
                </div>
            `;
        }
    } catch (error) {
        console.error('Get batch summary error:', error);
    }
}

// Programme Manager Dashboard Functions
async function loadPMDashboard() {
    try {
        const institutionsData = await apiCall('/dashboard/institutions');
        const summariesData = await apiCall('/sessions/programme/summary');
        
        const institutionsDiv = document.getElementById('pm-institutions');
        const summariesDiv = document.getElementById('pm-summaries');
        
        institutionsDiv.innerHTML = '';
        summariesDiv.innerHTML = '';
        
        if (institutionsData.success && institutionsData.data) {
            institutionsData.data.forEach(inst => {
                institutionsDiv.innerHTML += `<div class="list-item"><span>${inst.name}</span><span>${inst.email}</span></div>`;
            });
        }
        
        if (summariesData.success && summariesData.data) {
            summariesDiv.innerHTML = `
                <div class="stats">
                    <div class="stat-card">
                        <div class="value">${summariesData.data.present}</div>
                        <div class="label">Present</div>
                    </div>
                    <div class="stat-card">
                        <div class="value">${summariesData.data.total}</div>
                        <div class="label">Total</div>
                    </div>
                    <div class="stat-card">
                        <div class="value">${summariesData.data.attendance_rate.toFixed(1)}%</div>
                        <div class="label">Attendance Rate</div>
                    </div>
                </div>
            `;
        }
    } catch (error) {
        console.error('Load PM dashboard error:', error);
    }
}

// Monitoring Officer Dashboard Functions
async function loadMonitoringDashboard() {
    try {
        const data = await apiCall('/sessions/programme/summary');
        
        const summaryDiv = document.getElementById('monitoring-summary');
        
        if (data.success && data.data) {
            summaryDiv.innerHTML = `
                <div class="stats">
                    <div class="stat-card">
                        <div class="value">${data.data.present}</div>
                        <div class="label">Present</div>
                    </div>
                    <div class="stat-card">
                        <div class="value">${data.data.total}</div>
                        <div class="label">Total</div>
                    </div>
                    <div class="stat-card">
                        <div class="value">${data.data.attendance_rate.toFixed(1)}%</div>
                        <div class="label">Attendance Rate</div>
                    </div>
                </div>
            `;
        } else {
            summaryDiv.innerHTML = '<p>No data available</p>';
        }
    } catch (error) {
        console.error('Load monitoring dashboard error:', error);
    }
}

// Check for invite token in URL
function checkInviteToken() {
    const urlParams = new URLSearchParams(window.location.search);
    const inviteToken = urlParams.get('invite');
    
    if (inviteToken) {
        // Show signup with invite token
        showSignup();
        // Store invite token for signup
        document.getElementById('signup-invite-token').value = inviteToken;
    }
}

// Check URL params on load
checkInviteToken();
