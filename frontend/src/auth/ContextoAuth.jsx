import { createContext, useContext, useEffect, useState } from 'react'
import cliente from '../api/client'

const ContextoAuth = createContext(null)

export function ProveedorAuth({ children }) {
  const [usuario, setUsuario] = useState(null)
  const [cargando, setCargando] = useState(true)

  useEffect(() => {
    localStorage.removeItem('pv_usuario')
    cliente.get('/auth/yo')
      .then(({ data }) => setUsuario(data))
      .catch(() => setUsuario(null))
      .finally(() => setCargando(false))
  }, [])

  const login = async (username, password) => {
    const { data } = await cliente.post('/auth/login', { username, password })
    setUsuario(data)
    return data
  }

  const logout = async () => {
    await cliente.post('/auth/logout')
    setUsuario(null)
  }

  const esAdmin = () => usuario?.autoridades.includes('ROL_ADMIN') ?? false

  return (
    <ContextoAuth.Provider value={{ usuario, cargando, login, logout, esAdmin }}>
      {children}
    </ContextoAuth.Provider>
  )
}

export function useAuth() {
  return useContext(ContextoAuth)
}
