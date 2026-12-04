import { Spinner } from 'react-bootstrap'

export function LoadingPage({ message, asMain = true }) {
  const content = (
    <div className="text-center" role="status" aria-live="polite">
      <Spinner animation="border" variant="primary" aria-hidden="true" />
      <p className="mt-3 mb-0">{message}</p>
    </div>
  )

  if (!asMain) {
    return (
      <div className="container d-flex align-items-center justify-content-center">
        {content}
      </div>
    )
  }

  return (
    <main className="container d-flex align-items-center justify-content-center">
      {content}
    </main>
  )
}
