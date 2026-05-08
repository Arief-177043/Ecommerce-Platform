const API_BASE = '/api';

const api = {
  _token: () => localStorage.getItem('token'),

  _headers(extra = {}) {
    const h = { 'Content-Type': 'application/json', ...extra };
    const t = this._token();
    if (t) h['Authorization'] = `Bearer ${t}`;
    return h;
  },

  async _fetch(method, path, body) {
    const res = await fetch(API_BASE + path, {
      method,
      headers: this._headers(),
      body: body ? JSON.stringify(body) : undefined,
    });
    if (res.status === 204) return null;
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.message || `Error ${res.status}`);
    return data;
  },

  get:    (path)        => api._fetch('GET',    path),
  post:   (path, body)  => api._fetch('POST',   path, body),
  put:    (path, body)  => api._fetch('PUT',    path, body),
  patch:  (path, body)  => api._fetch('PATCH',  path, body),
  delete: (path)        => api._fetch('DELETE', path),

  // Auth
  register: (data) => api.post('/auth/register', data),
  login:    (data) => api.post('/auth/login', data),

  // Products
  getProducts: (params = {}) => api.get('/products?' + new URLSearchParams(params)),
  getProduct:  (id)          => api.get(`/products/${id}`),
  createProduct: (data)      => api.post('/products', data),
  updateProduct: (id, data)  => api.put(`/products/${id}`, data),
  deleteProduct: (id)        => api.delete(`/products/${id}`),

  // Cart
  getCart:     ()               => api.get('/cart'),
  addToCart:   (productId, qty) => api.post('/cart/items', { productId, quantity: qty }),
  updateCart:  (itemId, qty)    => api._fetch('PUT', `/cart/items/${itemId}?quantity=${qty}`),
  removeItem:  (itemId)         => api.delete(`/cart/items/${itemId}`),
  clearCart:   ()               => api.delete('/cart'),

  // Orders
  placeOrder:    (data)   => api.post('/orders', data),
  getMyOrders:   (page=0) => api.get(`/orders/my?page=${page}`),
  getOrder:      (id)     => api.get(`/orders/${id}`),
  getAllOrders:   (page=0) => api.get(`/orders?page=${page}`),
  updateStatus:  (id, s)  => api._fetch('PATCH', `/orders/${id}/status?status=${s}`),

  // Admin
  getUsers:    ()          => api.get('/admin/users'),
  updateRole:  (id, role)  => api._fetch('PATCH', `/admin/users/${id}/role?role=${role}`),
};
