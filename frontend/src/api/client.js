import axios from 'axios'

const cliente = axios.create({
  baseURL: '/api',
  withCredentials: true,
  timeout: 15000,
})

cliente.interceptors.request.use(async (config) => {
  const metodo = (config.method ?? 'get').toLowerCase()
  if (!['get', 'head', 'options'].includes(metodo)) {
    const { data } = await cliente.get('/auth/csrf')
    config.headers.set(data.headerName, data.token)
  }
  return config
})

export default cliente
