package tienda_backend.security;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tienda_backend.dto.registroUsuarioDTO;
import tienda_backend.dto.usuarioRespuestaDTO;
import tienda_backend.entidades.tokenRefresco;
import tienda_backend.entidades.usuario;
import tienda_backend.exception.noAutorizadoException;
import tienda_backend.repository.tokenRefrescoRepository;
import tienda_backend.repository.usuarioRepository;
import tienda_backend.service.usuarioService;

@Service
public class authService {

    private final usuarioRepository repositorio;
    private final usuarioService usuarios;
    private final PasswordEncoder encoder;
    private final jwtService jwt;
    private final tokenRefrescoRepository tokens;

    public authService(
            usuarioRepository repositorio,
            usuarioService usuarios,
            PasswordEncoder encoder,
            jwtService jwt,
            tokenRefrescoRepository tokens) {

        this.repositorio = repositorio;
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
        this.tokens = tokens;
    }

    public authRespuestaDTO login(loginDTO datos) {

        String correo = datos.correo().trim().toLowerCase();

        // Mismo mensaje si el correo no existe o la clave es incorrecta
        usuario u = repositorio.findByCorreo(correo)
            .filter(x -> encoder.matches(datos.contrasena(), x.getContrasena()))
            .orElseThrow(() ->
                new noAutorizadoException("Correo o contraseña incorrectos"));

        return construirRespuesta(u);
    }

    // El rol siempre es CLIENTE (lo fija usuarioService.registrar)
    public authRespuestaDTO registrar(registroUsuarioDTO datos) {
        return construirRespuesta(usuarios.registrar(datos));
    }

    // Datos del usuario autenticado (lo usa el frontend para validar el rol contra el backend)
    @Transactional(readOnly = true)
    public usuarioRespuestaDTO perfil(String correo) {
        return repositorio.findByCorreo(correo)
            .map(usuarioRespuestaDTO::de)
            .orElseThrow(() ->
                new noAutorizadoException("Usuario no válido"));
    }

    // Rotación del refresh token: cada token sirve UNA sola vez.
    // Si se reutiliza uno ya usado, se cierran todas las sesiones del usuario.
    // noRollbackFor: la revocación debe quedar guardada aunque se lance el error 401.
    @Transactional(noRollbackFor = noAutorizadoException.class)
    public authRespuestaDTO renovar(refreshDTO datos) {

        Jwt token;

        try {
            token = jwt.validarRefresh(datos.refreshToken());
        } catch (JwtException e) {
            throw new noAutorizadoException(
                "Refresh token inválido o expirado");
        }

        String jti = token.getId();

        tokenRefresco registro = (jti == null)
            ? null
            : tokens.findById(jti).orElse(null);

        if (registro == null) {
            throw new noAutorizadoException("Refresh token no reconocido");
        }

        if (registro.isRevocado()) {
            tokens.revocarTodos(registro.getUsuarioId());
            throw new noAutorizadoException(
                "Refresh token ya utilizado: inicia sesión nuevamente");
        }

        registro.setRevocado(true);
        tokens.save(registro);

        // Se vuelve a leer el usuario: si lo borraron o cambió de rol, se nota
        usuario u = repositorio.findByCorreo(token.getSubject())
            .orElseThrow(() ->
                new noAutorizadoException("Usuario no válido"));

        return construirRespuesta(u);
    }

    private authRespuestaDTO construirRespuesta(usuario u) {

        String refresh = jwt.generarRefresh(u);

        // Se registra el jti del refresh token para poder rotarlo después
        Jwt decodificado = jwt.validarRefresh(refresh);
        tokens.save(new tokenRefresco(
            decodificado.getId(), u.getId(), decodificado.getExpiresAt()));

        return new authRespuestaDTO(
            jwt.generarAcceso(u),
            refresh,
            "Bearer",
            jwt.segundosAcceso(),
            usuarioRespuestaDTO.de(u)
        );
    }
}
