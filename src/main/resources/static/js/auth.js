const auth = {
  save(data) {
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify({
      email: data.email,
      firstName: data.firstName,
      lastName: data.lastName,
      role: data.role,
    }));
  },

  getUser() {
    const u = localStorage.getItem('user');
    return u ? JSON.parse(u) : null;
  },

  isLoggedIn: () => !!localStorage.getItem('token'),
  isAdmin: () => { const u = auth.getUser(); return u && u.role === 'ROLE_ADMIN'; },

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = '/';
  },

  requireAuth() {
    if (!auth.isLoggedIn()) {
      window.location.href = '/pages/login.html';
      return false;
    }
    return true;
  },

  requireAdmin() {
    if (!auth.isAdmin()) {
      window.location.href = '/';
      return false;
    }
    return true;
  },
};

function renderNav() {
  const authLinks = document.getElementById('authLinks');
  const userMenu  = document.getElementById('userMenu');
  const adminLink = document.getElementById('adminLink');
  const cartCount = document.getElementById('cartCount');

  if (auth.isLoggedIn()) {
    if (authLinks) authLinks.style.display = 'none';
    if (userMenu)  userMenu.style.display  = 'contents';
    if (adminLink && auth.isAdmin()) adminLink.style.display = 'contents';
  }

  document.getElementById('logoutBtn')?.addEventListener('click', (e) => {
    e.preventDefault();
    auth.logout();
  });

  if (auth.isLoggedIn() && cartCount) {
    api.getCart().then(cart => {
      cartCount.textContent = cart.items?.length || 0;
    }).catch(() => {});
  }
}

function showToast(msg, type = 'success') {
  const t = document.getElementById('toast');
  if (!t) return;
  t.textContent = msg;
  t.className = `toast ${type} show`;
  setTimeout(() => t.classList.remove('show'), 3500);
}

document.addEventListener('DOMContentLoaded', renderNav);
