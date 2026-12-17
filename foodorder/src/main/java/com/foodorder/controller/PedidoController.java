package com.foodorder.controller;

import com.foodorder.service.ComprobanteService;
import com.foodorder.service.PedidoService;
import com.foodorder.service.UsuarioService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/pedido")
public class PedidoController {

    private final PedidoService pedidoService;
    private final UsuarioService usuarioService;
    private final ComprobanteService comprobanteService;

    @GetMapping("/listado")
    public String listado(Model model) {
        model.addAttribute("pedidos", pedidoService.getPedidos());
        model.addAttribute("totalVendido", pedidoService.getTotalVendido());
        return "pedido/listado";
    }

    @GetMapping("/historial")
    public String historial(Model model) {
        var usuario = usuarioService.getUsuarioActual();
        if (usuario.isEmpty()) {
            return "redirect:/login";
        }
        model.addAttribute("pedidos", pedidoService.getPedidosUsuario(usuario.get().getCorreo()));
        return "pedido/listado";
    }

    @GetMapping("/cocina")
    public String cocina(Model model) {
        model.addAttribute("pedidos", pedidoService.getPedidosCocina());
        model.addAttribute("estados", PedidoService.ESTADOS);
        return "pedido/cocina";
    }

    @GetMapping("/detalle/{idPedido}")
    public String detalle(@PathVariable Integer idPedido, Model model, RedirectAttributes redirectAttributes) {
        var usuario = usuarioService.getUsuarioActual();
        if (usuario.isEmpty()) {
            return "redirect:/login";
        }
        // Cocina y administrador ven todos los pedidos; el cliente solo los suyos (RN06)
        boolean soloPropios = !usuario.get().tieneRol("COCINA");
        var pedido = pedidoService.getPedido(idPedido, usuario.get().getCorreo(), soloPropios);
        if (pedido.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "pedido.error03");
            return "redirect:/";
        }
        model.addAttribute("pedido", pedido.get());
        return "pedido/detalle";
    }

    // descarga el pdf del pedido
    @GetMapping("/comprobante/{idPedido}")
    public ResponseEntity<byte[]> comprobante(@PathVariable Integer idPedido, Locale locale) {

        var usuario = usuarioService.getUsuarioActual().orElseThrow();
        boolean soloPropios = !usuario.tieneRol("COCINA");
        var pedido = pedidoService.getPedido(idPedido, usuario.getCorreo(), soloPropios);
        if (pedido.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var archivo = ContentDisposition.attachment().filename("comprobante-" + idPedido + ".pdf").build();
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header("Content-Disposition", archivo.toString()).body(comprobanteService.crearComprobante(pedido.get(), locale));
    }

    @PostMapping("/estado")
    public String estado(@RequestParam Integer idPedido, @RequestParam String estado, RedirectAttributes redirectAttributes) {
        try {
            pedidoService.actualizarEstado(idPedido, estado);
            redirectAttributes.addFlashAttribute("todoOk", "mensaje.actualizado");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "pedido.error04");
        }
        return "redirect:/pedido/cocina";
    }

}
