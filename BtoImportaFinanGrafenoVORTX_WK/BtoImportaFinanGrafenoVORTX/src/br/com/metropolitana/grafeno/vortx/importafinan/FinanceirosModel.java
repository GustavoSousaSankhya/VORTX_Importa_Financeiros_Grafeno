package br.com.metropolitana.grafeno.vortx.importafinan;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class FinanceirosModel {
	
	private BigDecimal idFatura;
	private String cnpjCliente;
	private String participante;
	private BigDecimal vlrOperacao;
	private BigDecimal codProd;
	private BigDecimal codCtoBcoInt;
	private String statusFatura;
	private String motivoStatus;
	private Timestamp dtFatura;
	private Timestamp dtBaixa;
	private BigDecimal vlrBaixa;
	private BigDecimal vlrAberto;
	private String tipMovimento;
	private String cnpjParcCobranca;
	private Timestamp dhInclusao;
	private BigDecimal codUsuInclusao;
	private String tipoParceiro;
	private BigDecimal parteGrafeno;
	private BigDecimal repasse;
	private String cnpjEmp;
	private BigDecimal codConta;
	
	public FinanceirosModel(BigDecimal idFatura, String cnpjCliente, String participante,
			BigDecimal vlrOperacao, BigDecimal codProd, BigDecimal codCtoBcoInt, String statusFatura,
			String motivoStatus, Timestamp dtFatura, Timestamp dtBaixa, BigDecimal vlrBaixa, BigDecimal vlrAberto,
			String tipMovimento,  String cnpjParcCobranca, Timestamp dhInclusao,
			BigDecimal codUsuInclusao, String tipoParceiro, BigDecimal parteGrafeno, BigDecimal repasse, String cnpjEmp, BigDecimal codConta) {
		super();
		this.idFatura = idFatura;
		this.cnpjCliente = cnpjCliente;
		this.participante = participante;
		this.vlrOperacao = vlrOperacao;
		this.codProd = codProd;
		this.codCtoBcoInt = codCtoBcoInt;
		this.statusFatura = statusFatura;
		this.motivoStatus = motivoStatus;
		this.dtFatura = dtFatura;
		this.dtBaixa = dtBaixa;
		this.vlrBaixa = vlrBaixa;
		this.vlrAberto = vlrAberto;
		this.tipMovimento = tipMovimento;
		this.cnpjParcCobranca = cnpjParcCobranca;
		this.dhInclusao = dhInclusao;
		this.codUsuInclusao = codUsuInclusao;
		this.tipoParceiro = tipoParceiro;
		this.parteGrafeno = parteGrafeno;
		this.repasse = repasse;
		this.cnpjEmp = cnpjEmp;
		this.codConta = codConta;
	}

	public BigDecimal getIdFatura() {
		return idFatura;
	}
	public void setIdFatura(BigDecimal idFatura) {
		this.idFatura = idFatura;
	}
	public String getCnpjCliente() {
		return cnpjCliente;
	}
	public void setCnpjCliente(String cnpjCliente) {
		this.cnpjCliente = cnpjCliente;
	}
	public String getParticipante() {
		return participante;
	}
	public void setParticipante(String participante) {
		this.participante = participante;
	}
	public BigDecimal getVlrOperacao() {
		return vlrOperacao;
	}
	public void setVlrOperacao(BigDecimal vlrOperacao) {
		this.vlrOperacao = vlrOperacao;
	}
	public BigDecimal getCodProd() {
		return codProd;
	}
	public void setCodProd(BigDecimal codProd) {
		this.codProd = codProd;
	}
	public BigDecimal getCodCtoBcoInt() {
		return codCtoBcoInt;
	}
	public void setCodCtoBcoInt(BigDecimal codCtoBcoInt) {
		this.codCtoBcoInt = codCtoBcoInt;
	}
	public String getStatusFatura() {
		return statusFatura;
	}
	public void setStatusFatura(String statusFatura) {
		this.statusFatura = statusFatura;
	}
	public String getMotivoStatus() {
		return motivoStatus;
	}
	public void setMotivoStatus(String motivoStatus) {
		this.motivoStatus = motivoStatus;
	}
	public Timestamp getDtFatura() {
		return dtFatura;
	}
	public void setDtFatura(Timestamp dtFatura) {
		this.dtFatura = dtFatura;
	}
	public Timestamp getDtBaixa() {
		return dtBaixa;
	}
	public void setDtBaixa(Timestamp dtBaixa) {
		this.dtBaixa = dtBaixa;
	}
	public BigDecimal getVlrBaixa() {
		return vlrBaixa;
	}
	public void setVlrBaixa(BigDecimal vlrBaixa) {
		this.vlrBaixa = vlrBaixa;
	}
	public BigDecimal getVlrAberto() {
		return vlrAberto;
	}
	public void setVlrAberto(BigDecimal vlrAberto) {
		this.vlrAberto = vlrAberto;
	}
	public String getTipMovimento() {
		return tipMovimento;
	}
	public void setTipMovimento(String tipMovimento) {
		this.tipMovimento = tipMovimento;
	}
	public Timestamp getDhInclusao() {
		return dhInclusao;
	}
	public void setDhInclusao(Timestamp dhInclusao) {
		this.dhInclusao = dhInclusao;
	}
	public BigDecimal getCodUsuInclusao() {
		return codUsuInclusao;
	}
	public void setCodUsuInclusao(BigDecimal codUsuInclusao) {
		this.codUsuInclusao = codUsuInclusao;
	}
	
	public String getCnpjParcCobranca() {
		return cnpjParcCobranca;
	}

	public void setCnpjParcCobranca(String cnpjParcCobranca) {
		this.cnpjParcCobranca = cnpjParcCobranca;
	}
	
	

	public String getTipoParceiro() {
		return tipoParceiro;
	}

	public void setTipoParceiro(String tipoParceiro) {
		this.tipoParceiro = tipoParceiro;
	}

	public BigDecimal getParteGrafeno() {
		return parteGrafeno;
	}

	public void setParteGrafeno(BigDecimal parteGrafeno) {
		this.parteGrafeno = parteGrafeno;
	}

	public BigDecimal getRepasse() {
		return repasse;
	}

	public void setRepasse(BigDecimal repasse) {
		this.repasse = repasse;
	}
	
	public String getCnpjEmp() {
		return cnpjEmp;
	}

	public void setCnpjEmp(String cnpjEmp) {
		this.cnpjEmp = cnpjEmp;
	}

	public BigDecimal getCodConta() {
		return codConta;
	}

	public void setCodConta(BigDecimal codConta) {
		this.codConta = codConta;
	}

	@Override
	public String toString() {
		return "FinanceirosModel [idFatura=" + idFatura + ", cnpjCliente=" + cnpjCliente + ", participante="
				+ participante + ", vlrOperacao=" + vlrOperacao + ", codProd=" + codProd + ", codCtoBcoInt="
				+ codCtoBcoInt + ", statusFatura=" + statusFatura + ", motivoStatus=" + motivoStatus + ", dtFatura="
				+ dtFatura + ", dtBaixa=" + dtBaixa + ", vlrBaixa=" + vlrBaixa + ", vlrAberto=" + vlrAberto
				+ ", tipMovimento=" + tipMovimento + ", cnpjParcCobranca=" + cnpjParcCobranca + ", dhInclusao="
				+ dhInclusao + ", codUsuInclusao=" + codUsuInclusao + ", tipoParceiro=" + tipoParceiro
				+ ", parteGrafeno=" + parteGrafeno + ", repasse=" + repasse + ", cnpjEmp=" + cnpjEmp + ", codConta="
				+ codConta + "]";
	}



	

	
	
	
}
