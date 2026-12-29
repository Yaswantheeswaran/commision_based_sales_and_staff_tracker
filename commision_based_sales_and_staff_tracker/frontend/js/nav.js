/* ==========================================================================
   nav.js — builds the sidebar + topbar app shell based on the logged-in
   role, and highlights the active page. Keeps navigation consistent
   across every screen without duplicating markup in each HTML file.
   ========================================================================== */

const ICONS = {
  dashboard: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="3" width="7" height="9" rx="1.5"/><rect x="14" y="3" width="7" height="5" rx="1.5"/><rect x="14" y="12" width="7" height="9" rx="1.5"/><rect x="3" y="16" width="7" height="5" rx="1.5"/></svg>',
  staff: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="9" cy="8" r="3.2"/><path d="M3 20c0-3.3 2.7-6 6-6s6 2.7 6 6"/><circle cx="18" cy="8" r="2.6"/><path d="M15 20c.2-2.6 1.8-4.7 4-5.6"/></svg>',
  product: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M21 8 12 3 3 8l9 5 9-5Z"/><path d="M3 8v8l9 5 9-5V8"/><path d="M12 13v8"/></svg>',
  sales: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M3 3v16a2 2 0 0 0 2 2h16"/><path d="M7 15l4-4 3 3 5-6"/></svg>',
  commission: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M4 20V10M12 20V4M20 20v-7"/></svg>',
  leaderboard: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M8 21h8M12 17v4M7 4h10v4a5 5 0 0 1-10 0V4Z"/><path d="M7 5H4a3 3 0 0 0 3 5M17 5h3a3 3 0 0 1-3 5"/></svg>',
  payroll: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="5" width="18" height="14" rx="2"/><path d="M3 10h18M7 15h4"/></svg>',
  addSale: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M12 5v14M5 12h14"/></svg>',
  mySales: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M4 5h16M4 12h16M4 19h10"/></svg>',
};

const MANAGER_NAV = [
  { href: '/pages/manager-dashboard.html', label: 'Dashboard', icon: 'dashboard', key: 'dashboard' },
  { href: '/pages/staff-management.html', label: 'Staff Management', icon: 'staff', key: 'staff' },
  { href: '/pages/product-management.html', label: 'Product Management', icon: 'product', key: 'products' },
  { href: '/pages/sales-management.html', label: 'Sales Records', icon: 'sales', key: 'sales' },
  { href: '/pages/commission-settings.html', label: 'Commission Settings', icon: 'commission', key: 'commission' },
  { href: '/pages/leaderboard.html', label: 'Leaderboard', icon: 'leaderboard', key: 'leaderboard' },
  { href: '/pages/payroll.html', label: 'Payroll & Payslips', icon: 'payroll', key: 'payroll' },
];

const STAFF_NAV = [
  { href: '/pages/staff-dashboard.html', label: 'My Dashboard', icon: 'dashboard', key: 'dashboard' },
  { href: '/pages/add-sale.html', label: 'Add Sale', icon: 'addSale', key: 'add-sale' },
  { href: '/pages/my-sales.html', label: 'My Sales', icon: 'mySales', key: 'my-sales' },
  { href: '/pages/my-commission.html', label: 'My Commission', icon: 'commission', key: 'my-commission' },
  { href: '/pages/leaderboard.html', label: 'Leaderboard', icon: 'leaderboard', key: 'leaderboard' },
];

function initials(name) {
  if (!name) return '?';
  return name.trim().split(/\s+/).slice(0, 2).map(w => w[0]).join('').toUpperCase();
}

function renderShell(activeKey, pageTitle) {
  const role = Session.getRole();
  const navItems = role === 'MANAGER' ? MANAGER_NAV : STAFF_NAV;
  const fullName = Session.getFullName() || 'User';

  const navHtml = navItems.map(item => `
    <a class="nav-link ${item.key === activeKey ? 'active' : ''}" href="${item.href}">
      ${ICONS[item.icon]}<span>${item.label}</span>
    </a>`).join('');

  const shell = document.getElementById('app-shell');
  shell.innerHTML = `
    <nav id="sidebar">
      <div class="brand">
        <svg class="brand-mark" viewBox="0 0 30 26" fill="none">
          <rect x="0" y="15" width="7" height="11" rx="1.5" fill="#7B8CA6"/>
          <rect x="11.5" y="8" width="7" height="18" rx="1.5" fill="#D9A441"/>
          <rect x="23" y="0" width="7" height="26" rx="1.5" fill="#0E8F6B"/>
        </svg>
        <div>
          <div class="brand-name">Sales Tracker</div>
          <div class="brand-sub">Commission Engine</div>
        </div>
      </div>
      <div class="nav-section-label">${role === 'MANAGER' ? 'Manager' : 'Sales Staff'}</div>
      ${navHtml}
      <div class="sidebar-footer">
        <div class="user-chip">
          <div class="user-avatar">${initials(fullName)}</div>
          <div>
            <div class="user-name">${fullName}</div>
            <div class="user-role">${role === 'MANAGER' ? 'Store Manager' : 'Sales Staff'}</div>
          </div>
        </div>
        <button class="logout-btn" id="logout-btn">Log out</button>
      </div>
    </nav>
    <div id="main-column">
      <header id="topbar">
        <div class="topbar-title">${pageTitle}</div>
        <div class="topbar-meta" id="topbar-clock"></div>
      </header>
      <main id="page-content"></main>
    </div>
  `;

  document.getElementById('logout-btn').addEventListener('click', () => {
    Session.clear();
    window.location.href = '/index.html';
  });

  const clockEl = document.getElementById('topbar-clock');
  const tick = () => {
    clockEl.textContent = new Date().toLocaleString('en-IN', {
      weekday: 'short', day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit'
    });
  };
  tick();
  setInterval(tick, 30000);
}
