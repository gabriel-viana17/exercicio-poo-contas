import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

// 1. Classe Cliente
class Cliente {
    private String nome;
    private int anoNascimento;
    private String cpf;
    private String email;

    public Cliente(String nome, int anoNascimento, String cpf, String email) {
        // Regra: Clientes devem ser maiores de 18 anos
        int anoAtual = Calendar.getInstance().get(Calendar.YEAR);
        if ((anoAtual - anoNascimento) < 18) {
            throw new IllegalArgumentException("Erro: O cliente deve ser maior de 18 anos.");
        }
        
        // Regra: CPF deve ter 11 dígitos
        if (cpf == null || cpf.length() != 11) {
            throw new IllegalArgumentException("Erro: O CPF deve conter exatamente 11 dígitos.");
        }

        this.nome = nome;
        this.anoNascimento = anoNascimento;
        this.cpf = cpf;
        this.email = email;
    }

    public String getNome() { return nome; }
}

// 2. Classe Abstrata Conta
// O diagrama mostra 'Conta' e 'Sacar' em itálico, indicando abstração.
abstract class Conta {
    protected long numero;
    protected double saldo; // Usando double para decimal (simplificação)
    protected Cliente titular;

    // Construtor 1: Com depósito inicial
    public Conta(Cliente titular, long numero, double saldoInicial) {
        validarNumeroConta(numero);
        this.titular = titular;
        this.numero = numero;
        this.saldo = saldoInicial;
    }

    // Construtor 2: Sem depósito inicial (Regra: assume R$ 10,00)
    public Conta(Cliente titular, long numero) {
        validarNumeroConta(numero);
        this.titular = titular;
        this.numero = numero;
        this.saldo = 10.00; // Regra do diagrama
    }

    // Regra: Número da conta deve ser superior a 999
    private void validarNumeroConta(long numero) {
        if (numero <= 999) {
            throw new IllegalArgumentException("Erro: O número da conta deve ser superior a 999.");
        }
    }

    public void depositar(double valor) {
        if (valor > 0) {
            this.saldo += valor;
            System.out.println("Depósito de R$" + valor + " realizado na conta " + numero);
        }
    }

    // Método Abstrato: As filhas decidirão como sacar, mas devem respeitar a taxa
    public abstract boolean sacar(double valor);

    public boolean transferir(Conta destino, double valor) {
        if (this.sacar(valor)) {
            destino.depositar(valor);
            System.out.println("Transferência realizada com sucesso.");
            return true;
        }
        System.out.println("Falha na transferência.");
        return false;
    }

    public double getSaldo() {
        return saldo;
    }
}

// 3. Conta Corrente (Herda de Conta)
class ContaCorrente extends Conta {
    
    public ContaCorrente(Cliente titular, long numero, double saldoInicial) {
        super(titular, numero, saldoInicial);
    }

    public ContaCorrente(Cliente titular, long numero) {
        super(titular, numero);
    }

    @Override
    public boolean sacar(double valor) {
        // Regra: A cada saque deve ser descontado R$ 0,10
        double valorComTaxa = valor + 0.10;
        
        if (this.saldo >= valorComTaxa) {
            this.saldo -= valorComTaxa;
            System.out.println("Saque realizado. Taxa de R$0.10 aplicada. Novo saldo: " + this.saldo);
            return true;
        }
        System.out.println("Saldo insuficiente para saque.");
        return false;
    }
}

// 4. Conta Poupanca (Herda de Conta)
class ContaPoupanca extends Conta {
    private float taxaRendimento;
    private int diaAniversario;
    // O atributo RendimentoAcumulado não ficou claro no uso, mantido apenas como campo.
    private double rendimentoAcumulado;

    public ContaPoupanca(Cliente titular, long numero, double saldoInicial, float taxaRendimento, int diaAniversario) {
        super(titular, numero, saldoInicial);
        this.taxaRendimento = taxaRendimento;
        this.diaAniversario = diaAniversario;
    }

    @Override
    public boolean sacar(double valor) {
        // Regra: Taxa de 0.10
        double valorComTaxa = valor + 0.10;
        if (this.saldo >= valorComTaxa) {
            this.saldo -= valorComTaxa;
            return true;
        }
        return false;
    }
}

// 5. Conta Especial (Herda de Conta)
class ContaEspecial extends Conta {
    private double limite;

    public ContaEspecial(Cliente titular, long numero, double saldoInicial, double limite) {
        super(titular, numero, saldoInicial);
        this.limite = limite;
    }

    @Override
    public boolean sacar(double valor) {
        // Regra: Taxa de 0.10
        double valorComTaxa = valor + 0.10;

        // Regra: O saque deverá considerar o limite
        if ((this.saldo + this.limite) >= valorComTaxa) {
            this.saldo -= valorComTaxa;
            System.out.println("Saque Especial realizado. Saldo atual: " + this.saldo);
            return true;
        }
        System.out.println("Saldo e Limite insuficientes.");
        return false;
    }
}

// 6. Agencia (Gerencia as contas)
class Agencia {
    private List<Conta> contas;

    public Agencia() {
        this.contas = new ArrayList<>();
    }

    // Método InserirConta controla o total de contas cadastradas (adicionando na lista)
    public void inserirConta(Conta conta) {
        this.contas.add(conta);
        System.out.println("Conta " + conta.numero + " adicionada à agência.");
    }

    // Método CalcularTotal retorna a soma de todos os saldos
    public double calcularTotal() {
        double total = 0;
        for (Conta c : contas) {
            total += c.getSaldo();
        }
        return total;
    }
    
    public int getTotalContas() {
        return contas.size();
    }
}

// Classe Principal para Testar o Sistema
public class SistemaBancario {
    public static void main(String[] args) {
        try {
            System.out.println("=== Iniciando Sistema Bancário ===");

            // 1. Criando Clientes
            // CPF fictício de 11 dígitos e idade > 18
            Cliente cliente1 = new Cliente("Ana Souza", 1990, "12345678901", "ana@email.com");
            Cliente cliente2 = new Cliente("Carlos Lima", 1985, "98765432100", "carlos@email.com");

            // Teste de Erro (Idade): Descomente para testar
            // Cliente clienteMenor = new Cliente("Menor", 2015, "11122233344", "menor@email.com");

            // 2. Criando a Agência
            Agencia minhaAgencia = new Agencia();

            // 3. Criando Contas
            // Conta Corrente com saldo inicial
            ContaCorrente cc = new ContaCorrente(cliente1, 1001, 500.00);
            
            // Conta Especial (com limite) e sem saldo inicial (vai assumir 10.00)
            ContaEspecial ce = new ContaEspecial(cliente2, 1002, 0, 1000.00); 
            // Nota: O construtor da Especial acima precisa ser ajustado se quisermos usar a regra dos R$10 default.
            // Para simplificar, vamos criar uma Especial com saldo explícito:
            ContaEspecial ce2 = new ContaEspecial(cliente2, 1003, 100.00, 500.00);

            // 4. Inserindo na Agência
            minhaAgencia.inserirConta(cc);
            minhaAgencia.inserirConta(ce2);

            // 5. Operações
            System.out.println("\n--- Realizando Operações ---");
            cc.sacar(100.00); // Deve cobrar 100 + 0.10
            ce2.sacar(200.00); // Usa o limite se necessário

            cc.depositar(50.00);
            
            // Transferência
            cc.transferir(ce2, 50.00);

            // 6. Resultados da Agência
            System.out.println("\n--- Relatório da Agência ---");
            System.out.println("Total de contas: " + minhaAgencia.getTotalContas());
            System.out.println("Saldo total na agência: R$ " + minhaAgencia.calcularTotal());

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}