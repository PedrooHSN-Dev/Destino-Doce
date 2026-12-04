package destinodoce.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CategoriaProduto categoria;

    @Column(nullable = false, length = 100)
    private String sabor;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Produto() {

    }

    public Produto(String nome, CategoriaProduto categoria, String sabor, BigDecimal preco) {
        this.nome = Objects.requireNonNull(nome, "nome é obrigatório");
        this.categoria = Objects.requireNonNull(categoria, "categoria é obrigatória");
        this.sabor = Objects.requireNonNull(sabor, "sabor é obrigatório");
        this.preco = Objects.requireNonNull(preco, "preço é obrigatório");
        if (preco.signum() < 0) {
            throw new IllegalArgumentException("preço não pode ser negativo");
        }
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public CategoriaProduto getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaProduto categoria) {
        this.categoria = categoria;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        this.sabor = sabor;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        if (preco != null && preco.signum() < 0) {
            throw new IllegalArgumentException("preço não pode ser negativo");
        }
        this.preco = preco;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public String getNomeCompleto() {
        return nome + " - " + sabor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Produto other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return getNomeCompleto();
    }
}
