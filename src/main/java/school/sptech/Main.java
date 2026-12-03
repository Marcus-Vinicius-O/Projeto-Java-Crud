package school.sptech;

import school.sptech.especialistas.BancoDadosInstancia;
import school.sptech.especialistas.ServidorAplicacao;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        ConexaoH2 conexaoH2 = new ConexaoH2();
        RecursoMonitoradoDao dao = new RecursoMonitoradoDao(conexaoH2);
        CentralMonitoramento central = new CentralMonitoramento("Central B3 Telemetria");

        try (Scanner scanner = new Scanner(System.in)) {
            int opcao;
            do {
                exibirCabecalho("MONITORAMENTO & CRUD H2 - TERMINAL");
                System.out.println("1 - [CREATE] Cadastrar Servidor de Aplicacao");
                System.out.println("2 - [CREATE] Cadastrar Instancia de Banco de Dados");
                System.out.println("3 - [READ]   Listar todos e sincronizar Central");
                System.out.println("4 - [READ]   Buscar recurso por ID");
                System.out.println("5 - [UPDATE] Atualizar CPU e RAM/metrica por ID");
                System.out.println("6 - [DELETE] Excluir recurso por ID");
                System.out.println("0 - Sair");
                System.out.print("\nEscolha uma opcao: ");

                opcao = lerInteiro(scanner);
                System.out.println();

                switch (opcao) {
                    case 1 -> cadastrarServidorAplicacao(scanner, dao);
                    case 2 -> cadastrarBancoDados(scanner, dao);
                    case 3 -> listarESincronizar(dao, central);
                    case 4 -> buscarPorId(scanner, dao);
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
        String ambiente = lerTexto(scanner, "Ambiente (ex: producao): ");
        double cpu = lerDouble(scanner, "Uso de CPU (%): ");
        double ram = lerDouble(scanner, "Uso de RAM (%): ");
        int latencia = lerInteiroPrompt(scanner, "Latencia p99 (ms): ");
        int threads = lerInteiroPrompt(scanner, "Threads ativas: ");

        RecursoMonitorado criado = dao.inserir(
                new ServidorAplicacao(null, hostname, ambiente, cpu, ram, latencia, threads)
        );
        System.out.println("[SUCESSO] Inserido no H2 -> " + criado);
    }

    private static void cadastrarBancoDados(Scanner scanner, RecursoMonitoradoDao dao) {
        exibirCabecalho("CREATE - BANCO DE DADOS");
        String hostname = lerTexto(scanner, "Hostname: ");
        String ambiente = lerTexto(scanner, "Ambiente (ex: producao): ");
        double cpu = lerDouble(scanner, "Uso de CPU (%): ");
        double ram = lerDouble(scanner, "Uso de RAM (%): ");
        double ioWait = lerDouble(scanner, "IO Wait (%): ");
        int conexoes = lerInteiroPrompt(scanner, "Conexoes ativas: ");

        RecursoMonitorado criado = dao.inserir(
                new BancoDadosInstancia(null, hostname, ambiente, cpu, ram, ioWait, conexoes)
        );
        System.out.println("[SUCESSO] Inserido no H2 -> " + criado);
    }

    private static void listarESincronizar(RecursoMonitoradoDao dao, CentralMonitoramento central) {
        exibirCabecalho("READ - RECURSOS NO H2 & CENTRAL");
        List<RecursoMonitorado> recursos = dao.listarTodos();
        central.sincronizarRecursos(recursos);

        if (recursos.isEmpty()) {
            System.out.println("Nenhum recurso cadastrado no banco H2.");
            return;
        }

        for (RecursoMonitorado recurso : recursos) {
            String status = recurso.estaEmAlerta() ? "[ALERTA]" : "[OK]";
            System.out.println("  " + status + " " + recurso);
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Total: %d | Media CPU: %.2f%% | Em alerta: %d%n",
                central.getRecursos().size(),
                central.calcularMediaCpu(),
                central.buscarEmAlerta().size());
    }

    private static void buscarPorId(Scanner scanner, RecursoMonitoradoDao dao) {
        exibirCabecalho("READ - BUSCAR POR ID");
        int id = lerInteiroPrompt(scanner, "Informe o ID: ");
        Optional<RecursoMonitorado> encontrado = dao.buscarPorId(id);
        encontrado.ifPresentOrElse(
                r -> System.out.println("[ENCONTRADO] " + r),
                () -> System.out.println("[NAO ENCONTRADO] Nenhum recurso com ID " + id)
        );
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
            app.setLatenciaP99Ms(novaLatencia);
        } else if (recurso instanceof BancoDadosInstancia db) {
            double novoIoWait = lerDouble(scanner, "Novo IO Wait (%): ");
            db.setIoWaitPercentual(novoIoWait);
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
        return scanner.nextLine();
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