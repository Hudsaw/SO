package escalonador;

import java.util.*;

// Classe que representa um processo
class Processo {
    int id;
    int tempoChegada;
    int tempoTermino;
    int tempoRestante;

    int tempoInicioExecucao = -1;
    int tempoConclusao;

    public Processo(int id, int tempoChegada, int tempoTermino) {
        this.id = id;
        this.tempoChegada = tempoChegada;
        this.tempoTermino = tempoTermino;
        this.tempoRestante = tempoTermino;
    }

    public int getTurnaround() {
        return tempoConclusao - tempoChegada;
    }

    public int getWaitingTime() {
        return getTurnaround() - tempoTermino;
    }
}

// Classe principal
public class Escalonador {

    // Classe estática para armazenar resultados
    public static class Resultado {
        public double turnaroundMedio;
        public double waitingMedio;

        public Resultado(double turnaroundMedio, double waitingMedio) {
            this.turnaroundMedio = turnaroundMedio;
            this.waitingMedio = waitingMedio;
        }
    }

    public static void main(String[] args) {
        // Criar 100 processos com tempo entre 50 e 100 ciclos
        List<Processo> processos = new ArrayList<>();
        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            int tempo = rand.nextInt(51) + 50; // entre 50 e 100
            processos.add(new Processo(i, 0, tempo));
        }

        // Simular estratégias
        Resultado fcfs = simularFCFS(new ArrayList<>(processos));
        Resultado sjf = simularSJF(new ArrayList<>(processos));
        Resultado rr5 = simularRR(new ArrayList<>(processos), 5);
        Resultado rr10 = simularRR(new ArrayList<>(processos), 10);
        Resultado rr20 = simularRR(new ArrayList<>(processos), 20);

        // Exibir cabeçalho
        System.out.println("\n=== RESULTADOS MÉDIOS ===");
        System.out.printf("%-20s %-20s %-20s%n", "Estratégia", "Turnaround Médio", "Waiting Médio");
        System.out.println("-".repeat(60));

        // Agora os printf funcionam porque turnaroundMedio e waitingMedio são double públicos
        System.out.printf("%-20s %-20.2f %-20.2f%n", "FCFS", fcfs.turnaroundMedio, fcfs.waitingMedio);
        System.out.printf("%-20s %-20.2f %-20.2f%n", "SJF", sjf.turnaroundMedio, sjf.waitingMedio);
        System.out.printf("%-20s %-20.2f %-20.2f%n", "RR (q=5)", rr5.turnaroundMedio, rr5.waitingMedio);
        System.out.printf("%-20s %-20.2f %-20.2f%n", "RR (q=10)", rr10.turnaroundMedio, rr10.waitingMedio);
        System.out.printf("%-20s %-20.2f %-20.2f%n", "RR (q=20)", rr20.turnaroundMedio, rr20.waitingMedio);
    }

    // FCFS: executa na ordem de chegada (todos chegam no tempo 0)
    public static Resultado simularFCFS(List<Processo> processos) {
        int tempoAtual = 0;
        for (Processo p : processos) {
            p.tempoInicioExecucao = tempoAtual;
            tempoAtual += p.tempoTermino;
            p.tempoConclusao = tempoAtual;
        }
        return calcularMetricas(processos);
    }

    // SJF: ordena por tempo de execução mais curto
    public static Resultado simularSJF(List<Processo> processos) {
        processos.sort((a, b) -> Integer.compare(a.tempoTermino, b.tempoTermino));
        int tempoAtual = 0;
        for (Processo p : processos) {
            p.tempoInicioExecucao = tempoAtual;
            tempoAtual += p.tempoTermino;
            p.tempoConclusao = tempoAtual;
        }
        return calcularMetricas(processos);
    }

    // Round-Robin com quantum
    public static Resultado simularRR(List<Processo> processos, int quantum) {
        Queue<Processo> fila = new LinkedList<>(processos);
        int tempoAtual = 0;

        while (!fila.isEmpty()) {
            Processo atual = fila.poll();

            if (atual.tempoInicioExecucao == -1) {
                atual.tempoInicioExecucao = tempoAtual;
            }

            int tempoExecutar = Math.min(quantum, atual.tempoRestante);
            tempoAtual += tempoExecutar;
            atual.tempoRestante -= tempoExecutar;

            if (atual.tempoRestante == 0) {
                atual.tempoConclusao = tempoAtual;
            } else {
                fila.offer(atual);
            }
        }
        return calcularMetricas(processos);
    }

    // Calcula turnaround e waiting médios
    public static Resultado calcularMetricas(List<Processo> processos) {
        double totalTurnaround = 0;
        double totalWaiting = 0;

        for (Processo p : processos) {
            totalTurnaround += p.getTurnaround();
            totalWaiting += p.getWaitingTime();
        }

        int n = processos.size();
        return new Resultado(totalTurnaround / n, totalWaiting / n);
    }
}
