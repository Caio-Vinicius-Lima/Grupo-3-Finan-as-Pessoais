package ProgramaClasses;
import ProgramaExcecoes.*;
import java.time.LocalDate;
import java.time.YearMonth;

public abstract class Transacao {

    private int id;
    private LocalDate data;
    private double valor;
    private String descricao;
    private String categoria;

    public Transacao(int id, LocalDate data, double valor,String descricao, String categoria) throws ValorInvalidoException,DataInvalidaException {
        if (valor <= 0) {
            throw new ValorInvalidoException("O valor da transação deve ser maior que zero.");
        }
        if (data == null || (data.getYear() < 2020 && data.getYear() > 2032)) {
            throw new DataInvalidaException("A data da transação é inválida,as transações devem estar entre 2021 até 2031 .");
        }
        this.id = id;
        this.data = data;
        this.valor = valor;
        this.descricao = descricao;
        this.categoria = categoria;
    }

    public int getId() {
        return id;
    }

    public LocalDate getData() {
        return data;
    }

    public double getValor() {
        return valor;
    }

    public String getDescricao() {
        return getTipo() + ": " + descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public abstract double aplicar(Conta conta);

    public abstract String getTipo();
}
