package model;
import java.util.ArrayList;

public class Historico {
    private int codigoItem;
    private String nomeItem;
    private ArrayList<String> Registros = new ArrayList<>();
    
    public Historico(int codigoItem, String nomeItem){
        this.codigoItem = codigoItem;
        this.nomeItem = nomeItem;
    }

    public int getId(){
        return this.codigoItem;
    }

    public void registrarNoHistorico(double preco){
        Registros.add(preco + "  ||  Data:");
    }

    public void ListarHistorico(){
        for(String itens : Registros){
            System.out.println(nomeItem);
            System.out.println(itens);
        }
    }
}
