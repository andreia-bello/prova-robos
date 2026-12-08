public class RoboDefensivo extends Robo {

    public RoboDefensivo(int codigo, String nome, int ataque, int defesa) throws Exception {
        super(codigo, nome, ataque, defesa);
    }

    public RoboDefensivo(int codigo, String nome, int ataque, int defesa, int energia, int vitorias, int derrotas, int empates, int pontos) throws Exception {
        super(codigo, nome, ataque, defesa, energia, vitorias, derrotas, empates, pontos);
    }

    @Override
    public int ajustarDanoRecebido(int dano) {
        return Math.max(2, dano - 3);   
    }

    @Override
    public String getTipo() {
        return "Defensivo";
    }
    
}
