export type Role = "ADMIN" | "LOJISTA";

export interface User {
	id: string;
	nome: string;
	email: string;
	role: Role;
	lojaId?: string;
	lojaNome?: string;
}

export interface Session {
	accessToken: string;
	refreshToken: string;
	user: User;
}

const KEY = "renata.session";

function read(): Session | null {
	try {
		const raw = localStorage.getItem(KEY);
		return raw ? (JSON.parse(raw) as Session) : null;
	} catch {
		return null;
	}
}

let session: Session | null = read();

export const auth = {
	session: () => session,
	user: () => session?.user ?? null,
	isAuthenticated: () => Boolean(session?.accessToken),
	save(newSession: Session) {
		session = newSession;
		localStorage.setItem(KEY, JSON.stringify(newSession));
	},
	refreshTokens(accessToken: string, refreshToken: string) {
		if (!session) return;
		session = { ...session, accessToken, refreshToken };
		localStorage.setItem(KEY, JSON.stringify(session));
	},
	clean() {
		session = null;
		localStorage.removeItem(KEY);
	},
};
