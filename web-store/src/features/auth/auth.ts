export type Papel = "ADMIN" | "LOJISTA";

export interface Usuario {
	id: string;
	nome: string;
	email: string;
	papel: Papel;
	lojaId?: string;
	lojaNome?: string;
}

export interface Session {
	accessToken: string;
	refreshToken: string;
	usuario: Usuario;
}

const CHAVE = "renata.session";

function ler(): Session | null {
	try {
		const bruto = localStorage.getItem(CHAVE);
		return bruto ? (JSON.parse(bruto) as Session) : null;
	} catch {
		return null;
	}
}

let session: Session | null = ler();

export const auth = {
	session: () => session,
	usuario: () => session?.usuario ?? null,
	autenticado: () => Boolean(session?.accessToken),
	salvar(nova: Session) {
		session = nova;
		localStorage.setItem(CHAVE, JSON.stringify(nova));
	},
	refreshTokens(accessToken: string, refreshToken: string) {
		if (!session) return;
		session = { ...session, accessToken, refreshToken };
		localStorage.setItem(CHAVE, JSON.stringify(session));
	},
	clean() {
		session = null;
		localStorage.removeItem(CHAVE);
	},
};
