package sv.com.wingssystems.agelsa.controller;


import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sv.com.wingssystems.agelsa.config.SpringSecurityUser;
import sv.com.wingssystems.agelsa.domain.BclClientes;
import sv.com.wingssystems.agelsa.domain.BclClientesMarcas;
import sv.com.wingssystems.agelsa.service.BclClientesService;
import sv.com.wingssystems.agelsa.utils.Constants;
import sv.com.wingssystems.agelsa.utils.ServiceResponse;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesInput;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesOutput;
import sv.com.wingssystems.agelsa.utils.select2.S2Request;
import sv.com.wingssystems.agelsa.utils.select2.S2Response;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import javax.validation.ValidationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Controller
@RequestMapping("/clientes")
public class BclClientesController {

    private final BclClientesService bclClientesService;

    private static final String BCL_CLIENTES = "bclClientes";
    private static final String BCL_CLIENTES_MARCAS_LIST = "bclClientesMarcasList";

    public BclClientesController(BclClientesService bclClientesService) {
        this.bclClientesService = bclClientesService;
    }

    @GetMapping({"", "/"})
    public String index(Model model) {
        return "pages/bclClientes/index";
    }

    @GetMapping("/dt")
    public @ResponseBody
    DataTablesOutput<BclClientes> dtList(@Valid DataTablesInput input,
                                         Authentication auth,
                                         HttpSession session) {
        return bclClientesService.findAll(input,auth);
    }

    @GetMapping("/nuevo")
    public String create(Model model) {
        return edit(model, null);
    }

    @GetMapping("/{idCliente}")
    public String edit(Model model, @PathVariable Integer idCliente) {
        if (!model.containsAttribute(BCL_CLIENTES)) {
            BclClientes newBclClientes = new BclClientes();
            List<BclClientesMarcas> bclClientesMarcasList = new ArrayList<>();
            model.addAttribute(BCL_CLIENTES, newBclClientes);
            model.addAttribute(BCL_CLIENTES_MARCAS_LIST, bclClientesMarcasList);
            Optional.ofNullable(idCliente).ifPresent(idClienteNotNull ->
                    model.addAttribute(BCL_CLIENTES, bclClientesService.findById(idCliente))
            );
            Optional.ofNullable(idCliente).ifPresent(idClienteNotNull ->
                    model.addAttribute(BCL_CLIENTES_MARCAS_LIST, bclClientesService.findAllMarcasByCliente(idCliente))
            );
        }
        return "pages/bclclientes/form";
    }

    @PostMapping("/save")
    public String save(@Valid BclClientes.DTO bclClientes,
                       BindingResult bdResult,
                       RedirectAttributes atts,
                       Authentication auth,
                       HttpSession session,
                       @RequestParam Integer[] marcas) {
        ServiceResponse serviceResponse = ServiceResponse.of(false);
        SpringSecurityUser user = (SpringSecurityUser) auth.getPrincipal();
        String idUsuario = user.getUsername();
        String redirectTo = "redirect:/clientes/";
        try {
            if (bdResult.hasErrors())
                throw new ValidationException(Constants.convertBindingResultErrorsToString(bdResult));
            serviceResponse = bclClientesService.saveClienteAndMarcas(bclClientes,idUsuario,marcas);
        } catch (Exception e) {
            log.error(e.getMessage());
        } finally {
            atts.addFlashAttribute(Constants.SERVICE_RESPONSE_NAME, serviceResponse);
            atts.addFlashAttribute(BCL_CLIENTES, bclClientes);
            if (!serviceResponse.getSuccess()) {
                atts.addFlashAttribute(BindingResult.class.getCanonicalName() + "." + BCL_CLIENTES, bdResult);
                Integer id = bclClientes.getIdCliente() != null ?
                        bclClientes.getIdCliente() : null;
                redirectTo += id;
            }
        }
        return redirectTo;
    }

    @PostMapping("/delete")
    public @ResponseBody
    ServiceResponse delete(@Valid BclClientes.DTO bclClientes) {
        ServiceResponse serviceResponse = ServiceResponse.of(false);
        try {
            serviceResponse = bclClientesService.delete(bclClientes);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return serviceResponse;
    }

    @GetMapping("/s2-marcas")
    public @ResponseBody
    S2Response s2Marcas(@Valid S2Request s2Request) {
        return bclClientesService.findAllMarcas(s2Request);
    }

    @GetMapping("/s2-ubicaciones")
    public @ResponseBody
    S2Response s2Ubicaciones(@Valid S2Request s2Request) {
        return bclClientesService.findAllUbicaciones(s2Request);
    }

    @GetMapping("/get-clientes-marcas")
    public @ResponseBody
    List<BclClientesMarcas> findAllMarcasByCliente (Integer idCliente) {
        return bclClientesService.findAllMarcasByCliente(idCliente);
    }


}
