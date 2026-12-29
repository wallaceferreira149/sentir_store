import { httpClient } from "@/api/httpClient";

export interface Pagina<T> {
	itens: T[];
	pagina: number;
	tamanho: number;
	total: number;
}

export interface ClienteResumo {
	id: string;
	nome: string;
	telefone: string;
	ativo: boolean;
	consentimentoEm: string;
	criadoEm: string;
}

export interface Endereco {
	id: string;
	cep: string;
	logradouro: string;
	numero: string;
	complemento?: string;
	bairro: string;
	cidade: string;
	uf: string;
	padrao: boolean;
}

export interface ClienteDetalhe extends ClienteResumo {
	enderecos: Endereco[];
	codigoAcesso?: string;
}

export interface NovoCliente {
	nome: string;
	telefone: string;
	consentimento: boolean;
}

export function listarClientes(busca: string, pagina: number) {
	const parametros = new URLSearchParams({
		pagina: String(pagina),
		tamanho: "20",
	});
	if (busca.trim()) parametros.set("busca", busca.trim());
	return httpClient.get<Pagina<ClienteResumo>>(
		`/api/v1/clientes?${parametros.toString()}`,
	);
}

export function criarCliente(dados: NovoCliente) {
	return httpClient.post<ClienteDetalhe>("/api/v1/clientes", dados);
}

export function reemitirCodigo(clienteId: string) {
	return httpClient.post<{ codigoAcesso: string }>(
		`/api/v1/clientes/${clienteId}/codigo-acesso`,
	);
}
