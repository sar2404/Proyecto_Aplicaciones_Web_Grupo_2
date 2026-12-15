package com.foodorder.repository;

import com.foodorder.domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Estebankito
 */

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // Consulta derivada: productos disponibles
    public List<Producto> findByEstadoTrue();

    // Consulta JPQL: productos disponibles de una categoria (HU05)
    @Query(value = "SELECT p FROM Producto p WHERE p.estado = true AND p.categoria.idCategoria = :idCategoria ORDER BY p.nombre ASC")
    public List<Producto> consultaJPQLPorCategoria(@Param("idCategoria") Integer idCategoria);

}
