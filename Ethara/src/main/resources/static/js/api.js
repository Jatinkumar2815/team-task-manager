// API Configuration
 const API_BASE = 'http://localhost:8080';;

// Token Management
const Auth = {
    getToken: () => localStorage.getItem('tm_token'),
    getUser: () => JSON.parse(localStorage.getItem('tm_user') || 'null'),
    setSession: (token, user) => {
        localStorage.setItem('tm_token', token);
        localStorage.setItem('tm_user', JSON.stringify(user));
    },
    clearSession: () => {
        localStorage.removeItem('tm_token');
        localStorage.removeItem('tm_user');
    },
    isLoggedIn: () => !!localStorage.getItem('tm_token'),
    isAdmin: () => {
        const user = Auth.getUser();
        return user && user.role === 'ADMIN';
    },
    requireAuth: () => {
        if (!Auth.isLoggedIn()) {
            window.location.href = '../index.html';
            return false;
        }
        return true;
    }
};

// Core API request function
async function apiRequest(endpoint, method = 'GET', body = null) {
    const headers = { 'Content-Type': 'application/json' };
    const token = Auth.getToken();
    if (token) headers['Authorization'] = `Bearer ${token}`;

    const config = { method, headers };
    if (body) config.body = JSON.stringify(body);

    const response = await fetch(`${API_BASE}${endpoint}`, config);

    if (response.status === 401) {
        Auth.clearSession();
        window.location.href = '../index.html';
        return;
    }

    const data = await response.json();
    if (!response.ok) throw new Error(data.error || data.message || 'Request failed');
    return data;
}

// API Methods
const API = {
    // Auth
    signup: (data) => apiRequest('/auth/signup', 'POST', data),
    login: (data) => apiRequest('/auth/login', 'POST', data),
    getMe: () => apiRequest('/auth/me'),

    // Projects
    getProjects: () => apiRequest('/projects'),
    getProject: (id) => apiRequest(`/projects/${id}`),
    createProject: (data) => apiRequest('/projects', 'POST', data),
    updateProject: (id, data) => apiRequest(`/projects/${id}`, 'PUT', data),
    deleteProject: (id) => apiRequest(`/projects/${id}`, 'DELETE'),
    addMember: (projectId, userId) => apiRequest(`/projects/${projectId}/members/${userId}`, 'POST'),
    removeMember: (projectId, userId) => apiRequest(`/projects/${projectId}/members/${userId}`, 'DELETE'),
    getProjectTasks: (id) => apiRequest(`/projects/${id}/tasks`),

    // Tasks
    getTasks: () => apiRequest('/tasks'),
    getTask: (id) => apiRequest(`/tasks/${id}`),
    createTask: (data) => apiRequest('/tasks', 'POST', data),
    updateTask: (id, data) => apiRequest(`/tasks/${id}`, 'PUT', data),
    updateTaskStatus: (id, status) => apiRequest(`/tasks/${id}/status`, 'PATCH', { status }),
    deleteTask: (id) => apiRequest(`/tasks/${id}`, 'DELETE'),
    getOverdueTasks: () => apiRequest('/tasks/overdue'),

    // Dashboard
    getDashboardStats: () => apiRequest('/dashboard/stats'),
    getAllUsers: () => apiRequest('/dashboard/users/all'),
};

// Toast notifications
function showToast(message, type = 'success') {
    const container = document.getElementById('toast-container') || createToastContainer();
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.innerHTML = `
        <span class="toast-icon">${type === 'success' ? '✓' : type === 'error' ? '✕' : 'ℹ'}</span>
        <span>${message}</span>
    `;
    container.appendChild(toast);
    setTimeout(() => toast.classList.add('show'), 10);
    setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => toast.remove(), 300);
    }, 3500);
}

function createToastContainer() {
    const container = document.createElement('div');
    container.id = 'toast-container';
    document.body.appendChild(container);
    return container;
}

// Modal utility
function openModal(modalId) {
    document.getElementById(modalId).classList.add('active');
    document.body.style.overflow = 'hidden';
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('active');
    document.body.style.overflow = '';
}

// Format date
function formatDate(dateStr) {
    if (!dateStr) return '—';
    return new Date(dateStr).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
}

function isOverdue(dateStr, status) {
    if (!dateStr || status === 'DONE') return false;
    return new Date(dateStr) < new Date();
}

// Status/Priority badge helpers
function statusBadge(status) {
    const map = {
        'TODO': ['badge-todo', 'To Do'],
        'IN_PROGRESS': ['badge-progress', 'In Progress'],
        'IN_REVIEW': ['badge-review', 'In Review'],
        'DONE': ['badge-done', 'Done'],
        'ACTIVE': ['badge-active', 'Active'],
        'COMPLETED': ['badge-done', 'Completed'],
        'ON_HOLD': ['badge-review', 'On Hold'],
        'ARCHIVED': ['badge-todo', 'Archived']
    };
    const [cls, label] = map[status] || ['badge-todo', status];
    return `<span class="badge ${cls}">${label}</span>`;
}

function priorityBadge(priority) {
    const map = {
        'LOW': ['priority-low', 'Low'],
        'MEDIUM': ['priority-medium', 'Medium'],
        'HIGH': ['priority-high', 'High'],
        'CRITICAL': ['priority-critical', 'Critical']
    };
    const [cls, label] = map[priority] || ['priority-medium', priority];
    return `<span class="priority-dot ${cls}"></span><span>${label}</span>`;
}

// Navbar updater
function updateNavbar() {
    const user = Auth.getUser();
    if (!user) return;
    const nameEl = document.getElementById('nav-username');
    const roleEl = document.getElementById('nav-userrole');
    const avatarEl = document.getElementById('nav-avatar');
    if (nameEl) nameEl.textContent = user.name;
    if (roleEl) roleEl.textContent = user.role;
    if (avatarEl) avatarEl.textContent = user.name.charAt(0).toUpperCase();
}

// Logout
function logout() {
    Auth.clearSession();
    window.location.href = '../index.html';
}