package com.epiis.hire.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.epiis.hire.business.BusinessCompany;
import com.epiis.hire.dto.request.RequestCompanyRegister;
import com.epiis.hire.dto.request.RequestCompanyUpdate;
import com.epiis.hire.dto.response.ResponseCompanyRegister;
import com.epiis.hire.dto.response.ResponseCompanyGet;
import com.epiis.hire.dto.response.ResponseCompanyUpdate;
import com.epiis.hire.generic.ResponseGeneric;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(path = "company")
@Tag(name = "Empresa", description = "Endpoints para empresas")
public class CompanyController {

    private final BusinessCompany businessCompany;

    public CompanyController(BusinessCompany businessCompany) {
        this.businessCompany = businessCompany;
    }

    @PostMapping(path = "register")
    @Operation(summary = "Registrar empresa", description = "Crea la cuenta de usuario y el perfil de empresa asociado")
    public ResponseEntity<ResponseCompanyRegister> actionRegister(
            @Valid @RequestBody RequestCompanyRegister request,
            BindingResult bindingResult) {

        try {
            ResponseCompanyRegister response;

            if (bindingResult.hasErrors()) {
                response = new ResponseCompanyRegister();
                bindingResult.getAllErrors().forEach(error -> response.listMessage.add(error.getDefaultMessage()));
                return ResponseEntity.ok(response);
            }

            response = businessCompany.register(request);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping(path = "getbyid")
    @Operation(summary = "Obtener empresa por ID", description = "Devuelve los detalles del perfil de la empresa")
    public ResponseEntity<ResponseCompanyGet> actionGetById(
            @RequestParam(name = "idCompany") String idCompany) {
        try {
            ResponseCompanyGet response = businessCompany.getById(idCompany);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping(path = "update")
    @Operation(summary = "Actualizar perfil de empresa", description = "Modifica los detalles del perfil de la empresa")
    public ResponseEntity<ResponseCompanyUpdate> actionUpdate(
            @Valid @RequestBody RequestCompanyUpdate request,
            BindingResult bindingResult) {
        try {
            ResponseCompanyUpdate response;
            if (bindingResult.hasErrors()) {
                response = new ResponseCompanyUpdate();
                bindingResult.getAllErrors().forEach(error -> response.listMessage.add(error.getDefaultMessage()));
                return ResponseEntity.ok(response);
            }
            response = businessCompany.update(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
