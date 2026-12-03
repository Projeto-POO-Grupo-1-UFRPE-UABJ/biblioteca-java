package modelos;

public abstract class Usuario {
	
	private int id;
	private String nome;
	private String matricula;
	private int limite;
	private double multaPendente;
	
	public Usuario(int id, String nome, String matricula) {
		this.nome = nome;
		this.id = id;
		this.matricula = matricula;
		this.limite = 0;
		this.multaPendente = 0;
	}

	public Usuario(int id, String nome, String matricula, int limite) {
    	this.id = id;
    	this.nome = nome;
    	this.matricula = matricula;
    	this.limite = limite;
		this.multaPendente = 0;
	}

	public Usuario(int id, String nome, String matricula, int limite, double multaPendente) {
		this.id = id;
		this.nome = nome;
		this.matricula = matricula;
		this.limite = limite;
		this.multaPendente = Math.max(0.0, multaPendente);
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public void setMatricula(String matricula) {
		this.matricula = matricula;
	}

	public int getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getMatricula() {
		return matricula;
	}

	public int getLimite() {
		return limite;
	}

	public double getMultaPendente() {
		return multaPendente;
	}
	
	public boolean temLimite() {
		return limite < getLimiteMaximo();
	}

	public void somarLimite() {
		if (limite < getLimiteMaximo()) {
        	limite++;
    	}
	}

	public void subtrairLimite() {
		if(limite > 0) {
			limite--;
		}
	}

	public boolean temMulta() {
		return multaPendente > 0.0;
	}

	public void adicionarMulta(double valor) {
		if (valor > 0) {
			this.multaPendente += valor;
		}
	}

	public void quitarMulta() {
		this.multaPendente = 0.0;
	}
	
	public abstract int getPrazo();       
	 
    public abstract double getTaxa();     
 
    public abstract int getLimiteMaximo();
 
    public abstract String getTipo(); 
    
}
