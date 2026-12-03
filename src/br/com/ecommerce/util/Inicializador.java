package br.com.ecommerce.util;

import java.time.LocalDate;

import br.com.ecommerce.service.CupomDescontoService;
import br.com.ecommerce.service.ProdutoDigitalService;
import br.com.ecommerce.service.ProdutoFisicoService;
import br.com.ecommerce.service.ServiceContainer;
import br.com.ecommerce.service.UsuarioService;

public class Inicializador {

    public static void before(ServiceContainer services) {
        UsuarioService usuarioService = services.getUsuarioService();
        if (usuarioService.getUsuarios().isEmpty()) {
            usuarioService.cadastrarAdmin("Admin", "admin@gmail.com", "1234", "123.456.789-10", "20260001", "Administrativo");
            usuarioService.cadastrarCliente("Cliente", "cliente@gmail.com", "1234", "987.654.321-12");
        }

        CupomDescontoService cupomDescontoService = services.getCupomDescontoService();
        if (cupomDescontoService.getCupons().isEmpty()) {
            LocalDate validadeCupons = LocalDate.now().plusMonths(6);
            cupomDescontoService.cadastrarCupom("BEMVINDO10", 10, validadeCupons, 50.0, 100);
            cupomDescontoService.cadastrarCupom("CLIENTE15", 15, validadeCupons, 100.0, 50);
            cupomDescontoService.cadastrarCupom("TECH20", 20, validadeCupons, 200.0, 30);
            cupomDescontoService.cadastrarCupom("OFERTA5", 5, validadeCupons, 0.0, 200);
            cupomDescontoService.cadastrarCupom("PREMIUM25", 25, validadeCupons, 500.0, 10);
        }

        ProdutoDigitalService produtoDigitalService = services.getProdutoDigitalService();
        if (produtoDigitalService.carregarProdutosDigitais().isEmpty()) {
            produtoDigitalService.cadastrarProdutoDigital("E-book Java Essencial",
                    "Guia introdutório de programação Java", 49.90, 100,
                    "https://exemplo.com/java-essencial.pdf", 12.5);
            produtoDigitalService.cadastrarProdutoDigital("Curso de Git",
                    "Curso digital de controle de versão", 89.90, 80,
                    "https://exemplo.com/curso-git", 250.0);
            produtoDigitalService.cadastrarProdutoDigital("E-book Banco de Dados",
                    "Material sobre modelagem e SQL", 39.90, 120,
                    "https://exemplo.com/banco-de-dados.pdf", 18.0);
            produtoDigitalService.cadastrarProdutoDigital("Curso de Orientação a Objetos",
                    "Curso digital de orientação a objetos", 119.90, 60,
                    "https://exemplo.com/curso-poo", 420.0);
            produtoDigitalService.cadastrarProdutoDigital("Pacote de Ícones UI",
                    "Coleção digital de ícones para interfaces", 24.90, 200,
                    "https://exemplo.com/icones-ui.zip", 35.0);
        }

        ProdutoFisicoService produtoFisicoService = services.getProdutoFisicoService();
        if (produtoFisicoService.carregarProdutosFisicos().isEmpty()) {
            produtoFisicoService.cadastrarProdutoFisico("Teclado USB",
                    "Teclado padrão ABNT2", 99.90, 30, 0.75, 3.0, 44.0, 14.0);
            produtoFisicoService.cadastrarProdutoFisico("Mouse Óptico",
                    "Mouse USB com três botões", 49.90, 50, 0.12, 4.0, 11.0, 6.5);
            produtoFisicoService.cadastrarProdutoFisico("Headset Estéreo",
                    "Fone com microfone integrado", 159.90, 25, 0.35, 19.0, 18.0, 9.0);
            produtoFisicoService.cadastrarProdutoFisico("Webcam HD",
                    "Câmera USB para chamadas de vídeo", 199.90, 20, 0.20, 7.0, 10.0, 6.0);
            produtoFisicoService.cadastrarProdutoFisico("Suporte para Notebook",
                    "Suporte ajustável de mesa", 89.90, 35, 0.90, 5.0, 26.0, 23.0);
        }

        services.getProdutoService().carregarProdutos();
    }
}
