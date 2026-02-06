package com.pichincha.cuenta.clients;

import com.pichincha.cuenta.model.ClienteModel;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "msa.cliente", url = "${msa.cliente.url}")
public interface ClienteClientRest {

    @GetMapping("/{identificacion}")
    ResponseEntity<ClienteModel> obtenerClientePorIdentificacion(@PathVariable String identificacion);

    @GetMapping("/id/{clienteId}")
    ResponseEntity<ClienteModel> obtenerClientePorId(@PathVariable Long clienteId);

}
