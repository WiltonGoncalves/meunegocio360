import { useEffect, useRef, useState } from 'react'
import { Button, Container, Dropdown, Nav, Navbar } from 'react-bootstrap'
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router'
import { useAuth } from '../features/auth'
import { useEmpresa } from '../features/empresa'
import { ACCESS_PROFILE_LABELS } from '../shared/lib/accessProfiles.js'
import { AppFooter } from '../shared/ui/AppFooter.jsx'
import { LoadingPage } from '../shared/ui/LoadingPage.jsx'
import brandLogo from '../assets/logo_meunegocio360_v1_branca.png'
import { getNavigationItems } from './navigation.js'

function SearchMark() {
  return (
    <span className="app-search-mark d-flex d-lg-none" aria-hidden="true">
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
  const [isSigningOut, setIsSigningOut] = useState(false)
  const [expanded, setExpanded] = useState(false)
  const headerRef = useRef(null)
  const toggleRef = useRef(null)
  const brandRef = useRef(null)
  const mainRef = useRef(null)
  const previousPathname = useRef(null)
  const companyName = empresa?.nomeFantasia || empresa?.razaoSocial
  const profileName = ACCESS_PROFILE_LABELS[user?.perfil]
  const firstName = user?.nome?.trim().split(/\s+/)[0] || ''
  const items = getNavigationItems(user?.perfil, companyStatus)

  useEffect(() => {
    if (companyStatus === 'carregando') {
      return
    }

    const mediaQuery = window.matchMedia('(min-width: 992px)')
    const resetExpandedMenu = (event) => {
      if (event.matches) {
        setExpanded(false)
      }
    }

    mediaQuery.addEventListener('change', resetExpandedMenu)
    return () => mediaQuery.removeEventListener('change', resetExpandedMenu)
  }, [companyStatus])

  useEffect(() => {
    if (!expanded) {
      return undefined
    }

    const closeOnOutsideClick = (event) => {
      if (!headerRef.current?.contains(event.target)) {
        setExpanded(false)
      }
    }

    document.addEventListener('pointerdown', closeOnOutsideClick)
    return () =>
      document.removeEventListener('pointerdown', closeOnOutsideClick)
  }, [expanded])

  useEffect(() => {
    if (previousPathname.current === null) {
      previousPathname.current = location.pathname
      return
    }

    if (previousPathname.current !== location.pathname) {
      previousPathname.current = location.pathname
      setExpanded(false)

      const reducedMotion = window.matchMedia(
        '(prefers-reduced-motion: reduce)',
      ).matches
      window.scrollTo({
        top: 0,
        behavior: reducedMotion ? 'auto' : 'smooth',
      })
      mainRef.current?.focus({ preventScroll: true })
    }
  }, [location.pathname])

  if (companyStatus === 'carregando') {
    return <LoadingPage message="Carregando os dados da empresa..." />
  }

  const handleSignOut = async () => {
    setIsSigningOut(true)
    try {
      await signOut()
      navigate('/login', { replace: true })
    } catch {
      navigate('/login', { replace: true, state: { logoutError: true } })
    } finally {
      setIsSigningOut(false)
    }
  }

  const handleNavbarKeyDown = (event) => {
    if (event.key === 'Escape' && expanded) {
      setExpanded(false)
      toggleRef.current?.focus()
    }
  }

  const menu = (
    <div className="app-menu-content d-flex flex-column flex-lg-row align-items-stretch align-items-lg-center w-100">
      <Nav
        className="app-navigation flex-column flex-lg-row"
        onSelect={() => setExpanded(false)}
      >
        {items.map((item) => (
          <Nav.Link
            as={NavLink}
            to={item.to}
            key={item.to}
            end={item.to === '/'}
          >
            {item.label}
          </Nav.Link>
        ))}
      </Nav>

      <div className="app-mobile-account d-lg-none">
        <hr />
        {companyName && <p className="fw-semibold mb-2">{companyName}</p>}
        <p className="mb-1">{user.nome}</p>
        {profileName && <p className="mb-3">{profileName}</p>}
        <Button
          type="button"
          variant="outline-dark"
          className="w-100"
          onClick={handleSignOut}
          disabled={isSigningOut}
        >
          {isSigningOut ? 'Saindo...' : 'Sair'}
        </Button>
      </div>

      <div className="app-desktop-account d-none d-lg-flex align-items-center gap-3 ms-lg-auto">
        {companyName && (
          <span className="app-company-name fw-semibold" title={companyName}>
            {companyName}
          </span>
        )}
        <Dropdown align="end">
          <Dropdown.Toggle
            as={Button}
            type="button"
            variant="outline-dark"
            aria-label={`Menu da conta de ${user.nome}`}
          >
            {firstName}
          </Dropdown.Toggle>
          <Dropdown.Menu>
            <Dropdown.ItemText className="text-break">
              {user.nome}
            </Dropdown.ItemText>
            {profileName && (
              <Dropdown.ItemText>{profileName}</Dropdown.ItemText>
            )}
            {companyName && (
              <Dropdown.ItemText className="text-break">
                {companyName}
              </Dropdown.ItemText>
            )}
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
      </div>
    </div>
  )

  return (
    <div className="app-shell min-vh-100 d-flex flex-column bg-body">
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
      <header ref={headerRef}>
        <Navbar
          expand="lg"
          variant="light"
          expanded={expanded}
          onToggle={setExpanded}
          onKeyDown={handleNavbarKeyDown}
          className="app-navbar"
          aria-label="Navegação principal"
        >
          <Container className="app-navbar-container">
            <Navbar.Toggle
              ref={toggleRef}
              label="Abrir ou fechar menu"
              aria-controls="app-navigation"
              aria-expanded={expanded}
              className="app-menu-toggle"
            />
            <Navbar.Brand
              as={Link}
              to="/"
              ref={brandRef}
              className="app-navbar-brand"
              aria-label="MeuNegocio360 — início"
            >
              <span className="app-brand-frame">
                <img
                  className="app-brand-logo"
                  src={brandLogo}
                  alt=""
                  width="2752"
                  height="1536"
                />
              </span>
            </Navbar.Brand>
            <SearchMark />
            <Navbar.Collapse id="app-navigation">{menu}</Navbar.Collapse>
          </Container>
        </Navbar>
      </header>

      <main
        id="conteudo-principal"
        className="flex-grow-1"
        tabIndex="-1"
        ref={mainRef}
      >
        <Outlet />
      </main>
      <AppFooter brandRef={brandRef} />
    </div>
  )
}

export default AppLayout
