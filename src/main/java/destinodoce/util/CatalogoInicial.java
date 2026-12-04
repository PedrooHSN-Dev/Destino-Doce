package destinodoce.util;

import destinodoce.modelo.CategoriaProduto;
import destinodoce.modelo.Cliente;
import destinodoce.modelo.Produto;
import destinodoce.repositorio.ClienteRepositorio;
import destinodoce.repositorio.ProdutoRepositorio;

import java.math.BigDecimal;

public class CatalogoInicial {

    public static void popularSeVazio() {
        ProdutoRepositorio produtoRepositorio = new ProdutoRepositorio();
        ClienteRepositorio clienteRepositorio = new ClienteRepositorio();

        if (!produtoRepositorio.listarAtivos().isEmpty()) {
            return;
        }

        produtoRepositorio.salvar(new Produto("Trufa", CategoriaProduto.TRUFA, "Chocolate ao leite", new BigDecimal("4.50")));
        produtoRepositorio.salvar(new Produto("Trufa", CategoriaProduto.TRUFA, "Chocolate branco", new BigDecimal("4.50")));
        produtoRepositorio.salvar(new Produto("Trufa", CategoriaProduto.TRUFA, "Morango", new BigDecimal("5.00")));
        produtoRepositorio.salvar(new Produto("Bolo no pote", CategoriaProduto.BOLO_NO_POTE, "Ninho com morango", new BigDecimal("12.00")));
        produtoRepositorio.salvar(new Produto("Bolo no pote", CategoriaProduto.BOLO_NO_POTE, "Chocolate com avelã", new BigDecimal("13.50")));
        produtoRepositorio.salvar(new Produto("Pastelzinho", CategoriaProduto.PASTELZINHO, "Doce de leite", new BigDecimal("3.00")));
        produtoRepositorio.salvar(new Produto("Cone", CategoriaProduto.CONE, "Oreo", new BigDecimal("8.00")));
        produtoRepositorio.salvar(new Produto("Cone", CategoriaProduto.CONE, "Nutella", new BigDecimal("9.00")));

        clienteRepositorio.salvar(new Cliente("Ana Souza", "62999990001", "Rua das Flores, 100"));
        clienteRepositorio.salvar(new Cliente("Bruno Lima", "62999990002", "Av. Central, 200"));
        clienteRepositorio.salvar(new Cliente("Carla Mendes", "62999990003", "Rua do Comércio, 300"));
    }
}
