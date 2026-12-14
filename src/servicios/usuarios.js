import api, { comoLista, esNoEncontrado } from './api.js'
import { normalizarUsuario } from './auth.js'
import { nombreCompleto } from './adaptadores.js'

// El «run» del frontend es el id numérico del backend (como texto).
// Quita las claves sin valor para no mandar `undefined` en el cuerpo.
const sinVacios = (o) => Object.fromEntries(Object.entries(o).filter(([, v]) => v !== undefined))

const ruta = (run) => `/usuarios/${encodeURIComponent(run)}`

export const listarUsuarios = () => api.get('/usuarios').then((r) => comoLista(r.data).map(normalizarUsuario))
export const obtenerUsuario = (run) =>
  api.get(ruta(run)).then((r) => normalizarUsuario(r.data)).catch((e) => {
    if (esNoEncontrado(e)) return null
    throw e
  })
// El backend crea usuarios con POST /usuarios/registro (siempre rol CLIENTE). Valida el RUN (módulo 11) y exige región, comuna y dirección.
export const crearUsuario = (usuario) =>
  api.post('/usuarios/registro', sinVacios({
    nombre: nombreCompleto(usuario),
    correo: usuario.correo,
    contrasena: usuario.password,
    run: usuario.run,
    region: usuario.region,
    comuna: usuario.comuna,
    direccion: usuario.direccion,
  })).then((r) => r.data)
// PUT /usuarios/{run o id}: el RUN, el rol y la contraseña no se cambian desde aquí.
export const actualizarUsuario = (run, cambios) =>
  api.put(ruta(run), sinVacios({
    nombre: nombreCompleto(cambios),
    correo: cambios.correo,
    region: cambios.region,
    comuna: cambios.comuna,
    direccion: cambios.direccion,
  })).then((r) => r.data)
export const eliminarUsuario = (run) => api.delete(ruta(run)).then((r) => r.data)
