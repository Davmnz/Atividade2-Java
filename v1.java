class DepositoV1 {
    private int itens = 0;

    public synchronized void colocar(int qtd) {
        itens += qtd;
        System.out.println("[Depósito] +"+qtd+" -> total: " + itens);
    }

    /** Tenta retirar; se não houver item suficiente, não retira */
    public synchronized boolean retirar(int qtd) {
        if (itens >= qtd) {
            itens -= qtd;
            System.out.println("[Depósito] -"+qtd+" -> total: " + itens);
            return true;
        } else {
            System.out.println("[Depósito] indisponível para retirar "+qtd+" (total: " + itens + ")");
            return false;
        }
    }

    public synchronized int getItens() { return itens; }
}

class Produtor implements Runnable {
    private final DepositoV1 dep;
    private final int pausaMs;

    public Produtor(DepositoV1 d, int pausaMs) {
        this.dep = d; this.pausaMs = pausaMs;
    }

    @Override public void run() {
        for (int i = 1; i <= 100; i++) {       // produz 100 caixas (1 a 1)
            dep.colocar(1);
            try { Thread.sleep(pausaMs); } catch (InterruptedException ignored) {}
        }
        System.out.println("[Produtor] Produção encerrada (100 caixas). Total no depósito: " + dep.getItens());
    }
}

class Consumidor implements Runnable {
    private final DepositoV1 dep;
    private final int pausaMs;

    public Consumidor(DepositoV1 d, int pausaMs) {
        this.dep = d; this.pausaMs = pausaMs;
    }

    @Override public void run() {
        int consumidas = 0;
        while (consumidas < 20) {              // consome 20 caixas (1 a 1)
            boolean ok = dep.retirar(1);
            if (ok) consumidas++;
            try { Thread.sleep(pausaMs); } catch (InterruptedException ignored) {}
        }
        System.out.println("[Consumidor] Consumo encerrado (20 caixas). Total no depósito: " + dep.getItens());
    }
}

 class MainV1 {
    public static void main(String[] args) throws Exception {
        DepositoV1 dep = new DepositoV1();

        Thread tp = new Thread(new Produtor(dep, 20));   // pausa entre produções
        Thread tc = new Thread(new Consumidor(dep, 50)); // pausa entre consumos

        tp.start();
        tc.start();

        tp.join();
        tc.join();

        System.out.println("[Main] Fim. Total final no depósito: " + dep.getItens());
    }
}
