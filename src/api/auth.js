import request from './request.js'
import { matchesLoginRole } from '../data/loginRoles.js'
import { setSession } from '../composables/useAuth.js'

// Development only: json-server exposes demo users, not a production authentication endpoint.
export async function login({ username, password }, audience) {
  const users = await request.get('/users', { params: { username, password } })
  if (!users.length) throw new Error('用户名或密码错误')
  const { id, nickname, role } = users[0]
  if (!matchesLoginRole(role, audience)) {
    throw new Error(audience === 'customer' ? '请使用顾客账号登录' : '请使用后台账号登录')
  }
  const token = `mock-token-${id}`
  setSession(token)
  return { id, nickname, role, token }
}
export function logout() { setSession('') }
