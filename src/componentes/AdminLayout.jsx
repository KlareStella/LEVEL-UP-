import { useEffect, useState } from 'react'
import { Link, Navigate, NavLink, Outlet, useLocation } from 'react-router'
import { obtenerPerfil } from '../servicios/auth.js'

// Layout del panel de administración, con etiquetas semánticas:
//   <aside> (barra lateral) → <header> (marca) + <nav> (menú) + <footer> (sesión)
//   <main>  (contenido de cada página; cada página abre con su propio <header>)
//
// Antes de mostrar el panel se confirma el rol con el backend (GET /auth/me). El rol guardado en el
// localStorage lo puede editar cualquiera desde el navegador; el que devuelve el backend sale de la base de datos.
export default function AdminLayout({ sesion, onSalir, onRolVerificado, expirada = false }) {
  const ubicacion = useLocation()
  const [estado, setEstado] = useState('verificando') // verificando | ok | error
  const [intento, setIntento] = useState(0)
  const idSesion = sesion?.id ?? sesion?.run ?? null

  useEffect(() => {
    if (!idSesion) return undefined
    let vigente = true
    setEstado('verificando')
    obtenerPerfil()
      .then((usuario) => {
        if (!vigente) return
        // Si el rol real no coincide con el guardado en el navegador, manda el del backend.
        if (usuario.tipoUsuario !== sesion.tipoUsuario) onRolVerificado?.(usuario)
        setEstado('ok')
      })
      .catch(() => { if (vigente) setEstado('error') })
    return () => { vigente = false }
    // Solo se vuelve a verificar al cambiar de usuario o al pulsar «Reintentar».
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [idSesion, intento])

  if (!sesion) return <Navigate to="/login" replace state={{ from: ubicacion.pathname, expirada }} />

  const esAdmin = sesion.tipoUsuario === 'Administrador'
  if (!esAdmin && sesion.tipoUsuario !== 'Vendedor') return <Navigate to="/" replace />

  if (estado !== 'ok') {
    return (
      <main className="admin-main" aria-busy={estado === 'verificando'}>
        {estado === 'verificando'
          ? <p role="status">Verificando permisos…</p>
          : (
            <div className="form-alert is-visible is-error" role="alert">
              No se pudo confirmar tu rol con el servidor.{' '}
              <button type="button" className="btn btn-outline btn-sm" onClick={() => setIntento((n) => n + 1)}>Reintentar</button>{' '}
              <Link to="/">Ir a la tienda</Link>
            </div>
          )}
      </main>
    )
  }

  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <header className="admin-brand"><span className="brand-mark" aria-hidden="true"></span>Level-Up Admin</header>
        <nav aria-label="Menú de administración">
          <ul className="admin-nav">
            {/* El Vendedor solo ve Órdenes y Productos; el resto del menú es del Administrador. */}
            {esAdmin && <li><NavLink to="/admin" end>📊 Dashboard</NavLink></li>}
            <li className="nav-section-label">Catálogo</li>
            <li><NavLink to="/admin/ordenes">🧾 Órdenes</NavLink></li>
            <li><NavLink to="/admin/productos" end>🎮 Productos</NavLink></li>
            {esAdmin && <li><NavLink to="/admin/productos/criticos">⚠️ Críticos</NavLink></li>}
            {esAdmin && <li><NavLink to="/admin/categorias">🏷️ Categorías</NavLink></li>}
            {esAdmin && <li><NavLink to="/admin/reportes">📈 Reportes</NavLink></li>}
            {esAdmin && <li className="nav-section-label">Personas</li>}
            {esAdmin && <li><NavLink to="/admin/usuarios">👤 Usuarios</NavLink></li>}
            {esAdmin && <li><NavLink to="/admin/perfil">🙍 Perfil</NavLink></li>}
          </ul>
        </nav>
        <footer className="admin-sidebar-footer">
          <p><strong>{`${sesion.nombre} ${sesion.apellidos || ''}`.trim()}</strong></p>
          <p><span className={`badge badge-role-${sesion.tipoUsuario}`}>{sesion.tipoUsuario}</span></p>
          <p style={{ marginTop: 10 }}>
            <a href="#salir" onClick={(e) => { e.preventDefault(); onSalir('/login') }}>Cerrar sesión</a> · <Link to="/">Ir a la tienda</Link>
          </p>
        </footer>
      </aside>
      <main className="admin-main">
        <Outlet />
      </main>
    </div>
  )
}
