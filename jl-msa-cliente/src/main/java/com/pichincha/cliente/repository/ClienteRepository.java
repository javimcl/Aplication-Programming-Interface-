package com.pichincha.cliente.repository;

import java.util.Optional;
import com.pichincha.cliente.model.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    @Query(value = "SELECT * FROM  Cliente c WHERE c.identificacion = :identificacion", nativeQuery = true)
    Optional<Cliente> obtenerPorIdentificacion(String identificacion);

}
