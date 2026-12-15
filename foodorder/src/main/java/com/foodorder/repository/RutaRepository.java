package com.foodorder.repository;

import com.foodorder.domain.Ruta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RutaRepository extends JpaRepository<Ruta, Integer> {

    // Primero las rutas publicas y despues las que requieren rol
    public List<Ruta> findAllByOrderByRequiereRolAsc();

}
