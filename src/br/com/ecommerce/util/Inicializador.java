package br.com.ecommerce.util;

import br.com.ecommerce.service.UsuarioService;

public class Inicializador {
	
	public static void before() {
		UsuarioService service = new UsuarioService();
		
		if(service.getUsuarios().isEmpty()) {
			service.cadastrarAdmin("Admin", "admin@gmail.com", "1234", "123.456.789-10", "20260001", "Administrativo");			
		}
		
	}
	
	
	
}
