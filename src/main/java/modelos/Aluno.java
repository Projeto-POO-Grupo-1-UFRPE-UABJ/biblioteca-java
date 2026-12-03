package modelos;

public class Aluno extends Usuario {

	    public Aluno(int id, String nome, String matricula) {
	        super(id, nome, matricula);
	    }

		public Aluno(int id, String nome, String matricula, int limite) {
    		super(id, nome, matricula, limite);
		}

		public Aluno(int id, String nome, String matricula, int limite, double multaPendente) {
			super(id, nome, matricula, limite, multaPendente);
		}
	 
	    @Override
	    public int getPrazo() {
	        return 7;       
	    }
	 
	    @Override
	    public double getTaxa() {
	        return 1.00;  
	    }
	 
	    @Override
	    public int getLimiteMaximo() {
	        return 3;  
	    }
	 
	    @Override
	    public String getTipo() {
	        return "Aluno";
	    }
	}
