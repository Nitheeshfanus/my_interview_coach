/**
 * ===========================================
 * AI Interview Coach - Authentication Script
 * ===========================================
 * 
 * This script handles:
 * - Form validation (client-side)
 * - API calls (to Spring Boot backend)
 * - View switching (login ↔ signup ↔ welcome)
 * - Error/success message display
 */

// ===========================================
// Configuration
// ===========================================

/**
 * API Base URL
 * Change this to match your backend server address
 */
const API_BASE_URL = 'http://localhost:8080/api/auth';

// ===========================================
// DOM Elements
// ===========================================

// Views
const loginView = document.getElementById('loginView');
const signupView = document.getElementById('signupView');
const welcomeView = document.getElementById('welcomeView');

// Forms
const loginForm = document.getElementById('loginForm');
const signupForm = document.getElementById('signupForm');

// Login Form Inputs
const loginEmail = document.getElementById('loginEmail');
const loginPassword = document.getElementById('loginPassword');
const loginEmailError = document.getElementById('loginEmailError');
const loginPasswordError = document.getElementById('loginPasswordError');
const loginServerMessage = document.getElementById('loginServerMessage');

// Signup Form Inputs
const signupName = document.getElementById('signupName');
const signupEmail = document.getElementById('signupEmail');
const signupPassword = document.getElementById('signupPassword');
const signupConfirmPassword = document.getElementById('signupConfirmPassword');
const signupNameError = document.getElementById('signupNameError');
const signupEmailError = document.getElementById('signupEmailError');
const signupPasswordError = document.getElementById('signupPasswordError');
const signupConfirmPasswordError = document.getElementById('signupConfirmPasswordError');
const signupServerMessage = document.getElementById('signupServerMessage');

// Navigation Links
const showSignupLink = document.getElementById('showSignup');
const showLoginLink = document.getElementById('showLogin');

// Welcome View Elements
const userNameSpan = document.getElementById('userName');
const logoutBtn = document.getElementById('logoutBtn');

// ===========================================
// Utility Functions
// ===========================================

/**
 * Validate email format using regex
 * @param {string} email - Email to validate
 * @returns {boolean} - True if valid email format
 */
function isValidEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

/**
 * Show error message below an input field
 * @param {HTMLElement} input - Input element
 * @param {HTMLElement} errorSpan - Error message span
 * @param {string} message - Error message to display
 */
function showError(input, errorSpan, message) {
    input.classList.add('error');
    errorSpan.textContent = message;
    errorSpan.classList.add('visible');
}

/**
 * Clear error message from an input field
 * @param {HTMLElement} input - Input element
 * @param {HTMLElement} errorSpan - Error message span
 */
function clearError(input, errorSpan) {
    input.classList.remove('error');
    errorSpan.textContent = '';
    errorSpan.classList.remove('visible');
}

/**
 * Show server message (success or error)
 * @param {HTMLElement} element - Message container element
 * @param {string} message - Message to display
 * @param {boolean} isError - True for error, false for success
 */
function showServerMessage(element, message, isError = true) {
    element.textContent = message;
    element.classList.remove('error', 'success');
    element.classList.add(isError ? 'error' : 'success');
}

/**
 * Hide server message
 * @param {HTMLElement} element - Message container element
 */
function hideServerMessage(element) {
    element.textContent = '';
    element.classList.remove('error', 'success');
}

/**
 * Set button loading state
 * @param {HTMLElement} button - Button element
 * @param {boolean} isLoading - True to show loading, false to show normal
 */
function setButtonLoading(button, isLoading) {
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

// ===========================================
// View Switching Functions
// ===========================================

/**
 * Switch to login view
 * Clears all form fields and error messages
 */
function showLoginView() {
    // Hide other views
    signupView.style.display = 'none';
    welcomeView.style.display = 'none';
    
    // Show login view
    loginView.style.display = 'block';
    
    // Clear form
    loginForm.reset();
    clearError(loginEmail, loginEmailError);
    clearError(loginPassword, loginPasswordError);
    hideServerMessage(loginServerMessage);
    
    // Focus on first input
    loginEmail.focus();
}

/**
 * Switch to signup view
 * Clears all form fields and error messages
 */
function showSignupView() {
    // Hide other views
    loginView.style.display = 'none';
    welcomeView.style.display = 'none';
    
    // Show signup view
    signupView.style.display = 'block';
    
    // Clear form
    signupForm.reset();
    clearError(signupName, signupNameError);
    clearError(signupEmail, signupEmailError);
    clearError(signupPassword, signupPasswordError);
    clearError(signupConfirmPassword, signupConfirmPasswordError);
    hideServerMessage(signupServerMessage);
    
    // Focus on first input
    signupName.focus();
}

/**
 * Switch to welcome view (after successful login)
 * @param {string} userName - User's full name to display
 */
function showWelcomeView(userName) {
    // Hide auth views
    loginView.style.display = 'none';
    signupView.style.display = 'none';
    
    // Show welcome view
    welcomeView.style.display = 'block';
    
    // Update user name
    userNameSpan.textContent = userName;
}

// ===========================================
// Form Validation Functions
// ===========================================

/**
 * Validate login form
 * @returns {boolean} - True if all fields are valid
 */
function validateLoginForm() {
    let isValid = true;
    
    // Clear previous errors
    clearError(loginEmail, loginEmailError);
    clearError(loginPassword, loginPasswordError);
    
    // Validate email
    const email = loginEmail.value.trim();
    if (!email) {
        showError(loginEmail, loginEmailError, 'Email is required');
        isValid = false;
    } else if (!isValidEmail(email)) {
        showError(loginEmail, loginEmailError, 'Please enter a valid email');
        isValid = false;
    }
    
    // Validate password
    const password = loginPassword.value;
    if (!password) {
        showError(loginPassword, loginPasswordError, 'Password is required');
        isValid = false;
    } else if (password.length < 6) {
        showError(loginPassword, loginPasswordError, 'Password must be at least 6 characters');
        isValid = false;
    }
    
    return isValid;
}

/**
 * Validate signup form
 * @returns {boolean} - True if all fields are valid
 */
function validateSignupForm() {
    let isValid = true;
    
    // Clear previous errors
    clearError(signupName, signupNameError);
    clearError(signupEmail, signupEmailError);
    clearError(signupPassword, signupPasswordError);
    clearError(signupConfirmPassword, signupConfirmPasswordError);
    
    // Validate full name
    const name = signupName.value.trim();
    if (!name) {
        showError(signupName, signupNameError, 'Full name is required');
        isValid = false;
    } else if (name.length < 2) {
        showError(signupName, signupNameError, 'Name must be at least 2 characters');
        isValid = false;
    }
    
    // Validate email
    const email = signupEmail.value.trim();
    if (!email) {
        showError(signupEmail, signupEmailError, 'Email is required');
        isValid = false;
    } else if (!isValidEmail(email)) {
        showError(signupEmail, signupEmailError, 'Please enter a valid email');
        isValid = false;
    }
    
    // Validate password
    const password = signupPassword.value;
    if (!password) {
        showError(signupPassword, signupPasswordError, 'Password is required');
        isValid = false;
    } else if (password.length < 6) {
        showError(signupPassword, signupPasswordError, 'Password must be at least 6 characters');
        isValid = false;
    }
    
    // Validate confirm password
    const confirmPassword = signupConfirmPassword.value;
    if (!confirmPassword) {
        showError(signupConfirmPassword, signupConfirmPasswordError, 'Please confirm your password');
        isValid = false;
    } else if (password !== confirmPassword) {
        showError(signupConfirmPassword, signupConfirmPasswordError, 'Passwords do not match');
        isValid = false;
    }
    
    return isValid;
}

// ===========================================
// API Functions
// ===========================================

/**
 * Store tokens in localStorage
 */
function storeTokens(accessToken, refreshToken) {
    localStorage.setItem('accessToken', accessToken);
    localStorage.setItem('refreshToken', refreshToken);
}

/**
 * Clear tokens from localStorage
 */
function clearTokens() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
}

/**
 * Get access token from localStorage
 */
function getAccessToken() {
    return localStorage.getItem('accessToken');
}

/**
 * Call the login API
 * @param {string} email - User's email
 * @param {string} password - User's password
 * @returns {Promise<Object>} - API response
 */
async function loginAPI(email, password) {
    const response = await fetch(`${API_BASE_URL}/login`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({ email, password }),
    });
    
    const data = await response.json();
    
    // Convert to consistent format
    if (response.ok) {
        return { success: true, data };
    } else {
        return { success: false, message: data.message || 'Login failed' };
    }
}

/**
 * Call the signup API
 * @param {string} fullName - User's full name
 * @param {string} email - User's email
 * @param {string} password - User's password
 * @returns {Promise<Object>} - API response
 */
async function signupAPI(fullName, email, password) {
    const response = await fetch(`${API_BASE_URL}/signup`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({ fullName, email, password }),
    });
    
    const data = await response.json();
    
    // Convert to consistent format
    if (response.ok) {
        return { success: true, data };
    } else {
        return { success: false, message: data.message || 'Signup failed' };
    }
}

// ===========================================
// Form Submit Handlers
// ===========================================

/**
 * Handle login form submission
 * @param {Event} event - Form submit event
 */
async function handleLogin(event) {
    // Prevent page reload
    event.preventDefault();
    
    // Hide any previous server message
    hideServerMessage(loginServerMessage);
    
    // Validate form
    if (!validateLoginForm()) {
        return; // Stop if validation fails
    }
    
    // Get form data
    const email = loginEmail.value.trim();
    const password = loginPassword.value;
    
    // Get submit button and show loading
    const submitBtn = loginForm.querySelector('button[type="submit"]');
    setButtonLoading(submitBtn, true);
    
    try {
        // Call API
        const response = await loginAPI(email, password);
        
        if (response.success) {
            // Store JWT tokens
            storeTokens(response.data.accessToken, response.data.refreshToken);
            
            // Login successful - redirect to dashboard
            window.location.href = 'dashboard/';
        } else {
            // Show error message
            showServerMessage(loginServerMessage, response.message, true);
        }
    } catch (error) {
        // Network or server error
        console.error('Login error:', error);
        showServerMessage(
            loginServerMessage, 
            'Unable to connect to server. Please try again later.',
            true
        );
    } finally {
        // Hide loading
        setButtonLoading(submitBtn, false);
    }
}

/**
 * Handle signup form submission
 * @param {Event} event - Form submit event
 */
async function handleSignup(event) {
    // Prevent page reload
    event.preventDefault();
    
    // Hide any previous server message
    hideServerMessage(signupServerMessage);
    
    // Validate form
    if (!validateSignupForm()) {
        return; // Stop if validation fails
    }
    
    // Get form data
    const fullName = signupName.value.trim();
    const email = signupEmail.value.trim();
    const password = signupPassword.value;
    
    // Get submit button and show loading
    const submitBtn = signupForm.querySelector('button[type="submit"]');
    setButtonLoading(submitBtn, true);
    
    try {
        // Call API
        const response = await signupAPI(fullName, email, password);
        
        if (response.success) {
            // Store JWT tokens
            storeTokens(response.data.accessToken, response.data.refreshToken);
            
            // Signup successful - redirect to dashboard
            window.location.href = 'dashboard/';
        } else {
            // Show error message
            showServerMessage(signupServerMessage, response.message, true);
        }
    } catch (error) {
        // Network or server error
        console.error('Signup error:', error);
        showServerMessage(
            signupServerMessage,
            'Unable to connect to server. Please try again later.',
            true
        );
    } finally {
        // Hide loading
        setButtonLoading(submitBtn, false);
    }
}

/**
 * Handle logout button click
 */
function handleLogout() {
    // Clear JWT tokens
    clearTokens();
    
    // Switch back to login view
    showLoginView();
}

// ===========================================
// Real-time Validation (Clear errors on input)
// ===========================================

/**
 * Clear error when user starts typing
 * Improves UX by removing error messages as user corrects input
 */
function setupRealTimeValidation() {
    // Login form
    loginEmail.addEventListener('input', () => clearError(loginEmail, loginEmailError));
    loginPassword.addEventListener('input', () => clearError(loginPassword, loginPasswordError));
    
    // Signup form
    signupName.addEventListener('input', () => clearError(signupName, signupNameError));
    signupEmail.addEventListener('input', () => clearError(signupEmail, signupEmailError));
    signupPassword.addEventListener('input', () => clearError(signupPassword, signupPasswordError));
    signupConfirmPassword.addEventListener('input', () => clearError(signupConfirmPassword, signupConfirmPasswordError));
}

// ===========================================
// Event Listeners
// ===========================================

/**
 * Initialize all event listeners
 * Called when DOM is fully loaded
 */
function initEventListeners() {
    // Form submissions
    loginForm.addEventListener('submit', handleLogin);
    signupForm.addEventListener('submit', handleSignup);
    
    // View switching
    showSignupLink.addEventListener('click', (e) => {
        e.preventDefault();
        showSignupView();
    });
    
    showLoginLink.addEventListener('click', (e) => {
        e.preventDefault();
        showLoginView();
    });
    
    // Logout
    logoutBtn.addEventListener('click', handleLogout);
    
    // Real-time validation
    setupRealTimeValidation();
}

// ===========================================
// Session Restore
// ===========================================

/**
 * Check if user is already logged in (has valid token)
 * If so, show welcome view directly
 */
async function checkExistingSession() {
    const token = getAccessToken();
    if (!token) {
        // No token, show login
        loginEmail.focus();
        return;
    }

    try {
        // Verify token by calling /me endpoint
        const response = await fetch(`${API_BASE_URL}/me`, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });

        if (response.ok) {
            // Already logged in - redirect to dashboard
            window.location.href = 'dashboard/';
        } else {
            // Token invalid, clear and show login
            clearTokens();
            loginEmail.focus();
        }
    } catch (error) {
        // Network error, stay on login
        console.error('Session check failed:', error);
        loginEmail.focus();
    }
}

// ===========================================
// Initialize Application
// ===========================================

/**
 * App entry point
 * Runs when DOM is fully loaded
 */
document.addEventListener('DOMContentLoaded', () => {
    console.log('AI Interview Coach - Auth Module Initialized');
    
    // Set up all event listeners
    initEventListeners();
    
    // Check if user already logged in
    checkExistingSession();
});
