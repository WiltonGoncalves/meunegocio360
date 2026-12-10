import { useCallback } from 'react'
import { Button, Container } from 'react-bootstrap'

export function AppFooter({ brandRef }) {
  const returnToTop = useCallback(() => {
    const reducedMotion = window.matchMedia(
      '(prefers-reduced-motion: reduce)',
    ).matches
    window.scrollTo({ top: 0, behavior: reducedMotion ? 'auto' : 'smooth' })
    brandRef?.current?.focus({ preventScroll: true })
  }, [brandRef])

  return (
    <footer className="app-footer bg-footer">
      <Container className="d-flex flex-column flex-md-row align-items-center align-items-md-start justify-content-between gap-3 py-4">
        <div className="text-center text-md-start">
          <p className="fw-semibold mb-1">MeuNegocio360</p>
          <p className="text-body-secondary mb-0">
            Gestão simples para o seu negócio.
          </p>
        </div>
        <div className="d-flex flex-column flex-sm-row align-items-center gap-2 gap-sm-3">
          <p className="text-body-secondary mb-0">
            © {new Date().getFullYear()} MeuNegocio360
          </p>
          <Button type="button" variant="outline-dark" onClick={returnToTop}>
            Voltar ao topo
          </Button>
        </div>
      </Container>
    </footer>
  )
}
