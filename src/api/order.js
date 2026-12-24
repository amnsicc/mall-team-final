import request from './request.js'

export function createOrder(payload) {
  return request.post('/orders', payload)
}
