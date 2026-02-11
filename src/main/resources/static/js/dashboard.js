// Dashboard JavaScript - FIXED VERSION

const API_BASE = '';
let currentUser = null;
let availableSkills = [];
let availableRoles = [];

// Check Authentication
function checkAuth() {
    const userStr = localStorage.getItem('user');
    if (!userStr) {
        window.location.href = '/login.html';
        return null;
    }
    return JSON.parse(userStr);
}

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    currentUser = checkAuth();
    if (!currentUser) return;

    // Set user name
    document.getElementById('userName').textContent = currentUser.name;
    document.getElementById('displayName').textContent = currentUser.name;

    // Logout
    document.getElementById('logoutBtn').addEventListener('click', () => {
        localStorage.removeItem('user');
        window.location.href = '/login.html';
    });

    // Navigation
    setupNavigation();

    // Load initial data
    loadSkills();
    loadJobRoles();
    loadUserSkills();
    loadOverviewStats();
});

// Navigation
function setupNavigation() {
    const navLinks = document.querySelectorAll('.sidebar .nav-link');
    navLinks.forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();

            // Update active state
            navLinks.forEach(l => l.classList.remove('active'));
            link.classList.add('active');

            // Show corresponding section
            const section = link.getAttribute('data-section');
            showSection(section);
        });
    });
}

function showSection(sectionId) {
    document.querySelectorAll('.content-section').forEach(section => {
        section.classList.add('d-none');
    });
    document.getElementById(sectionId).classList.remove('d-none');

    // Load section-specific data if needed
    if (sectionId === 'skills') {
        loadUserSkills();
    } else if (sectionId === 'analyze') {
        populateJobRoleSelect('jobRoleSelect');
    } else if (sectionId === 'roadmap') {
        populateJobRoleSelect('roadmapRoleSelect');
        loadLatestRoadmap();
    }
}

// Load Skills
async function loadSkills() {
    try {
        const response = await fetch(API_BASE + '/api/skills');
        availableSkills = await response.json();
        populateSkillSelect();
    } catch (error) {
        console.error('Error loading skills:', error);
    }
}

function populateSkillSelect() {
    const select = document.getElementById('skillSelect');
    if (!select) return;

    select.innerHTML = '<option value="">Choose a skill...</option>';
    availableSkills.forEach(skill => {
        select.innerHTML += `<option value="${skill.id}">${skill.name} (${skill.category})</option>`;
    });
}

// Load Job Roles
async function loadJobRoles() {
    try {
        const response = await fetch(API_BASE + '/api/jobs');
        availableRoles = await response.json();
    } catch (error) {
        console.error('Error loading job roles:', error);
    }
}

function populateJobRoleSelect(selectId) {
    const select = document.getElementById(selectId);
    if (!select) return;

    select.innerHTML = '<option value="">Choose a role...</option>';
    availableRoles.forEach(role => {
        select.innerHTML += `<option value="${role.id}">${role.roleName}</option>`;
    });
}

// Load User Skills
async function loadUserSkills() {
    try {
        const response = await fetch(API_BASE + '/api/skills/user/' + currentUser.userId);
        const userSkills = await response.json();
        displayUserSkills(userSkills);
        updateOverviewStats(userSkills);
    } catch (error) {
        console.error('Error loading user skills:', error);
        document.getElementById('userSkillsList').innerHTML = '<p class="text-muted">No skills added yet. Add your first skill above!</p>';
    }
}

function displayUserSkills(skills) {
    const container = document.getElementById('userSkillsList');
    if (!skills || skills.length === 0) {
        container.innerHTML = '<p class="text-muted">No skills added yet. Add your first skill above!</p>';
        return;
    }

    container.innerHTML = skills.map(us => `
        <div class="skill-item d-flex justify-content-between align-items-center">
            <div>
                <strong>${us.skill.name}</strong>
                <span class="badge bg-secondary ms-2">${us.skill.category}</span>
            </div>
            <div>
                <span class="skill-badge level-${us.proficiencyLevel}">Level ${us.proficiencyLevel}</span>
                <button class="btn btn-sm btn-outline-danger ms-2" onclick="deleteSkill(${us.skill.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </div>
        </div>
    `).join('');
}

// Add Skill
document.addEventListener('DOMContentLoaded', () => {
    const addSkillForm = document.getElementById('addSkillForm');
    if (addSkillForm) {
        addSkillForm.addEventListener('submit', async (e) => {
            e.preventDefault();

            const skillId = document.getElementById('skillSelect').value;
            const proficiencyLevel = parseInt(document.getElementById('proficiencyLevel').value);

            if (!skillId) return;

            try {
                const response = await fetch(API_BASE + '/api/skills/user', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        userId: currentUser.userId,
                        skillId: parseInt(skillId),
                        proficiencyLevel
                    })
                });

                if (response.ok) {
                    addSkillForm.reset();
                    loadUserSkills();
                } else {
                    const error = await response.json();
                    alert(error.message || 'Error adding skill');
                }
            } catch (error) {
                console.error('Error adding skill:', error);
                alert('Network error. Please try again.');
            }
        });
    }
});

// Delete Skill
async function deleteSkill(skillId) {
    if (!confirm('Are you sure you want to remove this skill?')) return;

    try {
        await fetch(API_BASE + '/api/skills/user/' + currentUser.userId + '/' + skillId, {
            method: 'DELETE'
        });
        loadUserSkills();
    } catch (error) {
        console.error('Error deleting skill:', error);
    }
}

// ===== ANALYZE SKILLS - COMPLETELY REWRITTEN =====
document.addEventListener('DOMContentLoaded', () => {
    const analyzeForm = document.getElementById('analyzeForm');
    if (analyzeForm) {
        analyzeForm.addEventListener('submit', analyzeSkillsHandler);
    }
});

async function analyzeSkillsHandler(e) {
    e.preventDefault();

    const jobRoleId = document.getElementById('jobRoleSelect').value;
    if (!jobRoleId) {
        alert('Please select a job role');
        return;
    }

    console.log('Analyzing skills - User ID:', currentUser.userId, 'Job Role ID:', jobRoleId);

    try {
        // Build URL properly
        const url = API_BASE + '/api/skills/analyze?userId=' + currentUser.userId + '&jobRoleId=' + jobRoleId;
        console.log('Calling:', url);

        const response = await fetch(url, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        });

        console.log('Response status:', response.status);

        if (!response.ok) {
            const errorText = await response.text();
            console.error('API Error:', errorText);
            throw new Error('Server returned error: ' + response.status);
        }

        const analysis = await response.json();
        console.log('Analysis result:', analysis);

        displayAnalysisResults(analysis);
    } catch (error) {
        console.error('Error in analysis:', error);
        alert('Error analyzing skills: ' + error.message + '. Check console for details.');
    }
}
// ===== END ANALYZE SKILLS =====

function displayAnalysisResults(analysis) {
    const container = document.getElementById('analysisResults');
    container.classList.remove('d-none');

    const scorePercentage = analysis.readinessScore;
    const scoreColor = scorePercentage >= 70 ? 'success' : scorePercentage >= 40 ? 'warning' : 'danger';

    container.innerHTML = `
        <div class="card mb-3">
            <div class="card-body text-center">
                <h5>Readiness Score</h5>
                <div class="readiness-circle mb-3" style="background: conic-gradient(var(--${scoreColor}-color) ${scorePercentage}%, var(--light-bg) 0%);">
                    <span>${scorePercentage.toFixed(1)}%</span>
                </div>
                <p class="lead">${analysis.readinessLevel}</p>
                <p class="text-muted">${analysis.recommendation}</p>
            </div>
        </div>
        
        <div class="row">
            <div class="col-md-6">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0"><i class="fas fa-check text-success me-2"></i>Matched Skills (${analysis.matchedSkills.length})</h5>
                    </div>
                    <div class="card-body">
                        ${analysis.matchedSkills.length > 0 ? analysis.matchedSkills.map(skill => `
                            <div class="mb-2">
                                <strong>${skill.skillName}</strong>
                                <span class="badge bg-success ms-2">Your Level: ${skill.userLevel}</span>
                                <span class="badge bg-info ms-1">Required: ${skill.requiredLevel}</span>
                            </div>
                        `).join('') : '<p class="text-muted">No matched skills yet</p>'}
                    </div>
                </div>
            </div>
            <div class="col-md-6">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0"><i class="fas fa-exclamation-triangle text-warning me-2"></i>Missing Skills (${analysis.missingSkills.length})</h5>
                    </div>
                    <div class="card-body">
                        ${analysis.missingSkills.length > 0 ? analysis.missingSkills.map(skill => `
                            <div class="mb-2">
                                <strong>${skill.skillName}</strong>
                                <span class="badge priority-${skill.priority.toLowerCase()} ms-2">${skill.priority} Priority</span>
                                <span class="badge bg-secondary ms-1">Level ${skill.requiredLevel} needed</span>
                            </div>
                        `).join('') : '<p class="text-success">You have all required skills!</p>'}
                    </div>
                </div>
            </div>
        </div>
    `;
}

// Generate Roadmap
document.addEventListener('DOMContentLoaded', () => {
    const roadmapForm = document.getElementById('roadmapForm');
    if (roadmapForm) {
        roadmapForm.addEventListener('submit', async (e) => {
            e.preventDefault();

            const jobRoleId = document.getElementById('roadmapRoleSelect').value;
            if (!jobRoleId) return;

            try {
                const response = await fetch(API_BASE + '/api/roadmap/generate?userId=' + currentUser.userId + '&jobRoleId=' + jobRoleId, {
                    method: 'POST'
                });
                const roadmap = await response.json();
                displayRoadmap(roadmap);
            } catch (error) {
                console.error('Error generating roadmap:', error);
                alert('Error generating roadmap. Please try again.');
            }
        });
    }
});

async function loadLatestRoadmap() {
    try {
        const response = await fetch(API_BASE + '/api/roadmap/user/' + currentUser.userId);
        if (response.ok) {
            const roadmap = await response.json();
            displayRoadmap(roadmap);
        }
    } catch (error) {
        // No roadmap yet
    }
}

function displayRoadmap(roadmap) {
    const container = document.getElementById('roadmapResults');

    const weeksText = roadmap.estimatedWeeks === 1 ? '1 week' : `${roadmap.estimatedWeeks} weeks`;

    container.innerHTML = `
        <div class="card mb-4">
            <div class="card-header">
                <h5 class="mb-0">Career Roadmap: ${roadmap.targetRole}</h5>
            </div>
            <div class="card-body">
                <div class="row mb-3">
                    <div class="col-md-4">
                        <strong>Readiness Score:</strong> ${roadmap.readinessScore.toFixed(1)}%
                    </div>
                    <div class="col-md-4">
                        <strong>Estimated Time:</strong> ${weeksText}
                    </div>
                    <div class="col-md-4">
                        <strong>Total Steps:</strong> ${roadmap.steps.length}
                    </div>
                </div>
            </div>
        </div>
        
        <h5>Learning Path</h5>
        <div class="roadmap-timeline">
            ${roadmap.steps.map((step, index) => `
                <div class="roadmap-step">
                    <div class="d-flex justify-content-between align-items-start mb-2">
                        <h6>Step ${step.stepOrder}: ${step.skillName}</h6>
                        <span class="badge bg-primary">${step.estimatedHours}h</span>
                    </div>
                    <p class="text-muted mb-2">${step.description}</p>
                    <div>
                        <strong>Resources:</strong>
                        <ul class="mt-1 mb-0">
                            ${step.resources.map(resource => `<li>${resource}</li>`).join('')}
                        </ul>
                    </div>
                </div>
            `).join('')}
        </div>
    `;
}

// Overview Stats
function updateOverviewStats(userSkills) {
    document.getElementById('skillCount').textContent = userSkills.length;

    if (userSkills.length > 0) {
        const avgLevel = userSkills.reduce((sum, s) => sum + s.proficiencyLevel, 0) / userSkills.length;
        document.getElementById('avgLevel').textContent = avgLevel.toFixed(1);
    }
}

async function loadOverviewStats() {
    // This will be populated after first analysis/roadmap
}
