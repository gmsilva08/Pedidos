package br.com.gabriel.pedidos.controller;

import br.com.gabriel.pedidos.dto.PedidoAceitoResponse;
import br.com.gabriel.pedidos.model.Pedido;
import br.com.gabriel.pedidos.model.StatusPedido;
import br.com.gabriel.pedidos.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoAceitoResponse> criar(@Valid @RequestBody Pedido pedido) {
        Pedido recebido = pedidoService.receber(pedido);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new PedidoAceitoResponse(recebido.id(), "Pedido recebido e será processado"));
    }

    @GetMapping("/status/{id}")
    public ResponseEntity<StatusPedido> consultarStatus(@PathVariable UUID id) {
        return pedidoService.consultarStatus(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}