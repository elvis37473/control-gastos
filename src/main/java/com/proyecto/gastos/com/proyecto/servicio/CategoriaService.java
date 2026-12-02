package com.proyecto.gastos.com.proyecto.servicio;

import com.proyecto.gastos.com.proyecto.modelo.Categoria;
import com.proyecto.gastos.com.proyecto.modelo.Movimiento;
import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import com.proyecto.gastos.com.proyecto.repositorio.CategoriaRepository;
import com.proyecto.gastos.com.proyecto.repositorio.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public CategoriaService(CategoriaRepository categoriaRepository,
            UsuarioRepository usuarioRepository) {
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<String> obtenerCategorias(Integer usuarioId, String tipo) {
        List<String> categorias = new ArrayList<>();
        categorias.addAll(Movimiento.INGRESO.equals(tipo)
                ? Movimiento.CATEGORIAS_INGRESO
                : Movimiento.CATEGORIAS_GASTO);
        categoriaRepository.findAllByUsuario_IdOrderByTipoAscNombreAsc(usuarioId).stream()
                .filter(categoria -> tipo.equals(categoria.getTipo()))
                .map(Categoria::getNombre)
                .forEach(nombre -> {
                    if (!categorias.contains(nombre)) {
                        categorias.add(nombre);
                    }
                });
        return categorias;
    }

    public List<Categoria> obtenerPersonalizadas(Integer usuarioId) {
        return categoriaRepository.findAllByUsuario_IdOrderByTipoAscNombreAsc(usuarioId);
    }

    @Transactional
    public Categoria crear(Integer usuarioId, String tipo, String nombre) {
        if (!Movimiento.INGRESO.equals(tipo) && !Movimiento.GASTO.equals(tipo)) {
            throw new IllegalArgumentException("Tipo de categoría no válido");
        }
        String normalizado = nombre == null ? "" : nombre.strip();
        if (normalizado.isBlank() || normalizado.length() > 40) {
            throw new IllegalArgumentException(
                    "El nombre debe tener entre 1 y 40 caracteres");
        }
        if (categoriaRepository.existsByUsuario_IdAndTipoAndNombreIgnoreCase(
                usuarioId, tipo, normalizado)) {
            throw new IllegalArgumentException("Esa categoría ya existe");
        }
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la cuenta"));
        return categoriaRepository.save(new Categoria(tipo, normalizado, usuario));
    }

    @Transactional
    public void eliminar(Integer usuarioId, Integer categoriaId) {
        Categoria categoria = categoriaRepository.findByIdAndUsuario_Id(categoriaId, usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la categoría"));
        categoriaRepository.delete(categoria);
    }
}
