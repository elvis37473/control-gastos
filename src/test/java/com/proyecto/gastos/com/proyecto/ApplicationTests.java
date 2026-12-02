package com.proyecto.gastos.com.proyecto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.proyecto.gastos.com.proyecto.modelo.Movimiento;
import com.proyecto.gastos.com.proyecto.modelo.Presupuesto;
import com.proyecto.gastos.com.proyecto.modelo.Usuario;
import com.proyecto.gastos.com.proyecto.repositorio.MovimientoRepository;
import com.proyecto.gastos.com.proyecto.repositorio.PresupuestoRepository;
import com.proyecto.gastos.com.proyecto.servicio.RegistroService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
class ApplicationTests {

	@Autowired
	private MovimientoRepository movimientoRepository;

	@Autowired
	private PresupuestoRepository presupuestoRepository;

	@Autowired
	private RegistroService registroService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@PersistenceContext
	private EntityManager entityManager;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void aislaDatosPorUsuarioYConvierteYearMonth() {
		Usuario primero = registroService.registrar("PruebaUno", "Test-secret-123");
		Movimiento movimientoPrimero = new Movimiento(
				Movimiento.GASTO, 12500, LocalDate.of(2099, 1, 5), "Alimentación", "Prueba uno");
		movimientoPrimero.setUsuario(primero);
		movimientoPrimero = movimientoRepository.save(movimientoPrimero);
		Presupuesto presupuesto = new Presupuesto(
				YearMonth.of(2099, 1), "Alimentación", 200000);
		presupuesto.setUsuario(primero);
		presupuesto = presupuestoRepository.save(presupuesto);

		Usuario segundo = registroService.registrar("PruebaDos", "Test-secret-456");
		Movimiento movimientoSegundo = new Movimiento(
				Movimiento.GASTO, 8000, LocalDate.of(2099, 1, 6), "Transporte", "Prueba dos");
		movimientoSegundo.setUsuario(segundo);
		movimientoSegundo = movimientoRepository.save(movimientoSegundo);

		entityManager.flush();
		entityManager.clear();

		assertTrue(movimientoPrimero.getId() > 0);
		assertTrue(movimientoSegundo.getId() > 0);
		assertTrue(presupuesto.getId() > 0);
		assertEquals("pruebauno", primero.getNombreUsuario());
		assertTrue(passwordEncoder.matches("Test-secret-123", primero.getPasswordHash()));
		assertEquals(0, movimientoRepository.countByUsuarioIsNull());
		assertEquals(0, presupuestoRepository.countByUsuarioIsNull());
		assertTrue(movimientoRepository.findByIdAndUsuario_Id(
				movimientoPrimero.getId(), primero.getId()).isPresent());
		assertTrue(movimientoRepository.findByIdAndUsuario_Id(
				movimientoSegundo.getId(), segundo.getId()).isPresent());
		assertFalse(movimientoRepository.findByIdAndUsuario_Id(
				movimientoPrimero.getId(), segundo.getId()).isPresent());
		assertEquals(YearMonth.of(2099, 1),
				presupuestoRepository.findById(presupuesto.getId()).orElseThrow().getMes());
		assertEquals(12500, movimientoRepository.findByIdAndUsuario_Id(
				movimientoPrimero.getId(), primero.getId())
				.orElseThrow().getValor());
	}
}
