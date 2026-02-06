package com.pichincha.cuenta.config;

import com.pichincha.cuenta.exception.ResourceNotFoundException;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;

/**
 * Decoder personalizado para manejar errores de Feign Client.
 * Convierte los errores HTTP de servicios externos en excepciones manejables.
 */
@Component
public class FeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultErrorDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        switch (response.status()) {
            case 404:
                // Convertir 404 de servicios externos en ResourceNotFoundException
                return new ResourceNotFoundException(
                    "Recurso no encontrado en el servicio externo: " + methodKey
                );
            case 400:
                return new IllegalArgumentException(
                    "Solicitud inválida al servicio externo: " + methodKey
                );
            default:
                // Para otros errores, usar el decoder por defecto
                return defaultErrorDecoder.decode(methodKey, response);
        }
    }
}
