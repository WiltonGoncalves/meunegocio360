import { useEffect, useRef, useState } from 'react'
import { Button, Container, Dropdown, Nav, Navbar } from 'react-bootstrap'
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router'
import { useAuth } from '../features/auth'
import { useEmpresa } from '../features/empresa'
import { ACCESS_PROFILE_LABELS } from '../shared/lib/accessProfiles.js'
import { getNavigationItems } from './navigation.js'
import brandLogo from '../assets/logo_meunegocio360_v1_branca.png'
import { AppFooter } from '../shared/ui/AppFooter.jsx'

function BrandMark() {
  return (
    <span className="app-brand-frame">
      <img className="app-brand-logo" src={brandLogo} alt="" />
    </span>
  )
}

function SearchMark() {
  return (
    <span className="app-search-mark" aria-hidden="true">
      <svg viewBox="0 0 24 24" focusable="false">
        <circle cx="10.8" cy="10.8" r="6.3" />
        <path d="m15.4 15.4 4.2 4.2" />
      </svg>
    </span>
  )
}

function AppLayout() {
  const { user, signOut } = useAuth()
  const { empresa, status: companyStatus } = useEmpresa()
  const navigate = useNavigate()
  const location = useLocation()
  const [expanded, setExpanded] = useState(false)
  const [isSigningOut, setIsSigningOut] = useState(false)
  const signingOutRef = useRef(false)
  const navbarRef = useRef(null)
  const toggleRef = useRef(null)
  const mainRef = useRef(null)
  const brandRef = useRef(null)
  const previousPathname = useRef(null)
  const companyName = empresa?.nomeFantasia || empresa?.razaoSocial
  const menuItems = getNavigationItems(user?.perfil, companyStatus)
  const firstName = user?.nome?.trim().split(/\s+/)[0] || 'Conta'
  const profileName =
    ACCESS_PROFILE_LABELS[user?.perfil] || 'Perfil não identificado'
  const fullName = user?.nome || 'Usuário'
  const displayedCompanyName = companyName || 'Empresa não cadastrada'

  useEffect(() => {
    if (previousPathname.current === null) {
      previousPathname.current = location.pathname
      return
    }

    if (previousPathname.current !== location.pathname) {
      previousPathname.current = location.pathname
      setExpanded(false)
      window.scrollTo({ top: 0, behavior: 'auto' })
      mainRef.current?.focus()
    }
  }, [location.pathname])

  useEffect(() => {
    if (!expanded) {
      return undefined
    }

    const handlePointerDown = (event) => {
      if (!navbarRef.current?.contains(event.target)) {
        setExpanded(false)
      }
    }

    const handleKeyDown = (event) => {
      if (event.key === 'Escape') {
        setExpanded(false)
        toggleRef.current?.focus()
      }
    }

    document.addEventListener('pointerdown', handlePointerDown)
    document.addEventListener('keydown', handleKeyDown)
    return () => {
      document.removeEventListener('pointerdown', handlePointerDown)
      document.removeEventListener('keydown', handleKeyDown)
    }
  }, [expanded])

  useEffect(() => {
    const closeOnDesktop = () => {
      if (window.innerWidth >= 992) {
        setExpanded(false)
      }
    }

    window.addEventListener('resize', closeOnDesktop)
    return () => window.removeEventListener('resize', closeOnDesktop)
  }, [])

  const handleSignOut = async () => {
    if (signingOutRef.current) {
      return
    }

    signingOutRef.current = true
    setIsSigningOut(true)
    try {
      await signOut()
      navigate('/login', { replace: true })
    } catch {
      navigate('/login', { replace: true, state: { logoutError: true } })
    }
  }

  const closeMenu = () => setExpanded(false)

  return (
    <div className="app-page-shell min-vh-100 d-flex flex-column bg-body">
      <a
        className="visually-hidden-focusable app-skip-link"
        href="#conteudo-principal"
        onClick={(event) => {
          event.preventDefault()
          mainRef.current?.focus()
        }}
      >
        Ir para o conteúdo principal
      </a>

      <header ref={navbarRef}>
        <Navbar
          as="nav"
          expand="lg"
          variant="light"
          expanded={expanded}
          onToggle={setExpanded}
          className="app-navbar"
          aria-label="Navegação principal"
        >
          <Container className="app-navbar-container">
            <Navbar.Toggle
              ref={toggleRef}
              aria-controls="app-navigation"
              aria-expanded={expanded}
              label={
                expanded
                  ? 'Fechar menu de navegação'
                  : 'Abrir menu de navegação'
              }
              className="app-navbar-toggle d-lg-none"
            />
            <Navbar.Brand
              as={Link}
              to="/"
              ref={brandRef}
              className="app-navbar-brand"
              aria-label="MeuNegocio360 — início"
            >
              <BrandMark />
            </Navbar.Brand>
            <div className="app-mobile-search d-lg-none">
              <SearchMark />
            </div>

            <Navbar.Collapse id="app-navigation">
              <div className="app-navigation-content d-lg-flex align-items-lg-center w-100">
                <Nav className="app-navigation">
                  {menuItems.map((item) => (
                    <Nav.Link
                      as={NavLink}
                      to={item.to}
                      key={item.to}
                      end={item.to === '/'}
                      onClick={closeMenu}
                    >
                      {item.label}
                    </Nav.Link>
                  ))}
                </Nav>

                <span
                  className="app-company-name d-none d-lg-block"
                  title={displayedCompanyName}
                >
                  {displayedCompanyName}
                </span>
                <Dropdown className="app-account-dropdown d-none d-lg-flex ms-lg-auto">
                  <Dropdown.Toggle
                    variant="outline-dark"
                    id="account-menu"
                    aria-label={`Menu da conta de ${fullName}`}
                  >
                    {firstName}
                  </Dropdown.Toggle>
                  <Dropdown.Menu align="end">
                    <dl className="app-account-details">
                      <div className="app-account-entry">
                        <dt>Nome</dt>
                        <dd>{fullName}</dd>
                      </div>
                      <div className="app-account-entry">
                        <dt>Perfil</dt>
                        <dd>{profileName}</dd>
                      </div>
                      <div className="app-account-entry">
                        <dt>Empresa</dt>
                        <dd>{displayedCompanyName}</dd>
                      </div>
                    </dl>
                    <Dropdown.Divider />
                    <Dropdown.Item
                      as="button"
                      type="button"
                      disabled={isSigningOut}
                      onClick={handleSignOut}
                    >
                      {isSigningOut ? 'Saindo...' : 'Sair'}
                    </Dropdown.Item>
                  </Dropdown.Menu>
                </Dropdown>

                <section
                  className="app-mobile-account d-lg-none"
                  aria-label="Conta"
                >
                  <dl className="app-account-details">
                    <div className="app-account-entry">
                      <dt>Nome</dt>
                      <dd>{fullName}</dd>
                    </div>
                    <div className="app-account-entry">
                      <dt>Perfil</dt>
                      <dd>{profileName}</dd>
                    </div>
                    <div className="app-account-entry">
                      <dt>Empresa</dt>
                      <dd>{displayedCompanyName}</dd>
                    </div>
                  </dl>
                  <Button
                    type="button"
                    variant="outline-dark"
                    className="w-100"
                    disabled={isSigningOut}
                    onClick={handleSignOut}
                  >
                    {isSigningOut ? 'Saindo...' : 'Sair'}
                  </Button>
                </section>
              </div>
            </Navbar.Collapse>
          </Container>
        </Navbar>
      </header>

      <main
        id="conteudo-principal"
        ref={mainRef}
        className="app-main flex-grow-1"
        tabIndex="-1"
      >
        <Outlet />
      </main>

      {companyStatus !== 'carregando' && <AppFooter brandRef={brandRef} />}
    </div>
  )
}

export default AppLayout
