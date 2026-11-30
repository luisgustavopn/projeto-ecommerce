package br.com.ecommerce.model.produto;

import br.com.ecommerce.enums.UnidadeFederativa;
import br.com.ecommerce.model.Endereco;
import br.com.ecommerce.util.ObjetoSerializavel;

public class ProdutoFisico extends Produto implements ObjetoSerializavel {
	    private double pesoKg;
	    private double alturaCm;
	    private double larguraCm;
	    private double profundidadeCm;

	    public ProdutoFisico(String id, String nome, String descricao, double precoBase, int estoque, double pesoKg, double alturaCm, double larguraCm, double profundidadeCm){
            super(id, nome, descricao, precoBase, estoque);
            this.pesoKg = pesoKg;
			this.alturaCm = alturaCm;
			this.larguraCm = larguraCm;
			this.profundidadeCm = profundidadeCm;
        }

	    public double calcularFrete(Endereco destino){
			if(destino.getUf() == UnidadeFederativa.CE || destino.getUf() == UnidadeFederativa.PB){
				return 15;
			} else if(destino.getUf() == UnidadeFederativa.PE || destino.getUf() == UnidadeFederativa.AL || destino.getUf() == UnidadeFederativa.SE){
				return 20;
			} else if (destino.getUf() == UnidadeFederativa.MA || destino.getUf() == UnidadeFederativa.PI || destino.getUf() == UnidadeFederativa.BA) {
				return 25;
			} else if(destino.getUf() == UnidadeFederativa.GO || destino.getUf() == UnidadeFederativa.DF || destino.getUf() == UnidadeFederativa.MG || destino.getUf() == UnidadeFederativa.ES || destino.getUf() == UnidadeFederativa.RJ){
				return 30;
			} else if (destino.getUf() == UnidadeFederativa.AP || destino.getUf() == UnidadeFederativa.PA || destino.getUf() == UnidadeFederativa.TO) {
				return 40;
			}else if(destino.getUf() == UnidadeFederativa.MS || destino.getUf() == UnidadeFederativa.SP || destino.getUf() == UnidadeFederativa.PR || destino.getUf() == UnidadeFederativa.SC || destino.getUf() == UnidadeFederativa.RS){
				return 45;
			}else if(destino.getUf() == UnidadeFederativa.RR || destino.getUf() == UnidadeFederativa.AM || destino.getUf() == UnidadeFederativa.AC || destino.getUf() == UnidadeFederativa.RO || destino.getUf() == UnidadeFederativa.MT){
				return 50;
			}
			return 0;
		};

	    public boolean isEntregaImediata() {
			return false;
		}

		@Override
		public String formatarLinhaArquivo() {
			return id + ";" + nome + ";" + descricao + ";" + precoBase + ";" + estoque + ";" + pesoKg + ";" + alturaCm + ";" + larguraCm + ";" + profundidadeCm + ";" + getAtivo();
		}

		//Getters e Setters

		public double getPesoKg() {
			return pesoKg;
		}

		public void setPesoKg(double pesoKg) {
			this.pesoKg = pesoKg;
		}

		public double getAlturaCm() {
			return alturaCm;
		}

		public void setAlturaCm(double alturaCm) {
			this.alturaCm = alturaCm;
		}

		public double getLarguraCm() {
			return larguraCm;
		}

		public void setLarguraCm(double larguraCm) {
			this.larguraCm = larguraCm;
		}

		public double getProfundidadeCm() {
			return profundidadeCm;
		}

		public void setProfundidadeCm(double profundidadeCm) {
			this.profundidadeCm = profundidadeCm;
		}

}
