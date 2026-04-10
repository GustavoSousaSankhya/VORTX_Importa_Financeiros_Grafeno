package br.com.metropolitana.grafeno.vortx.importafinan;

public class Queries {
	public final String queryArquivo = "SELECT ARQUIVOIMPORT "
			+ " FROM AD_IMPORTFINGRAF "
			+ " WHERE IDIMPORTACAO = :IDIMPORTACAO";	
}