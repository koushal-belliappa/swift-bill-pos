/**
 * SwiftBill POS — app.js  (v2 — fixed & enhanced)
 * Modular ES6+ Vanilla JS · No build tools required
 */

'use strict';

/* ═══════════════════════════════════════════
   STATE
═══════════════════════════════════════════ */
const State = {
  user:          null,   // { userId, username, displayName, role }
  cart:          [],     // [{ product, quantity }]
  heldCarts:     [],     // [{ id, label, cart, coupon, timestamp }]
  appliedCoupon: null,   // { couponCode, discountAmount }
  products:      [],
  categories:    [],
  currentFilter: '',
  currentSearch: '',
  lastOrder:     null,
  ordersById:    {},
  restockId:     null,
  editProductId: null,
  _searchTimer:  null,
  _historyTimer: null,
  _adminTimer:   null,
};

/* ═══════════════════════════════════════════
   API HELPERS
═══════════════════════════════════════════ */
const API = {
  async request(method, path, body = null) {
    const opts = { method, headers: { 'Content-Type': 'application/json' } };
    if (body) opts.body = JSON.stringify(body);
    const res = await fetch('/api' + path, opts);
    const data = await res.json().catch(() => null);
    if (!res.ok) throw new Error(data?.message || `HTTP ${res.status}: ${res.statusText}`);
    return data;
  },
  get:    path       => API.request('GET',    path),
  post:   (path, b)  => API.request('POST',   path, b),
  put:    (path, b)  => API.request('PUT',    path, b),
  delete: path       => API.request('DELETE', path),
};

/* ═══════════════════════════════════════════
   AUTH
═══════════════════════════════════════════ */
async function handleLogin(e) {
  e.preventDefault();
  const btn   = document.getElementById('login-btn');
  const errEl = document.getElementById('login-error');
  errEl.classList.add('hidden');
  btn.disabled = true; btn.querySelector('span').textContent = 'Signing in…';

  try {
    const data = await API.post('/auth/login', {
      username: document.getElementById('login-username').value.trim(),
      password: document.getElementById('login-password').value,
    });
    State.user = data;
    sessionStorage.setItem('swiftbill_user', JSON.stringify(data));
    showApp();
  } catch (err) {
    errEl.textContent = err.message;
    errEl.classList.remove('hidden');
  } finally {
    btn.disabled = false; btn.querySelector('span').textContent = 'Sign In';
  }
}

function showApp() {
  document.getElementById('login-screen').classList.add('hidden');
  document.getElementById('app').classList.remove('hidden');
  document.getElementById('user-display-name').textContent = State.user.displayName;
  document.getElementById('user-role-badge').textContent   = State.user.role;

  // Show admin-only nav buttons only for ADMIN role
  const isAdmin = State.user.role === 'ADMIN';
  document.querySelectorAll('.admin-only').forEach(el => {
    el.classList.toggle('hidden', !isAdmin);
  });

  switchTab('pos');
  loadCategories();
  loadProducts('', '');
}

function logout() {
  State.user = null; State.cart = []; State.heldCarts = [];
  State.appliedCoupon = null; State.lastOrder = null;
  sessionStorage.removeItem('swiftbill_user');
  document.getElementById('app').classList.add('hidden');
  document.getElementById('login-screen').classList.remove('hidden');
  document.getElementById('login-username').value = '';
  document.getElementById('login-password').value = '';
  renderCart();
}

function openProfileModal() {
  if (!State.user) return;
  setText('profile-username', State.user.username);
  setText('profile-role', State.user.role);
  setValue('profile-display-name', State.user.displayName || '');
  setValue('profile-current-password', '');
  setValue('profile-new-password', '');
  hideEl('profile-form-error');
  openModal('profile-modal');
  setTimeout(() => document.getElementById('profile-display-name')?.focus(), 50);
}

async function saveProfile(e) {
  e.preventDefault();
  if (!State.user) return;
  const btn = document.getElementById('profile-save-btn');
  hideEl('profile-form-error');

  const displayName     = document.getElementById('profile-display-name').value.trim();
  const currentPassword = document.getElementById('profile-current-password').value;
  const newPassword     = document.getElementById('profile-new-password').value;

  if (displayName.length < 2) {
    showEl('profile-form-error');
    setText('profile-form-error', 'Name must be at least 2 characters.');
    return;
  }

  btn.disabled = true; btn.textContent = 'Saving…';
  try {
    const updated = await API.put(`/auth/profile/${State.user.userId}`, {
      displayName,
      currentPassword: currentPassword || null,
      newPassword:     newPassword || null,
    });
    State.user = updated;
    sessionStorage.setItem('swiftbill_user', JSON.stringify(updated));
    setText('user-display-name', updated.displayName);
    closeModal('profile-modal');
    showToast(`Profile saved! Welcome, ${updated.displayName}`, 'success');
  } catch (err) {
    showEl('profile-form-error');
    setText('profile-form-error', err.message);
  } finally {
    btn.disabled = false; btn.textContent = '💾 Save Profile';
  }
}

function togglePassword() {
  const inp = document.getElementById('login-password');
  inp.type = inp.type === 'password' ? 'text' : 'password';
}

/* ═══════════════════════════════════════════
   TABS
═══════════════════════════════════════════ */
function switchTab(tab) {
  // Guard admin-only tabs
  if ((tab === 'products' || tab === 'analytics') && State.user?.role !== 'ADMIN') {
    showToast('Admin access required', 'warning'); return;
  }
  document.querySelectorAll('.tab-content').forEach(el => el.classList.remove('active'));
  document.querySelectorAll('.nav-btn').forEach(btn => btn.classList.remove('active'));
  const targetTab = document.getElementById('tab-' + tab);
  if (targetTab) {
    targetTab.classList.remove('hidden');
    targetTab.classList.add('active');
  }
  document.querySelector('[data-tab="' + tab + '"]')?.classList.add('active');

  if (tab === 'history')   loadOrders(document.getElementById('history-search')?.value.trim() || '');
  if (tab === 'products')  loadAdminProducts(document.getElementById('admin-product-search')?.value.trim() || '');
  if (tab === 'analytics') loadAnalytics();
}

/* ═══════════════════════════════════════════
   THEME & MULTICOLOR PALETTE
═══════════════════════════════════════════ */
const CATEGORY_COLORS = {
  'Fruits':        { color: '#e11d48', bg: 'rgba(225,29,72,.13)' },
  'Vegetables':    { color: '#16a34a', bg: 'rgba(22,163,74,.13)' },
  'Fruits & Veg':  { color: '#16a34a', bg: 'rgba(22,163,74,.13)' },
  'Groceries':     { color: '#d97706', bg: 'rgba(217,119,6,.13)' },
  'Bakery':        { color: '#ea580c', bg: 'rgba(234,88,12,.13)' },
  'Dairy':         { color: '#0284c7', bg: 'rgba(2,132,199,.13)' },
  'Beverages':     { color: '#0d9488', bg: 'rgba(13,148,136,.13)' },
  'Snacks':        { color: '#db2777', bg: 'rgba(219,39,119,.13)' },
  'Personal Care': { color: '#7c3aed', bg: 'rgba(124,58,237,.13)' },
  'Home Care':     { color: '#2563eb', bg: 'rgba(37,99,235,.13)' },
  'Stationery':    { color: '#059669', bg: 'rgba(5,150,105,.13)' },
};
const FALLBACK_COLORS = [
  { color: '#6366f1', bg: 'rgba(99,102,241,.13)' },
  { color: '#e11d48', bg: 'rgba(225,29,72,.13)' },
  { color: '#0891b2', bg: 'rgba(8,145,178,.13)' },
  { color: '#65a30d', bg: 'rgba(101,163,13,.13)' },
];

function getCategoryStyle(category) {
  if (!category) return FALLBACK_COLORS[0];
  if (CATEGORY_COLORS[category]) return CATEGORY_COLORS[category];
  let hash = 0;
  for (let i = 0; i < category.length; i++) hash = (hash * 31 + category.charCodeAt(i)) | 0;
  return FALLBACK_COLORS[Math.abs(hash) % FALLBACK_COLORS.length];
}

function toggleTheme() {
  const html = document.documentElement;
  const next = html.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
  html.setAttribute('data-theme', next);
  localStorage.setItem('swiftbill_theme', next);
  document.getElementById('theme-btn').textContent = next === 'dark' ? '☀️' : '🌙';
}

function toggleColorMenu() {
  document.getElementById('color-menu')?.classList.toggle('hidden');
}

function setAccentTheme(accent) {
  document.documentElement.setAttribute('data-accent', accent);
  localStorage.setItem('swiftbill_accent', accent);
  document.querySelectorAll('.color-swatch-opt').forEach(btn =>
    btn.classList.toggle('active', btn.dataset.accent === accent));
  document.getElementById('color-menu')?.classList.add('hidden');
  const names = {
    multicolor: '🌈 Multicolor', indigo: 'Indigo', emerald: 'Emerald',
    ocean: 'Ocean Blue', sunset: 'Sunset', rose: 'Rose Pink', purple: 'Royal Purple',
  };
  showToast(`Theme: ${names[accent] || accent}`, 'success', 1800);
}

function applySavedAppearance() {
  const savedTheme  = localStorage.getItem('swiftbill_theme')  || 'light';
  const savedAccent = localStorage.getItem('swiftbill_accent') || 'multicolor';
  document.documentElement.setAttribute('data-theme', savedTheme);
  document.documentElement.setAttribute('data-accent', savedAccent);
  const themeBtn = document.getElementById('theme-btn');
  if (themeBtn) themeBtn.textContent = savedTheme === 'dark' ? '☀️' : '🌙';
  document.querySelectorAll('.color-swatch-opt').forEach(btn =>
    btn.classList.toggle('active', btn.dataset.accent === savedAccent));
}

/* ═══════════════════════════════════════════
   PRODUCTS (POS catalog)
═══════════════════════════════════════════ */
async function loadCategories() {
  try {
    State.categories = await API.get('/products/categories');
    const c = document.getElementById('category-filters');
    c.innerHTML = `<button class="cat-btn active" data-cat="" onclick="filterCategory('')">All</button>`;
    State.categories.forEach(cat => {
      const cs  = getCategoryStyle(cat);
      const btn = document.createElement('button');
      btn.className = 'cat-btn';
      btn.dataset.cat = cat;
      btn.style.setProperty('--cat-color', cs.color);
      btn.innerHTML = `<span class="cat-dot"></span><span>${escHtml(cat)}</span>`;
      btn.onclick = () => filterCategory(cat);
      c.appendChild(btn);
    });
  } catch (err) { console.error('Categories load failed:', err.message); }
}

async function loadProducts(search, category) {
  const grid = document.getElementById('product-grid');
  grid.innerHTML = loadingHTML();
  try {
    const params = new URLSearchParams();
    if (search)   params.set('search', search);
    if (category) params.set('category', category);
    State.products = await API.get('/products?' + params.toString());
    renderProductGrid(State.products);
  } catch (err) {
    grid.innerHTML = `<div class="error-placeholder" style="grid-column:1/-1; padding:2rem; text-align:center; color:var(--text-muted)">
      ⚠️ ${escHtml(err.message)}</div>`;
  }
}

const VECTOR_SHAPES = {
  apple: `<circle cx="32" cy="36" r="18" fill="#ef4444"/><ellipse cx="26" cy="29" rx="4" ry="7" fill="#fca5a5" opacity=".55" transform="rotate(-20 26 29)"/><path d="M32 18c0-5 3-8 6-9" stroke="#78350f" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M33 17c5-4 11-2 12 3-5 2-9 1-12-3z" fill="#22c55e"/>`,
  banana: `<path d="M16 42c6 6 20 8 31-2 5-5 6-14 4-20-3 6-8 14-18 17-7 2-13 1-17 5z" fill="#facc15" stroke="#ca8a04" stroke-width="1.5"/><path d="M12 37c6 5 18 6 27-3 4-4 5-11 3-16-2 5-7 11-15 14-6 2-11 1-15 5z" fill="#fde047" stroke="#eab308" stroke-width="1.5"/><path d="M47 16l3-3" stroke="#78350f" stroke-width="3" stroke-linecap="round"/>`,
  tomato: `<circle cx="32" cy="36" r="17" fill="#dc2626"/><ellipse cx="25" cy="29" rx="4" ry="6" fill="#fca5a5" opacity=".5" transform="rotate(-25 25 29)"/><path d="M24 22l8 4 8-4-4-5-4 3-4-3z" fill="#16a34a"/><path d="M32 14v7" stroke="#15803d" stroke-width="2.5" stroke-linecap="round"/>`,
  onion: `<path d="M32 15c-4 6-16 12-16 24a16 16 0 0032 0c0-12-12-18-16-24z" fill="#a855f7"/><path d="M32 19c-2 5-9 11-9 20a9 9 0 0018 0c0-9-7-15-9-20z" fill="#c084fc" opacity=".6"/><path d="M32 9v8" stroke="#65a30d" stroke-width="3" stroke-linecap="round"/>`,
  potato: `<ellipse cx="32" cy="34" rx="20" ry="14" fill="#d97706" transform="rotate(-12 32 34)"/><ellipse cx="30" cy="31" rx="14" ry="9" fill="#f59e0b" opacity=".5" transform="rotate(-12 30 31)"/><circle cx="24" cy="35" r="1.6" fill="#92400e"/><circle cx="37" cy="38" r="1.4" fill="#92400e"/><circle cx="34" cy="29" r="1.2" fill="#92400e"/>`,
  carrot: `<path d="M24 20l26 26c-4 4-8 4-12 0L18 28c-3-4 2-11 6-8z" fill="#f97316" stroke="#ea580c" stroke-width="1.5"/><path d="M18 19l-5-7M21 16l-1-9M24 19l7-6" stroke="#16a34a" stroke-width="3" stroke-linecap="round"/>`,
  broccoli: `<path d="M27 36h10l2 16H25z" fill="#84cc16"/><circle cx="23" cy="28" r="10" fill="#16a34a"/><circle cx="41" cy="28" r="10" fill="#16a34a"/><circle cx="32" cy="22" r="11" fill="#22c55e"/><circle cx="28" cy="20" r="3" fill="#86efac" opacity=".5"/>`,
  greens: `<path d="M32 50c-12-6-16-22-8-34 8 8 10 18 8 34z" fill="#16a34a"/><path d="M32 50c12-6 16-22 8-34-8 8-10 18-8 34z" fill="#22c55e"/><path d="M32 52V20" stroke="#bbf7d0" stroke-width="2" stroke-linecap="round"/>`,
  citrus: `<circle cx="32" cy="34" r="18" fill="#fb923c"/><circle cx="32" cy="34" r="14" fill="#fed7aa"/><circle cx="32" cy="34" r="11" fill="#f97316"/><path d="M32 20v28M18 34h28M22 24l20 20M42 24L22 44" stroke="#fff7ed" stroke-width="2"/>`,
  watermelon: `<path d="M12 28a22 22 0 0040 0z" fill="#16a34a"/><path d="M15 28a19 19 0 0034 0z" fill="#ef4444"/><circle cx="26" cy="35" r="1.5" fill="#1e293b"/><circle cx="32" cy="39" r="1.5" fill="#1e293b"/><circle cx="38" cy="35" r="1.5" fill="#1e293b"/>`,
  grapes: `<path d="M32 12v8" stroke="#65a30d" stroke-width="3" stroke-linecap="round"/><circle cx="26" cy="24" r="6" fill="#7c3aed"/><circle cx="38" cy="24" r="6" fill="#8b5cf6"/><circle cx="21" cy="33" r="6" fill="#7c3aed"/><circle cx="32" cy="33" r="6" fill="#9333ea"/><circle cx="43" cy="33" r="6" fill="#7c3aed"/><circle cx="27" cy="43" r="6" fill="#6d28d9"/><circle cx="37" cy="43" r="6" fill="#7c3aed"/><circle cx="32" cy="51" r="5" fill="#6d28d9"/>`,
  mango: `<path d="M36 16c-12 0-20 10-18 22 2 10 12 14 20 10 10-5 12-20 6-28-2-3-5-4-8-4z" fill="#f59e0b"/><ellipse cx="29" cy="28" rx="4" ry="8" fill="#fde68a" opacity=".55" transform="rotate(-15 29 28)"/><path d="M36 16c3-4 8-5 11-2-3 4-7 5-11 2z" fill="#16a34a"/>`,
  berry: `<path d="M32 52c-10-4-16-14-14-24 2-6 8-8 14-8s12 2 14 8c2 10-4 20-14 24z" fill="#e11d48"/><path d="M24 20l8 5 8-5-4-6-4 3-4-3z" fill="#16a34a"/><circle cx="27" cy="32" r="1.4" fill="#fef08a"/><circle cx="36" cy="32" r="1.4" fill="#fef08a"/><circle cx="32" cy="40" r="1.4" fill="#fef08a"/>`,
  coconut: `<circle cx="32" cy="38" r="16" fill="#16a34a"/><circle cx="32" cy="30" r="11" fill="#ecfdf5"/><circle cx="32" cy="30" r="7" fill="#d1fae5"/><path d="M34 29l10-15h5" stroke="#ef4444" stroke-width="3" fill="none" stroke-linecap="round"/>`,
  corn: `<ellipse cx="32" cy="32" rx="10" ry="19" fill="#facc15"/><path d="M22 26c-4 10-2 22 10 26M42 26c4 10 2 22-10 26" fill="#16a34a"/><path d="M25 22h14M24 29h16M25 36h14" stroke="#eab308" stroke-width="1.5"/>`,
  chilli: `<path d="M40 16c4 14-2 28-18 34 8-8 10-18 8-30 0-4 6-7 10-4z" fill="#dc2626"/><path d="M35 16l4-6" stroke="#16a34a" stroke-width="3" stroke-linecap="round"/>`,
  mushroom: `<path d="M14 34c0-12 8-18 18-18s18 6 18 18z" fill="#f8fafc" stroke="#cbd5e1" stroke-width="2"/><rect x="25" y="34" width="14" height="16" rx="5" fill="#e2e8f0"/><circle cx="25" cy="24" r="3" fill="#cbd5e1"/><circle cx="38" cy="26" r="2.2" fill="#cbd5e1"/>`,
  milk: `<path d="M20 22l6-9h12l6 9v30H20z" fill="#f8fafc" stroke="#0284c7" stroke-width="2"/><rect x="20" y="29" width="24" height="14" fill="#38bdf8"/><path d="M26 13h12v5H26z" fill="#0284c7"/><circle cx="32" cy="36" r="4" fill="#fff"/>`,
  yogurt: `<path d="M18 24h28l-4 26H22z" fill="#fff" stroke="#0284c7" stroke-width="2"/><path d="M16 20h32v5H16z" rx="2" fill="#38bdf8"/><path d="M24 20c3-6 13-6 16 0" fill="#e0f2fe"/><path d="M38 11l-4 11" stroke="#64748b" stroke-width="3" stroke-linecap="round"/>`,
  cheese: `<path d="M12 42l22-22 18 10v16H12z" fill="#facc15" stroke="#ca8a04" stroke-width="1.5"/><circle cx="28" cy="36" r="3.2" fill="#ca8a04"/><circle cx="40" cy="38" r="2.5" fill="#ca8a04"/><circle cx="34" cy="29" r="2" fill="#ca8a04"/>`,
  butter: `<rect x="14" y="28" width="36" height="18" rx="4" fill="#fde047" stroke="#eab308" stroke-width="1.8"/><path d="M10 46h44v4H10z" rx="2" fill="#cbd5e1"/><rect x="22" y="28" width="20" height="5" fill="#fef9c3"/>`,
  bread: `<path d="M14 28c0-9 8-14 18-14s18 5 18 14v20H14z" fill="#d97706"/><path d="M18 30c0-7 6-11 14-11s14 4 14 11v15H18z" fill="#fde68a"/><path d="M24 26h16M24 33h16" stroke="#f59e0b" stroke-width="2" stroke-linecap="round"/>`,
  croissant: `<path d="M12 38c4-12 14-18 20-18s16 6 20 18c-6 4-12 2-20 2s-14 2-20-2z" fill="#f59e0b" stroke="#b45309" stroke-width="1.5"/><path d="M24 22l-2 17M32 20v20M40 22l2 17" stroke="#b45309" stroke-width="1.5"/>`,
  cake: `<path d="M20 34h24l-4 18H24z" fill="#d97706"/><path d="M17 34c0-9 7-15 15-15s15 6 15 15c-4 3-8 0-15 0s-11 3-15 0z" fill="#ec4899"/><circle cx="32" cy="15" r="4" fill="#ef4444"/>`,
  juice: `<rect x="20" y="20" width="24" height="32" rx="3" fill="#f97316" stroke="#c2410c" stroke-width="1.5"/><rect x="20" y="29" width="24" height="14" fill="#ffedd5"/><circle cx="32" cy="36" r="5" fill="#fb923c"/><path d="M36 20v-7l9-4" stroke="#ef4444" stroke-width="3" fill="none" stroke-linecap="round"/>`,
  soda: `<path d="M27 11h10v6l5 8v26a3 3 0 01-3 3H25a3 3 0 01-3-3V25l5-8z" fill="#dc2626"/><rect x="22" y="30" width="20" height="12" fill="#fff"/><rect x="26" y="10" width="12" height="4" rx="1" fill="#1e293b"/><path d="M26 36h12" stroke="#dc2626" stroke-width="3" stroke-linecap="round"/>`,
  water: `<path d="M27 11h10v6l5 8v26a3 3 0 01-3 3H25a3 3 0 01-3-3V25l5-8z" fill="#bae6fd" stroke="#0284c7" stroke-width="1.8"/><rect x="22" y="31" width="20" height="11" fill="#0ea5e9"/><rect x="26" y="10" width="12" height="4" rx="1" fill="#0369a1"/><path d="M32 33c-3 4-3 6 0 7 3-1 3-3 0-7z" fill="#fff"/>`,
  energy: `<rect x="21" y="14" width="22" height="38" rx="4" fill="#334155" stroke="#0f172a" stroke-width="1.5"/><path d="M34 22l-7 11h6l-2 10 8-12h-6z" fill="#facc15"/>`,
  coffee: `<path d="M18 26h22v16a10 10 0 01-10 10h-2a10 10 0 01-10-10z" fill="#78350f"/><path d="M40 30h4a4 4 0 010 8h-4" stroke="#78350f" stroke-width="3" fill="none"/><path d="M24 20c0-4 3-4 3-7M31 20c0-4 3-4 3-7" stroke="#94a3b8" stroke-width="2" fill="none" stroke-linecap="round"/>`,
  tea: `<path d="M16 28h26v13a11 11 0 01-11 11h-4a11 11 0 01-11-11z" fill="#16a34a"/><path d="M42 31h4a4 4 0 010 8h-4" stroke="#16a34a" stroke-width="3" fill="none"/><path d="M29 28v10" stroke="#fef08a" stroke-width="1.5"/><rect x="26" y="37" width="6" height="6" fill="#fef08a"/>`,
  chips: `<path d="M17 15h30l-3 36H20z" fill="#ef4444" stroke="#b91c1c" stroke-width="1.5"/><circle cx="32" cy="33" r="9" fill="#fde047"/><path d="M17 15l3-4h24l3 4M20 51l3 3h18l3-3" fill="#f59e0b"/>`,
  cookie: `<circle cx="32" cy="34" r="18" fill="#d97706"/><circle cx="24" cy="28" r="2.6" fill="#451a03"/><circle cx="38" cy="27" r="2.2" fill="#451a03"/><circle cx="31" cy="36" r="2.8" fill="#451a03"/><circle cx="23" cy="40" r="2.2" fill="#451a03"/><circle cx="39" cy="40" r="2.5" fill="#451a03"/>`,
  chocolate: `<rect x="17" y="14" width="30" height="38" rx="3" fill="#78350f"/><path d="M17 30h30M17 40h30M32 14v38" stroke="#451a03" stroke-width="2"/><path d="M17 14h30v12l-15 5-15-5z" fill="#dc2626"/>`,
  popcorn: `<path d="M20 28h24l-4 24H24z" fill="#fff" stroke="#dc2626" stroke-width="2"/><path d="M26 28l1 24M32 28v24M38 28l-1 24" stroke="#dc2626" stroke-width="4"/><circle cx="24" cy="24" r="6" fill="#fef08a"/><circle cx="32" cy="21" r="7" fill="#fde047"/><circle cx="40" cy="24" r="6" fill="#fef08a"/>`,
  noodles: `<path d="M14 32h36a18 18 0 01-36 0z" fill="#ef4444"/><path d="M20 26c4-6 8-6 12 0s8 6 12 0" stroke="#facc15" stroke-width="3" fill="none"/><path d="M36 14l14 14M40 12l12 14" stroke="#78350f" stroke-width="2.5" stroke-linecap="round"/>`,
  sack: `<path d="M20 22l4-8h16l4 8c4 8 4 24-2 29H22c-6-5-6-21-2-29z" fill="#f59e0b" stroke="#b45309" stroke-width="1.5"/><rect x="22" y="30" width="20" height="12" rx="3" fill="#fef3c7"/><path d="M23 19h18" stroke="#b45309" stroke-width="2.5"/>`,
  oil: `<path d="M25 14h14v7l5 7v22a3 3 0 01-3 3H23a3 3 0 01-3-3V28l5-7z" fill="#facc15" stroke="#ca8a04" stroke-width="1.5"/><rect x="25" y="10" width="14" height="5" rx="1" fill="#dc2626"/><rect x="23" y="32" width="18" height="11" fill="#fff"/><circle cx="32" cy="37" r="3" fill="#f59e0b"/>`,
  jar: `<rect x="20" y="20" width="24" height="32" rx="5" fill="#fb923c" stroke="#c2410c" stroke-width="1.5"/><rect x="22" y="13" width="20" height="7" rx="2" fill="#dc2626"/><rect x="20" y="30" width="24" height="12" fill="#fff"/><circle cx="32" cy="36" r="4" fill="#ef4444"/>`,
  spice: `<rect x="20" y="20" width="24" height="32" rx="4" fill="#d97706" stroke="#92400e" stroke-width="1.5"/><rect x="23" y="13" width="18" height="7" rx="2" fill="#475569"/><rect x="20" y="29" width="24" height="13" fill="#fef3c7"/><path d="M27 35h10" stroke="#d97706" stroke-width="3" stroke-linecap="round"/>`,
  notebook: `<rect x="18" y="12" width="28" height="40" rx="3" fill="#3b82f6" stroke="#1d4ed8" stroke-width="1.5"/><rect x="22" y="18" width="20" height="10" rx="2" fill="#fff"/><path d="M14 18h6M14 26h6M14 34h6M14 42h6" stroke="#475569" stroke-width="3" stroke-linecap="round"/>`,
  pen: `<path d="M16 48l4-12 24-24 8 8-24 24z" fill="#6366f1" stroke="#4338ca" stroke-width="1.5"/><path d="M16 48l4-12 8 8z" fill="#e2e8f0"/><path d="M40 16l8 8" stroke="#facc15" stroke-width="3"/>`,
  scissors: `<circle cx="22" cy="44" r="7" fill="none" stroke="#e11d48" stroke-width="4"/><circle cx="42" cy="44" r="7" fill="none" stroke="#e11d48" stroke-width="4"/><path d="M26 38l14-24M38 38L24 14" stroke="#64748b" stroke-width="3.5" stroke-linecap="round"/>`,
  craft: `<rect x="22" y="22" width="20" height="30" rx="3" fill="#facc15" stroke="#ca8a04" stroke-width="1.5"/><path d="M28 22l4-10 4 10z" fill="#ef4444"/><rect x="22" y="32" width="20" height="10" fill="#fff"/>`,
  bottle: `<rect x="22" y="22" width="20" height="30" rx="5" fill="#8b5cf6" stroke="#6d28d9" stroke-width="1.5"/><path d="M28 15h8v7h-8zM24 13h14" stroke="#475569" stroke-width="3" stroke-linecap="round"/><rect x="22" y="31" width="20" height="12" fill="#f5f3ff"/>`,
  dental: `<path d="M16 34l32-12 4 12-32 12z" fill="#06b6d4"/><path d="M14 42l8-3" stroke="#ef4444" stroke-width="5" stroke-linecap="round"/><rect x="24" y="28" width="16" height="9" fill="#fff" transform="rotate(-20 32 32)"/>`,
  soap: `<rect x="14" y="24" width="36" height="22" rx="10" fill="#f472b6" stroke="#db2777" stroke-width="1.5"/><circle cx="44" cy="18" r="5" fill="#bae6fd" stroke="#0284c7" stroke-width="1.2"/><circle cx="20" cy="16" r="3.5" fill="#bae6fd" stroke="#0284c7" stroke-width="1.2"/>`,
  razor: `<rect x="20" y="14" width="24" height="10" rx="2" fill="#38bdf8" stroke="#0284c7" stroke-width="1.5"/><rect x="29" y="24" width="6" height="28" rx="3" fill="#0284c7"/>`,
  spray: `<path d="M22 28h20l2 24H20z" fill="#0ea5e9" stroke="#0369a1" stroke-width="1.5"/><path d="M28 28v-8h10l6 4h-10" stroke="#475569" stroke-width="3.5" fill="none" stroke-linecap="round"/><circle cx="32" cy="40" r="5" fill="#e0f2fe"/>`,
  detergent: `<path d="M20 22h24v30H20z" rx="5" fill="#2563eb"/><path d="M40 28h7v14h-7" stroke="#2563eb" stroke-width="4" fill="none"/><rect x="26" y="13" width="12" height="9" rx="2" fill="#f97316"/><circle cx="32" cy="37" r="6" fill="#dbeafe"/>`,
  towels: `<rect x="18" y="18" width="28" height="34" rx="4" fill="#f8fafc" stroke="#94a3b8" stroke-width="2"/><ellipse cx="32" cy="18" rx="14" ry="4" fill="#e2e8f0" stroke="#94a3b8" stroke-width="1.5"/><ellipse cx="32" cy="18" rx="5" ry="2" fill="#94a3b8"/>`,
  pineapple: `<ellipse cx="32" cy="39" rx="13" ry="16" fill="#f59e0b" stroke="#b45309" stroke-width="1.5"/><path d="M23 33l18 12M41 33L23 45M25 27l14 10M39 27L25 37" stroke="#b45309" stroke-width="1.4"/><path d="M32 24l-8-12 6 3 2-9 2 9 6-3z" fill="#16a34a"/>`,
  donut: `<circle cx="32" cy="34" r="18" fill="#d97706"/><path d="M16 32c0-10 8-16 16-16s16 6 16 16c-3 3-6 0-10 2s-8 0-12-2-7 3-10 0z" fill="#ec4899"/><circle cx="32" cy="34" r="6" fill="#fff7ed"/><path d="M24 23l3 2M38 24l-3 2M31 20v3" stroke="#fef08a" stroke-width="2" stroke-linecap="round"/>`,
  icecream: `<rect x="17" y="25" width="30" height="26" rx="4" fill="#38bdf8" stroke="#0284c7" stroke-width="1.5"/><path d="M19 25c2-8 24-8 26 0" fill="#fef08a"/><circle cx="26" cy="21" r="6" fill="#fbcfe8"/><circle cx="38" cy="21" r="6" fill="#fde68a"/><rect x="21" y="34" width="22" height="10" rx="2" fill="#fff"/>`,
  broom: `<path d="M32 10v22" stroke="#b45309" stroke-width="4" stroke-linecap="round"/><path d="M22 32h20l5 20H17z" fill="#eab308" stroke="#a16207" stroke-width="1.5"/><path d="M24 44v8M32 42v10M40 44v8" stroke="#a16207" stroke-width="1.8"/>`,
  default: `<rect x="16" y="20" width="32" height="30" rx="5" fill="#6366f1"/><path d="M16 28h32M32 20v30" stroke="#c7d2fe" stroke-width="2"/>`,
};

const ART_RULES = [
  [/banana/, 'banana'], [/pineapple/, 'pineapple'], [/apple|pomegranate|anar|pear|plum|peach|fig|apricot/, 'apple'], [/tomato/, 'tomato'],
  [/onion|beetroot|turnip|shalgam/, 'onion'], [/potato|shakarkandi/, 'potato'], [/carrot/, 'carrot'],
  [/broccoli|cauliflower|cabbage|lettuce/, 'broccoli'],
  [/spinach|coriander|palak|capsicum|pepper|cucumber|lady finger|lauki|karela|turai|beans|peas|zucchini|mint|pudina|curry|drumstick|tindora|gawar/, 'greens'],
  [/orange|lemon|mosambi|lime|kinnow|passion/, 'citrus'], [/watermelon|melon/, 'watermelon'], [/grape|blueberry|blueberries|mulberry|mulberries|lychee/, 'grapes'],
  [/mango|papaya|guava|chikoo|sapota|custard|avocado/, 'mango'], [/strawberr|cherr|dragon fruit|raspberry/, 'berry'], [/coconut/, 'coconut'],
  [/corn\b/, 'corn'], [/chilli|chillies|garlic|ginger|brinjal|eggplant/, 'chilli'], [/mushroom|lotus/, 'mushroom'],
  [/milk|buttermilk|chaas|badam|kesar|lassi|shake/, 'milk'], [/dahi|yogurt|curd|doi|shrikhand/, 'yogurt'],
  [/paneer|cheese|mozzarella|cheddar|parmesan|gouda/, 'cheese'], [/butter\b|ghee|cream\b|milkmaid|mithai mate/, 'butter'],
  [/ice cream|tub\b|kulfi/, 'icecream'],
  [/donut/, 'donut'], [/croissant|cinnamon|khari|danish/, 'croissant'], [/muffin|cake|cupcake|brownie|cheesecake|pie\b/, 'cake'],
  [/bread|pav|bun|sourdough|loaf|rusk|pizza|breadstick|baguette|focaccia|bagel|pita|tortilla|crouton/, 'bread'],
  [/coffee|nescafe|bru|bournvita|horlicks|boost|cold brew|frappuccino/, 'coffee'], [/tea\b|tetley|taj mahal|ice tea|twinings|tulsi/, 'tea'],
  [/red bull|gatorade|monster|sting/, 'energy'], [/coca-cola|sprite|thums up|limca|pepsi|mountain dew|schweppes|ginger ale|appy/, 'soda'],
  [/water\b|perrier/, 'water'], [/juice|aamras|pulpy|guava|frooti|maaza|slice|sugarcane/, 'juice'],
  [/lays|lay's|pringles|kurkure|mad angles|bhujia|khatta|almond|doritos|too yumm|makhana|trail mix|peanuts|moong dal|pretzel|cashew|raisin/, 'chips'],
  [/popcorn/, 'popcorn'], [/oreo|good day|cookies|bourbon|parle|nutrichoice|fantasy|wafer|shortbread|cracker|macaroon|biscuit/, 'cookie'],
  [/kitkat|silk|5 star|chocolate|nutella|lindt|toblerone|jelly|mentos|protein/, 'chocolate'],
  [/noodle|maggi|pasta|penne|spaghetti|vermicelli/, 'noodles'],
  [/rice|basmati|masoori|atta|flour|besan|oats|corn flakes|dal\b|rajma|chana|poha|rava|suji|quinoa|chia|wheat/, 'sack'],
  [/oil\b|olive|sesame/, 'oil'], [/honey|ketchup|jam|puree|sauce|vinegar|mayonnaise|peanut butter/, 'jar'],
  [/salt|sugar|masala|turmeric|pepper|jeera|cumin|rai\b|mustard|cardamom|elaichi|cinnamon/, 'spice'],
  [/notebook|paper|sketchbook|diary|register|folder|envelope|sticky/, 'notebook'],
  [/pen\b|marker|highlighter|pencil|geometry|ruler|chalk|brush/, 'pen'],
  [/scissors/, 'scissors'], [/stapler|tape|post-it|glue|clip|flag|duster|ink|clay|play-doh|watercolour/, 'craft'],
  [/shampoo|lotion|face wash|cream|roll-on|sun\b|spf|perfume|spray|lip balm|cleanser|serum|shower|scrub|micellar|shave/, 'bottle'],
  [/toothpaste|sensodyne|colgate|mouthwash|listerine|toothbrush/, 'dental'],
  [/razor/, 'razor'], [/soap|beauty bar|handwash|pears|dove|santoor/, 'soap'],
  [/kitchen towel|paper roll|wipes|cotton buds/, 'towels'],
  [/broom|dustpan|mop/, 'broom'],
  [/detergent|ariel|surf excel|dishwash|pril|vim|comfort|rin\b|pods/, 'detergent'],
  [/cleaner|harpic|lizol|colin|dettol|mosquito|mortein|good knight|freshener|vanish|domex|clorox|bleach|drain|sanitizer|bucket|toilet brush|sponge|microfiber/, 'spray'],
];

function getProductArtKey(p) {
  const name = (p.name || '').toLowerCase();
  for (const [re, key] of ART_RULES) {
    if (re.test(name)) return key;
  }
  const catDefaults = {
    'Fruits': 'apple', 'Vegetables': 'greens', 'Fruits & Veg': 'apple',
    'Groceries': 'sack', 'Bakery': 'bread', 'Dairy': 'milk',
    'Beverages': 'juice', 'Snacks': 'chips', 'Personal Care': 'bottle', 'Home Care': 'spray', 'Stationery': 'notebook',
  };
  return catDefaults[p.category] || 'default';
}

function getPackBadge(name) {
  const m = (name || '').match(/(\d+(?:\.\d+)?\s*(?:kg|g|ml|l|pk|pack|pg|sheets|cm))/i);
  return m ? m[1].replace(/\s+/g, '') : '';
}

function renderProductVisual(p, imgClass, showPack = false) {
  const artKey = getProductArtKey(p);
  const shapes = VECTOR_SHAPES[artKey] || VECTOR_SHAPES.default;
  const svg = `<svg class="product-art-svg" viewBox="0 0 64 64" aria-hidden="true">${shapes}</svg>`;
  const photo = (p.imageUrl && p.imageUrl.trim())
    ? `<img src="${escHtml(p.imageUrl.trim())}" class="${imgClass}" alt="${escHtml(p.name)}" loading="lazy" onerror="this.remove()" />`
    : '';
  const pack = showPack ? getPackBadge(p.name) : '';
  const packHtml = pack ? `<span class="product-pack-badge">${escHtml(pack)}</span>` : '';
  return svg + photo + packHtml;
}

function renderProductGrid(products) {
  const grid = document.getElementById('product-grid');
  if (!products.length) {
    grid.innerHTML = `<div style="grid-column:1/-1; padding:3rem; text-align:center; color:var(--text-muted)">
      🔍 No products found.</div>`; return;
  }
  grid.innerHTML = products.map(p => {
    const oos   = p.outOfStock || p.stock === 0;
    const low   = !oos && p.stock <= 5;
    const cs    = getCategoryStyle(p.category);
    const badge = oos ? `<span class="stock-badge badge-out">Out of Stock</span>`
                : low ? `<span class="stock-badge badge-low">Low (${p.stock})</span>`
                      : `<span class="stock-badge badge-instock">In Stock (${p.stock})</span>`;
    return `
      <div class="product-card ${oos ? 'out-of-stock' : ''}"
           style="--cat-color:${cs.color};--cat-bg:${cs.bg}"
           onclick="${oos ? '' : `addToCart(${p.id})`}"
           title="${oos ? 'Out of stock' : 'Click to add'}">
        <div class="product-card-media">${renderProductVisual(p, 'product-card-img', true)}</div>
        <span class="product-card-category">${escHtml(p.category)}</span>
        <span class="product-card-name">${escHtml(p.name)}</span>
        <span class="product-card-sku">${p.sku || p.barcode || ''}</span>
        <span class="product-card-price">₹${fmt(p.price)}</span>
        ${badge}
      </div>`;
  }).join('');
}

function filterCategory(cat) {
  State.currentFilter = cat;
  document.querySelectorAll('.cat-btn').forEach(b => b.classList.toggle('active', b.dataset.cat === cat));
  loadProducts(State.currentSearch, cat);
}

function debounceSearch() {
  clearTimeout(State._searchTimer);
  State._searchTimer = setTimeout(() => {
    State.currentSearch = document.getElementById('product-search').value.trim();
    loadProducts(State.currentSearch, State.currentFilter);
  }, 350);
}

function clearSearch() {
  document.getElementById('product-search').value = '';
  State.currentSearch = '';
  loadProducts('', State.currentFilter);
}

/* ═══════════════════════════════════════════
   CART
═══════════════════════════════════════════ */
function addToCart(productId) {
  const p = State.products.find(x => x.id === productId);
  if (!p || p.stock === 0) return;
  const item = State.cart.find(i => i.product.id === productId);
  if (item) {
    if (item.quantity >= p.stock) { showToast(`Only ${p.stock} in stock`, 'warning'); return; }
    item.quantity++;
  } else {
    State.cart.push({ product: p, quantity: 1 });
  }
  renderCart();
  showToast(`${p.name} added`, 'success');
}

function changeQty(productId, delta) {
  const item = State.cart.find(i => i.product.id === productId);
  if (!item) return;
  item.quantity = Math.max(0, Math.min(item.quantity + delta, item.product.stock));
  if (item.quantity === 0) State.cart = State.cart.filter(i => i.product.id !== productId);
  renderCart();
}

function removeFromCart(productId) {
  State.cart = State.cart.filter(i => i.product.id !== productId);
  renderCart();
}

function clearCart() {
  if (!State.cart.length) return;
  State.cart = []; State.appliedCoupon = null;
  renderCart(); resetCouponUI();
}

function renderCart() {
  const container = document.getElementById('cart-items');
  const count = State.cart.reduce((s, i) => s + i.quantity, 0);
  document.getElementById('cart-count').textContent = count;

  if (!State.cart.length) {
    container.innerHTML = `<div class="cart-empty">
      <span class="cart-empty-icon">🛒</span><p>Cart is empty</p>
      <small>Click a product or scan barcode</small></div>`;
    document.getElementById('checkout-btn').disabled = true;
    updateBillSummary(); return;
  }

  container.innerHTML = State.cart.map(item => {
    const cs = getCategoryStyle(item.product.category);
    return `
    <div class="cart-item">
      <div class="cart-item-main">
        <div class="cart-thumb-box" style="--cat-bg:${cs.bg}">${renderProductVisual(item.product, 'cart-item-thumb')}</div>
        <div>
          <div class="cart-item-name">${escHtml(item.product.name)}</div>
          <div class="cart-item-price">₹${fmt(item.product.price)} × ${item.quantity}</div>
        </div>
      </div>
      <div class="cart-item-controls">
        <button class="qty-btn" onclick="changeQty(${item.product.id},-1)">−</button>
        <span class="qty-display">${item.quantity}</span>
        <button class="qty-btn" onclick="changeQty(${item.product.id},+1)">+</button>
        <span class="cart-item-total">₹${fmt(item.product.price * item.quantity)}</span>
        <button class="remove-item-btn" onclick="removeFromCart(${item.product.id})" title="Remove">🗑</button>
      </div>
    </div>`;
  }).join('');

  document.getElementById('checkout-btn').disabled = false;
  updateBillSummary();
}

function updateBillSummary() {
  const { subtotal, couponDiscount, loyaltyDiscount, cgst, sgst, total } = calcBreakdown();
  setText('summary-subtotal', `₹${fmt(subtotal)}`);
  setText('summary-cgst',     `₹${fmt(cgst)}`);
  setText('summary-sgst',     `₹${fmt(sgst)}`);
  setText('summary-total',    `₹${fmt(total)}`);

  const couponRow = document.getElementById('coupon-discount-row');
  if (couponDiscount > 0 && State.appliedCoupon) {
    couponRow.style.display = 'flex';
    setText('coupon-code-label',      State.appliedCoupon.couponCode);
    setText('summary-coupon-discount',`-₹${fmt(couponDiscount)}`);
  } else {
    couponRow.style.display = 'none';
  }

  const loyaltyRow = document.getElementById('loyalty-discount-row');
  if (loyaltyDiscount > 0) {
    loyaltyRow.style.display = 'flex';
    setText('summary-loyalty-discount', `-₹${fmt(loyaltyDiscount)}`);
  } else {
    loyaltyRow.style.display = 'none';
  }
}

function calcBreakdown() {
  const subtotal        = State.cart.reduce((s, i) => s + i.product.price * i.quantity, 0);
  const couponDiscount  = State.appliedCoupon ? Number(State.appliedCoupon.discountAmount) : 0;
  const afterCoupon     = subtotal - couponDiscount;
  const loyaltyDiscount = afterCoupon >= 2000 ? parseFloat((afterCoupon * 0.05).toFixed(2)) : 0;
  const taxable         = afterCoupon - loyaltyDiscount;
  const base            = taxable / 1.18;
  const totalGst        = taxable - base;
  const cgst            = totalGst / 2;
  const sgst            = totalGst - cgst;
  const total           = Math.round(taxable);
  return { subtotal, couponDiscount, loyaltyDiscount, cgst, sgst, taxable, total };
}

/* ═══════════════════════════════════════════
   COUPON
═══════════════════════════════════════════ */
async function applyCoupon() {
  const code = document.getElementById('coupon-input').value.trim().toUpperCase();
  if (!code) return;
  const statusEl = document.getElementById('coupon-status');
  const { subtotal } = calcBreakdown();
  try {
    const res = await API.post('/coupons/validate', { code, subtotal: String(subtotal) });
    State.appliedCoupon = res;
    statusEl.className = 'coupon-status success';
    statusEl.textContent = `✅ ${res.message}`;
    document.getElementById('remove-coupon-btn').style.display = 'inline-flex';
    updateBillSummary();
  } catch (err) {
    State.appliedCoupon = null;
    statusEl.className = 'coupon-status error';
    statusEl.textContent = `❌ ${err.message}`;
    updateBillSummary();
  }
}

function removeCoupon() { State.appliedCoupon = null; resetCouponUI(); updateBillSummary(); }

function resetCouponUI() {
  document.getElementById('coupon-input').value = '';
  document.getElementById('coupon-status').textContent = '';
  document.getElementById('coupon-status').className = 'coupon-status';
  document.getElementById('remove-coupon-btn').style.display = 'none';
}

/* ═══════════════════════════════════════════
   HOLD / PARK CART
═══════════════════════════════════════════ */
function holdCart() {
  if (!State.cart.length) { showToast('Cart is empty — nothing to hold', 'warning'); return; }
  const id    = Date.now();
  const label = `Customer ${State.heldCarts.length + 1}`;
  State.heldCarts.push({ id, label, cart: JSON.parse(JSON.stringify(State.cart)),
    coupon: State.appliedCoupon, timestamp: new Date().toLocaleTimeString() });
  State.cart = []; State.appliedCoupon = null;
  renderCart(); resetCouponUI(); updateHeldBtn();
  showToast(`Cart parked as "${label}"`, 'success');
}

function updateHeldBtn() {
  document.getElementById('held-btn').textContent = `📌 Held (${State.heldCarts.length})`;
}

function showHeldCarts() {
  const container = document.getElementById('held-list');
  container.innerHTML = State.heldCarts.length ? State.heldCarts.map(hc => `
    <div class="held-cart-item">
      <div class="held-cart-info">
        <strong>${hc.label}</strong>
        <span>${hc.cart.length} item(s) · Held at ${hc.timestamp}</span>
      </div>
      <div>
        <button class="btn btn-primary btn-sm" onclick="resumeCart(${hc.id})">▶ Resume</button>
        <button class="btn btn-danger btn-sm"  onclick="discardHeld(${hc.id})">🗑</button>
      </div>
    </div>`).join('') : `<p class="text-muted text-center">No parked carts.</p>`;
  openModal('held-modal');
}

function resumeCart(id) {
  if (State.cart.length && !confirm('Replace current cart with the held cart?')) return;
  const hc = State.heldCarts.find(c => c.id === id); if (!hc) return;
  State.cart = hc.cart; State.appliedCoupon = hc.coupon;
  State.heldCarts = State.heldCarts.filter(c => c.id !== id);
  updateHeldBtn(); renderCart();
  if (State.appliedCoupon) {
    document.getElementById('coupon-input').value = State.appliedCoupon.couponCode;
    document.getElementById('remove-coupon-btn').style.display = 'inline-flex';
  }
  closeModal('held-modal');
  showToast(`Cart "${hc.label}" resumed`, 'success');
}

function discardHeld(id) {
  State.heldCarts = State.heldCarts.filter(c => c.id !== id);
  updateHeldBtn(); showHeldCarts();
}

/* ═══════════════════════════════════════════
   PAYMENT MODAL
═══════════════════════════════════════════ */
let _payMode = 'CASH';

function updateUpiQrDisplay(amount) {
  setText('upi-qr-amount', `₹${fmt(amount)}`);
}

function updateSplitQrDisplay(remainder) {
  setText('split-qr-amount', `₹${fmt(remainder)}`);
}

function toggleSplitQr() {
  const box = document.getElementById('split-upi-qr-box');
  const btn = document.getElementById('split-qr-toggle-btn');
  if (!box) return;
  const isHidden = box.classList.toggle('hidden');
  if (btn) btn.textContent = isHidden ? '📱 Show UPI QR for Remainder' : '🙈 Hide UPI QR';
  if (!isHidden) calcSplitRemainder();
}

function openPaymentModal() {
  if (!State.cart.length) return;
  const { total } = calcBreakdown();
  document.getElementById('pay-total-display').textContent = `₹${fmt(total)}`;
  ['pay-customer-phone','cash-tendered','upi-ref','card-ref','split-cash','split-other','split-ref']
    .forEach(id => { const el = document.getElementById(id); if (el) el.value = ''; });
  document.getElementById('change-display').style.display = 'none';
  document.getElementById('split-info').textContent = '';
  const splitQrBox = document.getElementById('split-upi-qr-box');
  if (splitQrBox) splitQrBox.classList.add('hidden');
  const splitQrBtn = document.getElementById('split-qr-toggle-btn');
  if (splitQrBtn) splitQrBtn.textContent = '📱 Show UPI QR for Remainder';
  updateUpiQrDisplay(total);
  updateSplitQrDisplay(total);
  hideEl('payment-error');
  selectPayMode('CASH');
  openModal('payment-modal');
}

function selectPayMode(mode) {
  _payMode = mode;
  document.querySelectorAll('.pay-mode-btn').forEach(b => b.classList.toggle('active', b.dataset.mode === mode));
  document.querySelectorAll('.pay-section').forEach(s => s.classList.add('hidden'));
  document.getElementById('pay-' + mode.toLowerCase()).classList.remove('hidden');
}

function calcChange() {
  const { total } = calcBreakdown();
  const tendered  = parseFloat(document.getElementById('cash-tendered').value) || 0;
  const changeEl  = document.getElementById('change-display');
  if (tendered > 0) {
    setText('change-amount', `₹${fmt(Math.max(0, tendered - total))}`);
    changeEl.style.display = 'flex';
  } else { changeEl.style.display = 'none'; }
}

function calcSplitRemainder() {
  const { total } = calcBreakdown();
  const cashAmt   = parseFloat(document.getElementById('split-cash').value) || 0;
  const other     = Math.max(0, total - cashAmt);
  document.getElementById('split-other').value = other.toFixed(2);
  setText('split-info', `Total ₹${fmt(total)} = Cash ₹${fmt(cashAmt)} + UPI/Card ₹${fmt(other)}`);
  updateSplitQrDisplay(other);
}

/* ═══════════════════════════════════════════
   CHECKOUT
═══════════════════════════════════════════ */
async function processCheckout() {
  const btn = document.getElementById('confirm-pay-btn');
  hideEl('payment-error'); btn.disabled = true; btn.textContent = '⏳ Processing…';

  try {
    const { total } = calcBreakdown();
    const payments  = buildPayments(total);
    const payload   = {
      items:         State.cart.map(i => ({ productId: i.product.id, quantity: i.quantity })),
      couponCode:    State.appliedCoupon?.couponCode || null,
      payments,
      cashierName:   State.user.displayName,
      customerPhone: document.getElementById('pay-customer-phone')?.value.trim() || null,
    };

    const order = await API.post('/orders/checkout', payload);
    State.lastOrder = order;
    State.cart = []; State.appliedCoupon = null;
    renderCart(); resetCouponUI();
    closeModal('payment-modal');
    showReceipt(order);
    // Refresh product stock in catalog
    loadProducts(State.currentSearch, State.currentFilter);
    showToast(`${order.invoiceNumber} — ₹${fmt(order.totalAmount)} ✓`, 'success');
  } catch (err) {
    showEl('payment-error');
    setText('payment-error', `❌ ${err.message}`);
  } finally {
    btn.disabled = false; btn.textContent = '✅ Confirm Payment';
  }
}

function buildPayments(total) {
  if (_payMode === 'CASH') {
    const tendered = parseFloat(document.getElementById('cash-tendered').value);
    if (!tendered || tendered < total)
      throw new Error(`Cash tendered ₹${tendered || 0} is less than total ₹${total}`);
    return [{ method: 'CASH', amount: total, cashTendered: tendered }];
  }
  if (_payMode === 'UPI')
    return [{ method: 'UPI', amount: total, referenceId: document.getElementById('upi-ref').value.trim() }];
  if (_payMode === 'CARD')
    return [{ method: 'CARD', amount: total, referenceId: document.getElementById('card-ref').value.trim() }];
  if (_payMode === 'SPLIT') {
    const cashAmt  = parseFloat(document.getElementById('split-cash').value) || 0;
    const otherAmt = parseFloat(document.getElementById('split-other').value) || 0;
    if (cashAmt <= 0 && otherAmt <= 0) throw new Error('Enter split amounts');
    const result = [];
    if (cashAmt  > 0) result.push({ method: 'CASH', amount: cashAmt, cashTendered: cashAmt });
    if (otherAmt > 0) result.push({ method: 'UPI',  amount: otherAmt, referenceId: document.getElementById('split-ref').value.trim() });
    return result;
  }
  return [];
}

/* ═══════════════════════════════════════════
   RECEIPT
═══════════════════════════════════════════ */
function showReceipt(order) {
  State.lastOrder = order;
  document.getElementById('receipt-content').innerHTML = buildReceiptHTML(order);
  const waInput = document.getElementById('wa-phone-input');
  if (waInput) waInput.value = order?.customerPhone || '';
  openModal('receipt-modal');
}

function normalizeWhatsAppPhone(raw) {
  let digits = String(raw || '').replace(/\D/g, '');
  if (!digits) return '';
  if (digits.length === 11 && digits.startsWith('0')) digits = '91' + digits.slice(1);
  else if (digits.length === 10) digits = '91' + digits;
  return digits.length >= 10 && digits.length <= 15 ? digits : '';
}

function buildWhatsAppBillText(order) {
  const payLines = (order.payments || []).map(p =>
    `${p.method}${p.referenceId ? ' (' + p.referenceId + ')' : ''}: ₹${fmt(p.amount)}`
  ).join(', ');
  const cash = (order.payments || []).find(p => p.method === 'CASH');
  const items = order.items || [];
  const itemLines = items.slice(0, 25).map((i, idx) =>
    `${idx + 1}. ${i.productName} × ${i.quantity} = ₹${fmt(i.lineTotal)}`
  );
  if (items.length > 25) {
    itemLines.push(`...and ${items.length - 25} more item(s)`);
  }

  const lines = [
    '🧾 *SwiftBill POS — E-Receipt*',
    '━━━━━━━━━━━━━━━━━━━━━━',
    `*Invoice:* ${order.invoiceNumber}`,
    `*Date:* ${formatBillDate(order.createdAt)}`,
    `*Time:* ${formatBillTime(order.createdAt)}`,
    `*Cashier:* ${order.cashierName}`,
    ...(order.customerPhone ? [`*Customer:* ${order.customerPhone}`] : []),
    '━━━━━━━━━━━━━━━━━━━━━━',
    '*Items:*',
    ...itemLines,
    '━━━━━━━━━━━━━━━━━━━━━━',
    `Subtotal: ₹${fmt(order.subtotal)}`,
    ...(order.couponDiscount > 0 ? [`Coupon (${order.couponCode}): -₹${fmt(order.couponDiscount)}`] : []),
    ...(order.loyaltyDiscount > 0 ? [`Loyalty Discount (5%): -₹${fmt(order.loyaltyDiscount)}`] : []),
    `CGST (9%): ₹${fmt(order.cgst)}`,
    `SGST (9%): ₹${fmt(order.sgst)}`,
    `*TOTAL: ₹${fmt(order.totalAmount)}*`,
    `Payment: ${payLines}`,
    ...(cash?.changeDue > 0 ? [`Change Due: ₹${fmt(cash.changeDue)}`] : []),
    '━━━━━━━━━━━━━━━━━━━━━━',
    'Thank you for shopping with us! 😊',
    '_Powered by SwiftBill POS_',
  ];
  return lines.join('\n');
}

function buildWhatsAppUrl(order, rawPhone) {
  const waPhone = normalizeWhatsAppPhone(rawPhone);
  if (!waPhone) return '';
  const text = buildWhatsAppBillText(order);
  const encodedText = encodeURIComponent(text);
  const isMobile = /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(navigator.userAgent || '');
  return isMobile
    ? `https://api.whatsapp.com/send?phone=${waPhone}&text=${encodedText}`
    : `https://web.whatsapp.com/send?phone=${waPhone}&text=${encodedText}`;
}

function openWhatsAppForOrder(order, rawPhone) {
  const url = buildWhatsAppUrl(order, rawPhone);
  if (!url) return false;
  navigator.clipboard?.writeText(buildWhatsAppBillText(order)).catch(() => {});
  window.open(url, '_blank', 'noopener');
  return true;
}

function sendWhatsAppReceipt() {
  const order = State.lastOrder;
  if (!order) return;
  const waInput = document.getElementById('wa-phone-input');
  const rawPhone = (waInput?.value || order.customerPhone || '').trim();
  const waPhone = normalizeWhatsAppPhone(rawPhone);
  if (!waPhone) {
    showToast('Enter a valid customer WhatsApp number (e.g. 9876543210)', 'warning');
    waInput?.focus();
    return;
  }

  const updatedOrder = { ...order, customerPhone: rawPhone };
  State.lastOrder = updatedOrder;
  if (rawPhone !== (order.customerPhone || '').trim()) {
    document.getElementById('receipt-content').innerHTML = buildReceiptHTML(updatedOrder);
    API.put(`/orders/${order.id}/customer-phone`, { customerPhone: rawPhone })
      .then(saved => {
        State.lastOrder = saved;
        if (State.ordersById) State.ordersById[saved.id] = saved;
        if (!document.getElementById('tab-history')?.classList.contains('hidden')) {
          loadOrders(document.getElementById('history-search')?.value.trim() || '');
        }
      })
      .catch(() => {});
  }

  openWhatsAppForOrder(updatedOrder, rawPhone);
  showToast(`Opening WhatsApp Web for ${rawPhone} — press Enter to send!`, 'success');
}

function sendHistoryWhatsApp(id) {
  const order = State.ordersById?.[id];
  if (!order) {
    viewOrderReceipt(id);
    return;
  }
  if (normalizeWhatsAppPhone(order.customerPhone)) {
    openWhatsAppForOrder(order, order.customerPhone);
    showToast(`Opening WhatsApp Web for ${order.customerPhone} — press Enter to send!`, 'success');
  } else {
    showReceipt(order);
    setTimeout(() => document.getElementById('wa-phone-input')?.focus(), 50);
    showToast('Enter customer WhatsApp number and click Send', 'warning');
  }
}

function buildReceiptHTML(order) {
  const payLines = (order.payments || []).map(p =>
    `${p.method}${p.referenceId ? ' (' + p.referenceId + ')' : ''}: ₹${fmt(p.amount)}`).join('<br>');
  const cash = (order.payments || []).find(p => p.method === 'CASH');
  const changeSection = (cash?.changeDue > 0) ? `
    <div class="receipt-row"><span>Cash Tendered</span><span>₹${fmt(cash.cashTendered)}</span></div>
    <div class="receipt-row"><span>Change Due</span><span>₹${fmt(cash.changeDue)}</span></div>` : '';

  return `<div class="receipt">
    <div class="receipt-header">
      <div class="receipt-title">🧾 SwiftBill POS</div>
      <div>Smart Billing System</div>
      <div style="margin-top:.5rem;font-size:.75rem">
        Invoice: <strong>${order.invoiceNumber}</strong><br>
        Date: ${formatBillDate(order.createdAt)} | Time: <strong>${formatBillTime(order.createdAt)}</strong><br>
        Cashier: ${escHtml(order.cashierName)}
        ${order.customerPhone ? `<br>Customer Phone: <strong>${escHtml(order.customerPhone)}</strong>` : ''}
      </div>
    </div>
    <div class="receipt-items-header"><span>Item</span><span>Qty × Price = Total</span></div>
    ${(order.items || []).map(i => `
      <div class="receipt-item">
        <span class="name">${escHtml(i.productName)}</span>
        <span class="qty-price">${i.quantity} × ₹${fmt(i.unitPrice)} = ₹${fmt(i.lineTotal)}</span>
      </div>`).join('')}
    <div class="receipt-divider"></div>
    <div class="receipt-row"><span>Subtotal</span><span>₹${fmt(order.subtotal)}</span></div>
    ${order.couponDiscount > 0 ? `<div class="receipt-row"><span>Coupon (${order.couponCode})</span><span>-₹${fmt(order.couponDiscount)}</span></div>` : ''}
    ${order.loyaltyDiscount > 0 ? `<div class="receipt-row"><span>Loyalty Discount (5%)</span><span>-₹${fmt(order.loyaltyDiscount)}</span></div>` : ''}
    <div class="receipt-row"><span>CGST (9%)</span><span>₹${fmt(order.cgst)}</span></div>
    <div class="receipt-row"><span>SGST (9%)</span><span>₹${fmt(order.sgst)}</span></div>
    <div class="receipt-divider"></div>
    <div class="receipt-row receipt-total"><span>TOTAL</span><span>₹${fmt(order.totalAmount)}</span></div>
    <div class="receipt-divider"></div>
    <div class="receipt-row"><span>Payment</span><span>${payLines}</span></div>
    ${changeSection}
    <div class="receipt-footer">
      <div>━━━━━━━━━━━━━━━━━━━━━━━━</div>
      <div>Thank you for shopping with us! 😊</div>
      <div style="font-size:.7rem;margin-top:.4rem">Powered by SwiftBill POS</div>
    </div>
  </div>`;
}

function printReceipt() { window.print(); }

function downloadReceipt() {
  if (!State.lastOrder) return;
  const o = State.lastOrder;
  const lines = [
    '========================',
    '     SwiftBill POS      ',
    '========================',
    `Invoice : ${o.invoiceNumber}`,
    `Date    : ${formatBillDate(o.createdAt)}`,
    `Time    : ${formatBillTime(o.createdAt)}`,
    `Cashier : ${o.cashierName}`,
    ...(o.customerPhone ? [`Phone   : ${o.customerPhone}`] : []),
    '------------------------',
    ...(o.items || []).map(i =>
      `${i.productName.substring(0,18).padEnd(18)}  ${String(i.quantity).padStart(3)}  ₹${fmt(i.lineTotal)}`),
    '------------------------',
    `Subtotal         : ₹${fmt(o.subtotal)}`,
    ...(o.couponDiscount > 0 ? [`Coupon (${o.couponCode}) : -₹${fmt(o.couponDiscount)}`] : []),
    ...(o.loyaltyDiscount > 0 ? [`Loyalty 5%        : -₹${fmt(o.loyaltyDiscount)}`] : []),
    `CGST (9%)         : ₹${fmt(o.cgst)}`,
    `SGST (9%)         : ₹${fmt(o.sgst)}`,
    '========================',
    `TOTAL             : ₹${fmt(o.totalAmount)}`,
    '========================',
    'Thank you for shopping!',
  ];
  const blob = new Blob([lines.join('\n')], { type: 'text/plain' });
  const a    = document.createElement('a');
  a.href     = URL.createObjectURL(blob);
  a.download = `${o.invoiceNumber}.txt`;
  a.click(); URL.revokeObjectURL(a.href);
}

function copyReceipt() {
  const text = document.getElementById('receipt-content').innerText;
  navigator.clipboard.writeText(text)
    .then(() => showToast('Receipt copied!', 'success'))
    .catch(() => showToast('Copy failed', 'error'));
}

function closeReceiptModal() { closeModal('receipt-modal'); }

/* ═══════════════════════════════════════════
   BILL HISTORY
═══════════════════════════════════════════ */
async function loadOrders(search) {
  const wrap = document.getElementById('orders-table-wrap');
  wrap.innerHTML = loadingHTML();
  try {
    const qs      = search ? `?search=${encodeURIComponent(search)}` : '';
    const orders  = await API.get('/orders' + qs);
    renderOrdersTable(orders);
  } catch (err) {
    wrap.innerHTML = errHTML(err.message);
  }
}

function renderOrdersTable(orders) {
  const wrap       = document.getElementById('orders-table-wrap');
  const summaryBar = document.getElementById('orders-summary-bar');
  const isAdmin    = State.user?.role === 'ADMIN';
  if (!orders.length) {
    if (summaryBar) summaryBar.classList.add('hidden');
    wrap.innerHTML = `<p class="text-muted text-center" style="padding:3rem">No orders found.</p>`; return;
  }

  State.ordersById = Object.fromEntries(orders.map(o => [o.id, o]));
  const completed = orders.filter(o => o.status === 'COMPLETED');
  const totalSales = completed.reduce((s, o) => s + (Number(o.totalAmount) || 0), 0);
  if (summaryBar) {
    summaryBar.classList.remove('hidden');
    summaryBar.innerHTML = `
      <span>🧾 Bills: <strong>${orders.length}</strong></span>
      <span>✅ Completed: <strong>${completed.length}</strong></span>
      <span>💰 Revenue: <strong>₹${fmt(totalSales)}</strong></span>`;
  }

  wrap.innerHTML = `
    <table class="data-table">
      <thead>
        <tr>
          <th>Invoice</th><th>Date &amp; Time</th><th>Cashier</th><th>Customer</th>
          <th>Items</th><th>Total</th><th>Payment</th><th>Status</th><th>Actions</th>
        </tr>
      </thead>
      <tbody>
        ${orders.map(o => `
          <tr>
            <td><code>${o.invoiceNumber}</code></td>
            <td>${formatDate(o.createdAt)}</td>
            <td>${escHtml(o.cashierName)}</td>
            <td>${o.customerPhone ? `📱 ${escHtml(o.customerPhone)}` : '<span class="text-muted">—</span>'}</td>
            <td>${(o.items || []).length} item(s)</td>
            <td><strong>₹${fmt(o.totalAmount)}</strong></td>
            <td>${(o.payments || []).map(p => p.method).join(' + ')}</td>
            <td><span class="status-badge status-${(o.status || '').toLowerCase()}">${o.status}</span></td>
            <td>
              <div class="table-actions">
                <button class="btn btn-secondary btn-sm" onclick="viewOrderReceipt(${o.id})">🧾 Receipt</button>
                <button class="btn btn-whatsapp btn-sm" onclick="sendHistoryWhatsApp(${o.id})" title="Send receipt via WhatsApp">💬 WhatsApp</button>
                ${isAdmin && o.status === 'COMPLETED'
                  ? `<button class="btn btn-danger btn-sm" onclick="refundOrder(${o.id})">↩ Refund</button>` : ''}
              </div>
            </td>
          </tr>`).join('')}
      </tbody>
    </table>`;
}

function debounceHistorySearch() {
  clearTimeout(State._historyTimer);
  State._historyTimer = setTimeout(() =>
    loadOrders(document.getElementById('history-search').value.trim()), 400);
}

async function viewOrderReceipt(id) {
  try { const o = await API.get('/orders/' + id); State.lastOrder = o; showReceipt(o); }
  catch (err) { showToast(err.message, 'error'); }
}

async function refundOrder(id) {
  if (!confirm('Void/refund this order? Stock will be restored.')) return;
  try {
    await API.post(`/orders/${id}/refund`);
    showToast('Order refunded — stock restored.', 'success');
    loadOrders(document.getElementById('history-search').value.trim());
  } catch (err) { showToast(err.message, 'error'); }
}

/* ═══════════════════════════════════════════
   ADMIN — PRODUCTS
═══════════════════════════════════════════ */
async function loadAdminProducts(search) {
  const wrap = document.getElementById('admin-products-wrap');
  wrap.innerHTML = loadingHTML();
  try {
    const qs       = search ? `?search=${encodeURIComponent(search)}` : '';
    const products = await API.get('/products' + qs);
    renderAdminProductsTable(products);
  } catch (err) { wrap.innerHTML = errHTML(err.message); }
}

function renderAdminProductsTable(products) {
  const wrap = document.getElementById('admin-products-wrap');
  if (!products.length) {
    wrap.innerHTML = `<p class="text-muted text-center" style="padding:3rem">No products found.</p>`; return;
  }
  wrap.innerHTML = `
    <table class="data-table">
      <thead>
        <tr><th>ID</th><th>Name</th><th>Category</th><th>SKU</th>
            <th>Price</th><th>Stock</th><th>Status</th><th>Actions</th></tr>
      </thead>
      <tbody>
        ${products.map(p => {
          const stockBadge = p.stock === 0
            ? '<span class="stock-badge badge-out">Out</span>'
            : p.stock <= 5
            ? '<span class="stock-badge badge-low">Low</span>'
            : '<span class="stock-badge badge-instock">OK</span>';
          return `
            <tr>
              <td>${p.id}</td>
              <td>
                <div class="admin-prod-cell">
                  <div class="admin-thumb-box" style="--cat-bg:${getCategoryStyle(p.category).bg}">${renderProductVisual(p, 'admin-prod-thumb')}</div>
                  <div>
                    <strong>${escHtml(p.name)}</strong>
                    ${p.description ? `<br><small class="text-muted">${escHtml(p.description)}</small>` : ''}
                  </div>
                </div>
              </td>
              <td>${escHtml(p.category)}</td>
              <td><code>${p.sku || '—'}</code></td>
              <td>₹${fmt(p.price)}</td>
              <td>${p.stock} ${stockBadge}</td>
              <td>${p.active
                ? '<span class="stock-badge badge-instock">Active</span>'
                : '<span class="stock-badge badge-out">Inactive</span>'}</td>
              <td>
                <div class="table-actions">
                  <button class="btn btn-secondary btn-sm" onclick="openProductModal(${p.id})">✏ Edit</button>
                  <button class="btn btn-info btn-sm" onclick="openRestockModal(${p.id},'${escHtml(p.name).replace(/'/g,"\\'")}')">📦 Restock</button>
                  <button class="btn btn-danger btn-sm" onclick="deleteProduct(${p.id})">🗑 Delete</button>
                </div>
              </td>
            </tr>`;
        }).join('')}
      </tbody>
    </table>`;
}

function debounceAdminSearch() {
  clearTimeout(State._adminTimer);
  State._adminTimer = setTimeout(() =>
    loadAdminProducts(document.getElementById('admin-product-search').value.trim()), 350);
}

async function openProductModal(id = null) {
  State.editProductId = id;
  document.getElementById('product-modal-title').textContent = id ? 'Edit Product' : 'Add New Product';
  document.getElementById('product-id').value = id || '';
  document.getElementById('product-save-btn').textContent   = id ? 'Update Product' : 'Save Product';
  hideEl('product-form-error');

  // Populate category datalist
  const dl = document.getElementById('cat-list');
  dl.innerHTML = State.categories.map(c => `<option value="${c}"></option>`).join('');

  if (id) {
    try {
      const p = await API.get('/products/' + id);
      setValue('p-name',        p.name || '');
      setValue('p-category',    p.category || '');
      setValue('p-sku',         p.sku || '');
      setValue('p-barcode',     p.barcode || '');
      setValue('p-price',       p.price || '');
      setValue('p-stock',       p.stock ?? '');
      setValue('p-image-url',   p.imageUrl || '');
      setValue('p-description', p.description || '');
    } catch (err) { showToast('Failed to load: ' + err.message, 'error'); return; }
  } else {
    document.getElementById('product-form').reset();
  }
  updateProductImgPreview();
  openModal('product-modal');
}

function updateProductImgPreview() {
  const box = document.getElementById('p-image-preview');
  if (!box) return;
  const mockProd = {
    name:     document.getElementById('p-name')?.value.trim() || 'Item',
    category: document.getElementById('p-category')?.value.trim() || 'Groceries',
    sku:      document.getElementById('p-sku')?.value.trim() || '',
    imageUrl: document.getElementById('p-image-url')?.value.trim() || '',
  };
  box.innerHTML = renderProductVisual(mockProd, '');
}

async function saveProduct(e) {
  e.preventDefault();
  const btn = document.getElementById('product-save-btn');
  btn.disabled = true; btn.textContent = 'Saving…';
  hideEl('product-form-error');

  const rawImgUrl = document.getElementById('p-image-url')?.value.trim() || '';
  const payload = {
    name:        document.getElementById('p-name').value.trim(),
    category:    document.getElementById('p-category').value.trim(),
    sku:         document.getElementById('p-sku').value.trim()       || null,
    barcode:     document.getElementById('p-barcode').value.trim()   || null,
    price:       parseFloat(document.getElementById('p-price').value),
    stock:       parseInt(document.getElementById('p-stock').value),
    imageUrl:    State.editProductId ? rawImgUrl : (rawImgUrl || null),
    description: document.getElementById('p-description').value.trim() || null,
  };

  try {
    if (State.editProductId) {
      await API.put('/products/' + State.editProductId, payload);
      showToast('Product updated!', 'success');
    } else {
      await API.post('/products', payload);
      showToast('Product created!', 'success');
    }
    closeModal('product-modal');
    loadAdminProducts('');
    loadCategories();
    loadProducts(State.currentSearch, State.currentFilter);
  } catch (err) {
    showEl('product-form-error');
    setText('product-form-error', err.message);
  } finally {
    btn.disabled = false;
    btn.textContent = State.editProductId ? 'Update Product' : 'Save Product';
  }
}

async function deleteProduct(id) {
  if (!confirm('Delete this product? (Soft-delete — data is preserved)')) return;
  try {
    await API.delete('/products/' + id);
    showToast('Product deleted.', 'success');
    loadAdminProducts('');
    loadProducts(State.currentSearch, State.currentFilter);
  } catch (err) { showToast(err.message, 'error'); }
}

function openRestockModal(id, name) {
  State.restockId = id;
  setText('restock-product-name', `Restocking: ${name}`);
  setValue('restock-qty', '10');
  openModal('restock-modal');
}

async function confirmRestock() {
  const qty = parseInt(document.getElementById('restock-qty').value);
  if (!qty || qty <= 0) { showToast('Enter a valid quantity', 'warning'); return; }
  try {
    await API.post(`/products/${State.restockId}/restock?quantity=${qty}`);
    showToast(`Restocked +${qty} units!`, 'success');
    closeModal('restock-modal');
    loadAdminProducts('');
    loadProducts(State.currentSearch, State.currentFilter);
  } catch (err) { showToast(err.message, 'error'); }
}

/* ═══════════════════════════════════════════
   ADMIN — ANALYTICS
═══════════════════════════════════════════ */
async function loadAnalytics() {
  const c = document.getElementById('analytics-content');
  c.innerHTML = loadingHTML();
  try {
    const data = await API.get('/analytics/summary');
    renderAnalytics(data);
  } catch (err) { c.innerHTML = errHTML(err.message); }
}

function renderAnalytics(data) {
  const pmBreakdown = data.paymentMethodBreakdown || {};
  const pmTotal     = Object.values(pmBreakdown).reduce((s, v) => s + Number(v), 0);
  const BAR_COLORS  = ['#6366f1', '#10b981', '#ec4899', '#f59e0b', '#06b6d4'];

  const topHtml = (data.topProducts || []).length ? (data.topProducts || []).map((p, i) => {
    const pct = data.topProducts[0]?.totalQuantity
      ? (p.totalQuantity / data.topProducts[0].totalQuantity) * 100 : 0;
    const barColor = BAR_COLORS[i % BAR_COLORS.length];
    return `<div class="analytics-row">
      <span style="min-width:24px;font-weight:700;color:${barColor}">${i + 1}.</span>
      <span style="flex:1">${escHtml(p.productName)}</span>
      <div class="bar-wrap"><div class="bar-fill" style="width:${pct}%;background:${barColor}"></div></div>
      <span style="min-width:70px;text-align:right;font-weight:600">${p.totalQuantity} sold</span>
    </div>`;
  }).join('') : `<p class="text-muted">No sales data yet. Make your first sale!</p>`;

  const pmHtml = Object.keys(pmBreakdown).length ? Object.entries(pmBreakdown).map(([method, amount], i) => {
    const pct = pmTotal > 0 ? (Number(amount) / pmTotal) * 100 : 0;
    const barColor = BAR_COLORS[(i + 1) % BAR_COLORS.length];
    return `<div class="analytics-row">
      <span style="min-width:60px;font-weight:600;color:${barColor}">${method}</span>
      <div class="bar-wrap"><div class="bar-fill" style="width:${pct}%;background:${barColor}"></div></div>
      <span>₹${fmt(amount)} (${pct.toFixed(0)}%)</span>
    </div>`;
  }).join('') : `<p class="text-muted">No payment data yet.</p>`;

  const lowHtml = (data.lowStockProducts || []).length
    ? (data.lowStockProducts || []).map(p => `
      <div class="low-stock-item">
        <div><strong>${escHtml(p.productName)}</strong>${p.sku ? ` <small>— ${p.sku}</small>` : ''}</div>
        <span class="qty">Stock: ${p.stock}</span>
      </div>`).join('')
    : `<p class="text-muted">✅ All products are well-stocked!</p>`;

  document.getElementById('analytics-content').innerHTML = `
    <div class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-label">📅 Today's Revenue</div>
        <div class="kpi-value">₹${fmt(data.todayRevenue)}</div>
        <div class="kpi-sub">${data.todayOrders} orders today</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">📊 Total Revenue</div>
        <div class="kpi-value">₹${fmt(data.totalRevenue)}</div>
        <div class="kpi-sub">${data.totalOrders} orders total</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">💰 Avg Order Value</div>
        <div class="kpi-value">₹${fmt(data.averageOrderValue)}</div>
        <div class="kpi-sub">Per completed order</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">⚠️ Low Stock Alerts</div>
        <div class="kpi-value" style="color:var(--warning)">${(data.lowStockProducts || []).length}</div>
        <div class="kpi-sub">Products need restocking</div>
      </div>
    </div>
    <div class="analytics-grid">
      <div class="analytics-section">
        <h3>🏆 Top 5 Selling Products</h3>${topHtml}
      </div>
      <div class="analytics-section">
        <h3>💳 Payment Method Breakdown</h3>${pmHtml}
      </div>
      <div class="analytics-section" style="grid-column:1/-1">
        <h3>⚠️ Low Stock Restock Alerts</h3>${lowHtml}
      </div>
    </div>`;
}

/* ═══════════════════════════════════════════
   MODALS
═══════════════════════════════════════════ */
function openModal(id) {
  document.getElementById(id).classList.remove('hidden');
  document.body.style.overflow = 'hidden';
}
function closeModal(id) {
  document.getElementById(id).classList.add('hidden');
  document.body.style.overflow = '';
}

/* ═══════════════════════════════════════════
   TOAST
═══════════════════════════════════════════ */
function showToast(message, type = 'info', duration = 3000) {
  const c     = document.getElementById('toast-container');
  const t     = document.createElement('div');
  t.className = `toast ${type}`;
  const icon  = type === 'success' ? '✅' : type === 'error' ? '❌' : type === 'warning' ? '⚠️' : 'ℹ️';
  t.innerHTML = `<span>${icon}</span><span>${escHtml(message)}</span>`;
  c.appendChild(t);
  setTimeout(() => { t.style.opacity = '0'; t.style.transition = 'opacity .3s';
    setTimeout(() => t.remove(), 300); }, duration);
}

/* ═══════════════════════════════════════════
   KEYBOARD SHORTCUTS
═══════════════════════════════════════════ */
document.addEventListener('keydown', e => {
  if (e.key === '/' && !isTyping()) {
    e.preventDefault(); document.getElementById('product-search')?.focus();
  }
  if (e.key === 'F2') {
    e.preventDefault();
    if (!document.getElementById('checkout-btn')?.disabled) openPaymentModal();
  }
  if (e.key === 'Escape') {
    for (const id of ['receipt-modal','payment-modal','product-modal','held-modal','restock-modal','profile-modal']) {
      const el = document.getElementById(id);
      if (el && !el.classList.contains('hidden')) { closeModal(id); break; }
    }
  }
});
function isTyping() { return ['INPUT','TEXTAREA','SELECT'].includes(document.activeElement?.tagName); }

/* ═══════════════════════════════════════════
   HELPERS
═══════════════════════════════════════════ */
function fmt(v) {
  const n = typeof v === 'number' ? v : parseFloat(v) || 0;
  return n.toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}
function escHtml(s) {
  if (s == null) return '';
  return String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
}
function formatStoreTimestamp(iso, method, options) {
  if (!iso) return '—';
  try {
    const s = String(iso).trim();
    const d = new Date(/(?:Z|[+-]\d{2}:?\d{2})$/i.test(s) ? s : `${s}+05:30`);
    if (Number.isNaN(d.getTime())) return iso;
    return d[method]('en-IN', { timeZone: 'Asia/Kolkata', ...options });
  } catch { return iso; }
}
function formatDate(iso) {
  return formatStoreTimestamp(iso, 'toLocaleString', {
    day: '2-digit', month: 'short', year: 'numeric',
    hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: true,
  });
}
function formatBillDate(iso) {
  return formatStoreTimestamp(iso, 'toLocaleDateString', {
    day: '2-digit', month: 'short', year: 'numeric',
  });
}
function formatBillTime(iso) {
  return formatStoreTimestamp(iso, 'toLocaleTimeString', {
    hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: true,
  });
}
function loadingHTML() {
  return `<div class="loading-spinner"><div class="spinner"></div><p>Loading…</p></div>`;
}
function errHTML(msg) {
  return `<p class="text-muted text-center" style="padding:3rem">⚠️ ${escHtml(msg)}</p>`;
}
function setText(id, v) { const el = document.getElementById(id); if (el) el.textContent = v; }
function setValue(id, v) { const el = document.getElementById(id); if (el) el.value = v; }
function showEl(id) { document.getElementById(id)?.classList.remove('hidden'); }
function hideEl(id) { document.getElementById(id)?.classList.add('hidden'); }

/* ═══════════════════════════════════════════
   INIT
═══════════════════════════════════════════ */
document.addEventListener('DOMContentLoaded', async () => {
  applySavedAppearance();
  document.getElementById('login-form').addEventListener('submit', handleLogin);
  document.querySelectorAll('.modal-overlay').forEach(overlay =>
    overlay.addEventListener('click', e => { if (e.target === overlay) closeModal(overlay.id); }));
  document.addEventListener('click', e => {
    const wrap = document.querySelector('.color-picker-wrap');
    if (wrap && !wrap.contains(e.target)) document.getElementById('color-menu')?.classList.add('hidden');
  });

  const savedUser = sessionStorage.getItem('swiftbill_user');
  if (savedUser) {
    try {
      const parsed = JSON.parse(savedUser);
      if (parsed?.userId) {
        const fresh = await API.get(`/auth/profile/${parsed.userId}`).catch(() => parsed);
        State.user = fresh;
        sessionStorage.setItem('swiftbill_user', JSON.stringify(fresh));
        showApp();
      }
    } catch { sessionStorage.removeItem('swiftbill_user'); }
  }
});
