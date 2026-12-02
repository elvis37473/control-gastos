package com.proyecto.gastos.com.proyecto.repositorio;

import com.proyecto.gastos.com.proyecto.modelo.Categoria;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    List<Categoria> findAllByUsuario_IdOrderByTipoAscNombreAsc(Integer usuarioId);

    Optional<Categoria> findByIdAndUsuario_Id(Integer id, Integer usuarioId);

    boolean existsByUsuario_IdAndTipoAndNombreIgnoreCase(
            Integer usuarioId, String tipo, String nombre);
}
