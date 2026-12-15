package com.foodorder.repository;

import com.foodorder.domain.Pedido;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Estebankito
 */

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    public List<Pedido> findAllByOrderByIdPedidoDesc();

    public List<Pedido> findByUsuarioCorreoOrderByIdPedidoDesc(String correo);

    public List<Pedido> findByEstadoNotOrderByIdPedidoAsc(String estado);

    // Consulta SQL: total vendido en pedidos entregados (para el administrador)
    @Query(nativeQuery = true, value = "SELECT COALESCE(SUM(total), 0) FROM pedido WHERE estado = 'Entregado'")
    public BigDecimal consultaSQLTotalVendido();

}
