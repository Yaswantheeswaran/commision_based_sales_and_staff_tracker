/* ==========================================================================
   api.js — central fetch wrapper for the Commission-Based Sales Staff Tracker
   Every call attaches the JWT (if present), parses JSON, and surfaces
   backend error messages as toasts instead of raw stack traces.
   ========================================================================== */

const API_BASE_URL = window.API_BASE_URL || 'http://localhost:8080/api';

const Session = {
  getToken() { return localStorage.getItem('sst_token'); },
  getRole() { return localStorage.getItem('sst_role'); },
  getFullName() { return localStorage.getItem('sst_fullName'); },
  getStaffId() {
    const v = localStorage.getItem('sst_staffId');
    return v ? Number(v) : null;
  },
  setSession({ token, role, fullName, staffId }) {
    localStorage.setItem('sst_token', token);
    localStorage.setItem('sst_role', role);
    localStorage.setItem('sst_fullName', fullName);
    if (staffId !== null && staffId !== undefined) {
      localStorage.setItem('sst_staffId', staffId);
    } else {
      localStorage.removeItem('sst_staffId');
    }
  },
  clear() {
    localStorage.removeItem('sst_token');
    localStorage.removeItem('sst_role');
    localStorage.removeItem('sst_fullName');
    localStorage.removeItem('sst_staffId');
  },
  isLoggedIn() { return !!this.getToken(); },
  isManager() { return this.getRole() === 'MANAGER'; },
};

/** Redirects unauthenticated users to login, and enforces per-page role. */
function requireAuth(requiredRole) {
  if (!Session.isLoggedIn()) {
    window.location.href = '/index.html';
    return false;
  }
  if (requiredRole && Session.getRole() !== requiredRole) {
    window.location.href = Session.isManager() ? '/pages/manager-dashboard.html' : '/pages/staff-dashboard.html';
    return false;
  }
  return true;
}

async function apiRequest(path, { method = 'GET', body = null } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  const token = Session.getToken();
  if (token) headers['Authorization'] = `Bearer ${token}`;

  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      method,
      headers,
      body: body !== null ? JSON.stringify(body) : undefined,
    });
  } catch (networkErr) {
    showToast('Unable to reach the server. Is the backend running?', 'error');
    throw networkErr;
  }

  if (response.status === 401) {
    Session.clear();
    showToast('Your session has expired. Please log in again.', 'error');
    setTimeout(() => (window.location.href = '/index.html'), 900);
    throw new Error('Unauthorized');
  }

  let data = null;
  const text = await response.text();
  if (text) {
    try { data = JSON.parse(text); } catch { data = null; }
  }

  if (!response.ok) {
    const message = (data && data.error) || 'Something went wrong. Please try again.';
    showToast(message, 'error');
    throw new Error(message);
  }

  return data;
}

const Api = {
  get: (path) => apiRequest(path),
  post: (path, body) => apiRequest(path, { method: 'POST', body }),
  put: (path, body) => apiRequest(path, { method: 'PUT', body }),
  del: (path) => apiRequest(path, { method: 'DELETE' }),
};

/* ---------------- Toasts ---------------- */
function ensureToastStack() {
  let stack = document.getElementById('toast-stack');
  if (!stack) {
    stack = document.createElement('div');
    stack.id = 'toast-stack';
    document.body.appendChild(stack);
  }
  return stack;
}

function showToast(message, type = 'info') {
  const stack = ensureToastStack();
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.textContent = message;
  stack.appendChild(toast);
  setTimeout(() => toast.remove(), 4200);
}

/* ---------------- Formatting helpers ---------------- */
function formatCurrency(amount) {
  const n = Number(amount || 0);
  return '₹' + n.toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function formatDate(iso) {
  if (!iso) return '—';
  const d = new Date(iso);
  return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }) +
    ' ' + d.toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' });
}

const MONTH_NAMES = ['January','February','March','April','May','June','July','August','September','October','November','December'];

function currentMonthValue() {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
}
