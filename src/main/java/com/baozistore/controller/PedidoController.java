package com.baozistore.controller;

import com.baozistore.dto.PedidoRequest;
import com.baozistore.dto.PedidoResponse;
import com.baozistore.exception.RecursoNaoEncontradoException;
import com.baozistore.exception.RegraDeNegocioException;
import com.baozistore.model.Cliente;
import com.baozistore.model.Pedido;
import com.baozistore.model.Produto;
import com.baozistore.repository.ClienteRepository;
import com.baozistore.repository.PedidoRepository;
import com.baozistore.repository.ProdutoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final ProdutoRepository produtos;

    public PedidoController(PedidoRepository pedidos, ClienteRepository clientes, ProdutoRepository produtos) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.produtos = produtos;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse criar(@Valid @RequestBody PedidoRequest req) {
        Pedido pedido = new Pedido();
        preencher(pedido, req);
        return PedidoResponse.de(pedidos.save(pedido));
    }

    @GetMapping
    public List<PedidoResponse> listar() {
        return pedidos.findAll().stream().map(PedidoResponse::de).toList();
    }

    @GetMapping("/{id}")
    public PedidoResponse buscar(@PathVariable Long id) {
        return PedidoResponse.de(achar(id));
    }

    @PutMapping("/{id}")
    public PedidoResponse atualizar(@PathVariable Long id, @Valid @RequestBody PedidoRequest req) {
        Pedido pedido = achar(id);
        preencher(pedido, req);
        return PedidoResponse.de(pedidos.save(pedido));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(@PathVariable Long id) {
        achar(id);
        pedidos.deleteById(id);
    }

    private Pedido achar(Long id) {
        return pedidos.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", id));
    }

    private void preencher(Pedido pedido, PedidoRequest req) {
        Cliente cliente = clientes.findById(req.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", req.clienteId()));
        Produto produto = produtos.findById(req.produtoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", req.produtoId()));
        if (!Boolean.TRUE.equals(produto.getEstoque())) {
            throw new RegraDeNegocioException("Produto " + produto.getId() + " (" + produto.getNome() + ") sem estoque");
        }
        pedido.setCliente(cliente);
        pedido.setProduto(produto);
        pedido.setQuantidade(req.quantidade());
    }
}
