// Admin Panel JavaScript

const API_BASE = '';
let currentUser = null;

// Check Auth
function checkAuth() {
    const userStr = localStorage.getItem('user');
    if (!userStr) {
        window.location.href = '/login.html';
        return null;
    }
    const user = JSON.parse(userStr);
    if (user.role !== 'ADMIN') {
        window.location.href = '/dashboard.html';
        return null;
    }
    return user;
}

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    currentUser = checkAuth();
    if (!currentUser) return;

    document.getElementById('logoutBtn').addEventListener('click', () => {
        localStorage.removeItem('user');
        window.location.href = '/login.html';
    });

    loadJobRoles();
    loadStats();

    // Add Job Role Form
    document.getElementById('addJobRoleForm').addEventListener('submit', async (e) => {
        e.preventDefault();

        const roleName = document.getElementById('roleName').value;
        const description = document.getElementById('description').value;
        const experience = document.getElementById('experience').value;

        try {
            const response = await fetch(`${API_BASE}/api/admin/roles?roleName=${encodeURIComponent(roleName)}&description=${encodeURIComponent(description)}&experienceRequired=${experience}`, {
                method: 'POST'
            });

            if (response.ok) {
                alert('Job role created successfully!');
                e.target.reset();
                loadJobRoles();
                loadStats();
            } else {
                const error = await response.json();
                alert(error.message || 'Error creating job role');
            }
        } catch (error) {
            console.error('Error:', error);
            alert('Network error. Please try again.');
        }
    });
});

// Load Job Roles
async function loadJobRoles() {
    try {
        const response = await fetch(`${API_BASE}/api/admin/roles`);
        const roles = await response.json();
        displayJobRoles(roles);
    } catch (error) {
        console.error('Error loading job roles:', error);
    }
}

function displayJobRoles(roles) {
    const container = document.getElementById('jobRolesList');
    if (!roles || roles.length === 0) {
        container.innerHTML = '<p class="text-muted">No job roles yet.</p>';
        return;
    }

    container.innerHTML = roles.map(role => `
        <div class="card mb-3">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <h5 class="card-title">${role.roleName}</h5>
                        <p class="card-text text-muted">${role.description || 'No description'}</p>
                        <small class="text-muted">Experience Required: ${role.experienceRequired} years</small>
                    </div>
                    <div>
                        <button class="btn btn-sm btn-outline-primary me-2" onclick="viewSkills(${role.id}, '${role.roleName}')">
                            <i class="fas fa-eye"></i> View Skills
                        </button>
                        <button class="btn btn-sm btn-outline-danger" onclick="deleteRole(${role.id})">
                            <i class="fas fa-trash"></i>
                        </button>
                    </div>
                </div>
            </div>
        </div>
    `).join('');
}

// View Skills for a role
async function viewSkills(roleId, roleName) {
    try {
        const response = await fetch(`${API_BASE}/api/admin/roles/${roleId}/skills`);
        const skills = await response.json();

        if (skills.length === 0) {
            alert(`No skills configured for ${roleName} yet.`);
            return;
        }

        const skillsList = skills.map(rs =>
            `- ${rs.skill.name}: Weight ${rs.weight}, Required Level ${rs.requiredLevel}`
        ).join('\n');

        alert(`Skills for ${roleName}:\n\n${skillsList}`);
    } catch (error) {
        console.error('Error:', error);
    }
}

// Delete Role
async function deleteRole(roleId) {
    if (!confirm('Are you sure you want to delete this job role?')) return;

    try {
        await fetch(`${API_BASE}/api/admin/roles/${roleId}`, {
            method: 'DELETE'
        });
        loadJobRoles();
        loadStats();
    } catch (error) {
        console.error('Error:', error);
    }
}

// Load Stats
async function loadStats() {
    try {
        const [rolesResponse, skillsResponse] = await Promise.all([
            fetch(`${API_BASE}/api/admin/roles`),
            fetch(`${API_BASE}/api/skills`)
        ]);

        const roles = await rolesResponse.json();
        const skills = await skillsResponse.json();

        document.getElementById('totalRoles').textContent = roles.length;
        document.getElementById('totalSkills').textContent = skills.length;
        document.getElementById('totalUsers').textContent = 'Active';
    } catch (error) {
        console.error('Error loading stats:', error);
    }
}
