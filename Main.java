import java.util.List;
import java.util.ArrayList;

/*
CENÁRIO:

O sistema simula um conjunto estações de coleta de dados ambientais (PCDs) que monitoram
temperatura, pH e umidade.

O princípio da Inversão de Controle é aplicado usando o padrão Observer:
- As PCDs não controlam de forma direta quem consome os dados.
- Elas apenas disparam "eventos" quando algo relevante (fica a meu critério) acontece.
- As universidades (observadores) se registram e reagem de forma automatica.

Ou seja, o controle é invertido da seguinte forma:
- Antes (sem a inverão de controle): o sistema chamaria diretamente cada universidade.
- Agora (com a inversão de controle): os observadores (as universidades) decidem como reagir a determinado "evento".
*/

// Evento
class LeituraEvent {
    private String id;
    private double temperatura;
    private double ph;
    private double umidade;

    public LeituraEvent(String id, double temperatura, double ph, double umidade) {
        this.id = id;
        this.temperatura = temperatura;
        this.ph = ph;
        this.umidade = umidade;
    }

    public String getId() { return id; }
    public double getTemperatura() { return temperatura; }
    public double getPh() { return ph; }
    public double getUmidade() { return umidade; }
}

// Interface dos observadores
interface Observer {
    void update(LeituraEvent event);
}

// Classe base dos sujeitos (PCDs)
class Subject {
    private List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void notifyObservers(LeituraEvent event) {
        for (Observer obs : observers) {
            obs.update(event);
        }
    }
}

// PCDs
class PCD extends Subject {
    private String id;
    private double phAtual;

    public PCD(String id) {
        this.id = id;
    }

    /*
    O "evento" só é disparado quando há uma mudança considerável no pH.
    Se o pH variou 0.3 para mais ou para menos (valorabsoluto(ph - phAtual) > 0.3) o evento
    é enviado.
    */
    public void setLeituras(double temperatura, double ph, double umidade) {

        if (Math.abs(ph - phAtual) > 0.3) {
            System.out.println("\n[Evento disparado pela PCD " + id + " - alteração de pH]");

            phAtual = ph;

            LeituraEvent event = new LeituraEvent(id, temperatura, ph, umidade);
            notifyObservers(event);
        } else {
            System.out.println("\n[Sem mudança relevante no pH - nenhum evento disparado]");
        }
    }
}

// Observador
class Universidade implements Observer {
    private String nome;

    public Universidade(String nome) {
        this.nome = nome;
    }

    /*
    A partir do momento que o observador recebe o evento, dados são exibidos 
    (nome da uni, pcd que enviou, temp, etc) e um alerta é feito se o pH estiver
    fora do ideal (fora do intervalo [6.5, 7.5]).
    */
    @Override
    public void update(LeituraEvent event) {
        System.out.println("\n[Universidade: " + nome + "]");
        System.out.println("Recebeu dados da PCD: " + event.getId());

        System.out.println("- Temperatura: " + event.getTemperatura());
        System.out.println("- pH: " + event.getPh());
        System.out.println("- Umidade: " + event.getUmidade());

        if (event.getPh() < 6.5 || event.getPh() > 7.5) {
            System.out.println("ALERTA: pH fora do nível ideal");
        } else {
            System.out.println("pH dentro do normal");
        }
    }
}

public class Main {
    public static void main(String[] args) {

        Universidade usp = new Universidade("USP");
        Universidade ufrj = new Universidade("UFRJ");

        PCD pcd = new PCD("PCD-01");

        pcd.addObserver(usp);
        pcd.addObserver(ufrj);

        pcd.setLeituras(30, 7.0, 80);

        pcd.setLeituras(31, 7.6, 82);

        pcd.setLeituras(32, 7.7, 85);

        pcd.setLeituras(29, 6.2, 88);
    }
}