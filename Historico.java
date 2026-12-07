package model;
import java.util.ArrayList;
import java.io.Serializable;
import java.time.LocalDate;

//Classe que armazena em uma String o historico de preços mudados de UM produto, referenciado pelo codigo
public class Historico implements Serializable {
    private static final long serialVersionUID = 1L;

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
        Registros.add(preco + "  ||  Data: " + LocalDate.now());
    }

    public void ListarHistorico(){
        for(String itens : Registros){
            System.out.println(nomeItem);
            System.out.println(itens);
        }
    }
}
