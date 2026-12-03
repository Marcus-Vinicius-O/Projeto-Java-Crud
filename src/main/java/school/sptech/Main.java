package school.sptech;

import school.sptech.especialistas.BancoDadosInstancia;
import school.sptech.especialistas.ServidorAplicacao;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        ConexaoH2 conexaoH2 = new ConexaoH2();
        RecursoMonitoradoDao dao = new RecursoMonitoradoDao(conexaoH2);
        CentralMonitoramento central = new CentralMonitoramento("Central B3 Telemetria");

        try (Scanner scanner = new Scanner(System.in).useLocale(Locale.ROOT)) {
            int opcao;
            do {
                exibirCabecalho("MONITORAMENTO & CRUD H2 - TERMINAL");
                System.out.println("1 - [CREATE] Cadastrar Servidor de Aplicacao");
                System.out.println("2 - [CREATE] Cadastrar Instancia de Banco de Dados");
                System.out.println("3 - [READ]   Listar todos e sincronizar Central");
                System.out.println("4 - [READ]   Buscar recurso (por ID, Hostname ou Ambiente)");
                System.out.println("5 - [UPDATE] Atualizar metricas por ID");
                System.out.println("6 - [DELETE] Excluir recurso por ID");
                System.out.println("0 - Sair");
                System.out.print("\nEscolha uma opcao: ");

                opcao = lerInteiro(scanner);
                System.out.println();

                switch (opcao) {
                    case 1 -> cadastrarServidorAplicacao(scanner, dao);
                    case 2 -> cadastrarBancoDados(scanner, dao);
                    case 3 -> listarESincronizar(dao, central);
                    case 4 -> menuBusca(scanner, dao);
                    case 5 -> atualizarPorId(scanner, dao);
                    case 6 -> excluirPorId(scanner, dao);
                    case 0 -> System.out.println("Encerrando aplicacao...");
                    default -> System.out.println("[AVISO] Opcao invalida.");
                }
                System.out.println();
            } while (opcao != 0);
        }
    }

    private static void cadastrarServidorAplicacao(Scanner scanner, RecursoMonitoradoDao dao) {
        exibirCabecalho("CREATE - SERVIDOR DE APLICACAO");
        String hostname = lerTexto(scanner, "Hostname: ");
        String ambiente = lerTexto(scanner, "Ambiente (ex: producao, homologacao): ");
        double cpu = lerDouble(scanner, "Uso de CPU (%): ");
        double ram = lerDouble(scanner, "Uso de RAM (%): ");
        int latencia = lerInteiroPrompt(scanner, "Latencia p99 (ms): ");
        int threads = lerInteiroPrompt(scanner, "Threads ativas: ");

        RecursoMonitorado criado = dao.inserir(
                new ServidorAplicacao(null, hostname, ambiente, cpu, ram, latencia, threads)
        );
        System.out.println("[SUCESSO] Servidor cadastrado no H2:");
        exibirDetalhesRecurso(criado);
    }

    private static void cadastrarBancoDados(Scanner scanner, RecursoMonitoradoDao dao) {
        exibirCabecalho("CREATE - INSTANCIA DE BANCO DE DADOS");
        String hostname = lerTexto(scanner, "Hostname: ");
        String ambiente = lerTexto(scanner, "Ambiente (ex: producao, homologacao): ");
        double cpu = lerDouble(scanner, "Uso de CPU (%): ");
        double ram = lerDouble(scanner, "Uso de RAM (%): ");
        double ioWait = lerDouble(scanner, "IO Wait (%): ");
        int conexoes = lerInteiroPrompt(scanner, "Conexoes ativas: ");

        RecursoMonitorado criado = dao.inserir(
                new BancoDadosInstancia(null, hostname, ambiente, cpu, ram, ioWait, conexoes)
        );
        System.out.println("[SUCESSO] Banco de dados cadastrado no H2:");
        exibirDetalhesRecurso(criado);
    }

    private static void listarESincronizar(RecursoMonitoradoDao dao, CentralMonitoramento central) {
        exibirCabecalho("READ - LISTAGEM COMPLETA & CENTRAL");
        List<RecursoMonitorado> recursos = dao.listarTodos();
        central.sincronizarRecursos(recursos);

        if (recursos.isEmpty()) {
            System.out.println("Nenhum recurso cadastrado no banco H2.");
            return;
        }

        for (RecursoMonitorado recurso : recursos) {
            exibirDetalhesRecurso(recurso);
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Total: %d | Servidores: %d | Bancos: %d | Media CPU: %.2f%% | Em alerta: %d%n",
                central.getRecursos().size(),
                central.getServidoresAplicacao().size(),
                central.getBancosDados().size(),
                central.calcularMediaCpu(),
                central.buscarEmAlerta().size());
    }

    private static void menuBusca(Scanner scanner, RecursoMonitoradoDao dao) {
        exibirCabecalho("READ - BUSCA DE RECURSOS");
        System.out.println("1 - Buscar por ID");
        System.out.println("2 - Buscar por Hostname");
        System.out.println("3 - Buscar por Ambiente");
        System.out.print("\nEscolha o filtro de busca: ");

        int filtro = lerInteiro(scanner);
        System.out.println();

        switch (filtro) {
            case 1 -> {
                int id = lerInteiroPrompt(scanner, "Informe o ID: ");
                Optional<RecursoMonitorado> encontrado = dao.buscarPorId(id);
                encontrado.ifPresentOrElse(
                        r -> {
                            System.out.println("[ENCONTRADO]");
                            exibirDetalhesRecurso(r);
                        },
                        () -> System.out.println("[NAO ENCONTRADO] Nenhum recurso com ID " + id)
                );
            }
            case 2 -> {
                String hostname = lerTexto(scanner, "Informe parte ou todo o Hostname: ");
                List<RecursoMonitorado> encontrados = dao.buscarPorHostname(hostname);
                exibirListaResultados(encontrados, "hostname '" + hostname + "'");
            }
            case 3 -> {
                String ambiente = lerTexto(scanner, "Informe o Ambiente: ");
                List<RecursoMonitorado> encontrados = dao.buscarPorAmbiente(ambiente);
                exibirListaResultados(encontrados, "ambiente '" + ambiente + "'");
            }
            default -> System.out.println("[AVISO] Filtro de busca invalido.");
        }
    }

    private static void exibirListaResultados(List<RecursoMonitorado> lista, String criterio) {
        if (lista.isEmpty()) {
            System.out.println("[NAO ENCONTRADO] Nenhum recurso encontrado para " + criterio + ".");
            return;
        }
        System.out.printf("[ENCONTRADOS] %d recurso(s) para %s:%n", lista.size(), criterio);
        for (RecursoMonitorado recurso : lista) {
            exibirDetalhesRecurso(recurso);
        }
    }

    private static void exibirDetalhesRecurso(RecursoMonitorado recurso) {
        String status = recurso.estaEmAlerta() ? "[ALERTA]" : "[OK]";
        StringBuilder linha = new StringBuilder();
        linha.append(String.format("  %s ID=%d | %s | Host=%s | Ambiente=%s | CPU=%.1f%% | RAM=%.1f%% | Pressao=%.1f",
                status,
                recurso.getId(),
                recurso.getTipoRecurso(),
                recurso.getHostname(),
                recurso.getAmbiente(),
                recurso.getUsoCpuPercentual(),
                recurso.getUsoRamPercentual(),
                recurso.calcularIndicePressao()));

        if (recurso instanceof ServidorAplicacao app) {
            linha.append(String.format(" | LatenciaP99=%dms | Threads=%d",
                    app.getLatenciaP99Ms(),
                    app.getThreadsAtivas()));
        } else if (recurso instanceof BancoDadosInstancia db) {
            linha.append(String.format(" | IoWait=%.1f%% | Conexoes=%d",
                    db.getIoWaitPercentual(),
                    db.getConexoesAtivas()));
        }

        System.out.println(linha);
    }

    private static void atualizarPorId(Scanner scanner, RecursoMonitoradoDao dao) {
        exibirCabecalho("UPDATE - ATUALIZAR METRICAS POR ID");
        int id = lerInteiroPrompt(scanner, "Informe o ID para atualizar: ");
        Optional<RecursoMonitorado> opt = dao.buscarPorId(id);

        if (opt.isEmpty()) {
            System.out.println("[NAO ENCONTRADO] Nenhum recurso com ID " + id);
            return;
        }

        RecursoMonitorado recurso = opt.get();
        double novaCpu = lerDouble(scanner, "Novo uso de CPU (%): ");
        double novaRam = lerDouble(scanner, "Novo uso de RAM (%): ");
        recurso.setUsoCpuPercentual(novaCpu);
        recurso.setUsoRamPercentual(novaRam);

        if (recurso instanceof ServidorAplicacao app) {
            int novaLatencia = lerInteiroPrompt(scanner, "Nova latencia p99 (ms): ");
            int novasThreads = lerInteiroPrompt(scanner, "Novas threads ativas: ");
            app.setLatenciaP99Ms(novaLatencia);
            app.setThreadsAtivas(novasThreads);
        } else if (recurso instanceof BancoDadosInstancia db) {
            double novoIoWait = lerDouble(scanner, "Novo IO Wait (%): ");
            int novasConexoes = lerInteiroPrompt(scanner, "Novas conexoes ativas: ");
            db.setIoWaitPercentual(novoIoWait);
            db.setConexoesAtivas(novasConexoes);
        }

        boolean atualizado = dao.atualizar(recurso);
        System.out.println(atualizado ? "[SUCESSO] Registro atualizado no H2." : "[FALHA] Nao foi possivel atualizar.");
    }

    private static void excluirPorId(Scanner scanner, RecursoMonitoradoDao dao) {
        exibirCabecalho("DELETE - EXCLUIR POR ID");
        int id = lerInteiroPrompt(scanner, "Informe o ID para excluir: ");
        boolean removido = dao.excluirPorId(id);
        System.out.println(removido ? "[SUCESSO] Registro removido do H2." : "[NAO ENCONTRADO] Nenhum recurso com ID " + id);
    }

    private static void exibirCabecalho(String titulo) {
        System.out.println("==================================================");
        System.out.println(" " + titulo);
        System.out.println("==================================================");
    }

    private static String lerTexto(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int lerInteiroPrompt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return lerInteiro(scanner);
    }

    private static int lerInteiro(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Digite um numero inteiro valido: ");
            scanner.next();
        }
        int valor = scanner.nextInt();
        scanner.nextLine();
        return valor;
    }

    private static double lerDouble(Scanner scanner, String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextDouble()) {
            System.out.print("Digite um numero decimal valido (ex: 75.5): ");
            scanner.next();
        }
        double valor = scanner.nextDouble();
        scanner.nextLine();
        return valor;
    }
}