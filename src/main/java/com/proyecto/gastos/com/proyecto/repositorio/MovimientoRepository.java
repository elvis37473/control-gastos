package com.proyecto.gastos.com.proyecto.repositorio;

import com.proyecto.gastos.com.proyecto.modelo.Movimiento;
import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovimientoRepository extends JpaRepository<Movimiento, Integer> {

    List<Movimiento> findAllByUsuario_Id(Integer usuarioId);

    Optional<Movimiento> findByIdAndUsuario_Id(Integer id, Integer usuarioId);

    long countByUsuario_Id(Integer usuarioId);

    long countByUsuarioIsNull();

    @Modifying
    @Query("update Movimiento m set m.usuario = :usuario where m.usuario is null")
    int asignarSinUsuario(@Param("usuario") Usuario usuario);
}
