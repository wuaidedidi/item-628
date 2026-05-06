import request from './request'

// 认证接口
const auth = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  getCurrentUser: () => request.get('/auth/current'),
  logout: () => request.post('/auth/logout')
}

// 用户接口
const user = {
  page: (params) => request.get('/user/page', { params }),
  getById: (id) => request.get(`/user/${id}`),
  getProfile: () => request.get('/user/profile'),
  save: (data) => request.post('/user', data),
  updateProfile: (data) => request.put('/user/profile', data),
  updatePassword: (data) => request.put('/user/password', data),
  resetPassword: (id, data) => request.put(`/user/${id}/reset-password`, data),
  updateStatus: (id, data) => request.put(`/user/${id}/status`, data),
  delete: (id) => request.delete(`/user/${id}`)
}

// 仓库接口
const warehouse = {
  page: (params) => request.get('/warehouse/page', { params }),
  list: (params) => request.get('/warehouse/list', { params }),
  getById: (id) => request.get(`/warehouse/${id}`),
  save: (data) => request.post('/warehouse', data),
  updateStatus: (id, data) => request.put(`/warehouse/${id}/status`, data),
  delete: (id) => request.delete(`/warehouse/${id}`)
}

// 分类接口
const category = {
  tree: () => request.get('/category/tree'),
  list: (params) => request.get('/category/list', { params }),
  getById: (id) => request.get(`/category/${id}`),
  save: (data) => request.post('/category', data),
  delete: (id) => request.delete(`/category/${id}`)
}

// 商品接口
const product = {
  page: (params) => request.get('/product/page', { params }),
  list: (params) => request.get('/product/list', { params }),
  getById: (id) => request.get(`/product/${id}`),
  save: (data) => request.post('/product', data),
  updateStatus: (id, data) => request.put(`/product/${id}/status`, data),
  delete: (id) => request.delete(`/product/${id}`)
}

// 库存接口
const inventory = {
  page: (params) => request.get('/inventory/page', { params }),
  getByWarehouse: (warehouseId) => request.get(`/inventory/warehouse/${warehouseId}`),
  getLowStock: () => request.get('/inventory/low-stock')
}

// 入库接口
const stockIn = {
  page: (params) => request.get('/stock-in/page', { params }),
  getById: (id) => request.get(`/stock-in/${id}`),
  save: (data) => request.post('/stock-in', data),
  approve: (id) => request.post(`/stock-in/${id}/approve`),
  cancel: (id) => request.post(`/stock-in/${id}/cancel`),
  delete: (id) => request.delete(`/stock-in/${id}`)
}

// 出库接口
const stockOut = {
  page: (params) => request.get('/stock-out/page', { params }),
  getById: (id) => request.get(`/stock-out/${id}`),
  save: (data) => request.post('/stock-out', data),
  approve: (id) => request.post(`/stock-out/${id}/approve`),
  cancel: (id) => request.post(`/stock-out/${id}/cancel`),
  delete: (id) => request.delete(`/stock-out/${id}`)
}

// 盘点接口
const stockCheck = {
  page: (params) => request.get('/stock-check/page', { params }),
  getById: (id) => request.get(`/stock-check/${id}`),
  save: (data) => request.post('/stock-check', data),
  complete: (id) => request.post(`/stock-check/${id}/complete`),
  cancel: (id) => request.post(`/stock-check/${id}/cancel`),
  delete: (id) => request.delete(`/stock-check/${id}`)
}

// 报表接口
const report = {
  getDashboard: () => request.get('/report/dashboard'),
  getLowStock: () => request.get('/report/low-stock'),
  getStockTrend: () => request.get('/report/stock-trend'),
  getWarehouseDistribution: () => request.get('/report/warehouse-distribution'),
  getCategoryDistribution: () => request.get('/report/category-distribution')
}

// 日志接口
const log = {
  page: (params) => request.get('/log/page', { params }),
  clear: () => request.delete('/log/clear')
}

export default {
  auth,
  user,
  warehouse,
  category,
  product,
  inventory,
  stockIn,
  stockOut,
  stockCheck,
  report,
  log
}
