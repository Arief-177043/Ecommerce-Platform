let currentPage = 0;
let currentCategory = '';
let currentKeyword = '';
let searchTimer;

function productCard(p) {
  const outOfStock = p.stockQuantity <= 0;
  const img = p.imageUrl
    ? `<img class="product-img" src="${p.imageUrl}" alt="${p.name}" loading="lazy">`
    : `<div class="product-img-placeholder">🛍</div>`;

  return `
    <div class="product-card" onclick="viewProduct(${p.id})">
      ${img}
      <div class="product-info">
        <div class="product-category">${p.category}</div>
        <div class="product-name">${p.name}</div>
        <div class="product-price">$${parseFloat(p.price).toFixed(2)}</div>
        <div class="product-stock">${outOfStock ? 'Out of stock' : `${p.stockQuantity} available`}</div>
        <div class="product-actions">
          <button class="btn-add" ${outOfStock ? 'disabled' : ''}
            onclick="addToCart(event, ${p.id})">${outOfStock ? 'Out of Stock' : 'Add to Cart'}</button>
        </div>
      </div>
    </div>`;
}

function skeletonGrid() {
  return `<div class="loading-grid">${Array(8).fill('<div class="skeleton skeleton-card"></div>').join('')}</div>`;
}

async function loadProducts() {
  const grid = document.getElementById('productGrid');
  grid.innerHTML = skeletonGrid();

  try {
    const params = { page: currentPage, size: 12 };
    if (currentKeyword) params.keyword = currentKeyword;
    else if (currentCategory) params.category = currentCategory;

    const data = await api.getProducts(params);
    const products = data.content || [];

    grid.innerHTML = products.length
      ? products.map(productCard).join('')
      : `<div class="empty-state"><div class="icon">🔍</div><h3>No products found</h3><p>Try a different search or category.</p></div>`;

    renderPagination(data.totalPages, data.number);
  } catch (e) {
    grid.innerHTML = `<div class="empty-state"><div class="icon">⚠️</div><h3>Failed to load products</h3></div>`;
  }
}

function renderPagination(total, current) {
  const el = document.getElementById('pagination');
  if (total <= 1) { el.innerHTML = ''; return; }
  el.innerHTML = Array.from({ length: total }, (_, i) =>
    `<button class="page-btn ${i === current ? 'active' : ''}" onclick="goToPage(${i})">${i + 1}</button>`
  ).join('');
}

function goToPage(p) { currentPage = p; loadProducts(); window.scrollTo(0, 0); }

function viewProduct(id) { window.location.href = `/pages/product.html?id=${id}`; }

async function addToCart(e, productId) {
  e.stopPropagation();
  if (!auth.isLoggedIn()) {
    showToast('Please login to add items to cart', 'error');
    return;
  }
  try {
    await api.addToCart(productId, 1);
    showToast('Added to cart!');
    const cart = await api.getCart();
    document.getElementById('cartCount').textContent = cart.items?.length || 0;
  } catch (err) {
    showToast(err.message || 'Failed to add to cart', 'error');
  }
}

document.addEventListener('DOMContentLoaded', () => {
  loadProducts();

  document.querySelectorAll('.pill').forEach(btn => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.pill').forEach(p => p.classList.remove('active'));
      btn.classList.add('active');
      currentCategory = btn.dataset.cat;
      currentKeyword = '';
      currentPage = 0;
      document.getElementById('searchInput').value = '';
      loadProducts();
    });
  });

  document.getElementById('searchInput').addEventListener('input', (e) => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(() => {
      currentKeyword = e.target.value.trim();
      currentCategory = '';
      currentPage = 0;
      document.querySelectorAll('.pill').forEach(p => p.classList.remove('active'));
      document.querySelector('.pill[data-cat=""]').classList.add('active');
      loadProducts();
    }, 400);
  });
});
