import { Button, Container } from 'react-bootstrap'

export function AppFooter({ brandRef }) {
  const backToTop = () => {
    const reducedMotion = window.matchMedia(
      '(prefers-reduced-motion: reduce)',
    ).matches

    if (reducedMotion) {
      window.scrollTo(0, 0)
    } else {
      window.scrollTo({ top: 0, behavior: 'smooth' })
    }

    window.requestAnimationFrame(() => {
      brandRef.current?.focus({ preventScroll: true })
    })
  }

  return (
    <footer className="bg-footer text-body-secondary">
      <Container className="py-3">
        <div className="row align-items-center g-3">
          <div className="col-12 col-md-6 text-center text-md-start">
            <p className="mb-1 fw-semibold">MeuNegocio360</p>
            <p className="mb-0">Gestão simples para o seu negócio.</p>
          </div>
          <div className="col-12 col-md-6 d-flex flex-column flex-sm-row align-items-center justify-content-md-end gap-2 gap-sm-3">
            <span>© {new Date().getFullYear()} MeuNegocio360</span>
            <Button
              type="button"
              variant="link"
              className="p-0"
              onClick={backToTop}
            >
              Voltar ao topo
            </Button>
          </div>
        </div>
      </Container>
    </footer>
  )
}
