import {
  ACCESS_PROFILES,
  ALL_ACCESS_PROFILES,
} from '../shared/lib/accessProfiles.js'

export const navigationItems = Object.freeze([
  {
    label: 'Início',
    to: '/',
    profiles: ALL_ACCESS_PROFILES,
    requiresCompany: true,
  },
  {
    label: 'Clientes',
    to: '/clientes',
    profiles: [ACCESS_PROFILES.ADMIN, ACCESS_PROFILES.COMMERCIAL_OPERATOR],
    requiresCompany: true,
  },
  {
    label: 'Empresa',
    to: '/empresa',
    profiles: ALL_ACCESS_PROFILES,
    requiresCompany: true,
  },
  {
    label: 'Cadastrar empresa',
    to: '/empresa/cadastro',
    profiles: [ACCESS_PROFILES.ADMIN],
    requiresCompany: false,
  },
])

export function getNavigationItems(perfil, companyStatus) {
  if (companyStatus !== 'ativa' && companyStatus !== 'ausente') {
    return []
  }

  return navigationItems.filter(
    (item) =>
      item.profiles.includes(perfil) &&
      item.requiresCompany === (companyStatus === 'ativa'),
  )
}
