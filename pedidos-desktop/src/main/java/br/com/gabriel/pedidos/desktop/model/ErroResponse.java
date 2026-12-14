package br.com.gabriel.pedidos.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ErroResponse(int status, String mensagem, List<String> detalhes) {
}