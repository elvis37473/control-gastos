package com.proyecto.gastos.com.proyecto.inicializacion;

import com.proyecto.gastos.com.proyecto.repositorio.MovimientoRepository;
import com.proyecto.gastos.com.proyecto.repositorio.PresupuestoRepository;
import com.proyecto.gastos.com.proyecto.modelo.Movimiento;
import com.proyecto.gastos.com.proyecto.modelo.Presupuesto;
import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InicializadorDatos {

    private final MovimientoRepository movimientoRepository;
    private final PresupuestoRepository presupuestoRepository;

    public InicializadorDatos(MovimientoRepository movimientoRepository,
            PresupuestoRepository presupuestoRepository) {
        this.movimientoRepository = movimientoRepository;
        this.presupuestoRepository = presupuestoRepository;
    }

    @Transactional
    public void inicializarParaUsuario(Usuario usuario) {
        if (movimientoRepository.countByUsuario_Id(usuario.getId()) != 0
                || presupuestoRepository.countByUsuario_Id(usuario.getId()) != 0) {
            return;
        }

        Clock reloj = Clock.systemDefaultZone();
        List<Movimiento> movimientos = DatosDeEjemplo.generarMovimientos(reloj);
        movimientos.forEach(movimiento -> movimiento.setUsuario(usuario));
        List<Presupuesto> presupuestos = DatosDeEjemplo.generarPresupuestos(reloj);
        presupuestos.forEach(presupuesto -> presupuesto.setUsuario(usuario));
        movimientoRepository.saveAll(movimientos);
        presupuestoRepository.saveAll(presupuestos);
    }
}
