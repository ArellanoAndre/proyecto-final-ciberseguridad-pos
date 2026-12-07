import { useEffect, useState } from 'react'
import cliente from '../api/client'

const vacio = { ventaId: '', metodo: 'EFECTIVO', monto: '' }

export default function Pagos() {
  const [pagos, setPagos] = useState([])
  const [form, setForm] = useState(vacio)
  const [estado, setEstado] = useState('')

  const cargar = () => cliente.get('/pagos').then(({ data }) => setPagos(data))

  useEffect(() => {
    cargar().catch(() => setEstado('No se pudieron cargar los pagos.'))
  }, [])

  const procesar = async (evento) => {
    evento.preventDefault()
    setEstado('')
    try {
      const { data } = await cliente.post('/pagos/procesar', {
        ventaId: Number(form.ventaId),
        metodo: form.metodo,
        monto: Number(form.monto),
      })
      setEstado('Pago simulado registrado. Referencia ' + data.referencia)
      setForm(vacio)
      await cargar()
    } catch {
      setEstado('No se pudo registrar el pago simulado.')
    }
  }

  return (
    <section>
      <h1>Pagos</h1>
      <p>Los pagos son simulados.</p>
      <form onSubmit={procesar} style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
        <label>
          Venta (ID)
          <input type="number" min="1" required value={form.ventaId}
            onChange={(e) => setForm({ ...form, ventaId: e.target.value })} />
        </label>
        <label>
          Método
          <select value={form.metodo} onChange={(e) => setForm({ ...form, metodo: e.target.value })}>
            <option value="EFECTIVO">Efectivo</option>
            <option value="TARJETA">Tarjeta simulada</option>
            <option value="TRANSFERENCIA">Transferencia</option>
          </select>
        </label>
        <label>
          Monto
          <input type="number" min="0.01" step="0.01" required value={form.monto}
            onChange={(e) => setForm({ ...form, monto: e.target.value })} />
        </label>
        <button type="submit">Registrar pago</button>
      </form>
      {estado && <p role="status">{estado}</p>}
      <table>
        <thead>
          <tr><th>Venta</th><th>Método</th><th>Monto</th><th>Estado</th><th>Referencia</th></tr>
        </thead>
        <tbody>
          {pagos.map((pago) => (
            <tr key={pago.id}>
              <td>{pago.ventaId}</td>
              <td>{pago.metodo}</td>
              <td>{pago.monto}</td>
              <td>{pago.estado}</td>
              <td>{pago.referencia}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
