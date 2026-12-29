import axios, {
	type AxiosError,
	type AxiosInstance,
	type AxiosRequestConfig,
} from "axios";
import { auth } from "@/features/auth/auth";
import { ApiError } from "./apiError";

// Base URL: em dev usa o proxy do Vite (/api -> localhost:8080);
// em produção, preencha VITE_API_URL com a URL do backend.
const BASE = import.meta.env.VITE_API_URL ?? "";

// Instância axios configurada
const api: AxiosInstance = axios.create({
	baseURL: BASE,
	timeout: 10_000,
});

// --- Interceptor de requisição: injeta token JWT ---
api.interceptors.request.use(
	(config) => {
		const session = auth.session();
		if (session?.accessToken && config.headers) {
			config.headers.Authorization = `Bearer ${session.accessToken}`;
		}
		return config;
	},
	(error) => Promise.reject(error),
);

// --- Interceptor de resposta: trata 204, converte AxiosError -> ApiError e tenta refresh em 401 ---
api.interceptors.response.use(
	(response) => {
		// 204 No Content → retorna undefined para o consumidor
		if (response.status === 204) return undefined;
		return response.data;
	},
	async (error: AxiosError) => {
		const originalRequest = error.config as AxiosRequestConfig & {
			_retry?: boolean;
		};

		// Se 401 e ainda não tentou renovar, tenta renovar a sessão
		if (error.response?.status === 401 && !originalRequest._retry) {
			originalRequest._retry = true;

			const atual = auth.session();
			if (atual?.refreshToken) {
				try {
					const resp = await axios.post(`${BASE}/api/v1/auth/refresh`, {
						refreshToken: atual.refreshToken,
					});
					const data = resp.data as {
						accessToken: string;
						refreshToken: string;
					};
					auth.refreshTokens(data.accessToken, data.refreshToken);

					// Repete a requisição original com o novo token
					return api(originalRequest);
				} catch {
					// Falha no refresh → limpa sessão e lança erro para o consumidor tratar (ex: redirect login)
					auth.clean();
				}
			} else {
				auth.clean();
			}
		}

		// Conversão AxiosError -> ApiError (ProblemDetail)
		let problem: {
			status: number;
			detail?: string;
			title?: string;
			errors?: Record<string, string>;
		} = { status: error.response?.status ?? 0 };

		try {
			problem = {
				...problem,
				...(error.response?.data ?? {
					detail: error.message ?? "Erro desconhecido",
				}),
			};
		} catch {
			problem.detail = error.message ?? "Erro de rede";
		}

		// TODO: Corrigir com a classe ApiError
		// Lança ApiError compatível com o usado em src/lib/api.ts
		// const ApiErrorClass = (globalThis as any).___ApiErrorClass;
		if (typeof ApiErrorClass === "function") {
			throw new ApiError(problem.status, problem);
			// throw new ApiErrorClass(problem.status, problem);
		}

		// Fallback: lança erro estruturado
		const err = new Error(problem.detail ?? "Erro desconhecido") as any;
		err.status = problem.status;
		err.problem = problem;
		throw err;
	},
);

// --- Tipagem auxiliar ---
type ApiResponse<T> = T extends undefined ? undefined : T;

// --- Exporta a instância axios configurada com métodos de conveniência ---
export const httpClient = {
	// GET
	get<T>(path: string, config?: AxiosRequestConfig) {
		return api.get<T, ApiResponse<T>>(path, config);
	},
	// POST
	post<T, R = T>(path: string, body?: unknown, config?: AxiosRequestConfig) {
		return api.post<R, ApiResponse<R>>(path, body, config);
	},
	// PUT
	put<T, R = T>(path: string, body?: unknown, config?: AxiosRequestConfig) {
		return api.put<R, ApiResponse<R>>(path, body, config);
	},
	// PATCH
	patch<T, R = T>(path: string, body?: unknown, config?: AxiosRequestConfig) {
		return api.patch<R, ApiResponse<R>>(path, body, config);
	},
	// DELETE
	delete<T>(path: string, config?: AxiosRequestConfig) {
		return api.delete<T, ApiResponse<T>>(path, config);
	},
	// Upload com FormData
	upload<T>(path: string, file: File, fields: Record<string, string> = {}) {
		const data = new FormData();
		data.append("arquivo", file);
		for (const [key, value] of Object.entries(fields)) {
			data.append(key, value);
		}
		return api.post<T, ApiResponse<T>>(path, data, {
			headers: { "Content-Type": "multipart/form-data" },
		});
	},
} as const;
