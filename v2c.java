class DepositoV2 {
    private int itens = 0;

    public synchronized void colocar(int qtd) {
        itens += qtd;
        System.out.println("[Depósito] +"+qtd+" -> total: " + itens);
        notifyAll(); // acorda quem está esperando itens
    }

    /** Bloqueia enquanto não houver itens suficientes */
    public synchronized void retirar(int qtd) {
        while (itens < qtd) {           // condição de espera
            try {
                System.out.println("[Depósito] aguardando itens para retirar "+qtd+" (total: " + itens + ")");
                wait();
            } catch (InterruptedException ignored) {}
        }
        itens -= qtd;
        System.out.println("[Depósito] -"+qtd+" -> total: " + itens);
    }

    public synchronized int getItens() { return itens; }
}

class ProdutorV2 implements Runnable {
    private final DepositoV2 dep;
    private final int pausaMs;

    public ProdutorV2(DepositoV2 d, int pausaMs) { this.dep = d; this.pausaMs = pausaMs; }

    @Override public void run() {
        for (int i = 1; i <= 100; i++) {
            dep.colocar(1);
            try { Thread.sleep(pausaMs); } catch (InterruptedException ignored) {}
        }
        System.out.println("[Produtor] Produção encerrada (100 caixas). Total no depósito: " + dep.getItens());
    }
}

class ConsumidorV2 implements Runnable {
    private final DepositoV2 dep;
    private final int pausaMs;

    public ConsumidorV2(DepositoV2 d, int pausaMs) { this.dep = d; this.pausaMs = pausaMs; }

    @Override public void run() {
        for (int i = 1; i <= 20; i++) {
            dep.retirar(1);
            try { Thread.sleep(pausaMs); } catch (InterruptedException ignored) {}
        }
        System.out.println("[Consumidor] Consumo encerrado (20 caixas). Total no depósito: " + dep.getItens());
    }
}

class MainV2 {
    public static void main(String[] args) throws Exception {
        DepositoV2 dep = new DepositoV2();

        Thread tp = new Thread(new ProdutorV2(dep, 20));
        Thread tc = new Thread(new ConsumidorV2(dep, 50));

        tp.start();
        tc.start();

        tp.join();
        tc.join();

        System.out.println("[Main] Fim. Total final no depósito: " + dep.getItens());
    }
}
