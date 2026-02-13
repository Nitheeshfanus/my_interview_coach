const API_BASE_URL = 'http://localhost:8080/api';

// DOM Elements
const userNameSpan = document.getElementById('userName');
const interviewsTakenSpan = document.getElementById('interviewsTaken');
const lastScoreSpan = document.getElementById('lastScore');
const bestScoreSpan = document.getElementById('bestScore');
const resumeStatusDiv = document.getElementById('resumeStatus');
const logoutBtn = document.getElementById('logoutBtn');
const comingSoonModal = document.getElementById('comingSoonModal');
const modalTitle = document.getElementById('modalTitle');

// Token helpers
function getAccessToken() {
    return localStorage.getItem('accessToken');
}

function clearTokens() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
}

// Redirect to login if not authenticated
function redirectToLogin() {
    clearTokens();
    window.location.href = '../';
}

// Check authentication
function checkAuth() {
    const token = getAccessToken();
    if (!token) {
        redirectToLogin();
        return false;
    }
    return true;
}

// Fetch user info for welcome message
async function fetchUserInfo() {
    const token = getAccessToken();

    try {
        const response = await fetch(`${API_BASE_URL}/auth/me`, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });

        if (response.status === 401) {
            redirectToLogin();
            return;
        }

        if (response.ok) {
            const user = await response.json();
            userNameSpan.textContent = user.fullName || 'User';
        }
    } catch (error) {
        console.error('Error fetching user info:', error);
    }
}

// Fetch dashboard stats
async function fetchStats() {
    const token = getAccessToken();

    try {
        const response = await fetch(`${API_BASE_URL}/dashboard/stats`, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });

        if (response.status === 401) {
            redirectToLogin();
            return;
        }

        if (response.ok) {
            const stats = await response.json();
            interviewsTakenSpan.textContent = stats.interviewsTaken || 0;
            lastScoreSpan.textContent = stats.lastScore || 0;
            bestScoreSpan.textContent = stats.bestScore || 0;
        }
    } catch (error) {
        console.error('Error fetching stats:', error);
    }
}

// Fetch resume status
async function fetchResumeStatus() {
    const token = getAccessToken();

    try {
        const response = await fetch(`${API_BASE_URL}/dashboard/resume-status`, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });

        if (response.status === 401) {
            redirectToLogin();
            return;
        }

        if (response.ok) {
            const data = await response.json();
            
            if (data.hasResume) {
                resumeStatusDiv.className = 'resume-status uploaded';
                resumeStatusDiv.innerHTML = `
                    <span class="status-icon">✅</span>
                    <span class="status-text">Resume uploaded</span>
                `;
            } else {
                resumeStatusDiv.className = 'resume-status not-uploaded';
                resumeStatusDiv.innerHTML = `
                    <span class="status-icon">⚠️</span>
                    <span class="status-text">No resume uploaded – go to profile</span>
                `;
            }
        }
    } catch (error) {
        console.error('Error fetching resume status:', error);
        resumeStatusDiv.innerHTML = `
            <span class="status-icon">❌</span>
            <span class="status-text">Error loading status</span>
        `;
    }
}

// Show coming soon modal
function showComingSoon(feature) {
    modalTitle.textContent = feature + ' - Coming Soon';
    comingSoonModal.style.display = 'flex';
}

// Close modal
function closeModal() {
    comingSoonModal.style.display = 'none';
}

// Handle logout
function handleLogout() {
    clearTokens();
    window.location.href = '../';
}

// Close modal when clicking outside
comingSoonModal.addEventListener('click', (e) => {
    if (e.target === comingSoonModal) {
        closeModal();
    }
});

// Initialize dashboard
async function initDashboard() {
    if (!checkAuth()) return;

    // Fetch all data in parallel
    await Promise.all([
        fetchUserInfo(),
        fetchStats(),
        fetchResumeStatus()
    ]);
}

// Event listeners
logoutBtn.addEventListener('click', handleLogout);

// Make functions available globally for onclick handlers
window.showComingSoon = showComingSoon;
window.closeModal = closeModal;

// Initialize on page load
window.addEventListener('DOMContentLoaded', initDashboard);
