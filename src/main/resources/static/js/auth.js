// Authentication JavaScript for Login and Register

// API Base URL
const API_BASE = '';

// Helper Functions
function showError(elementId, message) {
    const element = document.getElementById(elementId);
    if (element) {
        element.textContent = message;
        element.classList.remove('d-none');
        setTimeout(() => element.classList.add('d-none'), 5000);
    }
}

function showSuccess(elementId, message) {
    const element = document.getElementById(elementId);
    if (element) {
        element.textContent = message;
        element.classList.remove('d-none');
        setTimeout(() => element.classList.add('d-none'), 5000);
    }
}

function setLoading(buttonId, loading) {
    const button = document.getElementById(buttonId);
    if (button) {
        if (loading) {
            button.disabled = true;
            button.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Processing...';
        } else {
            button.disabled = false;
        }
    }
}

// Login Form
const loginForm = document.getElementById('loginForm');
if (loginForm) {
    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const email = document.getElementById('email').value;
        const password = document.getElementById('password').value;
        
        setLoading('loginBtn', true);
        
        try {
            const response = await fetch(`${API_BASE}/api/auth/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email, password })
            });
            
            const data = await response.json();
            
            if (response.ok) {
                // Store user data
                localStorage.setItem('user', JSON.stringify(data));
                
                showSuccess('successMessage', 'Login successful! Redirecting...');
                
                // Redirect based on role
                setTimeout(() => {
                    if (data.role === 'ADMIN') {
                        window.location.href = '/admin.html';
                    } else {
                        window.location.href = '/dashboard.html';
                    }
                }, 1000);
            } else {
                showError('errorMessage', data.message || 'Invalid credentials');
                setLoading('loginBtn', false);
                document.getElementById('loginBtn').innerHTML = '<i class="fas fa-sign-in-alt me-2"></i>Login to Dashboard';
            }
        } catch (error) {
            showError('errorMessage', 'Network error. Please try again.');
            setLoading('loginBtn', false);
            document.getElementById('loginBtn').innerHTML = '<i class="fas fa-sign-in-alt me-2"></i>Login to Dashboard';
        }
    });
}

// Register Form
const registerForm = document.getElementById('registerForm');
if (registerForm) {
    // Password strength indicator
    const passwordInput = document.getElementById('password');
    if (passwordInput) {
        passwordInput.addEventListener('input', (e) => {
            const password = e.target.value;
            const strengthBar = document.getElementById('passwordStrength');
            const strengthText = document.getElementById('strengthText');
            
            let strength = 0;
            if (password.length >= 8) strength += 25;
            if (password.match(/[a-z]+/)) strength += 25;
            if (password.match(/[A-Z]+/)) strength += 25;
            if (password.match(/[0-9]+/) || password.match(/[^a-zA-Z0-9]+/)) strength += 25;
            
            strengthBar.style.width = strength + '%';
            
            if (strength <= 25) {
                strengthBar.className = 'progress-bar bg-danger';
                strengthText.textContent = 'Weak';
            } else if (strength <= 50) {
                strengthBar.className = 'progress-bar bg-warning';
                strengthText.textContent = 'Fair';
            } else if (strength <= 75) {
                strengthBar.className = 'progress-bar bg-info';
                strengthText.textContent = 'Good';
            } else {
                strengthBar.className = 'progress-bar bg-success';
                strengthText.textContent = 'Strong';
            }
        });
    }
    
    registerForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const name = document.getElementById('name').value;
        const email = document.getElementById('email').value;
        const password = document.getElementById('password').value;
        const confirmPassword = document.getElementById('confirmPassword').value;
        
        // Validate passwords match
        if (password !== confirmPassword) {
            showError('errorMessage', 'Passwords do not match!');
            return;
        }
        
        // Validate password length
        if (password.length < 8) {
            showError('errorMessage', 'Password must be at least 8 characters long');
            return;
        }
        
        setLoading('registerBtn', true);
        
        try {
            const response = await fetch(`${API_BASE}/api/auth/register`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ name, email, password })
            });
            
            const data = await response.json();
            
            if (response.ok) {
                showSuccess('successMessage', 'Registration successful! Redirecting to login...');
                
                setTimeout(() => {
                    window.location.href = '/login.html';
                }, 2000);
            } else {
                if (data.errors) {
                    const errorMessages = Object.values(data.errors).join(', ');
                    showError('errorMessage', errorMessages);
                } else {
                    showError('errorMessage', data.message || 'Registration failed');
                }
                setLoading('registerBtn', false);
                document.getElementById('registerBtn').innerHTML = '<i class="fas fa-user-plus me-2"></i>Create Account';
            }
        } catch (error) {
            showError('errorMessage', 'Network error. Please try again.');
            setLoading('registerBtn', false);
            document.getElementById('registerBtn').innerHTML = '<i class="fas fa-user-plus me-2"></i>Create Account';
        }
    });
}
