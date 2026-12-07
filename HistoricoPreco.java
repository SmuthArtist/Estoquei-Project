package model.preco;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

//Classe que armazena em uma String o historico de preços mudados de UM produto, referenciado pelo codigo
public class HistoricoPreco implements Serializable {
    private final int codigoItem;
    private final String nomeItem;
    private final ArrayList<String> Registros = new ArrayList<>();
    private static final long serialVersionUID = 1L;
    
    public HistoricoPreco(int codigoItem, String nomeItem){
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
