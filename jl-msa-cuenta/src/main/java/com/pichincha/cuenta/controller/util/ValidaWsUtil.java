package com.pichincha.cuenta.controller.util;

import java.util.HashMap;
import java.util.Map;
import com.pichincha.cuenta.controller.dto.salida.BaseResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;

public class ValidaWsUtil {

    public static ResponseEntity<BaseResponseDto> validar(
        BindingResult resultado) {
        Map<String, String> errores = new HashMap<>();
        resultado.getFieldErrors().forEach(error -> {
            errores.put(error.getField(),
                "El campo " + error.getField() + " " + error.getDefaultMessage());
        });
        return ResponseEntity.badRequest().body(BaseResponseDto.builder().data(errores).build());
    }

}
