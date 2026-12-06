import request from './request.js'

export const getDbMeta = () => request.get('/_meta')
export const getProductsFromDb = () => request.get('/products')
export const patchProductInDb = (id, data) => request.patch(`/products/${encodeURIComponent(id)}`, data)
