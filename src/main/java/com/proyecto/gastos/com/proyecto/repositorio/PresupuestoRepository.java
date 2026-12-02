package com.proyecto.gastos.com.proyecto.repositorio;

import com.proyecto.gastos.com.proyecto.modelo.Presupuesto;
import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PresupuestoRepository extends JpaRepository<Presupuesto, Integer> {

    List<Presupuesto> findAllByUsuario_Id(Integer usuarioId);

    Optional<Presupuesto> findByIdAndUsuario_Id(Integer id, Integer usuarioId);

    long countByUsuario_Id(Integer usuarioId);

    long countByUsuarioIsNull();

    @Modifying
    @Query("update Presupuesto p set p.usuario = :usuario where p.usuario is null")
    int asignarSinUsuario(@Param("usuario") Usuario usuario);
}
