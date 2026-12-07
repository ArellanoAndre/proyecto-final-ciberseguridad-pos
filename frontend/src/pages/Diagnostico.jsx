import { useEffect, useState } from 'react'
import cliente from '../api/client'

export default function Diagnostico() {
  const [salud, setSalud] = useState('Comprobando…')

  useEffect(() => {
    cliente.get('/salud')
      .then(() => setSalud('Servicio disponible'))
      .catch(() => setSalud('Servicio no disponible'))
  }, [])

  return (
    <section>
      <h1>Diagnóstico del sistema</h1>
      <p role="status">{salud}</p>
    </section>
  )
}
