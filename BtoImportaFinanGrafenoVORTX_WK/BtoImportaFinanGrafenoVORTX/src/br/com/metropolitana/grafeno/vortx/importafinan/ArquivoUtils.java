package br.com.metropolitana.grafeno.vortx.importafinan;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.com.sankhya.jape.EntityFacade;
import br.com.sankhya.jape.core.JapeSession;
import br.com.sankhya.jape.core.JapeSession.SessionHandle;
import br.com.sankhya.jape.sql.NativeSql;
import br.com.sankhya.modelcore.util.EntityFacadeFactory;

public class ArquivoUtils {
	Queries queries = new Queries();
	private String arquivoString;
	private BigDecimal idTelaArquivo;
	private List<String> cabecalhoSemIndices = new ArrayList<>();  
	private Map<String, Integer> cabecalhoComIndices = new HashMap<>();
	
	
	public ArquivoUtils(BigDecimal idTelaArquivo) throws SQLException, Exception {
	    EntityFacade dwf = EntityFacadeFactory.getDWFFacade();
	    
	    this.idTelaArquivo = idTelaArquivo;
	    
	    final byte[][] arquivoBytesHolder = new byte[1][];
	    arquivoBytesHolder[0] = new byte[200000];
	    
	    SessionHandle hnd = null;
	    try {
	        hnd = JapeSession.open();
	        hnd.setCanTimeout(false);
	        hnd.execWithTX(new JapeSession.TXBlock() {
	            public void doWithTx() throws Exception {
	                NativeSql nativeSql = new NativeSql(dwf.getJdbcWrapper());	
	                nativeSql.setNamedParameter("IDIMPORTACAO", idTelaArquivo);
	                ResultSet resultadoQueryArquivo = nativeSql.executeQuery(queries.queryArquivo);			
	                while(resultadoQueryArquivo.next()) {
	                    arquivoBytesHolder[0] = getBytesFile(resultadoQueryArquivo, "ARQUIVOIMPORT");		
	                }
	                resultadoQueryArquivo.close();
	            }
	        });
	        
	    } finally {
	        JapeSession.close(hnd);
	    }
	    
	    this.arquivoString = new String(arquivoBytesHolder[0], "ISO-8859-1");
	}
	
	public String getArquivoString() {
		return this.arquivoString;
	}
	
	public BigDecimal getIdTelaArquivo() {
        return this.idTelaArquivo;
    }
	
	public int getIndexCabecalho(String nomeColuna) {
		return this.cabecalhoComIndices.get(nomeColuna);
	}
	
	public void findIndexCabecalho(String[] cabecalhoSemIndices) throws ColunaNaoEncontrada{
		for(String coluna : cabecalhoSemIndices) {
			this.cabecalhoSemIndices.add(coluna);
		}
		
		
		String[] linhasArquivo = this.arquivoString.split("\n");
		String primeiraLinhaArquivo = linhasArquivo[0];	
		String[] cabecalhoSeparado = primeiraLinhaArquivo.split(";");
		
		int indexColuna = 0;
	
		System.out.println(primeiraLinhaArquivo);
		
		verifyHeader(primeiraLinhaArquivo);
		
		
		for(String coluna : cabecalhoSeparado) {
			coluna = coluna.replaceAll("^[^A-Z]*", "");
			for(String colunaUsuario : this.cabecalhoSemIndices) {
				if(colunaUsuario.trim().equals(coluna.trim())) {
					this.cabecalhoComIndices.put(colunaUsuario, indexColuna);
					break;
				}
			}
			indexColuna++;
		}
	}
	
	private void verifyHeader(String primeiraLinhaArquivo) throws ColunaNaoEncontrada{
		for(String cabecalhoUsuario : this.cabecalhoSemIndices) {
			String primeiraLinhaSeparado[] = primeiraLinhaArquivo.split(";");
			boolean existe = false;
			for(String coluna : primeiraLinhaSeparado) {
				coluna = coluna.replaceAll("^[^A-Z]*", "");
				if(coluna.trim().equals(cabecalhoUsuario.trim())) {
					existe = true;
					break;
				}
			}
			if(!existe) {
				throw new ColunaNaoEncontrada("Coluna " + cabecalhoUsuario + " não encontrada no arquivo");
			}
		}
		
	}
	
	private byte[] getBytesFile(ResultSet rs, String colName) throws Exception {
		int length;
		InputStream in = rs.getBinaryStream(colName);
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		StringBuffer buf = new StringBuffer();
		byte[] b = new byte[2048];
		boolean hasFileInfo = false;
		boolean writeDirectly = false;
		int offset = 0;
		while ((length = in.read(b)) > 0) {
			if (writeDirectly) {
				baos.write(b, 0, length);
				continue;
			}
			offset = buf.length();
			buf.append(new String(b));
			if (!hasFileInfo && "__start_fileinformation__".equals(buf.substring(0, 25))) {
				hasFileInfo = true;
			}
			if (hasFileInfo) {
				int i = buf.indexOf("__end_fileinformation__");
				if (i <= -1)
					continue;
				i += 23;
				baos.write(b, i, length - (i -= offset));
				writeDirectly = true;
				continue;
			}
			baos.write(b, 0, length);
			writeDirectly = true;
		}
		baos.flush();
		in.close();
		return baos.toByteArray();
	}
}

