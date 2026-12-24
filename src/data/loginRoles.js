export function matchesLoginRole(role, audience) {
  if (audience === 'customer') return role === 'customer'
  if (audience === 'admin') return role === 'admin' || role === 'editor'
  return true
}
