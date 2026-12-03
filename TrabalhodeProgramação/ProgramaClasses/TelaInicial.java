package ProgramaClasses;

import ProgramaExcecoes.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;

public class TelaInicial extends JFrame {

    private static final Color COR_FUNDO = new Color(7, 7, 7);
    private static final Color COR_CARD = new Color(19, 8, 9);
    private static final Color COR_BORDA_SUTIL = new Color(66, 22, 26);
    private static final Color COR_BOTAO = new Color(112, 20, 27);
    private static final Color COR_BOTAO_HOVER = new Color(138, 26, 35);
    private static final Color COR_FAIXA_ESQUERDA = new Color(218, 74, 84);
    private static final Color COR_BARRA_TITULO = new Color(165, 24, 34);
    private static final Color COR_TEXTO_SECUNDARIO = new Color(168, 118, 122);
    private static final Color COR_TEXTO_VERMELHO = new Color(224, 90, 100);
    private static final Color COR_PLACEHOLDER = new Color(105, 105, 105);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel containerTelas = new JPanel(cardLayout);

    private Conta conta1;
    private Conta conta2;

    private String nomeTitular = null;
    private double saldoInicialCadastro = 0.0;

    // Lógica original de data sincronizada com ContaCSV
    private int mes = 1;
    private int maisAno = 0;
    private final int dia = (int) (Math.random() * 27 + 1);
    private LocalDate dataAtual = LocalDate.of(2026, 1, dia);
    private YearMonth mesRelatorio = YearMonth.from(dataAtual);

    private final NumberFormat moedaBR = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final DateTimeFormatter formatoDataBR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JLabel lblStatusMenu;
    private JLabel lblStatusMovimentacoes;
    private JLabel lblSaldoMovimentacoes;
    private JLabel lblMesRelatorio;
    private JLabel lblGanhosRelatorio;
    private JLabel lblGastosRelatorio;
    private JLabel lblTransferidoRelatorio;
    private JLabel lblSaldoRelatorio;
    private JPanel painelCategoriasRelatorio;

    public TelaInicial() {
        inicializarDadosCSV();

        setTitle("Sistema de Finanças Pessoais");
        setSize(1024, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COR_FUNDO);
        setLayout(new BorderLayout());

        JPanel linhaTopo = new JPanel();
        linhaTopo.setBackground(COR_BARRA_TITULO);
        linhaTopo.setPreferredSize(new Dimension(getWidth(), 2));
        add(linhaTopo, BorderLayout.NORTH);

        containerTelas.setBackground(COR_FUNDO);
        containerTelas.add(criarTelaMenu(), "MENU");
        containerTelas.add(criarTelaCadastro(), "CADASTRO");
        containerTelas.add(criarTelaMovimentacoes(), "MOVIMENTACOES");
        containerTelas.add(criarTelaRelatorio(), "RELATORIO");

        add(containerTelas, BorderLayout.CENTER);
        atualizarDadosTelas();
        cardLayout.show(containerTelas, "MENU");
    }

    private void inicializarDadosCSV() {
        try {
             
            conta1 = new Conta("Sem Cadastro", 0.0);
            conta2 = new Conta("ContaSecundária", 0.0);

            ContaCSV.CriarArquivo();
            ContaCSV.LerCadastro();

            if (ContaCSV.getNomeCadastro() != null) {
                nomeTitular = ContaCSV.getNomeCadastro();
                saldoInicialCadastro = ContaCSV.getSaldoCadastro();
                mes = (ContaCSV.getMaisMes() > 0) ? ContaCSV.getMaisMes() : 1;
                maisAno = ContaCSV.getMaisAno();
                dataAtual = (ContaCSV.getData() != null)
                        ? ContaCSV.getData()
                        : LocalDate.of(2026 + maisAno, mes, dia);
                mesRelatorio = YearMonth.from(dataAtual);

                conta1 = new Conta(nomeTitular, saldoInicialCadastro);
                conta2 = new Conta("ContaSecundária", 0.0);
                ContaCSV.sincronizarContas(conta1, conta2);
            }
        } catch (ArquivoDadosException | ValorInvalidoException | ContaNaoEncontradaException e) {
            System.err.println("[AVISO CSV GUI] " + e.getMessage());
        }
    }

    private void avancarTempo() {
        mes++;
        if (mes > 12) {
            mes = 1;
            maisAno++;
        }
        dataAtual = LocalDate.of(2026 + maisAno, mes, dia);
    }

    private String textoStatusSistema() {
        String usuario = (nomeTitular != null) ? nomeTitular : "Não cadastrado";
        return "CONTA: " + usuario.toUpperCase() + "   |   DATA: " + dataAtual.format(formatoDataBR);
    }

    private JPanel criarTelaMenu() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(COR_FUNDO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 14, 0);
        painel.add(criarLogoFinancas(), gbc);

        lblStatusMenu = new JLabel(textoStatusSistema());
        lblStatusMenu.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblStatusMenu.setForeground(COR_TEXTO_SECUNDARIO);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 34, 0);
        painel.add(lblStatusMenu, gbc);

        BotaoMenu btnCadastro = new BotaoMenu("C A D A S T R O", true, 480, 52);
        BotaoMenu btnMovimentacoes = new BotaoMenu("M O V I M E N T A Ç Ã O", true, 480, 52);
        BotaoMenu btnRelatorio = new BotaoMenu("R E L A T Ó R I O", true, 480, 52);

        BotaoContorno btnApagarConta = new BotaoContorno("A P A G A R   C O N T A");
        btnApagarConta.setForeground(COR_TEXTO_VERMELHO);
        btnApagarConta.setPreferredSize(new Dimension(480, 44));

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 16, 0);
        painel.add(btnCadastro, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 16, 0);
        painel.add(btnMovimentacoes, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 22, 0);
        painel.add(btnRelatorio, gbc);

        gbc.gridy = 5;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);
        painel.add(btnApagarConta, gbc);

        btnCadastro.addActionListener(e -> cardLayout.show(containerTelas, "CADASTRO"));

        btnMovimentacoes.addActionListener(e -> {
            if (nomeTitular == null) {
                JOptionPane.showMessageDialog(this, "Realize o cadastro antes de acessar as movimentações.", "Aviso", JOptionPane.WARNING_MESSAGE);
                cardLayout.show(containerTelas, "CADASTRO");
                return;
            }
            atualizarDadosTelas();
            cardLayout.show(containerTelas, "MOVIMENTACOES");
        });

        btnRelatorio.addActionListener(e -> {
            if (nomeTitular == null) {
                JOptionPane.showMessageDialog(this, "Realize o cadastro antes de acessar o relatório.", "Aviso", JOptionPane.WARNING_MESSAGE);
                cardLayout.show(containerTelas, "CADASTRO");
                return;
            }
            atualizarDadosTelas();
            cardLayout.show(containerTelas, "RELATORIO");
        });

        btnApagarConta.addActionListener(e -> confirmarEApagarConta());

        return painel;
    }

    private JPanel criarTelaCadastro() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(COR_FUNDO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 35, 0);
        painel.add(criarLogoFinancas(), gbc);

        JPanel conteudo = new JPanel();
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        conteudo.setBackground(COR_FUNDO);
        conteudo.setPreferredSize(new Dimension(460, 330));

        conteudo.add(criarCabecalhoSecao("NOVO USUÁRIO", "Cadastro"));
        conteudo.add(Box.createVerticalStrut(32));

        JLabel lblNome = criarLabelCampo("NOME COMPLETO");
        JTextField txtNome = criarCampoTextoComPlaceholder("Digite seu nome");
        conteudo.add(lblNome);
        conteudo.add(Box.createVerticalStrut(8));
        conteudo.add(txtNome);
        conteudo.add(Box.createVerticalStrut(26));

        JLabel lblSaldo = criarLabelCampo("SALDO INICIAL");
        JPanel linhaSaldo = new JPanel(new BorderLayout(8, 0));
        linhaSaldo.setBackground(COR_FUNDO);
        linhaSaldo.setMaximumSize(new Dimension(460, 36));
        linhaSaldo.setAlignmentX(Component.LEFT_ALIGNMENT);
        linhaSaldo.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, COR_BORDA_SUTIL),
                new EmptyBorder(4, 0, 6, 0)
        ));

        JLabel lblPrefixoRS = new JLabel("R$");
        lblPrefixoRS.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lblPrefixoRS.setForeground(COR_TEXTO_SECUNDARIO);

        JTextField txtSaldo = criarCampoTextoComPlaceholder("0,00");
        txtSaldo.setBorder(null);

        linhaSaldo.add(lblPrefixoRS, BorderLayout.WEST);
        linhaSaldo.add(txtSaldo, BorderLayout.CENTER);

        conteudo.add(lblSaldo);
        conteudo.add(Box.createVerticalStrut(8));
        conteudo.add(linhaSaldo);
        conteudo.add(Box.createVerticalStrut(36));

        JPanel painelBotoes = new JPanel(new GridLayout(1, 2, 14, 0));
        painelBotoes.setBackground(COR_FUNDO);
        painelBotoes.setMaximumSize(new Dimension(460, 48));
        painelBotoes.setAlignmentX(Component.LEFT_ALIGNMENT);

        BotaoContorno btnVoltar = new BotaoContorno("VOLTAR");
        BotaoMenu btnCadastrar = new BotaoMenu("CADASTRAR", false, 220, 48);

        painelBotoes.add(btnVoltar);
        painelBotoes.add(btnCadastrar);
        conteudo.add(painelBotoes);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        painel.add(conteudo, gbc);

        btnVoltar.addActionListener(e -> cardLayout.show(containerTelas, "MENU"));

        btnCadastrar.addActionListener(e -> {
            String nomeDigitado = txtNome.getText().trim();
            String saldoDigitado = txtSaldo.getText().trim().replace(",", ".");

            if (nomeDigitado.isEmpty() || nomeDigitado.equals("Digite seu nome") || nomeDigitado.matches(".*\\d.*")) {
                JOptionPane.showMessageDialog(this, "Digite um nome válido (sem números).", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                double saldoInicial = (saldoDigitado.isEmpty() || saldoDigitado.equals("0.00"))
                        ? 0.0 : Double.parseDouble(saldoDigitado);

                ContaCSV.CriarArquivo();
                ContaCSV.Cadastrar(nomeDigitado, saldoInicial, dataAtual, mes, maisAno);

                nomeTitular = nomeDigitado;
                saldoInicialCadastro = saldoInicial;
                conta1 = new Conta(nomeTitular, saldoInicialCadastro);
                conta2 = new Conta("ContaSecundária", 0.0);
                ContaCSV.sincronizarContas(conta1, conta2);

                atualizarDadosTelas();
                JOptionPane.showMessageDialog(this, "Conta cadastrada e salva no CSV para " + nomeDigitado + "!");
                cardLayout.show(containerTelas, "MOVIMENTACOES");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Digite um valor numérico válido para o saldo.", "Erro", JOptionPane.ERROR_MESSAGE);
            } catch (ValorInvalidoException | ArquivoDadosException | ContaNaoEncontradaException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        return painel;
    }

    private JPanel criarTelaMovimentacoes() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(COR_FUNDO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 22, 0);
        painel.add(criarLogoFinancas(), gbc);

        JPanel conteudo = new JPanel();
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        conteudo.setBackground(COR_FUNDO);
        conteudo.setPreferredSize(new Dimension(460, 530));

        conteudo.add(criarCabecalhoSecao("ÁREA FINANCEIRA", "Movimentações"));
        conteudo.add(Box.createVerticalStrut(6));

        lblStatusMovimentacoes = new JLabel(textoStatusSistema());
        lblStatusMovimentacoes.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblStatusMovimentacoes.setForeground(COR_TEXTO_SECUNDARIO);
        lblStatusMovimentacoes.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(lblStatusMovimentacoes);
        conteudo.add(Box.createVerticalStrut(18));

        JPanel cardSaldo = new JPanel();
        cardSaldo.setLayout(new BoxLayout(cardSaldo, BoxLayout.Y_AXIS));
        cardSaldo.setBackground(COR_CARD);
        cardSaldo.setMaximumSize(new Dimension(460, 82));
        cardSaldo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardSaldo.setBorder(new CompoundBorder(
                new LineBorder(COR_BORDA_SUTIL, 1),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel lblTituloSaldo = new JLabel("SALDO ATUAL");
        lblTituloSaldo.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblTituloSaldo.setForeground(COR_TEXTO_SECUNDARIO);

        lblSaldoMovimentacoes = new JLabel("R$ 0,00");
        lblSaldoMovimentacoes.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblSaldoMovimentacoes.setForeground(Color.WHITE);

        cardSaldo.add(lblTituloSaldo);
        cardSaldo.add(Box.createVerticalStrut(6));
        cardSaldo.add(lblSaldoMovimentacoes);

        conteudo.add(cardSaldo);
        conteudo.add(Box.createVerticalStrut(20));

        BotaoMenu btnTransferir = new BotaoMenu("TRANSFERIR PARA OUTRA CONTA", true, 460, 46);
        BotaoMenu btnReceita = new BotaoMenu("INSERIR RECEITA", true, 460, 46);
        BotaoMenu btnDespesa = new BotaoMenu("INSERIR DESPESA", true, 460, 46);

        JPanel linhaInferior = new JPanel(new GridLayout(1, 4, 8, 0));
        linhaInferior.setBackground(COR_FUNDO);
        linhaInferior.setMaximumSize(new Dimension(460, 44));
        linhaInferior.setAlignmentX(Component.LEFT_ALIGNMENT);

        BotaoContorno btnHistorico = new BotaoContorno("HISTÓRICO");
        BotaoContorno btnEditar = new BotaoContorno("EDITAR");
        BotaoContorno btnExportar = new BotaoContorno("EXPORTAR");
        BotaoContorno btnVoltarMenu = new BotaoContorno("MENU");
        BotaoMenu btnExcluir = new BotaoMenu("EXCLUIR UMA TRANSAÇÃO", true, 460, 40);
        linhaInferior.add(btnHistorico);
        linhaInferior.add(btnEditar);
        linhaInferior.add(btnExportar);
        linhaInferior.add(btnVoltarMenu);

        btnTransferir.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnReceita.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDespesa.setAlignmentX(Component.LEFT_ALIGNMENT);

        conteudo.add(btnTransferir);
        conteudo.add(Box.createVerticalStrut(12));
        conteudo.add(btnReceita);
        conteudo.add(Box.createVerticalStrut(12));
        conteudo.add(btnDespesa);
        conteudo.add(Box.createVerticalStrut(16));
        conteudo.add(linhaInferior);
        conteudo.add(Box.createVerticalStrut(10));
        btnExcluir.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(btnExcluir);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        painel.add(conteudo, gbc);

        btnTransferir.addActionListener(e -> abrirDialogoTransacao("TRANSFERENCIA"));
        btnReceita.addActionListener(e -> abrirDialogoTransacao("RECEITA"));
        btnDespesa.addActionListener(e -> abrirDialogoTransacao("DESPESA"));
        btnHistorico.addActionListener(e -> mostrarHistoricoDialogo());
        btnEditar.addActionListener(e -> abrirDialogoEditarTransacao());
        btnExcluir.addActionListener(e -> abrirDialogoExcluirTransacao());
        btnExportar.addActionListener(e -> abrirDialogoExportar());
        btnVoltarMenu.addActionListener(e -> cardLayout.show(containerTelas, "MENU"));

        return painel;
    }

    private JPanel criarTelaRelatorio() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(COR_FUNDO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 22, 0);
        painel.add(criarLogoFinancas(), gbc);

        JPanel conteudo = new JPanel();
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        conteudo.setBackground(COR_FUNDO);
        conteudo.setPreferredSize(new Dimension(460, 475));

        conteudo.add(criarCabecalhoSecao("RESUMO MENSAL", "Relatório"));
        conteudo.add(Box.createVerticalStrut(8));

        JPanel barraMes = new JPanel(new BorderLayout());
        barraMes.setBackground(COR_FUNDO);
        barraMes.setMaximumSize(new Dimension(460, 28));
        barraMes.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblMesRelatorio = new JLabel(formatarMes(mesRelatorio));
        lblMesRelatorio.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblMesRelatorio.setForeground(COR_TEXTO_SECUNDARIO);

        JPanel botoesMes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        botoesMes.setBackground(COR_FUNDO);
        BotaoContorno btnMesAnt = new BotaoContorno("<");
        BotaoContorno btnMesProx = new BotaoContorno(">");
        btnMesAnt.setPreferredSize(new Dimension(42, 24));
        btnMesProx.setPreferredSize(new Dimension(42, 24));
        botoesMes.add(btnMesAnt);
        botoesMes.add(btnMesProx);

        barraMes.add(lblMesRelatorio, BorderLayout.WEST);
        barraMes.add(botoesMes, BorderLayout.EAST);
        conteudo.add(barraMes);
        conteudo.add(Box.createVerticalStrut(14));

        JPanel gradeCards = new JPanel(new GridLayout(2, 2, 12, 12));
        gradeCards.setBackground(COR_FUNDO);
        gradeCards.setMaximumSize(new Dimension(460, 152));
        gradeCards.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblGanhosRelatorio = new JLabel("R$ 0,00");
        lblGastosRelatorio = new JLabel("R$ 0,00");
        lblTransferidoRelatorio = new JLabel("R$ 0,00");
        lblSaldoRelatorio = new JLabel("R$ 0,00");

        gradeCards.add(criarCardResumo("GANHOS", lblGanhosRelatorio, COR_CARD, COR_BORDA_SUTIL, Color.WHITE));
        gradeCards.add(criarCardResumo("GASTOS", lblGastosRelatorio, COR_CARD, COR_BORDA_SUTIL, COR_TEXTO_VERMELHO));
        gradeCards.add(criarCardResumo("TRANSFERIDO", lblTransferidoRelatorio, COR_CARD, COR_BORDA_SUTIL, Color.WHITE));
        gradeCards.add(criarCardResumo("SALDO ACUMULADO", lblSaldoRelatorio, COR_BOTAO, COR_BOTAO, Color.WHITE));

        conteudo.add(gradeCards);
        conteudo.add(Box.createVerticalStrut(22));

        JLabel lblCatTitulo = new JLabel("GASTOS POR CATEGORIA");
        lblCatTitulo.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblCatTitulo.setForeground(Color.WHITE);
        lblCatTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(lblCatTitulo);
        conteudo.add(Box.createVerticalStrut(10));

        painelCategoriasRelatorio = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(COR_BORDA_SUTIL);
                float[] dash = {4f, 4f};
                g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dash, 0f));
                g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
            }
        };
        painelCategoriasRelatorio.setBackground(COR_CARD);
        painelCategoriasRelatorio.setMaximumSize(new Dimension(460, 62));
        painelCategoriasRelatorio.setPreferredSize(new Dimension(460, 62));
        painelCategoriasRelatorio.setAlignmentX(Component.LEFT_ALIGNMENT);

        conteudo.add(painelCategoriasRelatorio);
        conteudo.add(Box.createVerticalStrut(24));

        JPanel painelBotoes = new JPanel(new GridLayout(1, 2, 12, 0));
        painelBotoes.setBackground(COR_FUNDO);
        painelBotoes.setMaximumSize(new Dimension(460, 46));
        painelBotoes.setAlignmentX(Component.LEFT_ALIGNMENT);

        BotaoContorno btnMenu = new BotaoContorno("MENU");
        BotaoMenu btnNovaMov = new BotaoMenu("NOVA MOVIMENTAÇÃO", false, 260, 46);

        painelBotoes.add(btnMenu);
        painelBotoes.add(btnNovaMov);
        conteudo.add(painelBotoes);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        painel.add(conteudo, gbc);

        btnMesAnt.addActionListener(e -> {
            mesRelatorio = mesRelatorio.minusMonths(1);
            atualizarDadosTelas();
        });

        btnMesProx.addActionListener(e -> {
            mesRelatorio = mesRelatorio.plusMonths(1);
            atualizarDadosTelas();
        });

        btnMenu.addActionListener(e -> cardLayout.show(containerTelas, "MENU"));
        btnNovaMov.addActionListener(e -> {
            atualizarDadosTelas();
            cardLayout.show(containerTelas, "MOVIMENTACOES");
        });

        return painel;
    }

    private String[] obterCategoriasSistema() {
        String[] categorias = new String[7];
        for (int i = 0; i < 7; i++) {
            categorias[i] = Categoria.getTopico(i);
        }
        return categorias;
    }

    private void abrirDialogoTransacao(String tipo) {
        String titulo = switch (tipo) {
            case "RECEITA" -> "Inserir Receita";
            case "DESPESA" -> "Inserir Despesa";
            default -> "Transferir para Outra Conta";
        };

        JTextField txtValor = new JTextField();
        JTextField txtDescricao = new JTextField();
        JComboBox<String> comboCategoria = new JComboBox<>(obterCategoriasSistema());

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Data do Sistema: " + dataAtual.format(formatoDataBR)));
        form.add(new JLabel("Valor (R$):"));
        form.add(txtValor);
        form.add(new JLabel("Descrição:"));
        form.add(txtDescricao);
        form.add(new JLabel("Categoria:"));
        form.add(comboCategoria);

        int opcao = JOptionPane.showConfirmDialog(this, form, titulo, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcao != JOptionPane.OK_OPTION) return;

        try {
            double valor = Double.parseDouble(txtValor.getText().trim().replace(",", "."));
            String descricao = txtDescricao.getText().trim().isEmpty() ? titulo : txtDescricao.getText().trim();
            String categoria = (String) comboCategoria.getSelectedItem();
            int id = (int) (Math.random() * 1000000000);

            if (tipo.equals("RECEITA")) {
                Receita r = new Receita(id, dataAtual, valor, descricao, categoria);
                conta1.adicionarTransacao(r);
                ContaCSV.Adicionar(r);
                JOptionPane.showMessageDialog(this, "Receita registrada e salva no CSV!");

            } else if (tipo.equals("DESPESA")) {
                if (!conta1.saldo_Suficiente(valor)) {
                    throw new SaldoInsuficienteException("Saldo insuficiente para registrar esta despesa.");
                }
                Despesa d = new Despesa(id, dataAtual, valor, descricao, categoria);
                conta1.adicionarTransacao(d);
                ContaCSV.Adicionar(d);
                JOptionPane.showMessageDialog(this, "Despesa registrada e salva no CSV!");

            } else if (tipo.equals("TRANSFERENCIA")) {
                Transferencia t = new Transferencia(id, dataAtual, valor, descricao, categoria, conta1, conta2);
                t.realizar_Transferencia();
                ContaCSV.Adicionar(t);
                JOptionPane.showMessageDialog(this, "Transferência realizada! Saldo ContaSecundária: " + moedaBR.format(conta2.getSaldoAtual()));
            }

            mesRelatorio = YearMonth.from(dataAtual);
            avancarTempo();
            ContaCSV.AtualizarData(nomeTitular, saldoInicialCadastro, dataAtual, mes, maisAno);
            atualizarDadosTelas();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Digite um valor numérico válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (ValorInvalidoException | SaldoInsuficienteException | ContaNaoEncontradaException | DataInvalidaException | ArquivoDadosException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Operação Recusada", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirDialogoEditarTransacao() {
        List<Transacao> lista = new ArrayList<>(conta1.getTransacao());
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhuma transação registrada para editar.", "Editar Transação", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] itens = new String[lista.size()];
        for (int i = 0; i < lista.size(); i++) {
            Transacao t = lista.get(i);
            itens[i] = String.format("%d) [%s] %s | %s",
                    (i + 1),
                    t.getData().format(formatoDataBR),
                    t.getDescricao(),
                    moedaBR.format(t.getValor()));
        }

        JComboBox<String> comboTransacoes = new JComboBox<>(itens);
        int escolha = JOptionPane.showConfirmDialog(
                this,
                comboTransacoes,
                "Selecione a transação para editar",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (escolha != JOptionPane.OK_OPTION) return;

        int indice = comboTransacoes.getSelectedIndex();
        Transacao antiga = lista.get(indice);

        String descLimpa = antiga.getDescricao().replaceFirst("^(Receita|Despesa|Transferencia|Transferência):\\s*", "");

        JTextField txtValor = new JTextField(String.format(Locale.US, "%.2f", antiga.getValor()));
        JTextField txtDescricao = new JTextField(descLimpa);
        JComboBox<String> comboCategoria = new JComboBox<>(obterCategoriasSistema());
        comboCategoria.setSelectedItem(antiga.getCategoria());

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Data original: " + antiga.getData().format(formatoDataBR)));
        form.add(new JLabel("Novo Valor (R$):"));
        form.add(txtValor);
        form.add(new JLabel("Nova Descrição:"));
        form.add(txtDescricao);
        form.add(new JLabel("Nova Categoria:"));
        form.add(comboCategoria);

        int confirmar = JOptionPane.showConfirmDialog(this, form, "Editar Transação", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (confirmar != JOptionPane.OK_OPTION) return;

        try {
            double novoValor = Double.parseDouble(txtValor.getText().trim().replace(",", "."));
            String novaDesc = txtDescricao.getText().trim().isEmpty() ? descLimpa : txtDescricao.getText().trim();
            String novaCat = (String) comboCategoria.getSelectedItem();

            if (antiga instanceof Despesa || antiga instanceof Transferencia) {
                double saldoDisponivel = conta1.getSaldoAtual() + antiga.getValor();
                if (novoValor > saldoDisponivel) {
                    throw new SaldoInsuficienteException("Saldo insuficiente para o novo valor informado.");
                }
            }

            Transacao editada;
            if (antiga instanceof Receita) {
                editada = new Receita(antiga.getId(), antiga.getData(), novoValor, novaDesc, novaCat);
            } else if (antiga instanceof Despesa) {
                editada = new Despesa(antiga.getId(), antiga.getData(), novoValor, novaDesc, novaCat);
            } else {
                editada = new Transferencia(antiga.getId(), antiga.getData(), novoValor, novaDesc, novaCat, conta1, conta2);
            }

            lista.set(indice, editada);

            ContaCSV.ApagarArquivo();
            ContaCSV.CriarArquivo();
            ContaCSV.Cadastrar(nomeTitular, saldoInicialCadastro, dataAtual, mes, maisAno);
            for (Transacao t : lista) {
                ContaCSV.Adicionar(t);
            }

            conta1 = new Conta(nomeTitular, saldoInicialCadastro);
            conta2 = new Conta("ContaSecundária", 0.0);
            ContaCSV.sincronizarContas(conta1, conta2);

            atualizarDadosTelas();
            JOptionPane.showMessageDialog(this, "Transação atualizada com sucesso!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Digite um valor numérico válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (ValorInvalidoException | SaldoInsuficienteException | ContaNaoEncontradaException | DataInvalidaException | ArquivoDadosException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Operação Recusada", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirDialogoExcluirTransacao() {
        List<Transacao> lista = conta1.getTransacao();
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nenhuma transação registrada para excluir.",
                    "Excluir Transação",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String[] itens = new String[lista.size()];
        for (int i = 0; i < lista.size(); i++) {
            Transacao t = lista.get(i);
            itens[i] = String.format("%d) [%s] %s | %s",
                    (i + 1),
                    t.getData().format(formatoDataBR),
                    t.getDescricao(),
                    moedaBR.format(t.getValor()));
        }

        JComboBox<String> comboTransacoes = new JComboBox<>(itens);
        int escolha = JOptionPane.showConfirmDialog(
                this,
                comboTransacoes,
                "Selecione a transação para excluir",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (escolha != JOptionPane.OK_OPTION) return;

        int indice = comboTransacoes.getSelectedIndex();
        Transacao selecionada = lista.get(indice);
        int confirmar = JOptionPane.showConfirmDialog(
                this,
                "Deseja excluir esta transação?\n\n"
                        + selecionada.getDescricao() + " | "
                        + moedaBR.format(selecionada.getValor()),
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirmar != JOptionPane.YES_OPTION) return;

        try {
            List<Transacao> copia = new ArrayList<>(conta1.getTransacao());
            copia.remove(indice);

            ContaCSV.ApagarArquivo();
            ContaCSV.CriarArquivo();
            ContaCSV.Cadastrar(nomeTitular, saldoInicialCadastro, dataAtual, mes, maisAno);
            for (Transacao t : copia) {
                ContaCSV.Adicionar(t);
            }

            conta1 = new Conta(nomeTitular, saldoInicialCadastro);
            conta2 = new Conta("ContaSecundária", 0.0);
            ContaCSV.sincronizarContas(conta1, conta2);

            atualizarDadosTelas();
            JOptionPane.showMessageDialog(this, "Transação excluída com sucesso!");
        } catch (ArquivoDadosException | ValorInvalidoException | ContaNaoEncontradaException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Erro ao Excluir",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void abrirDialogoExportar() {
        String[] opcoes = {
                "1 - Temporal (Entre dois meses)",
                "2 - Filtrada por Categoria (Todos os meses)",
                "3 - Categoria e Mês específico"
        };

        String escolha = (String) JOptionPane.showInputDialog(
                this,
                "Selecione o tipo de filtro para exportar o extrato:",
                "Exportar Extrato Filtrado",
                JOptionPane.PLAIN_MESSAGE,
                null,
                opcoes,
                opcoes[0]
        );

        if (escolha == null) return;

        Integer[] meses = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
        String[] categorias = obterCategoriasSistema();
        int anoAtual = 2026 + maisAno;

        try {
            if (escolha.startsWith("1")) {
                JComboBox<Integer> cbInicio = new JComboBox<>(meses);
                JComboBox<Integer> cbFim = new JComboBox<>(meses);
                JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
                form.add(new JLabel("Mês inicial (1 a 12):"));
                form.add(cbInicio);
                form.add(new JLabel("Mês final (1 a 12):"));
                form.add(cbFim);

                int res = JOptionPane.showConfirmDialog(this, form, "Exportar Temporal", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (res != JOptionPane.OK_OPTION) return;

                int inicio = (int) cbInicio.getSelectedItem();
                int fim = (int) cbFim.getSelectedItem();
                if (inicio > fim) {
                    throw new IllegalArgumentException("O mês inicial não pode ser maior que o mês final.");
                }

                ContaCSV.Exportar(conta1, YearMonth.of(anoAtual, inicio), YearMonth.of(anoAtual, fim));
                JOptionPane.showMessageDialog(this, "Extrato temporal exportado com sucesso!");

            } else if (escolha.startsWith("2")) {
                JComboBox<String> cbCat = new JComboBox<>(categorias);
                JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
                form.add(new JLabel("Selecione a categoria:"));
                form.add(cbCat);

                int res = JOptionPane.showConfirmDialog(this, form, "Exportar por Categoria", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (res != JOptionPane.OK_OPTION) return;

                String categoria = (String) cbCat.getSelectedItem();
                ContaCSV.Exportar(conta1, categoria);
                JOptionPane.showMessageDialog(this, "Extrato da categoria '" + categoria + "' exportado com sucesso!");

            } else if (escolha.startsWith("3")) {
                JComboBox<String> cbCat = new JComboBox<>(categorias);
                JComboBox<Integer> cbMes = new JComboBox<>(meses);
                JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
                form.add(new JLabel("Selecione a categoria:"));
                form.add(cbCat);
                form.add(new JLabel("Selecione o mês (1 a 12):"));
                form.add(cbMes);

                int res = JOptionPane.showConfirmDialog(this, form, "Exportar Categoria e Mês", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (res != JOptionPane.OK_OPTION) return;

                String categoria = (String) cbCat.getSelectedItem();
                int escolhido = (int) cbMes.getSelectedItem();
                ContaCSV.Exportar(conta1, YearMonth.of(anoAtual, escolhido), categoria);
                JOptionPane.showMessageDialog(this, "Extrato filtrado exportado com sucesso!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro na Exportação", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void confirmarEApagarConta() {
        if (nomeTitular == null) {
            JOptionPane.showMessageDialog(this, "Nenhuma conta cadastrada para apagar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza mesmo?\nVocê vai perder o cadastro e todas as transações armazenadas até agora.",
                "Confirmar Exclusão da Conta",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            ContaCSV.ApagarArquivo();
            ContaCSV.CriarArquivo();

            nomeTitular = null;
            saldoInicialCadastro = 0.0;
            conta1 = new Conta("Sem Cadastro", 0.0);
            conta2 = new Conta("ContaSecundária", 0.0);
            mes = 1;
            maisAno = 0;
            dataAtual = LocalDate.of(2026, 1, dia);
            mesRelatorio = YearMonth.from(dataAtual);

            atualizarDadosTelas();
            JOptionPane.showMessageDialog(this, "Conta e arquivo CSV apagados com sucesso!");

        } catch (ArquivoDadosException ex){
            JOptionPane.showMessageDialog(this, "Erro ao apagar o arquivo: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarHistoricoDialogo() {
        List<Transacao> lista = conta1.getTransacao();
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhuma transação registrada até o momento.", "Histórico", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lista.size(); i++) {
            Transacao t = lista.get(i);
            sb.append(String.format("%d) [%s] %s | %s | %s\n",
                    (i + 1),
                    t.getData().format(formatoDataBR),
                    t.getDescricao(),
                    t.getCategoria(),
                    moedaBR.format(t.getValor())));
        }

        JTextArea area = new JTextArea(sb.toString(), 12, 48);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Histórico de Transações (" + nomeTitular + ")", JOptionPane.PLAIN_MESSAGE);
    }

    private void atualizarDadosTelas() {
        if (lblStatusMenu != null) lblStatusMenu.setText(textoStatusSistema());
        if (lblStatusMovimentacoes != null) lblStatusMovimentacoes.setText(textoStatusSistema());

        double saldoAtual = conta1.getSaldoAtual();
        if (lblSaldoMovimentacoes != null) lblSaldoMovimentacoes.setText(moedaBR.format(saldoAtual));
        if (lblSaldoRelatorio != null) lblSaldoRelatorio.setText(moedaBR.format(conta1.getSaldoAtual2(mesRelatorio)));
        if (lblMesRelatorio != null) lblMesRelatorio.setText(formatarMes(mesRelatorio));

        double ganhos = 0.0;
        double gastos = 0.0;
        double transferido = 0.0;
        Map<String, Double> gastosPorCategoria = new LinkedHashMap<>();

        for (Transacao t : conta1.getTransacao()) {
            if (YearMonth.from(t.getData()).equals(mesRelatorio)) {
                if (t instanceof Receita) {
                    ganhos += t.getValor();
                } else if (t instanceof Despesa) {
                    gastos += t.getValor();
                    gastosPorCategoria.merge(t.getCategoria(), t.getValor(), Double::sum);
                } else if (t instanceof Transferencia) {
                    transferido += t.getValor();
                }
            }
        }

        if (lblGanhosRelatorio != null) lblGanhosRelatorio.setText(moedaBR.format(ganhos));
        if (lblGastosRelatorio != null) lblGastosRelatorio.setText(moedaBR.format(gastos));
        if (lblTransferidoRelatorio != null) lblTransferidoRelatorio.setText(moedaBR.format(transferido));

        if (painelCategoriasRelatorio != null) {
            painelCategoriasRelatorio.removeAll();
            if (gastosPorCategoria.isEmpty()) {
                JLabel lblVazio = new JLabel("Nenhuma despesa registrada neste mês.", SwingConstants.CENTER);
                lblVazio.setFont(new Font("SansSerif", Font.PLAIN, 12));
                lblVazio.setForeground(COR_PLACEHOLDER);
                painelCategoriasRelatorio.add(lblVazio, BorderLayout.CENTER);
            } else {
                StringBuilder resumo = new StringBuilder("<html><center>");
                gastosPorCategoria.forEach((cat, val) ->
                        resumo.append("<b>").append(cat).append(":</b> ").append(moedaBR.format(val)).append(" &nbsp;&nbsp; ")
                );
                resumo.append("</center></html>");
                JLabel lblResumoCat = new JLabel(resumo.toString(), SwingConstants.CENTER);
                lblResumoCat.setFont(new Font("SansSerif", Font.PLAIN, 12));
                lblResumoCat.setForeground(Color.WHITE);
                painelCategoriasRelatorio.add(lblResumoCat, BorderLayout.CENTER);
            }
            painelCategoriasRelatorio.revalidate();
            painelCategoriasRelatorio.repaint();
        }
    }

    private JLabel criarLogoFinancas() {
        JLabel lblLogo = new JLabel("F I N A N Ç A S");
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 21));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBorder(new CompoundBorder(
                new MatteBorder(0, 3, 0, 0, COR_BARRA_TITULO),
                new EmptyBorder(2, 12, 2, 0)
        ));
        return lblLogo;
    }

    private JPanel criarCabecalhoSecao(String subtituloSuperior, String tituloPrincipal) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(COR_FUNDO);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setBorder(new CompoundBorder(
                new MatteBorder(0, 3, 0, 0, COR_BARRA_TITULO),
                new EmptyBorder(0, 14, 2, 0)
        ));

        JLabel lblSub = new JLabel(subtituloSuperior);
        lblSub.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblSub.setForeground(COR_TEXTO_VERMELHO);

        JLabel lblTit = new JLabel(tituloPrincipal);
        lblTit.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTit.setForeground(Color.WHITE);

        box.add(lblSub);
        box.add(Box.createVerticalStrut(4));
        box.add(lblTit);
        return box;
    }

    private JLabel criarLabelCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(COR_TEXTO_SECUNDARIO);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField criarCampoTextoComPlaceholder(String placeholder) {
        JTextField campo = new JTextField(placeholder);
        campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campo.setBackground(COR_FUNDO);
        campo.setForeground(COR_PLACEHOLDER);
        campo.setCaretColor(Color.WHITE);
        campo.setMaximumSize(new Dimension(460, 34));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, COR_BORDA_SUTIL),
                new EmptyBorder(4, 0, 6, 0)
        ));

        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (campo.getText().equals(placeholder)) {
                    campo.setText("");
                    campo.setForeground(Color.WHITE);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (campo.getText().isEmpty()) {
                    campo.setText(placeholder);
                    campo.setForeground(COR_PLACEHOLDER);
                }
            }
        });
        return campo;
    }

    private JPanel criarCardResumo(String titulo, JLabel lblValor, Color bg, Color borda, Color corValor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(bg);
        card.setBorder(new CompoundBorder(
                new LineBorder(borda, 1),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblTit.setForeground(COR_TEXTO_SECUNDARIO);

        lblValor.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblValor.setForeground(corValor);

        card.add(lblTit);
        card.add(Box.createVerticalStrut(6));
        card.add(lblValor);
        return card;
    }

    private String formatarMes(YearMonth ym) {
        String nomeMes = ym.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        nomeMes = nomeMes.substring(0, 1).toUpperCase() + nomeMes.substring(1);
        return nomeMes + " de " + ym.getYear();
    }

    private static class BotaoMenu extends JButton {
        private final boolean comFaixaEsquerda;
        private boolean hover = false;

        public BotaoMenu(String texto, boolean comFaixaEsquerda, int largura, int altura) {
            super(texto);
            this.comFaixaEsquerda = comFaixaEsquerda;
            setPreferredSize(new Dimension(largura, altura));
            setMaximumSize(new Dimension(largura, altura));
            setFont(new Font("SansSerif", Font.BOLD, 11));
            setForeground(Color.WHITE);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(hover ? COR_BOTAO_HOVER : COR_BOTAO);
            g2.fillRect(0, 0, getWidth(), getHeight());

            if (comFaixaEsquerda) {
                g2.setColor(COR_FAIXA_ESQUERDA);
                g2.fillRect(0, 0, 5, getHeight());
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class BotaoContorno extends JButton {
        private boolean hover = false;

        public BotaoContorno(String texto) {
            super(texto);
            setFont(new Font("SansSerif", Font.BOLD, 11));
            setForeground(Color.WHITE);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(hover ? new Color(26, 10, 12) : COR_FUNDO);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(COR_BORDA_SUTIL);
            g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaInicial().setVisible(true));
    }
}
