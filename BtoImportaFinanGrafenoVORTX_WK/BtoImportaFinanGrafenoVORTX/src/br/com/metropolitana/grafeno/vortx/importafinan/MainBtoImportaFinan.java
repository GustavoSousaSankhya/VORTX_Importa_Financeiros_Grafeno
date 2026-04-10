package br.com.metropolitana.grafeno.vortx.importafinan;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeoutException;

import br.com.sankhya.nfe.ssl.SessionTimeoutMonitor;
import com.sankhya.util.TimeUtils;

import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.extensions.actionbutton.Registro;
import br.com.sankhya.jape.EntityFacade;
import br.com.sankhya.jape.core.JapeSession;
import br.com.sankhya.jape.core.JapeSession.SessionHandle;
import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.jape.wrapper.JapeFactory;
import br.com.sankhya.jape.wrapper.JapeWrapper;
import br.com.sankhya.modelcore.util.DynamicEntityNames;
import br.com.sankhya.modelcore.util.EntityFacadeFactory;
import br.com.sankhya.ws.ServiceContext;

public class MainBtoImportaFinan implements AcaoRotinaJava{

    long startTime = System.currentTimeMillis();
    final long TIMEOUT_MS = 60 * 60 * 1000; // 60 minutos
	
	JapeWrapper logDAO = JapeFactory.dao("AD_LOGIMPORTFINGRAF");
	JapeWrapper importadorDAO = JapeFactory.dao("AD_IMPORTFINGRAF");
	JapeWrapper financeirosDAO = JapeFactory.dao("AD_FINANALITGRAF");
	JapeWrapper movGeradosDAO = JapeFactory.dao("AD_MOVGERADOSFINGRAF");

	JapeWrapper produtoDAO = JapeFactory.dao(DynamicEntityNames.PRODUTO);
	JapeWrapper parceiroDAO = JapeFactory.dao(DynamicEntityNames.PARCEIRO);
	JapeWrapper contaDAO = JapeFactory.dao(DynamicEntityNames.CONTA_BANCARIA);
	JapeWrapper usuDAO = JapeFactory.dao(DynamicEntityNames.USUARIO);
	JapeWrapper empresaDAO = JapeFactory.dao(DynamicEntityNames.EMPRESA);
    private DynamicVO importaVO;

    private ArquivoUtils arquivoUtilsCusto;
    private BigDecimal idTelaArquivo;
    private boolean isErro = false;
    private int contadorLinhasArquivo = 1;
    ContextoAcao ctx;

    @Override
    public void doAction(ContextoAcao ctx) throws Exception {

        try {
            ServiceContext serviceContext = ServiceContext.getCurrent();
            EntityFacade dwfFacade = EntityFacadeFactory.getDWFFacade();
            this.ctx = ctx;

            String[] cabecalho = { "IDFATURA", "CNPJCLIENTE", "PARTICIPANTE", "VLROPERACAO", "CODPROD", "CODCTABCOINT", "STATUSFATURA"
                    ,"MOTIVOSTATUS", "DTFATURA", "DTBAIXA", "VLRBAIXA", "VLRABERTO", "TIPMOVIMENTO", "CNPJPARCCOBR", "TIPOPARCCOBR", "PARTEGRAFENO", "REPASSE", "CNPJEMP", "CODCONTA"};

            // Verifica timeout periodicamente
            checkTimeout(startTime, TIMEOUT_MS);

            try {

                idTelaArquivo = getIdTelaArquivo(ctx);

                arquivoUtilsCusto = new ArquivoUtils(this.idTelaArquivo);
                arquivoUtilsCusto.findIndexCabecalho(cabecalho);

                checkTimeout(startTime, TIMEOUT_MS);

                encontraImportacao();
                if(verificaStatusImportacao()) {
                    ctx.setMensagemRetorno("Arquivo já importado");
                    return;
                }
                limpaLog();
                verificaArquivo();

                checkTimeout(startTime, TIMEOUT_MS);

                if (!isErro) {
                    montaFinanceirosModel();
                    checkTimeout(startTime, TIMEOUT_MS);

                    insereDadosImportacao();
                    ctx.setMensagemRetorno("Movimentos importados com sucesso!");
                }else {
                    insereStatusErroImportacao();
                    ctx.setMensagemRetorno("Erro na importacao verifique o log");
                }
            } catch (TimeoutException e) {
                ctx.setMensagemRetorno("Erro: " + e.getMessage());
                throw e;
            } catch (Exception e) {
                ctx.setMensagemRetorno("Erro: " + e.getMessage());
                System.out.println("br.com.sankhya.metropolitana.importfaturgraf.MainBtoImportaFinan()" + e.getMessage());
                System.out.println("Erro importador de financeiros grafeno");
                e.printStackTrace();
            }

        } catch (TimeoutException e) {
            ctx.setMensagemRetorno("Erro: Importação cancelada - timeout de 60 minutos excedido");
            System.out.println("Importação cancelada por timeout");
            // Realize rollback da transação manual se necessário
            throw e;
        }
    }

    private void checkTimeout(long startTime, long timeoutMs) throws TimeoutException {
        long elapsedTime = System.currentTimeMillis() - startTime;
        if (elapsedTime > timeoutMs) {
            throw new TimeoutException("Timeout de " + (timeoutMs/60000) + " minutos excedido");
        }
    }
	
    private void verificaArquivo() throws Exception {
        String[] linhasArquivo = this.arquivoUtilsCusto.getArquivoString().split("\n");
        String primeiraLinhaArquivo = linhasArquivo[0];

        for (String linha : linhasArquivo) {
            if (primeiraLinhaArquivo.equals(linha)) {
                this.contadorLinhasArquivo++;
            } else {
            	
                String[] linhaSeparadas = linha.split(";");

                String idFatura = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("IDFATURA")];
                String cnpjCliente = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("CNPJCLIENTE")];
                String participante = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("PARTICIPANTE")];
                String vlrOperacao = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("VLROPERACAO")];
                String codprod = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("CODPROD")];
                String codctabcoint = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("CODCTABCOINT")];
                String statusFatura = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("STATUSFATURA")];
                String motivoStatus = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("MOTIVOSTATUS")];
                String dtFatura = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("DTFATURA")];
                String dtBaixa = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("DTBAIXA")];
                String vlrBaixa = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("VLRBAIXA")];
                String vlrAberto = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("VLRABERTO")];
                String cnpjParcCobranca = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("CNPJPARCCOBR")];
                String tipoMovimento = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("TIPMOVIMENTO")];
                String tipoParceiro = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("TIPOPARCCOBR")];
                String cnpjEmp = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("CNPJEMP")];
                
                if (isNuloOuemBranco(idFatura)) {
                    geraErro("IDFATURA esta em branco!");
                    return;
                }
                
                if (isNuloOuemBranco(vlrOperacao)) {
                    geraErro("VLROPERACAO esta em branco!");
                    return;
                }
                
                if (isNuloOuemBranco(codctabcoint)) {
                    geraErro("CODCTABCOINT esta em branco!");
                    return;
                }
                
                if (isNuloOuemBranco(vlrBaixa) && isNuloOuemBranco(vlrAberto)) {
                    geraErro("Valor Baixa e Valor em Aberto estao em branco, preencha uma das colunas!");
                    return;
                }
                verificaCliente(cnpjCliente);
                verificaClienteCobranca(cnpjParcCobranca);
                verificaCNPJCliente(cnpjCliente, cnpjParcCobranca);
                if (isNuloOuemBranco(participante)) {
                    geraErro("PARTICIPANTE esta em branco!");
                    return;
                }

                verificaCodProduto(codprod);
                verificaStatusFatura(statusFatura);
                verificaMotivoStatus(motivoStatus);
                if (isNuloOuemBranco(dtFatura)) {
                    geraErro("DTFATURA esta em branco!");
                    return;
                }
                verificaTipoMovimento(tipoMovimento);
                verificaTipoParceiro(tipoParceiro);
                verificaEmpresa(cnpjEmp);
                
                this.contadorLinhasArquivo++;
            }
        }
    }
    
    private void montaFinanceirosModel() throws Exception {
        String[] linhasArquivo = this.arquivoUtilsCusto.getArquivoString().split("\n");
        String primeiraLinhaArquivo = linhasArquivo[0];
        
        List<String> linhasParaProcessar = new ArrayList<>();
        for (String linha : linhasArquivo) {
            if (!primeiraLinhaArquivo.equals(linha)) {
                linhasParaProcessar.add(linha);
            }
        }
        
        int tamanhoLote = 1000;
        
        for (int i = 0; i < linhasParaProcessar.size(); i += tamanhoLote) {
            int fim = Math.min(i + tamanhoLote, linhasParaProcessar.size());
            List<String> lote = linhasParaProcessar.subList(i, fim);
            checkTimeout(startTime, TIMEOUT_MS);

            processarLoteFinanceiro(lote);
           
        }
    }

    private void processarLoteFinanceiro(List<String> lote) throws Exception {
        SessionHandle hnd = null;
        try {
            hnd = JapeSession.open();
            //hnd.setCanTimeout(true);
	        //hnd.setSessionTimeout(1);
            hnd.execWithTX(new JapeSession.TXBlock() {
                public void doWithTx() throws Exception {
                	
                    for (String linha : lote) {
                        checkTimeout(startTime, TIMEOUT_MS);
                        FinanceirosModel financeiro = processarLinhaFinanceiro(linha);
                        inserirFinanceiroAnalitico(financeiro);
                    }
                }
            });
            
        } finally {
            JapeSession.close(hnd);
        }
    }

    private FinanceirosModel processarLinhaFinanceiro(String linha) throws Exception {
        String[] linhaSeparadas = linha.split(";");
        String idFatura = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("IDFATURA")];
        String cnpjCliente = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("CNPJCLIENTE")];
        String participante = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("PARTICIPANTE")];
        String vlrOperacao = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("VLROPERACAO")];
        String codProd = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("CODPROD")];
        String codCtoBcoInt = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("CODCTABCOINT")];
        String statusFatura = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("STATUSFATURA")];
        String motivoStatus = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("MOTIVOSTATUS")];
        String dtFatura = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("DTFATURA")];
        String dtBaixa = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("DTBAIXA")];
        String vlrBaixa = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("VLRBAIXA")];
        String vlrAberto = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("VLRABERTO")];
        String tipMovimento = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("TIPMOVIMENTO")];
        String cnpjParcCobranca = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("CNPJPARCCOBR")];
        Timestamp agora = new Timestamp(System.currentTimeMillis());
        BigDecimal codUsuario = usuDAO.findByPK(ctx.getUsuarioLogado()).asBigDecimal("CODUSU");
        String tipoParceiro = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("TIPOPARCCOBR")];
        String parteGrafeno = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("PARTEGRAFENO")];
        String repasse = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("REPASSE")];
        String cnpjEmpresa = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("CNPJEMP")];
        String codConta = linhaSeparadas[this.arquivoUtilsCusto.getIndexCabecalho("CODCONTA")];
        
        FinanceirosModel financeiro = new FinanceirosModel(
            verificaEretornaBigDecimal(idFatura),
            cnpjCliente,
            participante.length() > 100 ? participante.substring(0, 100) : participante.trim(),
            verificaEretornaBigDecimal(vlrOperacao),
            verificaEretornaBigDecimal(codProd),
            verificaEretornaBigDecimal(codCtoBcoInt),
            statusFatura,
            motivoStatus,
            verificaEretornaTimestamp(dtFatura),
            verificaEretornaTimestamp(dtBaixa),
            verificaEretornaBigDecimal(vlrBaixa),
            verificaEretornaBigDecimal(vlrAberto),
            tipMovimento,
            cnpjParcCobranca,
            agora,
            codUsuario,
            tipoParceiro,
            verificaEretornaBigDecimal(parteGrafeno),
            verificaEretornaBigDecimal(repasse),
            cnpjEmpresa,
            verificaEretornaBigDecimal(codConta));
        
        return financeiro;
    }

    private void inserirFinanceiroAnalitico(FinanceirosModel financeiro) throws Exception {
        DynamicVO financeiroAnalitico = financeirosDAO.create()
            .set("IDFATURA", financeiro.getIdFatura())
            .set("CNPJCLIENTE", financeiro.getCnpjCliente())
            .set("PARTICIPANTE", financeiro.getParticipante())
            .set("VLROPERACAO", financeiro.getVlrOperacao())
            .set("CODPROD", financeiro.getCodProd())
            .set("CODCTABCOINT", financeiro.getCodCtoBcoInt())
            .set("STATUSFATURA", financeiro.getStatusFatura())
            .set("MOTIVOSTATUS", financeiro.getMotivoStatus())
            .set("DTFATURA", financeiro.getDtFatura())
            .set("DTBAIXA", financeiro.getDtBaixa())
            .set("VLRBAIXA", financeiro.getVlrBaixa())
            .set("VLRABERTO", financeiro.getVlrAberto())
            .set("TIPMOVIMENTO", financeiro.getTipMovimento())
            .set("CNPJPARCCOBR", financeiro.getCnpjParcCobranca())
            .set("CODUSUINC", financeiro.getCodUsuInclusao())
            .set("DHINCLUSAO", financeiro.getDhInclusao())
            .set("TIPOPARCCOBR", financeiro.getTipoParceiro())
            .set("PARTEGRAFENO", financeiro.getParteGrafeno())
            .set("REPASSE", financeiro.getRepasse())
            .set("CNPJEMP", financeiro.getCnpjEmp())
            .set("CODCONTA", financeiro.getCodConta())
            .set("IDIMPORTACAO", idTelaArquivo)
            .save();
            
        // Se precisar salvar no movGeradosDAO, pode fazer aqui tambam
        /*movGeradosDAO.create()
            .set("IDIMPORTACAO", this.idTelaArquivo)
            .set("IDMOVIMENTO", financeiroAnalitico.asBigDecimal("ID"))
            .save();*/
    }
    
	private void limpaLog() throws Exception {
		SessionHandle hnd = null;
		try {
			hnd = JapeSession.open();
	        hnd.setCanTimeout(false);

			hnd.execWithTX(new JapeSession.TXBlock() {
				public void doWithTx() throws Exception {
					logDAO.deleteByCriteria("IDIMPORTACAO = ?", idTelaArquivo);
				}
			});

		} finally {
			JapeSession.close(hnd);
		}
	}
    
    private void verificaCodProduto(String codprodString) throws Exception {

        if (isNuloOuemBranco(codprodString)) {
            geraErro("Codigo do produto em branco");
            return;
        }
        	
    	if (produtoDAO.findByPK(new BigDecimal(codprodString)) == null) {
    		geraErro("Produto '" + codprodString + "' nao encontrado");
    	}
        
    }
    
    private void isNuLoGenerico(String campo) throws Exception {
    	if(isNuloOuemBranco(campo)) {
    		geraErro(campo+" Esta em branco");
    		return;
    	}
    }
    
    
    private void verificaCNPJCliente(String cnpjCliente, String cnpjParcCobranca) throws Exception {

        if (isNuloOuemBranco(cnpjCliente) && isNuloOuemBranco(cnpjParcCobranca)) {
            geraErro("CNPJ do cliente em branco");
            return;
        }
        
        if(!isNuloOuemBranco(cnpjCliente)) {
        	if (parceiroDAO.findOne("CGC_CPF = ?",cnpjCliente) == null) {
        		geraErro("CNPJ '" + cnpjCliente + "' nao encontrado no sistema");
        	}
        }else {
            if(!isNuloOuemBranco(cnpjParcCobranca)) {
            	if (parceiroDAO.findOne("CGC_CPF = ?",cnpjParcCobranca) == null) {
            		geraErro("CNPJ do parceiro Cobranaa'" + cnpjParcCobranca + "' nao encontrado no sistema");
            	}
            }
        }
     
    }
    
    private void verificaTipoParceiro(String tipoParceiro) throws Exception {
        if (tipoParceiro != null) {
            String tipoTrimmed = tipoParceiro.trim();
            if (!tipoTrimmed.isEmpty() && !"OR".equals(tipoTrimmed) && !"TE".equals(tipoTrimmed)) {
                geraErro("Tipo do Parceiro nao a uma opaao do sistema: Originador(OR), Terceiro(TE) ou Titular(Deixar em branco)!");
            }
        }
    }
    
    private void verificaTipoMovimento(String tipoMovimento) throws Exception {
        if (isNuloOuemBranco(tipoMovimento)) {
            geraErro("Tipo do Movimento em branco!");
            return;
        }
            	
    	if(!"F".equals(tipoMovimento.trim()) && !"C".equals(tipoMovimento.trim()) && !"E".equals(tipoMovimento.trim())) {
    		 geraErro("Tipo do Movimento nao a uma opaao do sistema: Faturamento(F), Cancelado(C) ou Estorno(E)!");
             return;
    	}
    
        
    }
    
    private void verificaEmpresa(String cnpjEmpresa) throws Exception {
        if (isNuloOuemBranco(cnpjEmpresa)) {
            geraErro("CNPJEMP em branco!");
            return;
        }
            	
    	if(empresaDAO.findOne("CGC = ?",cnpjEmpresa) == null) {
    		 geraErro("Empresa nao foi encontrada no sistema, CNPJEMP invalido");
             return;
    	}
    
        
    }
    
    private void verificaCliente(String cnpjParc) throws Exception {
        if (isNuloOuemBranco(cnpjParc)) {
            geraErro("CNPJCLIENTE em branco!");
            return;
        }
            	
    	if(parceiroDAO.findOne("CGC_CPF = ?",cnpjParc) == null) {
    		 geraErro("Cliente nao foi encontrado no sistema, CNPJCLIENTE invalido");
             return;
    	}
    
        
    }
    
    private void verificaClienteCobranca(String cnpjParcCobr) throws Exception {
        if (isNuloOuemBranco(cnpjParcCobr)) {
            geraErro("CNPJPARCCOBR em branco!");
            return;
        }
            	
    	if(parceiroDAO.findOne("CGC_CPF = ?",cnpjParcCobr) == null) {
    		 geraErro("Cliente nao foi encontrado no sistema, CNPJPARCCOBR invalido");
             return;
    	}
    
        
    }
    
    private void verificaMotivoStatus(String motivoStatus) throws Exception {
        if (isNuloOuemBranco(motivoStatus)) {
            geraErro("Motivo do Status em branco!");
            return;
        }
    	
    	if(!"PN".equals(motivoStatus.trim()) && !"PE".equals(motivoStatus.trim()) && !"PG".equals(motivoStatus.trim()) && !"RM".equals(motivoStatus.trim())) {
    		 geraErro("Motivo do Status nao a uma opaao do sistema: Pendente(PN), Perda(PE), Pago(PG) ou Recebimento em outro meio(RM) !");
             return;
    	}
    
        
    }
    
    private void verificaStatusFatura(String statusFatura) throws Exception {
        if (isNuloOuemBranco(statusFatura)) {
            geraErro("Status da Fatura em branco!");
            return;
        }
    	
    	if(!"BA".equals(statusFatura.trim()) && !"PA".equals(statusFatura.trim()) && !"PE".equals(statusFatura.trim())) {
    		 geraErro("Status da Fatura nao a uma opaao do sistema: Baixado(BA), Baixa Parcial(PA) ou Pendente(PE)!");
             return;
    	}

    }
    
    private boolean isNuloOuemBranco(String string) {
        return !(string != null && !string.trim().equals(""));
    }
	
    private BigDecimal getIdTelaArquivo(ContextoAcao ctx) throws Exception {
        Registro[] linhas = ctx.getLinhas();
        if (linhas.length == 0) {
        	throw new Exception("Nenhuma linha selecionada");
        }
        for (Registro registro : linhas) {
            this.idTelaArquivo = (BigDecimal) registro.getCampo("IDIMPORTACAO");
        }
		return idTelaArquivo;
    }
	
    private void geraErro(String erro) {
        SessionHandle hnd = null;
        try {
            hnd = JapeSession.open();
	        hnd.setCanTimeout(false);
            BigDecimal idTelaArquivoFinal = this.idTelaArquivo;
            int contadorLinhasFinal = this.contadorLinhasArquivo;
            
            final String erroFinal = (erro.length() > 98) ? erro.substring(0, 98) : erro;
            
            hnd.execWithTX(new JapeSession.TXBlock() {
                public void doWithTx() throws Exception {
                    logDAO.create()
                            .set("IDIMPORTACAO", idTelaArquivoFinal)
                            .set("ERRO", erroFinal)
                            .set("LINHAERRO", new BigDecimal(contadorLinhasFinal))
                            .save();
                }
            });
            this.isErro = true;
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JapeSession.close(hnd);
        }
    }
    
    private boolean verificaStatusImportacao() throws Exception {
    	return importaVO.asString("STATUSIMPORT")!= null && importaVO.asString("STATUSIMPORT").equals("Importado com sucesso");
    }
    
    private void encontraImportacao() throws Exception {
        this.importaVO = this.importadorDAO.findByPK(this.idTelaArquivo);
    }
    
	private void insereStatusErroImportacao() throws Exception {
   	 SessionHandle hnd = null;
	    try {
	        hnd = JapeSession.open();
	        hnd.setCanTimeout(false);
	        JapeWrapper importadorDAO = this.importadorDAO;
	        DynamicVO importaVO = this.importaVO;
	        
	        hnd.execWithTX(new JapeSession.TXBlock() {
	            public void doWithTx() throws Exception {
	        		BigDecimal codUsu = usuDAO.findByPK(ctx.getUsuarioLogado()).asBigDecimal("CODUSU");

	        		importadorDAO.prepareToUpdate(importaVO)
	        		.set("STATUSIMPORT", "Erro")
	        		.set("DHIMPORT", TimeUtils.getNow())
	        		.set("CODUSUIMPORT", codUsu)
	        		.update();
		    }
	        });
	        
	    } finally {
	        JapeSession.close(hnd);
	    }

	}
    
	private void insereDadosImportacao() throws Exception {
		SessionHandle hnd = null;
		DynamicVO importaVO = this.importaVO;
		try {
			hnd = JapeSession.open();
			hnd.setCanTimeout(false);
			hnd.execWithTX(new JapeSession.TXBlock() {
				public void doWithTx() throws Exception {
					BigDecimal codUsu = usuDAO.findByPK(ctx.getUsuarioLogado()).asBigDecimal("CODUSU");

					importadorDAO.prepareToUpdate(importaVO)
					.set("DHIMPORT", TimeUtils.getNow())
							.set("CODUSUIMPORT", codUsu)
							.set("STATUSIMPORT", "Importado com sucesso")
							.update();
				}
			});

		} finally {
			JapeSession.close(hnd);
		}

	}
    
    public BigDecimal verificaEretornaBigDecimal(String linha) {
    	
    	if(linha == null ) {
    		return null;
    	}
        try {
            linha = linha.replace(",", ".");
            linha = linha.replace("\n", "");
            return new BigDecimal(linha.trim());
        } catch (Exception e) {
            return null;
        }
    }
    
    public Timestamp verificaEretornaTimestamp(String linha) {
        if (linha == null || linha.trim().isEmpty()) {
            return null;
        }
        
        try {
            linha = linha.trim();
            
            String dataISO = linha.substring(6, 10) + "-" + 
                             linha.substring(3, 5) + "-" + 
                             linha.substring(0, 2) + " 00:00:00";
            
            return Timestamp.valueOf(dataISO);
            
        } catch (Exception e) {
            return null;
        }
    }

}
