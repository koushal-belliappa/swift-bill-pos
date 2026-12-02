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

const _svgCache = new Map();

const ITEM_EMOJI_RULES = [
  [/banana/, '🍌'], [/apple/, '🍎'], [/tomato/, '🍅'], [/onion/, '🧅'], [/potato/, '🥔'],
  [/capsicum|pepper/, '🫑'], [/spinach|coriander|palak/, '🥬'], [/carrot/, '🥕'],
  [/cucumber/, '🥒'], [/garlic/, '🧄'], [/ginger/, '🫚'], [/orange/, '🍊'],
  [/pomegranate|anar/, '🍎'], [/grape/, '🍇'], [/watermelon/, '🍉'], [/lemon/, '🍋'],
  [/papaya|mango/, '🥭'], [/broccoli/, '🥦'], [/corn\b/, '🌽'], [/beetroot/, '🍠'],
  [/chilli|chillies/, '🌶️'], [/mushroom/, '🍄'], [/coconut/, '🥥'], [/strawberr/, '🍓'],
  [/paneer|cheese|mozzarella|cheddar/, '🧀'], [/butter\b/, '🧈'], [/ghee/, '🫙'],
  [/milk|buttermilk|chaas|badam|kesar/, '🥛'], [/dahi|yogurt|curd|doi/, '🥣'],
  [/croissant|cinnamon|khari/, '🥐'], [/muffin|cake|cupcake/, '🧁'], [/pizza/, '🍕'],
  [/breadstick/, '🥖'], [/bread|pav|bun|sourdough|loaf|rusk/, '🍞'],
  [/coffee|nescafe|bru|bournvita/, '☕'], [/tea\b|tetley|taj mahal|ice tea/, '🍵'], [/red bull|gatorade|monster/, '⚡'],
  [/coca-cola|sprite|thums up|limca/, '🥤'], [/water\b/, '💧'], [/juice|aamras|pulpy|guava|frooti/, '🧃'],
  [/lays|lay's|pringles|kurkure|mad angles|bhujia|khatta/, '🍟'], [/popcorn/, '🍿'],
  [/oreo|good day|cookies|bourbon/, '🍪'], [/kitkat|silk|5 star|chocolate|nutella/, '🍫'],
  [/almond/, '🥜'], [/noodle|maggi/, '🍜'], [/honey/, '🍯'], [/ketchup|jam/, '🍓'],
  [/rice|basmati|masoori/, '🍚'], [/atta|flour|besan|oats|corn flakes/, '🌾'],
  [/dal\b|rajma|chana/, '🫘'], [/oil\b/, '🫗'], [/salt|sugar|masala|turmeric|chilli/, '🧂'],
  [/notebook|paper|sketchbook/, '📓'], [/pen\b|marker|highlighter/, '🖊️'], [/pencil|geometry/, '✏️'],
  [/scissors/, '✂️'], [/eraser|sharpener|punch/, '📏'], [/stapler|tape|post-it|glue/, '📎'],
  [/shampoo|lotion|face wash|cream|roll-on|sun\b|spf/, '🧴'],
  [/toothpaste|sensodyne|colgate|mouthwash|listerine|toothbrush/, '🪥'],
  [/razor/, '🪒'], [/soap|beauty bar|handwash|pears|dove|santoor/, '🧼'],
  [/kitchen towel|paper roll/, '🧻'], [/mop/, '🧹'], [/mosquito|mortein|good knight/, '🦟'],
  [/detergent|ariel|dishwash|pril|cleaner|harpic|lizol|comfort|scrub|freshener|dettol/, '🫧'],
];

function getProductEmoji(p) {
  const name = (p.name || '').toLowerCase();
  for (const [re, emoji] of ITEM_EMOJI_RULES) {
    if (re.test(name)) return emoji;
  }
  const catDefaults = {
    'Fruits & Veg': '🥗', 'Groceries': '🛒', 'Bakery': '🥐', 'Dairy': '🥛',
    'Beverages': '🧃', 'Snacks': '🍿', 'Personal Care': '🧴', 'Home Care': '🫧', 'Stationery': '📚',
  };
  return catDefaults[p.category] || '📦';
}

function getProductSvgUri(p) {
  const key = `${p.category || ''}|${p.name || ''}`;
  if (_svgCache.has(key)) return _svgCache.get(key);
  const cs = getCategoryStyle(p.category);
  const emoji = getProductEmoji(p);
  const tag = (p.sku || p.category || '').replace(/[<>&"']/g, '').slice(0, 12);
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 120">`
    + `<defs><radialGradient id="g" cx="50%" cy="45%" r="65%">`
    + `<stop offset="0%" stop-color="#ffffff" stop-opacity="0.95"/>`
    + `<stop offset="100%" stop-color="${cs.color}" stop-opacity="0.22"/>`
    + `</radialGradient></defs>`
    + `<rect width="200" height="120" fill="url(#g)"/>`
    + `<circle cx="100" cy="56" r="36" fill="${cs.color}" fill-opacity="0.14"/>`
    + `<text x="100" y="70" text-anchor="middle" font-size="46">${emoji}</text>`
    + `<text x="190" y="110" text-anchor="end" font-family="monospace" font-size="11" font-weight="bold" fill="${cs.color}" fill-opacity="0.7">${tag}</text>`
    + `</svg>`;
  const uri = 'data:image/svg+xml;charset=UTF-8,' + encodeURIComponent(svg);
  _svgCache.set(key, uri);
  return uri;
}

function renderProductImg(p, className) {
  const fallback = getProductSvgUri(p);
  const src = p.imageUrl && p.imageUrl.trim() ? escHtml(p.imageUrl.trim()) : fallback;
  return `<img src="${src}" data-fallback="${fallback}" onerror="if(this.dataset.fallback && this.src!==this.dataset.fallback){this.src=this.dataset.fallback;}" class="${className}" alt="${escHtml(p.name)}" loading="lazy" />`;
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
        <div class="product-card-media">${renderProductImg(p, 'product-card-img')}</div>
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

  container.innerHTML = State.cart.map(item => `
    <div class="cart-item">
      <div class="cart-item-main">
        ${renderProductImg(item.product, 'cart-item-thumb')}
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
    </div>`).join('');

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

function openPaymentModal() {
  if (!State.cart.length) return;
  const { total } = calcBreakdown();
  document.getElementById('pay-total-display').textContent = `₹${fmt(total)}`;
  ['pay-customer-phone','cash-tendered','upi-ref','card-ref','split-cash','split-other','split-ref']
    .forEach(id => { const el = document.getElementById(id); if (el) el.value = ''; });
  document.getElementById('change-display').style.display = 'none';
  document.getElementById('split-info').textContent = '';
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
  document.getElementById('receipt-content').innerHTML = buildReceiptHTML(order);
  openModal('receipt-modal');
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
        Date: ${formatDate(order.createdAt)}<br>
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
    `Date    : ${formatDate(o.createdAt)}`,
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
                  ${renderProductImg(p, 'admin-prod-thumb')}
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
  box.innerHTML = renderProductImg(mockProd, '');
}

async function saveProduct(e) {
  e.preventDefault();
  const btn = document.getElementById('product-save-btn');
  btn.disabled = true; btn.textContent = 'Saving…';
  hideEl('product-form-error');

  const payload = {
    name:        document.getElementById('p-name').value.trim(),
    category:    document.getElementById('p-category').value.trim(),
    sku:         document.getElementById('p-sku').value.trim()       || null,
    barcode:     document.getElementById('p-barcode').value.trim()   || null,
    price:       parseFloat(document.getElementById('p-price').value),
    stock:       parseInt(document.getElementById('p-stock').value),
    imageUrl:    document.getElementById('p-image-url')?.value.trim() || null,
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
function formatDate(iso) {
  if (!iso) return '—';
  try { return new Date(iso).toLocaleString('en-IN', {
    day:'2-digit', month:'short', year:'numeric', hour:'2-digit', minute:'2-digit' }); }
  catch { return iso; }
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
