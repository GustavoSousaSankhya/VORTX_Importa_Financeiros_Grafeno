package br.com.metropolitana.grafeno.vortx.importafinan;

public class ColunaNaoEncontrada extends Exception {

	private static final long serialVersionUID = 1L;
	
	public ColunaNaoEncontrada() {
		super("Coluna não encontrada");
	}
	
	public ColunaNaoEncontrada(String mensagem) {
		super(mensagem);
	}
}
