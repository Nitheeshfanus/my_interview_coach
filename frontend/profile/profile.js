const API_BASE_URL = 'http://localhost:8080/api/profile';

const profileForm = document.getElementById('profileForm');
const profileMessage = document.getElementById('profileMessage');

const fullNameInput = document.getElementById('fullName');
const emailInput = document.getElementById('email');
const phoneInput = document.getElementById('phone');
const targetRoleInput = document.getElementById('targetRole');
const experienceInput = document.getElementById('experience');
const educationInput = document.getElementById('education');
const skillsInput = document.getElementById('skills');

function getAccessToken() {
    return localStorage.getItem('accessToken');
}

function redirectToLogin() {
    window.location.href = '../';
}

function showMessage(message, isError = true) {
    profileMessage.textContent = message;
    profileMessage.classList.remove('error', 'success');
    profileMessage.classList.add(isError ? 'error' : 'success');
}

function clearMessage() {
    profileMessage.textContent = '';
    profileMessage.classList.remove('error', 'success');
}

function setLoading(button, isLoading) {
    const textSpan = button.querySelector('.btn-text');
    const loaderSpan = button.querySelector('.btn-loader');

    if (isLoading) {
        textSpan.style.display = 'none';
        loaderSpan.style.display = 'inline';
        button.disabled = true;
    } else {
        textSpan.style.display = 'inline';
        loaderSpan.style.display = 'none';
        button.disabled = false;
    }
}

function populateForm(data) {
    fullNameInput.value = data.fullName || '';
    emailInput.value = data.email || '';
    phoneInput.value = data.phone || '';
    targetRoleInput.value = data.targetRole || '';
    experienceInput.value = data.experience || '';
    educationInput.value = data.education || '';
    skillsInput.value = data.skills || '';
}

async function fetchProfile() {
    const token = getAccessToken();
    if (!token) {
        showMessage('Please log in to view your profile.', true);
        redirectToLogin();
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/me`, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
        });

        if (response.status === 401 || response.status === 403) {
            showMessage('Session expired. Please log in again.', true);
            localStorage.removeItem('accessToken');
            localStorage.removeItem('refreshToken');
            setTimeout(() => redirectToLogin(), 2000);
            return;
        }

        const data = await response.json();

        if (!response.ok) {
            showMessage(data.message || 'Unable to load profile.', true);
            return;
        }

        populateForm(data);
        clearMessage();

        // Set userId for resume upload
        currentUserId = data.userId;

        // Check if resume already uploaded
        if (data.hasResume) {
            showResumeStatus('Resume uploaded');
        } else {
            showUploadArea();
        }
    } catch (error) {
        console.error('Profile load error:', error);
        showMessage('Unable to connect to server. Please try again later.', true);
    }
}

async function updateProfile(event) {
    event.preventDefault();
    clearMessage();

    const token = getAccessToken();
    if (!token) {
        showMessage('Please log in to update your profile.', true);
        return;
    }

    const submitBtn = profileForm.querySelector('button[type="submit"]');
    setLoading(submitBtn, true);

    const payload = {
        fullName: fullNameInput.value.trim(),
        phone: phoneInput.value.trim(),
        targetRole: targetRoleInput.value.trim(),
        experience: experienceInput.value.trim(),
        education: educationInput.value.trim(),
        skills: skillsInput.value.trim(),
    };

    try {
        const response = await fetch(`${API_BASE_URL}/me`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`,
            },
            body: JSON.stringify(payload),
        });

        if (response.status === 401) {
            showMessage('Session expired. Please log in again.', true);
            return;
        }

        const data = await response.json();

        if (!response.ok) {
            showMessage(data.message || 'Unable to update profile.', true);
            return;
        }

        populateForm(data);
        showMessage('Profile updated successfully', false);
    } catch (error) {
        console.error('Profile update error:', error);
        showMessage('Unable to connect to server. Please try again later.', true);
    } finally {
        setLoading(submitBtn, false);
    }
}

profileForm.addEventListener('submit', updateProfile);

// ===========================================
// Resume Upload Functionality
// ===========================================

const resumeUploadArea = document.getElementById('resumeUploadArea');
const resumeInput = document.getElementById('resumeInput');
const resumeStatus = document.getElementById('resumeStatus');
const resumeFileName = document.getElementById('resumeFileName');
const resumeMessage = document.getElementById('resumeMessage');
const changeResumeBtn = document.getElementById('changeResumeBtn');
const downloadResumeBtn = document.getElementById('downloadResumeBtn');
const uploadProgress = document.getElementById('uploadProgress');
const progressFill = document.getElementById('progressFill');

let currentUserId = null;

function showResumeMessage(message, isError = true) {
    resumeMessage.textContent = message;
    resumeMessage.classList.remove('error', 'success');
    resumeMessage.classList.add(isError ? 'error' : 'success');
}

function clearResumeMessage() {
    resumeMessage.textContent = '';
    resumeMessage.classList.remove('error', 'success');
}

function showUploadArea() {
    resumeUploadArea.style.display = 'block';
    resumeStatus.style.display = 'none';
}

function showResumeStatus(fileName) {
    resumeUploadArea.style.display = 'none';
    resumeStatus.style.display = 'flex';
    resumeFileName.textContent = fileName;
}

function validatePDF(file) {
    const validTypes = ['application/pdf'];
    const maxSize = 5 * 1024 * 1024; // 5MB

    if (!validTypes.includes(file.type)) {
        return { valid: false, error: 'Only PDF files are allowed' };
    }

    if (file.size > maxSize) {
        return { valid: false, error: 'File size exceeds 5MB limit' };
    }

    return { valid: true };
}

async function uploadResume(file) {
    clearResumeMessage();

    const validation = validatePDF(file);
    if (!validation.valid) {
        showResumeMessage(validation.error, true);
        return;
    }

    const token = getAccessToken();
    if (!token) {
        showResumeMessage('Please log in to upload your resume.', true);
        return;
    }

    if (!currentUserId) {
        showResumeMessage('Unable to identify user. Please refresh the page.', true);
        return;
    }

    // Show progress
    uploadProgress.style.display = 'block';
    progressFill.style.width = '0%';

    const formData = new FormData();
    formData.append('file', file);

    try {
        // Simulate progress
        let progress = 0;
        const progressInterval = setInterval(() => {
            progress += 10;
            if (progress <= 90) {
                progressFill.style.width = progress + '%';
            }
        }, 100);

        const response = await fetch(`${API_BASE_URL}/${currentUserId}/upload-resume`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`
            },
            body: formData
        });

        clearInterval(progressInterval);
        progressFill.style.width = '100%';

        const data = await response.json();

        setTimeout(() => {
            uploadProgress.style.display = 'none';
            progressFill.style.width = '0%';

            if (!response.ok) {
                showResumeMessage(data.message || 'Failed to upload resume', true);
                return;
            }

            showResumeStatus(data.fileName || file.name);
            showResumeMessage('Resume uploaded successfully!', false);
        }, 300);

    } catch (error) {
        console.error('Resume upload error:', error);
        uploadProgress.style.display = 'none';
        showResumeMessage('Unable to connect to server. Please try again.', true);
    }
}

// Click to upload
resumeUploadArea.addEventListener('click', () => {
    resumeInput.click();
});

// File selected via input
resumeInput.addEventListener('change', (e) => {
    const file = e.target.files[0];
    if (file) {
        uploadResume(file);
    }
});

// Drag and drop
resumeUploadArea.addEventListener('dragover', (e) => {
    e.preventDefault();
    resumeUploadArea.classList.add('drag-over');
});

resumeUploadArea.addEventListener('dragleave', () => {
    resumeUploadArea.classList.remove('drag-over');
});

resumeUploadArea.addEventListener('drop', (e) => {
    e.preventDefault();
    resumeUploadArea.classList.remove('drag-over');
    
    const file = e.dataTransfer.files[0];
    if (file) {
        uploadResume(file);
    }
});

// Change resume button
changeResumeBtn.addEventListener('click', () => {
    showUploadArea();
    clearResumeMessage();
});

// Download resume button
downloadResumeBtn.addEventListener('click', async () => {
    const token = getAccessToken();
    if (!token || !currentUserId) {
        showResumeMessage('Unable to download. Please refresh the page.', true);
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/${currentUserId}/download-resume`, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });

        if (!response.ok) {
            showResumeMessage('Failed to download resume', true);
            return;
        }

        // Get filename from Content-Disposition header or use default
        const contentDisposition = response.headers.get('Content-Disposition');
        let fileName = 'resume.pdf';
        if (contentDisposition) {
            const match = contentDisposition.match(/filename="?([^"]+)"?/);
            if (match) fileName = match[1];
        }

        // Create blob and download
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = fileName;
        document.body.appendChild(a);
        a.click();
        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);

        showResumeMessage('Resume downloaded!', false);
    } catch (error) {
        console.error('Resume download error:', error);
        showResumeMessage('Failed to download resume', true);
    }
});

// Check resume status on load
async function checkResumeStatus() {
    const token = getAccessToken();
    if (!token || !currentUserId) return;

    try {
        const response = await fetch(`${API_BASE_URL}/${currentUserId}/resume-status`, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });

        if (response.ok) {
            const data = await response.json();
            if (data.message === 'Resume uploaded') {
                showResumeStatus('Resume uploaded');
            }
        }
    } catch (error) {
        console.error('Resume status check error:', error);
    }
}

window.addEventListener('DOMContentLoaded', () => {
    fetchProfile();
});
