import { useEffect } from 'react'

export function AwaitingCompanyPage() {
  useEffect(() => {
    document.title = 'Aguardando empresa | MeuNegocio360'
  }, [])

  return (
    <div className="container py-5">
      <section className="card shadow-sm">
        <div className="card-body p-4">
          <h1 className="h2">Aguardando o cadastro da empresa</h1>
          <p className="mb-0">
            Fale com o administrador do sistema para que ele cadastre ou reative
            a empresa.
          </p>
        </div>
      </section>
    </div>
  )
}
