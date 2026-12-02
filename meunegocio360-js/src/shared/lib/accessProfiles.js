export const ACCESS_PROFILES = Object.freeze({
  ADMIN: 'ADMIN',
  COMMERCIAL_OPERATOR: 'OPERADOR_COMERCIAL',
  FINANCIAL_OPERATOR: 'OPERADOR_FINANCEIRO',
})

export const ALL_ACCESS_PROFILES = Object.freeze(Object.values(ACCESS_PROFILES))

export const ACCESS_PROFILE_LABELS = Object.freeze({
  [ACCESS_PROFILES.ADMIN]: 'Administrador',
  [ACCESS_PROFILES.COMMERCIAL_OPERATOR]: 'Operador comercial',
  [ACCESS_PROFILES.FINANCIAL_OPERATOR]: 'Operador financeiro',
})
