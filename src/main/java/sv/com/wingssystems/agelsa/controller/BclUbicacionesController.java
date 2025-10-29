package sv.com.wingssystems.agelsa.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sv.com.wingssystems.agelsa.config.SpringSecurityUser;
import sv.com.wingssystems.agelsa.domain.BclUbicaciones;
import sv.com.wingssystems.agelsa.service.BclClientesUbicacionesService;
import sv.com.wingssystems.agelsa.utils.Constants;
import sv.com.wingssystems.agelsa.utils.ServiceResponse;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesInput;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesOutput;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import javax.validation.ValidationException;
import java.util.Optional;

@Slf4j
@Controller
@RequestMapping("/ubicaciones")
public class BclUbicacionesController {

    private final BclClientesUbicacionesService bclClientesUbicacionesService;

    private static final String BCL_UBICACIONES = "bclUbicaciones";

    public BclUbicacionesController(BclClientesUbicacionesService bclClientesUbicacionesService) {
        this.bclClientesUbicacionesService = bclClientesUbicacionesService;
    }

    @GetMapping({"", "/"})
    public String index(Model model) {
        return "pages/bclUbicaciones/index";
    }

    @GetMapping("/dt")
    public @ResponseBody
    DataTablesOutput<BclUbicaciones> dtList(@Valid DataTablesInput input) {
        return bclClientesUbicacionesService.findAll(input);
    }

    @GetMapping("/nuevo")
    public String create(Model model) {
        return edit(model, null);
    }

    @GetMapping("/{idUbicacion}")
    public String edit(Model model, @PathVariable Integer idUbicacion) {
        if (!model.containsAttribute(BCL_UBICACIONES)) {
            BclUbicaciones newBclUbicaciones = new BclUbicaciones();
            model.addAttribute(BCL_UBICACIONES, newBclUbicaciones);
            Optional.ofNullable(idUbicacion).ifPresent(idClienteNotNull ->
                    model.addAttribute(BCL_UBICACIONES, bclClientesUbicacionesService.findById(idUbicacion))
            );
        }
        return "pages/bclUbicaciones/form";
    }

    @PostMapping("/save")
    public String save(@Valid BclUbicaciones.DTO bclUbicaciones,
                       BindingResult bdResult,
                       RedirectAttributes atts,
                       Authentication auth,
                       HttpSession session) {
        ServiceResponse serviceResponse = ServiceResponse.of(false);
        SpringSecurityUser user = (SpringSecurityUser) auth.getPrincipal();
        String idUsuario = user.getUsername();
        String redirectTo = "redirect:/ubicaciones/";
        try {
            if (bdResult.hasErrors())
                throw new ValidationException(Constants.convertBindingResultErrorsToString(bdResult));
            serviceResponse = bclClientesUbicacionesService.save(bclUbicaciones,idUsuario);
        } catch (Exception e) {
            log.error(e.getMessage());
        } finally {
            atts.addFlashAttribute(Constants.SERVICE_RESPONSE_NAME, serviceResponse);
            atts.addFlashAttribute(BCL_UBICACIONES, bclUbicaciones);
            if (!serviceResponse.getSuccess()) {
                atts.addFlashAttribute(BindingResult.class.getCanonicalName() + "." + BCL_UBICACIONES, bdResult);
                Integer id = bclUbicaciones.getIdUbicacion() != null ?
                        bclUbicaciones.getIdUbicacion() : null;
                redirectTo += id;
            }
        }
        return redirectTo;
    }

    @PostMapping("/delete")
    public @ResponseBody
    ServiceResponse delete(@Valid BclUbicaciones.DTO bclUbicaciones) {
        ServiceResponse serviceResponse = ServiceResponse.of(false);
        try {
            serviceResponse = bclClientesUbicacionesService.delete(bclUbicaciones);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return serviceResponse;
    }


}
