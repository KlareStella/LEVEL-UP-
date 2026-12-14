
package tienda_backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import tienda_backend.entidades.usuario;
import tienda_backend.dto.registroUsuarioDTO;
import tienda_backend.exception.recursoNoEncontradoException;
import tienda_backend.repository.usuarioRepository;
import tienda_backend.util.validadorRun;

import java.util.List;

@Service
public class usuarioService {

    private final usuarioRepository repository;

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    public usuarioService(usuarioRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<usuario> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public usuario buscarPorId(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new recursoNoEncontradoException(
                    "Usuario no encontrado: " + id
                )
            );
    }

    // La referencia puede ser el id numérico o el RUN (sin puntos ni guion)
    @Transactional(readOnly = true)
    public usuario buscarPorReferencia(String referencia) {

        if (validadorRun.esValido(referencia)) {
            return repository.findByRun(validadorRun.normalizar(referencia))
                .orElseThrow(() ->
                    new recursoNoEncontradoException(
                        "Usuario no encontrado: " + referencia
                    )
                );
        }

        if (referencia != null && referencia.matches("[0-9]{1,18}")) {
            return buscarPorId(Long.parseLong(referencia));
        }

        throw new recursoNoEncontradoException(
            "Usuario no encontrado: " + referencia
        );
    }

    @Transactional(readOnly = true)
    public usuario buscarPorCorreo(String correo) {
        return repository.findByCorreo(correo)
            .orElseThrow(() ->
                new recursoNoEncontradoException(
                    "Usuario no encontrado"
                )
            );
    }

    @Transactional
    public usuario registrar(registroUsuarioDTO datos) {

        if (datos == null ||
            datos.nombre() == null ||
            datos.nombre().isBlank() ||
            datos.correo() == null ||
            datos.correo().isBlank() ||
            datos.contrasena() == null ||
            datos.contrasena().length() < 8) {

            throw new IllegalArgumentException(
                "Datos de registro inválidos"
            );
        }

        // RUN y dirección: obligatorios en el registro (el formato ya lo valida el DTO)
        if (datos.run() == null || datos.run().isBlank()) {
            throw new IllegalArgumentException("El RUN es obligatorio");
        }

        if (!validadorRun.esValido(datos.run())) {
            throw new IllegalArgumentException(
                "El RUN no es válido (revisa el dígito verificador)"
            );
        }

        if (datos.region() == null || datos.region().isBlank() ||
            datos.comuna() == null || datos.comuna().isBlank() ||
            datos.direccion() == null || datos.direccion().isBlank()) {

            throw new IllegalArgumentException(
                "Región, comuna y dirección son obligatorias"
            );
        }

        String run = validadorRun.normalizar(datos.run());
        String correo = datos.correo().trim().toLowerCase();

        if (repository.existsByCorreo(correo)) {
            throw new IllegalArgumentException(
                "El correo ya está registrado"
            );
        }

        if (repository.existsByRun(run)) {
            throw new IllegalArgumentException(
                "El RUN ya está registrado"
            );
        }

        usuario nuevo = new usuario();

        nuevo.setNombre(datos.nombre().trim());
        nuevo.setCorreo(correo);
        nuevo.setRun(run);
        nuevo.setRegion(datos.region().trim());
        nuevo.setComuna(datos.comuna().trim());
        nuevo.setDireccion(datos.direccion().trim());

        // Nunca guardamos la contraseña original
        nuevo.setContrasena(
            encoder.encode(datos.contrasena())
        );

        // Rol predeterminado para registros
        nuevo.setRol("CLIENTE");

        return repository.save(nuevo);
    }

    @Transactional
    public usuario actualizar(Long id, usuario datos) {

        usuario existente = buscarPorId(id);

        if (datos.getNombre() == null ||
            datos.getNombre().isBlank() ||
            datos.getCorreo() == null ||
            datos.getCorreo().isBlank()) {

            throw new IllegalArgumentException(
                "Nombre y correo son obligatorios"
            );
        }

        String nuevoCorreo =
            datos.getCorreo().trim().toLowerCase();

        if (!existente.getCorreo().equals(nuevoCorreo) &&
            repository.existsByCorreo(nuevoCorreo)) {

            throw new IllegalArgumentException(
                "El correo ya está registrado"
            );
        }

        existente.setNombre(datos.getNombre().trim());
        existente.setCorreo(nuevoCorreo);

        // Dirección: solo se cambia si viene en la solicitud
        if (datos.getRegion() != null) {
            existente.setRegion(datos.getRegion().trim());
        }
        if (datos.getComuna() != null) {
            existente.setComuna(datos.getComuna().trim());
        }
        if (datos.getDireccion() != null) {
            existente.setDireccion(datos.getDireccion().trim());
        }

        // No cambiamos RUN, rol ni contraseña desde aquí
        return repository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        usuario existente = buscarPorId(id);
        repository.delete(existente);
    }
}
